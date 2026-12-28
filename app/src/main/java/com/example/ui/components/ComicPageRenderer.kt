package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.BubbleTail
import com.example.data.model.ComicPage
import com.example.data.model.ComicPanelData
import com.example.data.model.PageLayout
import com.example.data.model.SfxCallout
import com.example.data.model.SpeechBubbleData
import com.example.ui.theme.BebasNeueFamily
import com.example.ui.theme.ComicCaptionAmber
import com.example.ui.theme.ComicCaptionSlate
import com.example.ui.theme.ComicSpeechWhite
import com.example.ui.theme.ComicVermilion
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PlusJakartaSansFamily
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Normalized camera target inside a rendered comic page (0..1 space) for smooth
 * panel-by-panel guided zoom transitions.
 */
data class PanelFocusTarget(
    val panelIndex: Int,
    val centerX: Float,
    val centerY: Float,
    val zoomScale: Float
)

fun getPanelFocusTargets(page: ComicPage): List<PanelFocusTarget> {
    return when (page.layout) {
        PageLayout.SPLASH -> listOf(
            PanelFocusTarget(panelIndex = 0, centerX = 0.50f, centerY = 0.48f, zoomScale = 1.06f)
        )
        PageLayout.TWO_TIER -> listOf(
            PanelFocusTarget(panelIndex = 0, centerX = 0.50f, centerY = 0.25f, zoomScale = 1.72f),
            PanelFocusTarget(panelIndex = 1, centerX = 0.50f, centerY = 0.72f, zoomScale = 1.72f)
        )
        PageLayout.THREE_PANEL_ACTION -> listOf(
            PanelFocusTarget(panelIndex = 0, centerX = 0.50f, centerY = 0.26f, zoomScale = 1.68f),
            PanelFocusTarget(panelIndex = 1, centerX = 0.26f, centerY = 0.72f, zoomScale = 1.88f),
            PanelFocusTarget(panelIndex = 2, centerX = 0.74f, centerY = 0.72f, zoomScale = 1.88f)
        )
        PageLayout.FOUR_GRID -> listOf(
            PanelFocusTarget(panelIndex = 0, centerX = 0.26f, centerY = 0.25f, zoomScale = 1.88f),
            PanelFocusTarget(panelIndex = 1, centerX = 0.74f, centerY = 0.25f, zoomScale = 1.88f),
            PanelFocusTarget(panelIndex = 2, centerX = 0.26f, centerY = 0.72f, zoomScale = 1.88f),
            PanelFocusTarget(panelIndex = 3, centerX = 0.74f, centerY = 0.72f, zoomScale = 1.88f)
        )
        PageLayout.WIDE_CINEMATIC -> listOf(
            PanelFocusTarget(panelIndex = 0, centerX = 0.50f, centerY = 0.30f, zoomScale = 1.56f),
            PanelFocusTarget(panelIndex = 1, centerX = 0.50f, centerY = 0.76f, zoomScale = 1.78f)
        )
    }.take(page.panels.size.coerceAtLeast(1))
}

/**
 * Renders an authentic multi-panel graphic novel page complete with gutter borders,
 * halftone dot texture, cropped high-res artwork or custom illustrated Canvas scenes,
 * narration boxes, speech bubbles, SFX lettering, page folio footer, and Guided Reading
 * spotlight dimming when [activePanelIndex] is specified.
 */
