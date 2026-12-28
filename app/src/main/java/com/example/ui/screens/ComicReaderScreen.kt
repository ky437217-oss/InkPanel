package com.example.ui.screens

import android.speech.tts.TextToSpeech
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.data.model.ComicBook
import com.example.data.model.ComicPage
import com.example.data.model.ComicPanelData
import com.example.ui.components.ComicPageView
import com.example.ui.components.GuidedReadingPill
import com.example.ui.components.PageTransitionStyle
import com.example.ui.components.ReaderBottomHud
import com.example.ui.components.ReaderTopHud
import com.example.ui.components.getPanelFocusTargets
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.ReaderBackdrop
import com.example.ui.viewmodel.StoreUiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.absoluteValue

private fun extractPanelNarration(panel: ComicPanelData): String {
    val lines = mutableListOf<String>()
    panel.caption?.let { lines.add(it) }
    panel.bubbles.forEach { lines.add("${it.speaker} says: ${it.text}") }
    return lines.joinToString(". ")
}

private fun extractPageNarration(page: ComicPage): String =
    page.panels.joinToString(". ") { extractPanelNarration(it) }

private fun countWords(text: String): Int =
    text.trim().split(Regex("\\s+")).count { it.isNotBlank() }

@Composable
fun ComicReaderScreen(
    comic: ComicBook,
    initialIssueId: String?,
    initialPageIndex: Int,
    uiState: StoreUiState,
    onBack: () -> Unit,
    onOpenSkillQuiz: (String) -> Unit,
    onLogSession: (issueId: String, durationSeconds: Int, wordsRead: Int, pagesRead: Int, usedReadAloud: Boolean) -> Unit,
    onSaveProgress: (issueId: String, pageIndex: Int, totalPages: Int) -> Unit,
    onToggleBookmark: (issueId: String, pageIndex: Int, label: String) -> Unit,
    onBrightnessChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val coroutineScope = rememberCoroutineScope()
    val density = LocalDensity.current

    var activeIssueId by remember(comic.id, initialIssueId) {
        mutableStateOf(
            comic.issues.find { it.issueId == initialIssueId }?.issueId
                ?: comic.issues.first().issueId
        )
    }
    val issue = remember(comic, activeIssueId) {
        comic.issues.find { it.issueId == activeIssueId } ?: comic.issues.first()
    }
    val pages = issue.pages
    val safeStartPage = initialPageIndex.coerceIn(0, (pages.size - 1).coerceAtLeast(0))

    var isVerticalMode by remember { mutableStateOf(uiState.preferences.defaultVerticalScroll) }
    var transitionStyle by remember { mutableStateOf(PageTransitionStyle.PAPER_TURN) }
    var showHud by remember { mutableStateOf(true) }

    // Free pinch-zoom state (outside Guided Mode)
    var freeZoomScale by remember { mutableFloatStateOf(1f) }
    var freePanOffsetX by remember { mutableFloatStateOf(0f) }
    var freePanOffsetY by remember { mutableFloatStateOf(0f) }

    // Guided Reading Mode (cinematic panel-by-panel zoom camera)
    var isGuidedMode by remember { mutableStateOf(false) }
    var activePanelIndex by remember { mutableIntStateOf(0) }
    var isAutoPlaying by remember { mutableStateOf(false) }
    var showGuidedHint by remember { mutableStateOf(true) }

    // Reading Skill telemetry & Read-Aloud TTS
    val sessionStartMs = remember { System.currentTimeMillis() }
    var elapsedSeconds by remember { mutableLongStateOf(0L) }
    var pagesVisited by remember { mutableStateOf(setOf(safeStartPage)) }
    var usedReadAloud by remember { mutableStateOf(false) }
    var isSpeaking by remember { mutableStateOf(false) }
    var speechRate by remember { mutableFloatStateOf(1.0f) }
    var ttsReady by remember { mutableStateOf(false) }

    val tts = remember(context) {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                engine?.language = Locale.US
                ttsReady = true
            }
        }
        engine
    }

    val pagerState = rememberPagerState(initialPage = safeStartPage, pageCount = { pages.size })
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = safeStartPage)

    val currentPageIndex by remember(isVerticalMode, pages.size) {
        derivedStateOf {
            if (isVerticalMode) {
                listState.firstVisibleItemIndex.coerceIn(0, (pages.size - 1).coerceAtLeast(0))
            } else {
                pagerState.currentPage.coerceIn(0, (pages.size - 1).coerceAtLeast(0))
            }
        }
    }

    val currentPage = pages[currentPageIndex]
    val panelTargets = remember(currentPage) { getPanelFocusTargets(currentPage) }
    val safePanelIdx = activePanelIndex.coerceIn(0, (panelTargets.size - 1).coerceAtLeast(0))
    val activeTarget = panelTargets[safePanelIdx]

    val bookmarkedPages = remember(uiState.bookmarks, comic.id, issue.issueId) {
        uiState.bookmarks
            .filter { it.comicId == comic.id && it.issueId == issue.issueId }
            .map { it.pageIndex }
            .toSet()
    }
    val isBookmarked = bookmarkedPages.contains(currentPageIndex)

    fun speakCurrentTarget() {
        if (!ttsReady) return
        val script = if (isGuidedMode) {
            extractPanelNarration(currentPage.panels[safePanelIdx])
        } else {
            extractPageNarration(currentPage)
        }
        if (script.isNotBlank()) {
            usedReadAloud = true
            tts.setSpeechRate(speechRate)
            tts.speak(script, TextToSpeech.QUEUE_FLUSH, null, "p_${currentPageIndex}_$safePanelIdx")
            isSpeaking = true
        }
    }

    fun stepToNextPanel() {
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        if (safePanelIdx < panelTargets.size - 1) {
            activePanelIndex = safePanelIdx + 1
        } else if (currentPageIndex < pages.size - 1) {
            val nextPage = currentPageIndex + 1
            activePanelIndex = 0
            coroutineScope.launch {
                pagerState.animateScrollToPage(
                    page = nextPage,
                    animationSpec = spring(dampingRatio = 0.88f, stiffness = Spring.StiffnessMediumLow)
                )
            }
        } else {
            isAutoPlaying = false
        }
    }

    fun stepToPrevPanel() {
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        if (safePanelIdx > 0) {
            activePanelIndex = safePanelIdx - 1
        } else if (currentPageIndex > 0) {
            val prevPage = currentPageIndex - 1
            val prevTargets = getPanelFocusTargets(pages[prevPage])
            activePanelIndex = (prevTargets.size - 1).coerceAtLeast(0)
            coroutineScope.launch {
                pagerState.animateScrollToPage(
                    page = prevPage,
                    animationSpec = spring(dampingRatio = 0.88f, stiffness = Spring.StiffnessMediumLow)
                )
            }
        }
    }

    fun finishAndLogSession() {
        val duration = ((System.currentTimeMillis() - sessionStartMs) / 1000L).toInt()
        val words = pagesVisited.sumOf { idx ->
            pages.getOrNull(idx)?.let { countWords(extractPageNarration(it)) } ?: 0
        }
        onLogSession(issue.issueId, duration, words, pagesVisited.size, usedReadAloud)
        tts.stop()
        isSpeaking = false
    }

    BackHandler {
        if (isGuidedMode) {
            isGuidedMode = false
            isAutoPlaying = false
        } else {
            finishAndLogSession()
            onBack()
        }
    }

    DisposableEffect(tts) {
        onDispose {
            tts.stop()
            tts.shutdown()
        }
    }

    // Live session timer
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            elapsedSeconds = ((System.currentTimeMillis() - sessionStartMs) / 1000L).coerceAtLeast(0L)
        }
    }

    // Fade out onboarding hint after a few seconds
    LaunchedEffect(Unit) {
        delay(3200L)
        showGuidedHint = false
    }

    // Save reading progress and trigger subtle haptics on page turn
    LaunchedEffect(currentPageIndex, activeIssueId) {
        freeZoomScale = 1f
        freePanOffsetX = 0f
        freePanOffsetY = 0f
        pagesVisited = pagesVisited + currentPageIndex
        if (isSpeaking && !isGuidedMode) {
            tts.stop()
            isSpeaking = false
        }
        onSaveProgress(issue.issueId, currentPageIndex, pages.size)
    }

    // Smart Auto-Play Guided Reading pacing based on word count inside active panel
    LaunchedEffect(isGuidedMode, isAutoPlaying, currentPageIndex, safePanelIdx) {
        if (isGuidedMode && isAutoPlaying) {
            val words = countWords(extractPanelNarration(currentPage.panels[safePanelIdx]))
            val delayMs = (3200L + words * 190L).coerceIn(3600L, 7800L)
            delay(delayMs)
            stepToNextPanel()
        }
    }

    // If user is speaking aloud while in Guided Mode, narrate the newly focused panel
    LaunchedEffect(safePanelIdx, currentPageIndex) {
        if (isGuidedMode && isSpeaking) {
            speakCurrentTarget()
        }
    }

    val timerText = remember(elapsedSeconds) {
        val m = elapsedSeconds / 60
        val s = elapsedSeconds % 60
        String.format(Locale.US, "%d:%02d", m, s)
    }

    val canGoPrevPanel = safePanelIdx > 0 || currentPageIndex > 0
    val canGoNextPanel = safePanelIdx < panelTargets.size - 1 || currentPageIndex < pages.size - 1

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(ReaderBackdrop)
    ) {
        val containerW = constraints.maxWidth.toFloat().coerceAtLeast(1f)
        val containerH = constraints.maxHeight.toFloat().coerceAtLeast(1f)

        // Cinematic spring-animated Guided Reading camera
        val guidedScale by animateFloatAsState(
            targetValue = if (isGuidedMode) activeTarget.zoomScale else freeZoomScale,
            animationSpec = spring(dampingRatio = 0.84f, stiffness = Spring.StiffnessMediumLow),
            label = "camera_zoom"
        )
        val guidedOffsetX by animateFloatAsState(
            targetValue = if (isGuidedMode) {
                (0.5f - activeTarget.centerX) * (containerW * 0.88f) * activeTarget.zoomScale * 0.82f
            } else {
                freePanOffsetX
            },
            animationSpec = spring(dampingRatio = 0.84f, stiffness = Spring.StiffnessMediumLow),
            label = "camera_pan_x"
        )
        val guidedOffsetY by animateFloatAsState(
            targetValue = if (isGuidedMode) {
                (0.5f - activeTarget.centerY) * (containerH * 0.72f) * activeTarget.zoomScale * 0.76f
            } else {
                freePanOffsetY
            },
            animationSpec = spring(dampingRatio = 0.84f, stiffness = Spring.StiffnessMediumLow),
            label = "camera_pan_y"
        )

        var dragAccumX by remember { mutableFloatStateOf(0f) }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(isGuidedMode, currentPageIndex, safePanelIdx, panelTargets.size) {
                    detectTapGestures(
                        onTap = { offset ->
                            if (isGuidedMode) {
                                val xFrac = offset.x / size.width.toFloat().coerceAtLeast(1f)
                                when {
                                    xFrac < 0.28f -> stepToPrevPanel()
                                    xFrac > 0.72f -> stepToNextPanel()
                                    else -> showHud = !showHud
                                }
                            } else {
                                showHud = !showHud
                            }
                        },
                        onDoubleTap = {
                            if (isGuidedMode) {
                                isGuidedMode = false
                                isAutoPlaying = false
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            } else if (freeZoomScale > 1.15f) {
                                freeZoomScale = 1f
                                freePanOffsetX = 0f
                                freePanOffsetY = 0f
                            } else {
                                freeZoomScale = 2.15f
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                        }
                    )
                }
                .then(
                    if (isGuidedMode) {
                        Modifier.pointerInput(currentPageIndex, safePanelIdx, panelTargets.size) {
                            detectHorizontalDragGestures(
                                onDragStart = { dragAccumX = 0f },
                                onDragEnd = {
                                    if (dragAccumX < -70f) stepToNextPanel()
                                    else if (dragAccumX > 70f) stepToPrevPanel()
                                    dragAccumX = 0f
                                },
                                onHorizontalDrag = { _, dragAmount -> dragAccumX += dragAmount }
                            )
                        }
                    } else {
                        Modifier.pointerInput(freeZoomScale > 1.05f) {
                            detectTransformGestures { _, pan, zoom, _ ->
                                val newScale = (freeZoomScale * zoom).coerceIn(1f, 3.2f)
                                freeZoomScale = newScale
                                if (newScale > 1.05f) {
                                    freePanOffsetX = (freePanOffsetX + pan.x).coerceIn(-620f, 620f)
                                    freePanOffsetY = (freePanOffsetY + pan.y).coerceIn(-820f, 820f)
                                } else {
                                    freePanOffsetX = 0f
                                    freePanOffsetY = 0f
                                }
                            }
                        }
                    }
                )
        ) {
            if (isVerticalMode && !isGuidedMode) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer(
                            scaleX = guidedScale,
                            scaleY = guidedScale,
                            translationX = guidedOffsetX,
                            translationY = guidedOffsetY
                        ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 72.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    itemsIndexed(pages, key = { _, p -> "${issue.issueId}_${p.pageNumber}" }) { pIdx, page ->
                        ComicPageView(
                            page = page,
                            comicTitle = comic.title,
                            issueNumber = issue.number,
                            coverResId = comic.coverResId,
                            showHalftone = uiState.preferences.showHalftoneTexture,
                            onPanelTap = { panelIdx ->
                                isVerticalMode = false
                                activePanelIndex = panelIdx
                                isGuidedMode = true
                                showHud = false
                                coroutineScope.launch { pagerState.scrollToPage(pIdx) }
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            },
                            modifier = Modifier.widthIn(max = 580.dp)
                        )
                    }
                }
            } else {
                val cameraDist = 14f * density.density
                HorizontalPager(
                    state = pagerState,
                    userScrollEnabled = !isGuidedMode && freeZoomScale <= 1.05f,
                    pageSpacing = if (transitionStyle == PageTransitionStyle.SLIDE) 18.dp else 0.dp,
                    modifier = Modifier.fillMaxSize()
                ) { idx ->
                    val pageOffset = (
                        (pagerState.currentPage - idx) + pagerState.currentPageOffsetFraction
                    )
                    val absOffset = pageOffset.absoluteValue.coerceIn(0f, 1f)

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .zIndex(if (idx == pagerState.currentPage) 1f else 0f)
                            .graphicsLayer {
                                if (!isGuidedMode) {
                                    when (transitionStyle) {
                                        PageTransitionStyle.PAPER_TURN -> {
                                            cameraDistance = cameraDist
                                            rotationY = -pageOffset * 32f
                                            transformOrigin = if (pageOffset >= 0f) {
                                                TransformOrigin(0f, 0.5f)
                                            } else {
                                                TransformOrigin(1f, 0.5f)
                                            }
                                            val s = 1f - absOffset * 0.14f
                                            scaleX = s
                                            scaleY = s
                                            alpha = 1f - absOffset * 0.35f
                                        }

                                        PageTransitionStyle.DEPTH_STACK -> {
                                            if (pageOffset > 0f) {
                                                // Outgoing page recedes gently behind incoming
                                                val s = 1f - absOffset * 0.16f
                                                scaleX = s
                                                scaleY = s
                                                alpha = 1f - absOffset * 0.48f
                                                translationX = pageOffset * size.width * 0.45f
                                            } else {
                                                // Incoming page glides crisply into place
                                                alpha = 1f - absOffset * 0.12f
                                            }
                                        }

                                        PageTransitionStyle.SLIDE -> {
                                            val s = 1f - absOffset * 0.05f
                                            scaleX = s
                                            scaleY = s
                                            alpha = 1f - absOffset * 0.18f
                                        }
                                    }
                                }
                            }
                            .padding(horizontal = 12.dp, vertical = 62.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .graphicsLayer {
                                    if (idx == currentPageIndex) {
                                        scaleX = guidedScale
                                        scaleY = guidedScale
                                        translationX = guidedOffsetX
                                        translationY = guidedOffsetY
                                    }
                                }
                        ) {
                            ComicPageView(
                                page = pages[idx],
                                comicTitle = comic.title,
                                issueNumber = issue.number,
                                coverResId = comic.coverResId,
                                showHalftone = uiState.preferences.showHalftoneTexture,
                                activePanelIndex = if (isGuidedMode && idx == currentPageIndex) safePanelIdx else null,
                                onPanelTap = { panelIdx ->
                                    if (idx == currentPageIndex) {
                                        if (isGuidedMode && panelIdx == safePanelIdx) {
                                            stepToNextPanel()
                                        } else {
                                            activePanelIndex = panelIdx
                                            isGuidedMode = true
                                            showHud = false
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        }
                                    }
                                },
                                modifier = Modifier.widthIn(max = 580.dp)
                            )
                        }
                    }
                }
            }

            // Software Brightness Dim Overlay
            val dimAlpha = (1f - uiState.preferences.readerBrightness).coerceIn(0f, 0.65f)
            if (dimAlpha > 0.01f) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = dimAlpha))
                )
            }

            // Subtle first-open onboarding badge hinting panel zoom
            AnimatedVisibility(
                visible = showGuidedHint && !isGuidedMode,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 24.dp)
            ) {
                Surface(
                    color = Color(0xCC14151B),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(20.dp)
                ) {
                    Text(
                        text = "TAP ANY PANEL TO ZOOM  •  SWIPE TO TURN PAGE",
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }

            // Translucent Top HUD
            AnimatedVisibility(
                visible = showHud,
                enter = slideInVertically { -it } + fadeIn(),
                exit = slideOutVertically { -it } + fadeOut(),
                modifier = Modifier.align(Alignment.TopCenter)
            ) {
                ReaderTopHud(
                    comicTitle = comic.title,
                    issueNumber = issue.number,
                    issueTitle = issue.title,
                    timerText = timerText,
                    isSpeaking = isSpeaking,
                    isGuidedMode = isGuidedMode,
                    isVerticalMode = isVerticalMode,
                    isBookmarked = isBookmarked,
                    onBack = {
                        finishAndLogSession()
                        onBack()
                    },
                    onToggleTts = {
                        if (isSpeaking) {
                            tts.stop()
                            isSpeaking = false
                        } else {
                            speakCurrentTarget()
                        }
                    },
                    onOpenQuiz = {
                        finishAndLogSession()
                        onOpenSkillQuiz(comic.id)
                    },
                    onToggleGuided = {
                        if (isGuidedMode) {
                            isGuidedMode = false
                            isAutoPlaying = false
                        } else {
                            isVerticalMode = false
                            activePanelIndex = 0
                            isGuidedMode = true
                            showHud = false
                        }
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    },
                    onToggleMode = { isVerticalMode = !isVerticalMode },
                    onToggleBookmark = {
                        onToggleBookmark(
                            issue.issueId,
                            currentPageIndex,
                            "Issue #${issue.number} • Page ${currentPageIndex + 1}"
                        )
                    }
                )
            }

            // Floating Minimal Guided Reading Pill (shown when zoomed in & HUD hidden)
            AnimatedVisibility(
                visible = isGuidedMode && !showHud,
                enter = slideInVertically { it } + fadeIn(),
                exit = slideOutVertically { it } + fadeOut(),
                modifier = Modifier.align(Alignment.BottomCenter)
            ) {
                GuidedReadingPill(
                    pageIndex = currentPageIndex,
                    pageCount = pages.size,
                    panelIndex = safePanelIdx,
                    panelCount = panelTargets.size,
                    isAutoPlaying = isAutoPlaying,
                    canGoPrev = canGoPrevPanel,
                    canGoNext = canGoNextPanel,
                    onPrevPanel = ::stepToPrevPanel,
                    onNextPanel = ::stepToNextPanel,
                    onToggleAutoPlay = { isAutoPlaying = !isAutoPlaying },
                    onExitGuided = {
                        isGuidedMode = false
                        isAutoPlaying = false
                    }
                )
            }

            // Full Bottom HUD with Miniature Page Thumbnail Strip & Transition Style Chips
            AnimatedVisibility(
                visible = showHud,
                enter = slideInVertically { it } + fadeIn(),
                exit = slideOutVertically { it } + fadeOut(),
                modifier = Modifier.align(Alignment.BottomCenter)
            ) {
                ReaderBottomHud(
                    comic = comic,
                    activeIssue = issue,
                    pages = pages,
                    currentPageIndex = currentPageIndex,
                    bookmarkedPages = bookmarkedPages,
                    isVerticalMode = isVerticalMode,
                    isGuidedMode = isGuidedMode,
                    transitionStyle = transitionStyle,
                    speechRate = speechRate,
                    brightness = uiState.preferences.readerBrightness,
                    timerText = timerText,
                    pagesVisitedCount = pagesVisited.size,
                    onSelectIssue = { item ->
                        activeIssueId = item.issueId
                        activePanelIndex = 0
                        coroutineScope.launch {
                            pagerState.scrollToPage(0)
                            listState.scrollToItem(0)
                        }
                    },
                    onSelectTransition = { transitionStyle = it },
                    onSelectSpeechRate = { rate ->
                        speechRate = rate
                        if (isSpeaking) tts.setSpeechRate(rate)
                    },
                    onJumpToPage = { idx ->
                        val target = idx.coerceIn(0, (pages.size - 1).coerceAtLeast(0))
                        activePanelIndex = 0
                        coroutineScope.launch {
                            if (isVerticalMode) listState.animateScrollToItem(target)
                            else pagerState.animateScrollToPage(target)
                        }
                    },
                    onPrevPage = {
                        val prev = (currentPageIndex - 1).coerceAtLeast(0)
                        activePanelIndex = 0
                        coroutineScope.launch {
                            if (isVerticalMode) listState.animateScrollToItem(prev)
                            else pagerState.animateScrollToPage(prev)
                        }
                    },
                    onNextPage = {
                        val next = (currentPageIndex + 1).coerceAtMost(pages.size - 1)
                        activePanelIndex = 0
                        coroutineScope.launch {
                            if (isVerticalMode) listState.animateScrollToItem(next)
                            else pagerState.animateScrollToPage(next)
                        }
                    },
                    onBrightnessChange = onBrightnessChange
                )
            }
        }
    }
}
