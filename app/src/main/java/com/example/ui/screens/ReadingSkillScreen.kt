package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.catalog.ComicCatalog
import com.example.data.local.VocabWordEntity
import com.example.ui.components.ComicCoverArt
import com.example.ui.components.SectionHeader
import com.example.ui.theme.BebasNeueFamily
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalInkPanelColors
import com.example.ui.viewmodel.CoachTipUiState
import com.example.ui.viewmodel.QuizUiState
import com.example.ui.viewmodel.ReadingBadge
import com.example.ui.viewmodel.ReadingSkillUiState
import com.example.ui.viewmodel.VocabGenUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ReadingSkillScreen(
    state: ReadingSkillUiState,
    quizState: QuizUiState,
    coachTipState: CoachTipUiState,
    vocabGenState: VocabGenUiState,
    onSelectComic: (String) -> Unit,
    onSetDailyGoal: (Int) -> Unit,
    onGenerateQuiz: () -> Unit,
    onSelectQuizAnswer: (Int, Int) -> Unit,
    onSubmitQuiz: () -> Unit,
    onDismissQuiz: () -> Unit,
    onGenerateVocab: () -> Unit,
    onToggleVocabMastered: (String, Boolean) -> Unit,
    onDeleteVocab: (String) -> Unit,
    onRequestCoachTip: () -> Unit,
    onOpenReader: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalInkPanelColors.current
    val selectedComic = state.selectedComic
    val goalProgress = (state.pagesToday.toFloat() / state.dailyPageGoal.coerceAtLeast(1)).coerceIn(0f, 1f)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 860.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                Column {
                    Text(
                        text = "READING SKILLS",
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "${state.levelTitle} • ${state.xpPoints} XP • Live fluency & AI comprehension coach",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Daily Goal Ring + Core Fluency Stats
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, ext.outlineSubtle)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            // Daily Page Goal Ring
                            Box(
                                modifier = Modifier.size(92.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                val track = MaterialTheme.colorScheme.surfaceVariant
                                val fill = if (goalProgress >= 1f) ext.freeGreen else MaterialTheme.colorScheme.primary
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    drawArc(
                                        color = track,
                                        startAngle = -90f,
                                        sweepAngle = 360f,
                                        useCenter = false,
                                        style = Stroke(width = 18f, cap = StrokeCap.Round)
                                    )
                                    drawArc(
                                        color = fill,
                                        startAngle = -90f,
                                        sweepAngle = 360f * goalProgress,
                                        useCenter = false,
                                        style = Stroke(width = 18f, cap = StrokeCap.Round)
                                    )
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "${state.pagesToday}/${state.dailyPageGoal}",
                                        fontFamily = BebasNeueFamily,
                                        fontSize = 24.sp,
                                        lineHeight = 22.sp
                                    )
                                    Text(
                                        text = "TODAY",
                                        fontFamily = JetBrainsMonoFamily,
                                        fontSize = 8.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    SkillStatBox("AVG WPM", if (state.avgWpm > 0) "${state.avgWpm}" else "—", Modifier.weight(1f))
                                    SkillStatBox("QUIZ AVG", "${state.comprehensionPercent}%", Modifier.weight(1f))
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    SkillStatBox("STREAK", "${state.dayStreak}d", Modifier.weight(1f))
                                    SkillStatBox("WORDS", "${state.masteredVocabCount}/${state.vocabWords.size}", Modifier.weight(1f))
                                }
                            }
                        }

                        // Customizable Daily Target Chips
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "DAILY GOAL:",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            listOf(2, 5, 10, 15).forEach { goal ->
                                FilterChip(
                                    selected = state.dailyPageGoal == goal,
                                    onClick = { onSetDailyGoal(goal) },
                                    label = { Text("$goal pages") },
                                    modifier = Modifier.height(48.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Reading Badges Rack
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(title = "Reading Badges")
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(state.badges, key = { it.id }) { badge ->
                            BadgeChipCard(badge = badge)
                        }
                    }
                }
            }

            // Select Comic for Active Skill Practice
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(title = "Practice Comic")
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(ComicCatalog.comics.take(6), key = { it.id }) { comic ->
                            val isSelected = comic.id == state.selectedComicId
                            Surface(
                                modifier = Modifier
                                    .width(102.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onSelectComic(comic.id) }
                                    .testTag("skill_pick_${comic.id}"),
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else ext.outlineSubtle
                                )
                            ) {
                                Column(modifier = Modifier.padding(6.dp)) {
                                    ComicCoverArt(
                                        comic = comic,
                                        showFreeStamp = false,
                                        showTitleOverlay = false,
                                        cornerRadius = 6.dp,
                                        elevation = 2.dp,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = comic.title,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // AI Reading Coach Actions Card
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, ext.outlineSubtle)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "AI Reading Coach",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = "Studying: ${selectedComic.title}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            OutlinedButton(
                                onClick = { onOpenReader(selectedComic.id) },
                                modifier = Modifier.height(48.dp),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Icon(Icons.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Read")
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = onGenerateQuiz,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("skill_generate_quiz_btn"),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Filled.Quiz, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Quiz Me", maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = onRequestCoachTip,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("skill_coach_tip_btn"),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Filled.Psychology, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Coach Tip", maxLines = 1)
                            }
                        }

                        // Coach Tip Output
                        when (coachTipState) {
                            is CoachTipUiState.Idle -> Unit
                            is CoachTipUiState.Loading -> {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.padding(top = 4.dp)
                                ) {
                                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                    Text("Analyzing your reading pace…", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                            is CoachTipUiState.Streaming -> {
                                CoachTipBox(text = coachTipState.text)
                            }
                            is CoachTipUiState.Success -> {
                                CoachTipBox(text = coachTipState.text)
                            }
                            is CoachTipUiState.Error -> {
                                InlineErrorCard(message = coachTipState.message, onRetry = onRequestCoachTip)
                            }
                        }
                    }
                }
            }

            // Interactive Comprehension Quiz Panel
            when (quizState) {
                is QuizUiState.Idle -> Unit
                is QuizUiState.Loading -> {
                    item {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, ext.outlineSubtle)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(18.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp)
                                Text(
                                    "Crafting 3 comprehension questions for ${quizState.comicTitle}…",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }
                is QuizUiState.Error -> {
                    item { InlineErrorCard(message = quizState.message, onRetry = onGenerateQuiz) }
                }
                is QuizUiState.Active -> {
                    item {
                        ComprehensionQuizCard(
                            state = quizState,
                            onSelectOption = onSelectQuizAnswer,
                            onSubmit = onSubmitQuiz,
                            onClose = onDismissQuiz
                        )
                    }
                }
            }

            // Vocabulary Builder Deck
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        title = "Vocabulary Deck (${state.vocabWords.size})",
                        actionLabel = if (vocabGenState is VocabGenUiState.Loading) "Loading…" else "Generate 4 Words",
                        onActionClick = onGenerateVocab
                    )
                    if (vocabGenState is VocabGenUiState.Loading) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                            Text("Pulling rich words from ${selectedComic.title}…", style = MaterialTheme.typography.bodySmall)
                        }
                    } else if (vocabGenState is VocabGenUiState.Error) {
                        InlineErrorCard(message = vocabGenState.message, onRetry = onGenerateVocab)
                    }
                    if (state.vocabWords.isEmpty() && vocabGenState is VocabGenUiState.Idle) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Filled.Translate, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    "Tap \"Generate 4 Words\" to build flashcards from ${selectedComic.title}.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            items(state.vocabWords, key = { it.word }) { word ->
                VocabWordCard(
                    item = word,
                    onToggleMastered = { onToggleVocabMastered(word.word, !word.isMastered) },
                    onDelete = { onDeleteVocab(word.word) }
                )
            }

            // Recent Timed Reading Sessions
            if (state.sessions.isNotEmpty()) {
                item { SectionHeader(title = "Recent Reading Sessions") }
                items(state.sessions.take(5), key = { it.id }) { session ->
                    val comic = ComicCatalog.getById(session.comicId)
                    val dateStr = SimpleDateFormat("MMM d • h:mm a", Locale.US).format(Date(session.completedAt))
                    val wpm = if (session.durationSeconds >= 5) {
                        ((session.wordsRead.toFloat() / session.durationSeconds) * 60f).toInt().coerceIn(30, 600)
                    } else 0
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, ext.outlineSubtle)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(comic?.title ?: session.comicId, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "$dateStr • ${session.pagesRead}p • ${session.durationSeconds}s" +
                                        if (session.usedReadAloud) " • Read-Aloud" else "",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (wpm > 0) {
                                Surface(color = ext.infoBlueContainer, shape = RoundedCornerShape(6.dp)) {
                                    Text(
                                        "$wpm WPM",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ext.infoBlue,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun SkillStatBox(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)) {
            Text(value, fontFamily = BebasNeueFamily, fontSize = 20.sp, lineHeight = 20.sp)
            Text(label, fontFamily = JetBrainsMonoFamily, fontSize = 8.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun BadgeChipCard(badge: ReadingBadge) {
    val ext = LocalInkPanelColors.current
    Surface(
        modifier = Modifier.width(126.dp),
        shape = RoundedCornerShape(12.dp),
        color = if (badge.unlocked) ext.goldContainer else MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, if (badge.unlocked) ext.gold else ext.outlineSubtle)
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Icon(
                Icons.Filled.WorkspacePremium,
                contentDescription = badge.title,
                tint = if (badge.unlocked) ext.gold else MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(22.dp)
            )
            Text(badge.title, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                badge.requirement,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2
            )
        }
    }
}

@Composable
private fun CoachTipBox(text: String) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.fillMaxWidth().padding(12.dp)
        )
    }
}

@Composable
private fun InlineErrorCard(message: String, onRetry: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.primaryContainer
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(Icons.Filled.ErrorOutline, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = onRetry, modifier = Modifier.height(48.dp)) {
                Text("Retry")
            }
        }
    }
}