@Composable
fun ComicPageView(
    page: ComicPage,
    comicTitle: String,
    issueNumber: Int,
    coverResId: Int?,
    showHalftone: Boolean,
    modifier: Modifier = Modifier,
    activePanelIndex: Int? = null,
    onPanelTap: ((Int) -> Unit)? = null
) {
    val paperColor = Color(page.pagePaperHex)
    val isDarkPaper = (page.pagePaperHex and 0x00FF0000L) < 0x00400000L
    val gutterColor = if (isDarkPaper) Color(0xFF0A0B0F) else paperColor
    val panelBorderColor = if (isDarkPaper) Color(0xFFECE7DA) else Color(0xFF141418)
    val folioColor = if (isDarkPaper) Color(0xFFB5B2BA) else Color(0xFF56535E)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(0.68f)
            .shadow(12.dp, RoundedCornerShape(4.dp))
            .clip(RoundedCornerShape(4.dp))
            .background(gutterColor)
            .border(1.dp, Color.Black.copy(alpha = 0.28f), RoundedCornerShape(4.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            val panels = page.panels
            when (page.layout) {
                PageLayout.SPLASH -> {
                    panels.firstOrNull()?.let { p ->
                        ComicPanelBox(
                            panel = p,
                            panelIndex = 0,
                            activePanelIndex = activePanelIndex,
                            onPanelTap = onPanelTap,
                            coverResId = coverResId,
                            borderColor = panelBorderColor,
                            showHalftone = showHalftone,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                PageLayout.TWO_TIER -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        panels.getOrNull(0)?.let { p ->
                            ComicPanelBox(
                                panel = p,
                                panelIndex = 0,
                                activePanelIndex = activePanelIndex,
                                onPanelTap = onPanelTap,
                                coverResId = coverResId,
                                borderColor = panelBorderColor,
                                showHalftone = showHalftone,
                                modifier = Modifier.weight(1f).fillMaxWidth()
                            )
                        }
                        panels.getOrNull(1)?.let { p ->
                            ComicPanelBox(
                                panel = p,
                                panelIndex = 1,
                                activePanelIndex = activePanelIndex,
                                onPanelTap = onPanelTap,
                                coverResId = coverResId,
                                borderColor = panelBorderColor,
                                showHalftone = showHalftone,
                                modifier = Modifier.weight(1f).fillMaxWidth()
                            )
                        }
                    }
                }

                PageLayout.THREE_PANEL_ACTION -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        panels.getOrNull(0)?.let { p ->
                            ComicPanelBox(
                                panel = p,
                                panelIndex = 0,
                                activePanelIndex = activePanelIndex,
                                onPanelTap = onPanelTap,
                                coverResId = coverResId,
                                borderColor = panelBorderColor,
                                showHalftone = showHalftone,
                                modifier = Modifier.weight(1.05f).fillMaxWidth()
                            )
                        }
                        Row(
                            modifier = Modifier.weight(1f).fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            panels.getOrNull(1)?.let { p ->
                                ComicPanelBox(
                                    panel = p,
                                    panelIndex = 1,
                                    activePanelIndex = activePanelIndex,
                                    onPanelTap = onPanelTap,
                                    coverResId = coverResId,
                                    borderColor = panelBorderColor,
                                    showHalftone = showHalftone,
                                    modifier = Modifier.weight(1f).fillMaxHeight()
                                )
                            }
                            panels.getOrNull(2)?.let { p ->
                                ComicPanelBox(
                                    panel = p,
                                    panelIndex = 2,
                                    activePanelIndex = activePanelIndex,
                                    onPanelTap = onPanelTap,
                                    coverResId = coverResId,
                                    borderColor = panelBorderColor,
                                    showHalftone = showHalftone,
                                    modifier = Modifier.weight(1f).fillMaxHeight()
                                )
                            }
                        }
                    }
                }

                PageLayout.FOUR_GRID -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.weight(1f).fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            panels.getOrNull(0)?.let { p ->
                                ComicPanelBox(p, 0, activePanelIndex, onPanelTap, coverResId, panelBorderColor, showHalftone, Modifier.weight(1f).fillMaxHeight())
                            }
                            panels.getOrNull(1)?.let { p ->
                                ComicPanelBox(p, 1, activePanelIndex, onPanelTap, coverResId, panelBorderColor, showHalftone, Modifier.weight(1f).fillMaxHeight())
                            }
                        }
                        Row(
                            modifier = Modifier.weight(1f).fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            panels.getOrNull(2)?.let { p ->
                                ComicPanelBox(p, 2, activePanelIndex, onPanelTap, coverResId, panelBorderColor, showHalftone, Modifier.weight(1f).fillMaxHeight())
                            }
                            panels.getOrNull(3)?.let { p ->
                                ComicPanelBox(p, 3, activePanelIndex, onPanelTap, coverResId, panelBorderColor, showHalftone, Modifier.weight(1f).fillMaxHeight())
                            }
                        }
                    }
                }

                PageLayout.WIDE_CINEMATIC -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        panels.getOrNull(0)?.let { p ->
                            ComicPanelBox(p, 0, activePanelIndex, onPanelTap, coverResId, panelBorderColor, showHalftone, Modifier.weight(1.35f).fillMaxWidth())
                        }
                        panels.getOrNull(1)?.let { p ->
                            ComicPanelBox(p, 1, activePanelIndex, onPanelTap, coverResId, panelBorderColor, showHalftone, Modifier.weight(0.95f).fillMaxWidth())
                        }
                    }
                }
            }
        }

        // Authentic bottom printed folio footer
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${comicTitle.uppercase()}  •  #$issueNumber",
                fontFamily = JetBrainsMonoFamily,
                fontSize = 8.sp,
                color = folioColor,
                letterSpacing = 0.6.sp
            )
            Text(
                text = "${page.pageNumber}",
                fontFamily = JetBrainsMonoFamily,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = folioColor
            )
        }
    }
}

