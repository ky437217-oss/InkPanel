package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.NavigateBefore
import androidx.compose.material.icons.automirrored.filled.NavigateNext
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.CloseFullscreen
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.StopCircle
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ComicBook
import com.example.data.model.ComicIssue
import com.example.data.model.ComicPage
import com.example.ui.theme.ComicVermilion
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PlusJakartaSansFamily
import com.example.ui.theme.ReaderHudSurface

enum class PageTransitionStyle(val label: String) {
    PAPER_TURN("3D Curl"),
    DEPTH_STACK("Depth"),
    SLIDE("Slide")
}

@Composable
fun ReaderTopHud(
    comicTitle: String,
    issueNumber: Int,
    issueTitle: String,
    timerText: String,
    isSpeaking: Boolean,
    isGuidedMode: Boolean,
    isBookmarked: Boolean,
    onBack: () -> Unit,
    onToggleTts: () -> Unit,
    onToggleGuided: () -> Unit,
    onToggleBookmark: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = ReaderHudSurface,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 4.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("reader_back_button")
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Exit reader",
                    tint = Color.White
                )
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 4.dp)
            ) {
                Text(
                    text = comicTitle,
                    fontFamily = PlusJakartaSansFamily,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "#$issueNumber $issueTitle • $timerText",
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 10.sp,
                    color = Color(0xFFB7B4BE),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(
                onClick = onToggleGuided,
                modifier = Modifier.testTag("reader_guided_toggle")
            ) {
                Icon(
                    imageVector = Icons.Filled.CenterFocusStrong,
                    contentDescription = if (isGuidedMode) "Exit Guided Reading Mode" else "Enter Guided Reading Mode",
                    tint = if (isGuidedMode) ComicVermilion else Color.White
                )
            }
            IconButton(
                onClick = onToggleTts,
                modifier = Modifier.testTag("reader_tts_button")
            ) {
                Icon(
                    imageVector = if (isSpeaking) Icons.Filled.StopCircle else Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = if (isSpeaking) "Stop read-aloud" else "Read aloud",
                    tint = if (isSpeaking) ComicVermilion else Color.White
                )
            }
            IconButton(
                onClick = onToggleBookmark,
                modifier = Modifier.testTag("reader_bookmark_button")
            ) {
                Icon(
                    imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                    contentDescription = "Bookmark page",
                    tint = if (isBookmarked) ComicVermilion else Color.White
                )
            }
        }
    }
}

