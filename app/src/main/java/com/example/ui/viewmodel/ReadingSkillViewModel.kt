package com.example.ui.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.GeneratedQuizQuestion
import com.example.data.ai.ReadingCoachAiService
import com.example.data.catalog.ComicCatalog
import com.example.data.local.InkPanelDatabase
import com.example.data.local.QuizAttemptEntity
import com.example.data.local.ReadingSessionEntity
import com.example.data.local.VocabWordEntity
import com.example.data.model.ComicBook
import com.example.data.repository.StoreRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

private const val TAG = "ReadingSkillVM"

sealed interface QuizUiState {
    data object Idle : QuizUiState
    data class Loading(val comicTitle: String) : QuizUiState
    data class Active(
        val comic: ComicBook,
        val questions: List<GeneratedQuizQuestion>,
        val selectedAnswers: Map<Int, Int> = emptyMap(),
        val submitted: Boolean = false
    ) : QuizUiState
    data class Error(val message: String) : QuizUiState
}

sealed interface CoachTipUiState {
    data object Idle : CoachTipUiState
    data object Loading : CoachTipUiState
    data class Streaming(val text: String) : CoachTipUiState
    data class Success(val text: String) : CoachTipUiState
    data class Error(val message: String) : CoachTipUiState
}

sealed interface VocabGenUiState {
    data object Idle : VocabGenUiState
    data object Loading : VocabGenUiState
    data class Error(val message: String) : VocabGenUiState
}

data class ReadingBadge(
    val id: String,
    val title: String,
    val requirement: String,
    val unlocked: Boolean
)

data class ReadingSkillUiState(
    val selectedComicId: String = "razors_edge",
    val sessions: List<ReadingSessionEntity> = emptyList(),
    val vocabWords: List<VocabWordEntity> = emptyList(),
    val quizAttempts: List<QuizAttemptEntity> = emptyList(),
    val dailyPageGoal: Int = 5,
    val pagesToday: Int = 0,
    val totalPagesLogged: Int = 0,
    val totalWordsRead: Int = 0,
    val avgWpm: Int = 0,
    val dayStreak: Int = 0,
    val comprehensionPercent: Int = 0,
    val xpPoints: Int = 0,
    val levelTitle: String = "Apprentice Reader",
    val badges: List<ReadingBadge> = emptyList()
) {
    val selectedComic: ComicBook
        get() = ComicCatalog.getById(selectedComicId) ?: ComicCatalog.comics.first()

    val masteredVocabCount: Int
        get() = vocabWords.count { it.isMastered }
}

class ReadingSkillViewModel(application: Application) : AndroidViewModel(application) {

    private val database = InkPanelDatabase.getInstance(application)
    private val repository = StoreRepository(database)
    private val aiService = ReadingCoachAiService()

    private val selectedComicId = MutableStateFlow(ComicCatalog.comics.first().id)

    private val _quizState = MutableStateFlow<QuizUiState>(QuizUiState.Idle)
    val quizState: StateFlow<QuizUiState> = _quizState.asStateFlow()

    private val _coachTipState = MutableStateFlow<CoachTipUiState>(CoachTipUiState.Idle)
    val coachTipState: StateFlow<CoachTipUiState> = _coachTipState.asStateFlow()

    private val _vocabGenState = MutableStateFlow<VocabGenUiState>(VocabGenUiState.Idle)
    val vocabGenState: StateFlow<VocabGenUiState> = _vocabGenState.asStateFlow()