/**
 * Lightweight miniature comic page layout preview used inside the interactive
 * bottom thumbnail scrubber strip.
 */
@Composable
fun ComicPageMiniThumbnail(
    page: ComicPage,
    isCurrent: Boolean,
    isBookmarked: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val paperColor = Color(page.pagePaperHex)
    val accentBorder = if (isCurrent) ComicVermilion else Color.White.copy(alpha = 0.25f)

    Box(
        modifier = modifier
            .aspectRatio(0.68f)
            .clip(RoundedCornerShape(4.dp))
            .background(paperColor)
            .border(if (isCurrent) 2.dp else 1.dp, accentBorder, RoundedCornerShape(4.dp))
            .clickable(onClick = onClick)
            .padding(3.dp)
    ) {
        val panels = page.panels
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            when (page.layout) {
                PageLayout.SPLASH -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(panels.firstOrNull()?.paletteTop ?: 0xFF22222A))
                    )
                }
                PageLayout.TWO_TIER, PageLayout.WIDE_CINEMATIC -> {
                    val topWeight = if (page.layout == PageLayout.WIDE_CINEMATIC) 1.3f else 1f
                    Box(
                        modifier = Modifier
                            .weight(topWeight)
                            .fillMaxWidth()
                            .background(Color(panels.getOrNull(0)?.paletteTop ?: 0xFF22222A))
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .background(Color(panels.getOrNull(1)?.paletteTop ?: 0xFF333340))
                    )
                }
                PageLayout.THREE_PANEL_ACTION -> {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .background(Color(panels.getOrNull(0)?.paletteTop ?: 0xFF22222A))
                    )
                    Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        Box(Modifier.weight(1f).fillMaxHeight().background(Color(panels.getOrNull(1)?.paletteTop ?: 0xFF333340)))
                        Box(Modifier.weight(1f).fillMaxHeight().background(Color(panels.getOrNull(2)?.paletteTop ?: 0xFF2A2A34)))
                    }
                }
                PageLayout.FOUR_GRID -> {
                    Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        Box(Modifier.weight(1f).fillMaxHeight().background(Color(panels.getOrNull(0)?.paletteTop ?: 0xFF22222A)))
                        Box(Modifier.weight(1f).fillMaxHeight().background(Color(panels.getOrNull(1)?.paletteTop ?: 0xFF333340)))
                    }
                    Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        Box(Modifier.weight(1f).fillMaxHeight().background(Color(panels.getOrNull(2)?.paletteTop ?: 0xFF2A2A34)))
                        Box(Modifier.weight(1f).fillMaxHeight().background(Color(panels.getOrNull(3)?.paletteTop ?: 0xFF1F1F28)))
                    }
                }
            }
        }

        // Page number badge
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .clip(RoundedCornerShape(3.dp))
                .background(if (isCurrent) ComicVermilion else Color.Black.copy(alpha = 0.72f))
                .padding(horizontal = 4.dp, vertical = 1.dp)
        ) {
            Text(
                text = page.pageNumber.toString(),
                fontFamily = JetBrainsMonoFamily,
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }

        if (isBookmarked) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(1.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Color(0xFFF6BE3A))
                    .padding(horizontal = 2.dp, vertical = 1.dp)
            ) {
                Text("★", fontSize = 6.sp, color = Color(0xFF141418))
            }
        }
    }
}