@Composable
fun ReaderBottomHud(
    comic: ComicBook,
    activeIssue: ComicIssue,
    pages: List<ComicPage>,
    currentPageIndex: Int,
    bookmarkedPages: Set<Int>,
    isVerticalMode: Boolean,
    isGuidedMode: Boolean,
    transitionStyle: PageTransitionStyle,
    speechRate: Float,
    brightness: Float,
    timerText: String,
    pagesVisitedCount: Int,
    onToggleMode: () -> Unit,
    onOpenQuiz: () -> Unit,
    onSelectIssue: (ComicIssue) -> Unit,
    onSelectTransition: (PageTransitionStyle) -> Unit,
    onSelectSpeechRate: (Float) -> Unit,
    onJumpToPage: (Int) -> Unit,
    onPrevPage: () -> Unit,
    onNextPage: () -> Unit,
    onBrightnessChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = ReaderHudSurface,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Interactive Mini Page Thumbnail Strip
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                itemsIndexed(pages, key = { _, p -> "${activeIssue.issueId}_thumb_${p.pageNumber}" }) { idx, page ->
                    ComicPageMiniThumbnail(
                        page = page,
                        isCurrent = idx == currentPageIndex,
                        isBookmarked = bookmarkedPages.contains(idx),
                        onClick = { onJumpToPage(idx) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .height(58.dp)
                            .testTag("reader_thumb_$idx")
                    )
                }
            }

            // Reader Mode, Quiz, Swipe Transition Style, Issue Switcher & Voice Speed Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = false,
                    onClick = onOpenQuiz,
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Psychology,
                            contentDescription = null,
                            tint = Color(0xFFF6BE3A),
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = { Text("Skill Quiz", fontSize = 11.sp) },
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("reader_skill_quiz_button"),
                    colors = FilterChipDefaults.filterChipColors(
                        labelColor = Color(0xFFF6BE3A)
                    )
                )
                if (!isGuidedMode) {
                    FilterChip(
                        selected = isVerticalMode,
                        onClick = onToggleMode,
                        leadingIcon = {
                            Icon(
                                imageVector = if (isVerticalMode) Icons.Filled.SwapHoriz else Icons.Filled.SwapVert,
                                contentDescription = null,
                                tint = if (isVerticalMode) Color.White else Color(0xFFD5D2DC),
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = { Text(if (isVerticalMode) "Strip" else "Paged", fontSize = 11.sp) },
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("reader_mode_toggle"),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFF474252),
                            selectedLabelColor = Color.White,
                            labelColor = Color(0xFFD5D2DC)
                        )
                    )
                }
                if (!isVerticalMode && !isGuidedMode) {
                    PageTransitionStyle.entries.forEach { style ->
                        FilterChip(
                            selected = transitionStyle == style,
                            onClick = { onSelectTransition(style) },
                            label = { Text(style.label, fontSize = 11.sp) },
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("transition_chip_${style.name.lowercase()}"),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ComicVermilion,
                                selectedLabelColor = Color.White,
                                labelColor = Color(0xFFD5D2DC)
                            )
                        )
                    }
                }
                if (comic.issues.size > 1) {
                    comic.issues.forEach { item ->
                        val selected = item.issueId == activeIssue.issueId
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectIssue(item) },
                            label = { Text("#${item.number} ${item.title}", fontSize = 11.sp) },
                            modifier = Modifier.height(48.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0xFF2E5C4E),
                                selectedLabelColor = Color.White,
                                labelColor = Color(0xFFD5D2DC)
                            )
                        )
                    }
                }
                listOf(0.85f to "0.85x", 1.0f to "1.0x", 1.25f to "1.25x").forEach { (rate, label) ->
                    FilterChip(
                        selected = speechRate == rate,
                        onClick = { onSelectSpeechRate(rate) },
                        label = { Text("Voice $label", fontSize = 11.sp) },
                        modifier = Modifier.height(48.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFF3E5E78),
                            selectedLabelColor = Color.White,
                            labelColor = Color(0xFFD5D2DC)
                        )
                    )
                }
            }

            // Page Scrubber Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onPrevPage, enabled = currentPageIndex > 0) {
                    Icon(
                        Icons.AutoMirrored.Filled.NavigateBefore,
                        contentDescription = "Previous page",
                        tint = if (currentPageIndex > 0) Color.White else Color.Gray
                    )
                }
                Slider(
                    value = currentPageIndex.toFloat(),
                    onValueChange = { onJumpToPage(it.toInt()) },
                    valueRange = 0f..(pages.size - 1).coerceAtLeast(1).toFloat(),
                    steps = (pages.size - 2).coerceAtLeast(0),
                    colors = SliderDefaults.colors(
                        thumbColor = ComicVermilion,
                        activeTrackColor = ComicVermilion,
                        inactiveTrackColor = Color.White.copy(alpha = 0.25f)
                    ),
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onNextPage, enabled = currentPageIndex < pages.size - 1) {
                    Icon(
                        Icons.AutoMirrored.Filled.NavigateNext,
                        contentDescription = "Next page",
                        tint = if (currentPageIndex < pages.size - 1) Color.White else Color.Gray
                    )
                }
            }

            // Status & Brightness Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "PAGE ${currentPageIndex + 1}/${pages.size} • $pagesVisitedCount READ • $timerText",
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 10.sp,
                    color = Color(0xFFD9D6DF)
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.width(120.dp)
                ) {
                    Icon(
                        Icons.Filled.LightMode,
                        contentDescription = "Reader brightness",
                        tint = Color(0xFFD9D6DF),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Slider(
                        value = brightness,
                        onValueChange = onBrightnessChange,
                        valueRange = 0.35f..1f,
                        colors = SliderDefaults.colors(
                            thumbColor = Color.White,
                            activeTrackColor = Color.White,
                            inactiveTrackColor = Color.White.copy(alpha = 0.25f)
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

/**
 * Compact floating Guided Reading controller pill anchored cleanly above system navigation
 * so readers can step panel-by-panel, auto-play, or return to full page effortlessly.
 */
@Composable
fun GuidedReadingPill(
    pageIndex: Int,
    pageCount: Int,
    panelIndex: Int,
    panelCount: Int,
    isAutoPlaying: Boolean,
    canGoPrev: Boolean,
    canGoNext: Boolean,
    onPrevPanel: () -> Unit,
    onNextPanel: () -> Unit,
    onToggleAutoPlay: () -> Unit,
    onExitGuided: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .navigationBarsPadding()
            .padding(horizontal = 10.dp, vertical = 14.dp)
            .widthIn(max = 396.dp),
        shape = RoundedCornerShape(32.dp),
        color = ReaderHudSurface,
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
        shadowElevation = 10.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onPrevPanel,
                enabled = canGoPrev,
                modifier = Modifier.testTag("guided_prev_panel")
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.NavigateBefore,
                    contentDescription = "Previous panel",
                    tint = if (canGoPrev) Color.White else Color.Gray
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(horizontal = 4.dp)
            ) {
                Text(
                    text = "GUIDED • P${pageIndex + 1}/$pageCount",
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 8.sp,
                    color = ComicVermilion,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                Text(
                    text = "PANEL ${panelIndex + 1}/$panelCount",
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 11.sp,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(top = 2.dp)
                ) {
                    repeat(panelCount) { idx ->
                        Box(
                            modifier = Modifier
                                .size(if (idx == panelIndex) 6.dp else 4.dp)
                                .clip(CircleShape)
                                .background(
                                    if (idx == panelIndex) ComicVermilion
                                    else Color.White.copy(alpha = 0.35f)
                                )
                        )
                    }
                }
            }

            IconButton(
                onClick = onToggleAutoPlay,
                modifier = Modifier.testTag("guided_autoplay_toggle")
            ) {
                Icon(
                    imageVector = if (isAutoPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = if (isAutoPlaying) "Pause auto-advance" else "Auto-advance panels",
                    tint = if (isAutoPlaying) Color(0xFFF6BE3A) else Color.White
                )
            }

            IconButton(
                onClick = onExitGuided,
                modifier = Modifier.testTag("guided_exit_button")
            ) {
                Icon(
                    Icons.Filled.CloseFullscreen,
                    contentDescription = "Exit Guided Reading",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }

            IconButton(
                onClick = onNextPanel,
                enabled = canGoNext,
                modifier = Modifier.testTag("guided_next_panel")
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.NavigateNext,
                    contentDescription = "Next panel",
                    tint = if (canGoNext) Color.White else Color.Gray
                )
            }
        }
    }
}
