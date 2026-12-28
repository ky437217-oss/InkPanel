package com.example.data.ai

import android.util.Log
import com.example.data.model.ComicBook
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "ReadingCoachAi"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

data class GeneratedQuizQuestion(
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class GeneratedVocabItem(
    val word: String,
    val pronunciation: String,
    val definition: String,
    val example: String
)

class ReadingCoachAiService {

    private val quizSchema = Schema.obj(
        properties = mapOf(
            "questions" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "question" to Schema.string(description = "Comprehension question based on the comic excerpt"),
                        "options" to Schema.array(
                            items = Schema.string(),
                            description = "Exactly 4 concise multiple-choice answers"
                        ),
                        "correctIndex" to Schema.integer(description = "Zero-based index (0..3) of the correct option"),
                        "explanation" to Schema.string(description = "One sentence explaining why the answer is right")
                    )
                ),
                description = "Exactly 3 reading comprehension questions"
            )
        )
    )

    private val vocabSchema = Schema.obj(
        properties = mapOf(
            "words" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "word" to Schema.string(description = "A rich vocabulary word or idiom appearing in or inspired by the comic"),
                        "pronunciation" to Schema.string(description = "Simple phonetic pronunciation guide"),
                        "definition" to Schema.string(description = "Clear concise definition"),
                        "example" to Schema.string(description = "Short example sentence referencing the comic tone")
                    )
                ),
                description = "Exactly 4 vocabulary words"
            )
        )
    )

    private fun createTextModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private fun createJsonModel(modelName: String, level: ThinkingLevel, schema: Schema): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = schema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryCoachModel by lazy {
        createTextModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }
    private val fallbackCoachModel by lazy {
        createTextModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private val primaryQuizModel by lazy {
        createJsonModel("gemini-4-hydrogen", ThinkingLevel.LOW, quizSchema)
    }
    private val fallbackQuizModel by lazy {
        createJsonModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, quizSchema)
    }

    private val primaryVocabModel by lazy {
        createJsonModel("gemini-4-hydrogen", ThinkingLevel.LOW, vocabSchema)
    }
    private val fallbackVocabModel by lazy {
        createJsonModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, vocabSchema)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out; failing over to gemini-3.5-flash-lite", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient error; failing over to gemini-3.5-flash-lite", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    private fun buildComicExcerpt(comic: ComicBook): String {
        val issue = comic.issues.firstOrNull()
        val lines = mutableListOf<String>()
        lines.add("Title: ${comic.title} (${comic.genre.label}, ${comic.ageRating.label})")
        lines.add("Synopsis: ${comic.synopsis}")
        issue?.pages?.take(4)?.forEach { page ->
            lines.add("Page ${page.pageNumber}:")
            page.panels.forEach { panel ->
                panel.caption?.let { lines.add("  Caption: $it") }
                panel.bubbles.forEach { lines.add("  ${it.speaker}: \"${it.text}\"") }
            }
        }
        return lines.joinToString("\n")
    }

    suspend fun generateComprehensionQuiz(comic: ComicBook): List<GeneratedQuizQuestion> {
        val prompt = """
            You are a reading skills coach helping a graphic novel reader build comprehension and inference.
            Based ONLY on the comic excerpt below, create exactly 3 thoughtful multiple-choice questions
            (each with exactly 4 distinct options, one correct index 0..3, and a brief explanation).
            Focus on plot details, character motivation, and visual/contextual clues.

            ${buildComicExcerpt(comic)}
        """.trimIndent()

        val jsonText = runWithFallback(primaryQuizModel, fallbackQuizModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (jsonText.isBlank()) throw IllegalStateException("AI returned an empty quiz response.")

        val root = JSONObject(jsonText)
        val arr = root.getJSONArray("questions")
        return (0 until arr.length()).map { i ->
            val obj = arr.getJSONObject(i)
            val optionsArr = obj.getJSONArray("options")
            val options = (0 until optionsArr.length()).map { optionsArr.getString(it) }
            GeneratedQuizQuestion(
                question = obj.getString("question"),
                options = options,
                correctIndex = obj.getInt("correctIndex").coerceIn(0, (options.size - 1).coerceAtLeast(0)),
                explanation = obj.getString("explanation")
            )
        }
    }

    suspend fun generateVocabularyDeck(comic: ComicBook): List<GeneratedVocabItem> {
        val prompt = """
            You are a vocabulary coach for digital comic readers.
            From the comic excerpt below, pick or derive 4 evocative, useful vocabulary words that fit its genre and dialogue.
            Return word, simple phonetic pronunciation, concise definition, and one short example sentence.

            ${buildComicExcerpt(comic)}
        """.trimIndent()

        val jsonText = runWithFallback(primaryVocabModel, fallbackVocabModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (jsonText.isBlank()) throw IllegalStateException("AI returned an empty vocabulary response.")

        val root = JSONObject(jsonText)
        val arr = root.getJSONArray("words")
        return (0 until arr.length()).map { i ->
            val obj = arr.getJSONObject(i)
            GeneratedVocabItem(
                word = obj.getString("word"),
                pronunciation = obj.getString("pronunciation"),
                definition = obj.getString("definition"),
                example = obj.getString("example")
            )
        }
    }

    suspend fun streamCoachTip(
        comic: ComicBook,
        pagesRead: Int,
        avgWpm: Int,
        onPartial: (String) -> Unit
    ): String {
        val prompt = """
            You are an encouraging reading skills coach inside a free digital comic store called InkPanel.
            The reader has read $pagesRead pages total (average speed: $avgWpm words/min) and is studying "${comic.title}" (${comic.genre.label}).
            In 3 crisp, practical bullet points (under 90 words total, plain text, no markdown symbols like **), give specific advice to sharpen:
            1) Visual-to-text inference in this comic's panels
            2) Reading pacing & dialogue rhythm
            3) One active reflection prompt to try on the next page.
        """.trimIndent()

        val result = runWithFallback(primaryCoachModel, fallbackCoachModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onPartial(buffer.toString())
                }
            }
            buffer.toString()
        }
        if (result.isBlank()) throw IllegalStateException("AI coach returned an empty tip.")
        return result
    }
}