@Composable
private fun ComicPanelBox(
    panel: ComicPanelData,
    panelIndex: Int,
    activePanelIndex: Int?,
    onPanelTap: ((Int) -> Unit)?,
    coverResId: Int?,
    borderColor: Color,
    showHalftone: Boolean,
    modifier: Modifier = Modifier
) {
    val isSpotlightActive = activePanelIndex != null
    val isThisFocused = activePanelIndex == panelIndex
    val panelAlpha by animateFloatAsState(
        targetValue = if (!isSpotlightActive || isThisFocused) 1f else 0.24f,
        animationSpec = tween(durationMillis = 260),
        label = "panel_spotlight_alpha"
    )
    val effectiveBorderColor = if (isSpotlightActive && isThisFocused) ComicVermilion else borderColor
    val effectiveBorderWidth = if (isSpotlightActive && isThisFocused) 3.dp else 2.2.dp

    val topColor = Color(panel.paletteTop)
    val bottomColor = Color(panel.paletteBottom)
    val accentColor = Color(panel.paletteAccent)
    val previewPainter = if (LocalInspectionMode.current && coverResId != null) {
        painterResource(coverResId)
    } else null
    val interactionSource = remember { MutableInteractionSource() }

    BoxWithConstraints(
        modifier = modifier
            .alpha(panelAlpha)
            .clip(RoundedCornerShape(2.dp))
            .background(bottomColor)
            .border(effectiveBorderWidth, effectiveBorderColor, RoundedCornerShape(2.dp))
            .then(
                if (onPanelTap != null) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = null
                    ) { onPanelTap(panelIndex) }
                } else {
                    Modifier
                }
            )
    ) {
        val boxW = constraints.maxWidth.toFloat().coerceAtLeast(1f)
        val boxH = constraints.maxHeight.toFloat().coerceAtLeast(1f)

        if (panel.useCoverArt && coverResId != null) {
            val scale = panel.cropScale.coerceIn(1f, 2.5f)
            val tx = (0.5f - panel.cropOffsetX) * boxW * (scale - 1f)
            val ty = (0.5f - panel.cropOffsetY) * boxH * (scale - 1f)
            AsyncImage(
                model = coverResId,
                contentDescription = panel.sceneMotif,
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer(
                        scaleX = scale,
                        scaleY = scale,
                        translationX = tx,
                        translationY = ty
                    )
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0f to Color.Black.copy(alpha = 0.28f),
                            0.5f to Color.Transparent,
                            1f to Color.Black.copy(alpha = 0.36f)
                        )
                    )
            )
        } else {
            ComicPanelCanvasScene(
                motif = panel.sceneMotif,
                top = topColor,
                bottom = bottomColor,
                accent = accentColor,
                modifier = Modifier.fillMaxSize()
            )
        }

        if (showHalftone) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawHalftoneDots(
                    color = Color.Black.copy(alpha = 0.08f),
                    step = 14f,
                    radius = 1.1f
                )
            }
        }

        if (!panel.caption.isNullOrBlank()) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(6.dp)
                    .widthIn(max = maxWidth * 0.88f)
                    .background(if (panel.isAmberCaption) ComicCaptionAmber else ComicCaptionSlate)
                    .border(1.4.dp, Color(0xFF141418))
                    .padding(horizontal = 7.dp, vertical = 4.dp)
            ) {
                Text(
                    text = panel.caption.uppercase(),
                    fontFamily = PlusJakartaSansFamily,
                    fontSize = 8.5.sp,
                    lineHeight = 10.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF141418),
                    letterSpacing = 0.3.sp
                )
            }
        }

        panel.sfx?.let { sfx ->
            SfxBadge(
                sfx = sfx,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset {
                        IntOffset(
                            x = ((sfx.xFraction - 0.16f).coerceIn(0.02f, 0.65f) * boxW).roundToInt(),
                            y = ((sfx.yFraction - 0.08f).coerceIn(0.08f, 0.78f) * boxH).roundToInt()
                        )
                    }
            )
        }

        panel.bubbles.forEach { bubble ->
            SpeechBubbleView(
                bubble = bubble,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset {
                        IntOffset(
                            x = ((bubble.xFraction - 0.28f).coerceIn(0.03f, 0.42f) * boxW).roundToInt(),
                            y = ((bubble.yFraction - 0.05f).coerceIn(0.18f, 0.68f) * boxH).roundToInt()
                        )
                    }
                    .widthIn(max = maxWidth * 0.62f)
            )
        }
    }
}