@Composable
private fun ComprehensionQuizCard(
    state: QuizUiState.Active,
    onSelectOption: (Int, Int) -> Unit,
    onSubmit: () -> Unit,
    onClose: () -> Unit
) {
    val ext = LocalInkPanelColors.current
    val score = state.questions.indices.count { i -> state.selectedAnswers[i] == state.questions[i].correctIndex }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("COMPREHENSION QUIZ", style = MaterialTheme.typography.headlineLarge)
                TextButton(onClick = onClose, modifier = Modifier.height(48.dp)) { Text("Close") }
            }

            if (state.submitted) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = ext.freeGreenContainer
                ) {
                    Text(
                        text = "Score: $score / ${state.questions.size} • +${score * 40} XP earned!",
                        style = MaterialTheme.typography.titleSmall,
                        color = ext.onFreeGreenContainer,
                        modifier = Modifier.fillMaxWidth().padding(12.dp)
                    )
                }
            }

            state.questions.forEachIndexed { qIdx, q ->
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("${qIdx + 1}. ${q.question}", style = MaterialTheme.typography.titleSmall)
                    q.options.forEachIndexed { optIdx, opt ->
                        val picked = state.selectedAnswers[qIdx] == optIdx
                        val isCorrect = optIdx == q.correctIndex
                        val bg = when {
                            state.submitted && isCorrect -> ext.freeGreenContainer
                            state.submitted && picked && !isCorrect -> MaterialTheme.colorScheme.primaryContainer
                            picked -> MaterialTheme.colorScheme.secondaryContainer
                            else -> MaterialTheme.colorScheme.surfaceContainerLow
                        }
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = !state.submitted) { onSelectOption(qIdx, optIdx) },
                            shape = RoundedCornerShape(8.dp),
                            color = bg,
                            border = BorderStroke(
                                1.dp,
                                if (picked) MaterialTheme.colorScheme.primary else Color.Transparent
                            )
                        ) {
                            Text(
                                text = opt,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                            )
                        }
                    }
                    if (state.submitted) {
                        Text(
                            text = q.explanation,
                            style = MaterialTheme.typography.bodySmall,
                            fontStyle = FontStyle.Italic,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (!state.submitted) {
                Button(
                    onClick = onSubmit,
                    enabled = state.selectedAnswers.size == state.questions.size,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text("Submit Quiz")
                }
            }
        }
    }
}

@Composable
private fun VocabWordCard(
    item: VocabWordEntity,
    onToggleMastered: () -> Unit,
    onDelete: () -> Unit
) {
    val ext = LocalInkPanelColors.current
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, if (item.isMastered) ext.freeGreen else ext.outlineSubtle)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(item.word, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        "/${item.pronunciation}/",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onToggleMastered) {
                        Icon(
                            Icons.Filled.CheckCircle,
                            contentDescription = "Mark mastered",
                            tint = if (item.isMastered) ext.freeGreen else MaterialTheme.colorScheme.outline
                        )
                    }
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Filled.DeleteOutline, contentDescription = "Remove word")
                    }
                }
            }
            Text(item.definition, style = MaterialTheme.typography.bodyMedium)
            Text(
                "\"${item.example}\"",
                style = MaterialTheme.typography.bodySmall,
                fontStyle = FontStyle.Italic,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