    val skillState: StateFlow<ReadingSkillUiState> = combine(
        selectedComicId,
        repository.readingSessions,
        repository.vocabWords,
        repository.quizAttempts,
        repository.preferences
    ) { comicId, sessions, vocab, quizzes, prefs ->
        val totalSeconds = sessions.sumOf { it.durationSeconds }
        val totalWords = sessions.sumOf { it.wordsRead }
        val totalPages = sessions.sumOf { it.pagesRead }
        val avgWpm = if (totalSeconds >= 5) {
            ((totalWords.toFloat() / totalSeconds) * 60f).toInt().coerceIn(30, 600)
        } else 0

        val startOfDay = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val pagesToday = sessions.filter { it.completedAt >= startOfDay }.sumOf { it.pagesRead }
        val uniqueDays = sessions.map { it.completedAt / 86_400_000L }.toSet().size
        val quizAnswered = quizzes.sumOf { it.totalQuestions }
        val quizCorrect = quizzes.sumOf { it.score }
        val compPercent = if (quizAnswered > 0) ((quizCorrect.toFloat() / quizAnswered) * 100f).toInt() else 0
        val masteredCount = vocab.count { it.isMastered }
        val usedTts = sessions.any { it.usedReadAloud }

        val xp = totalPages * 25 + quizCorrect * 40 + masteredCount * 20
        val levelTitle = when {
            xp >= 1200 -> "Archive Master"
            xp >= 650 -> "Graphic Scholar"
            xp >= 300 -> "Panel Sleuth"
            xp >= 100 -> "Page Turner"
            else -> "Apprentice Reader"
        }

        val badges = listOf(
            ReadingBadge("first_session", "First Read", "Finish 1 reading session", sessions.isNotEmpty()),
            ReadingBadge("daily_goal", "Goal Getter", "Hit daily page target", pagesToday >= prefs.dailyPageGoal),
            ReadingBadge("quiz_ace", "Quiz Ace", "Score 100% on a quiz", quizzes.any { it.totalQuestions > 0 && it.score == it.totalQuestions }),
            ReadingBadge("word_hunter", "Word Hunter", "Master 3 vocab words", masteredCount >= 3),
            ReadingBadge("audio_reader", "Story Listener", "Use Read-Aloud narration", usedTts),
            ReadingBadge("speed_reader", "Swift Eye", "Read at 140+ WPM", avgWpm >= 140)
        )

        ReadingSkillUiState(
            selectedComicId = comicId,
            sessions = sessions,
            vocabWords = vocab,
            quizAttempts = quizzes,
            dailyPageGoal = prefs.dailyPageGoal,
            pagesToday = pagesToday,
            totalPagesLogged = totalPages,
            totalWordsRead = totalWords,
            avgWpm = avgWpm,
            dayStreak = uniqueDays,
            comprehensionPercent = compPercent,
            xpPoints = xp,
            levelTitle = levelTitle,
            badges = badges
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ReadingSkillUiState()
    )

    fun selectComic(comicId: String) {
        selectedComicId.value = comicId
    }

    fun setDailyPageGoal(goal: Int) {
        viewModelScope.launch {
            repository.updatePreferences { it.copy(dailyPageGoal = goal.coerceIn(2, 30)) }
        }
    }

    fun logReadingSession(
        comicId: String,
        issueId: String,
        durationSeconds: Int,
        wordsRead: Int,
        pagesRead: Int,
        usedReadAloud: Boolean
    ) {
        viewModelScope.launch {
            repository.logReadingSession(
                comicId = comicId,
                issueId = issueId,
                durationSeconds = durationSeconds,
                wordsRead = wordsRead,
                pagesRead = pagesRead,
                usedReadAloud = usedReadAloud
            )
        }
    }

    fun generateQuiz(comic: ComicBook = skillState.value.selectedComic) {
        viewModelScope.launch {
            _quizState.value = QuizUiState.Loading(comic.title)
            try {
                val questions = aiService.generateComprehensionQuiz(comic)
                if (questions.isEmpty()) {
                    _quizState.value = QuizUiState.Error("No questions generated. Please try again.")
                } else {
                    _quizState.value = QuizUiState.Active(comic = comic, questions = questions)
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Quiz generation timed out", e)
                _quizState.value = QuizUiState.Error("Quiz request timed out. Check connection and retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Quiz generation failed", e)
                _quizState.value = QuizUiState.Error(e.localizedMessage ?: "Failed to generate comprehension quiz.")
            }
        }
    }

    fun selectQuizAnswer(questionIndex: Int, optionIndex: Int) {
        val current = _quizState.value
        if (current is QuizUiState.Active && !current.submitted) {
            _quizState.value = current.copy(
                selectedAnswers = current.selectedAnswers + (questionIndex to optionIndex)
            )
        }
    }

    fun submitQuiz() {
        val current = _quizState.value
        if (current is QuizUiState.Active && !current.submitted) {
            val score = current.questions.indices.count { i ->
                current.selectedAnswers[i] == current.questions[i].correctIndex
            }
            _quizState.value = current.copy(submitted = true)
            viewModelScope.launch {
                repository.recordQuizAttempt(current.comic.id, score, current.questions.size)
            }
        }
    }

    fun dismissQuiz() {
        _quizState.value = QuizUiState.Idle
    }

    fun generateVocabDeck(comic: ComicBook = skillState.value.selectedComic) {
        viewModelScope.launch {
            _vocabGenState.value = VocabGenUiState.Loading
            try {
                val generated = aiService.generateVocabularyDeck(comic)
                val entities = generated.map { item ->
                    VocabWordEntity(
                        word = item.word.trim(),
                        comicId = comic.id,
                        pronunciation = item.pronunciation.trim(),
                        definition = item.definition.trim(),
                        example = item.example.trim()
                    )
                }
                repository.saveVocabWords(entities)
                _vocabGenState.value = VocabGenUiState.Idle
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Vocab generation timed out", e)
                _vocabGenState.value = VocabGenUiState.Error("Vocabulary request timed out. Please retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Vocab generation failed", e)
                _vocabGenState.value = VocabGenUiState.Error(e.localizedMessage ?: "Failed to generate vocabulary cards.")
            }
        }
    }

    fun toggleWordMastered(word: String, mastered: Boolean) {
        viewModelScope.launch {
            repository.setVocabMastered(word, mastered)
        }
    }

    fun deleteVocabWord(word: String) {
        viewModelScope.launch {
            repository.deleteVocabWord(word)
        }
    }

    fun requestCoachTip(comic: ComicBook = skillState.value.selectedComic) {
        viewModelScope.launch {
            _coachTipState.value = CoachTipUiState.Loading
            try {
                val snapshot = skillState.value
                val text = aiService.streamCoachTip(
                    comic = comic,
                    pagesRead = snapshot.totalPagesLogged,
                    avgWpm = snapshot.avgWpm
                ) { partial ->
                    _coachTipState.value = CoachTipUiState.Streaming(partial)
                }
                _coachTipState.value = CoachTipUiState.Success(text)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Coach tip timed out", e)
                _coachTipState.value = CoachTipUiState.Error("Coaching request timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Coach tip failed", e)
                _coachTipState.value = CoachTipUiState.Error(e.localizedMessage ?: "Could not load reading coaching tip.")
            }
        }
    }
}