@Composable
private fun SpeechBubbleView(
    bubble: SpeechBubbleData,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(if (bubble.isThought) 18.dp else 14.dp)
    Box(
        modifier = modifier
            .shadow(3.dp, shape)
            .clip(shape)
            .background(ComicSpeechWhite)
            .border(1.6.dp, Color(0xFF141418), shape)
            .padding(horizontal = 8.dp, vertical = 5.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            if (bubble.tail != BubbleTail.NONE) {
                Text(
                    text = bubble.speaker.uppercase(),
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 6.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF6B6672),
                    letterSpacing = 0.4.sp
                )
            }
            Text(
                text = bubble.text,
                fontFamily = PlusJakartaSansFamily,
                fontSize = 8.5.sp,
                lineHeight = 10.5.sp,
                fontWeight = FontWeight.Bold,
                fontStyle = if (bubble.isThought) FontStyle.Italic else FontStyle.Normal,
                color = Color(0xFF141418),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun SfxBadge(
    sfx: SfxCallout,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .rotate(sfx.rotation)
            .background(Color(0xFF141418).copy(alpha = 0.72f), RoundedCornerShape(4.dp))
            .border(1.5.dp, Color(sfx.colorHex), RoundedCornerShape(4.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(
            text = sfx.text,
            fontFamily = BebasNeueFamily,
            fontSize = 20.sp,
            lineHeight = 20.sp,
            color = Color(sfx.colorHex),
            letterSpacing = 1.sp
        )
    }
}

@Composable
private fun ComicPanelCanvasScene(
    motif: String,
    top: Color,
    bottom: Color,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        drawRect(
            brush = Brush.verticalGradient(0f to top, 1f to bottom)
        )

        when (motif) {
            "rain_roof", "city_chase", "door_breach" -> {
                val bars = floatArrayOf(0.18f, 0.34f, 0.24f, 0.42f, 0.30f, 0.46f, 0.26f)
                val bw = w / bars.size
                bars.forEachIndexed { i, frac ->
                    val bh = h * frac
                    drawRect(
                        color = Color(0xFF0A0C12),
                        topLeft = Offset(i * bw, h - bh),
                        size = Size(bw + 1f, bh)
                    )
                    if (i % 2 == 1) {
                        drawRect(accent.copy(alpha = 0.65f), Offset(i * bw + bw * 0.25f, h - bh + 12f), Size(bw * 0.22f, 8f))
                    }
                }
                for (i in 0..18) {
                    val rx = (i * 37f) % w
                    val ry = (i * 53f) % h
                    drawLine(
                        color = Color.White.copy(alpha = 0.22f),
                        start = Offset(rx, ry),
                        end = Offset(rx - 14f, ry + 32f),
                        strokeWidth = 1.5f
                    )
                }
            }

            "diner_steam", "lantern_glow" -> {
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(accent.copy(alpha = 0.85f), Color.Transparent),
                        center = Offset(w * 0.5f, h * 0.52f),
                        radius = w * 0.52f
                    ),
                    radius = w * 0.52f,
                    center = Offset(w * 0.5f, h * 0.52f)
                )
                drawRoundRect(
                    Color(0xFF141418).copy(alpha = 0.65f),
                    Offset(w * 0.1f, h * 0.72f),
                    Size(w * 0.8f, h * 0.28f),
                    CornerRadius(8f, 8f)
                )
            }

            "card_scan" -> {
                drawRoundRect(
                    color = Color(0xFF0E1B18),
                    topLeft = Offset(w * 0.22f, h * 0.22f),
                    size = Size(w * 0.56f, h * 0.56f),
                    cornerRadius = CornerRadius(12f, 12f),
                    style = Stroke(width = 4f)
                )
                for (i in 0..3) {
                    drawLine(
                        accent.copy(alpha = 0.8f),
                        Offset(w * 0.30f, h * (0.34f + i * 0.11f)),
                        Offset(w * 0.70f, h * (0.34f + i * 0.11f)),
                        strokeWidth = 4f
                    )
                }
            }

            "planet_horizon", "alien_canyon" -> {
                val center = Offset(w * 0.55f, h * 0.38f)
                drawCircle(accent.copy(alpha = 0.75f), w * 0.20f, center)
                drawOval(
                    color = Color.White.copy(alpha = 0.55f),
                    topLeft = Offset(center.x - w * 0.34f, center.y - w * 0.05f),
                    size = Size(w * 0.68f, w * 0.10f),
                    style = Stroke(width = 3f)
                )
                drawPath(
                    Path().apply {
                        moveTo(0f, h * 0.72f)
                        lineTo(w * 0.32f, h * 0.56f)
                        lineTo(w * 0.66f, h * 0.68f)
                        lineTo(w, h * 0.50f)
                        lineTo(w, h)
                        lineTo(0f, h)
                        close()
                    },
                    color = Color(0xFF1A1412).copy(alpha = 0.82f)
                )
            }

            "katana_flash", "petal_storm" -> {
                val origin = Offset(w * 0.5f, h * 0.5f)
                for (i in 0 until 20) {
                    val a = i * (2 * PI / 20)
                    drawLine(
                        color = accent.copy(alpha = 0.35f),
                        start = origin,
                        end = Offset(origin.x + cos(a).toFloat() * w, origin.y + sin(a).toFloat() * h),
                        strokeWidth = if (i % 3 == 0) 3.5f else 1.5f
                    )
                }
                drawLine(Color.White, Offset(0f, h * 0.85f), Offset(w, h * 0.15f), strokeWidth = 6f)
                for (i in 0..9) {
                    val px = ((i * 73f) % w)
                    val py = ((i * 41f) % h)
                    drawCircle(Color(0xFFD92B2B), radius = 4f + (i % 3) * 2f, center = Offset(px, py))
                }
            }

            else -> {
                drawCircle(accent.copy(alpha = 0.35f), w * 0.30f, Offset(w * 0.5f, h * 0.45f))
                drawArc(
                    color = Color(0xFF141418).copy(alpha = 0.72f),
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(w * 0.16f, h * 0.25f),
                    size = Size(w * 0.68f, h * 0.90f),
                    style = Stroke(width = 18f)
                )
                drawRect(Color(0xFF0E1016).copy(alpha = 0.65f), Offset(0f, h * 0.76f), Size(w, h * 0.24f))
            }
        }
    }
}
