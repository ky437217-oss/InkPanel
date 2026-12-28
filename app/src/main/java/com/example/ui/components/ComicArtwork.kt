package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.ComicBook
import com.example.data.model.CoverMotif
import com.example.ui.theme.BebasNeueFamily
import com.example.ui.theme.ComicVermilion
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PlusJakartaSansFamily
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Renders a realistic physical-feel digital comic book cover with spine bevel shading,
 * corner price/FREE stamp, optional halftone texture, and either bundled graphic-novel art
 * or bespoke multi-layered illustrated Canvas cover art.
 */
@Composable
fun ComicCoverArt(
    comic: ComicBook,
    modifier: Modifier = Modifier,
    showFreeStamp: Boolean = true,
    showTitleOverlay: Boolean = true,
    cornerRadius: Dp = 8.dp,
    elevation: Dp = 6.dp
) {
    val shape = RoundedCornerShape(cornerRadius)
    val previewPainter = if (LocalInspectionMode.current && comic.coverResId != null) {
        painterResource(comic.coverResId)
    } else {
        null
    }

    Box(
        modifier = modifier
            .aspectRatio(3f / 4f)
            .shadow(elevation = elevation, shape = shape, clip = false)
            .clip(shape)
            .background(Color(comic.coverPrimaryHex))
            .border(0.75.dp, Color.Black.copy(alpha = 0.22f), shape)
    ) {
        if (comic.coverResId != null) {
            AsyncImage(
                model = comic.coverResId,
                contentDescription = "${comic.title} comic book cover",
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            // Subtle top & bottom gradient scrims so masthead typography stays legible
            if (showTitleOverlay) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0f to Color.Black.copy(alpha = 0.56f),
                                0.30f to Color.Transparent,
                                0.68f to Color.Transparent,
                                1f to Color.Black.copy(alpha = 0.72f)
                            )
                        )
                )
            }
        } else {
            IllustratedCanvasCover(
                motif = comic.coverMotif,
                primary = Color(comic.coverPrimaryHex),
                accent = Color(comic.coverAccentHex),
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0f to Color.Black.copy(alpha = 0.45f),
                            0.38f to Color.Transparent,
                            0.72f to Color.Transparent,
                            1f to Color.Black.copy(alpha = 0.72f)
                        )
                    )
            )
        }

        // Authentic physical comic spine bevel & fold crease along the left edge
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .width(12.dp)
                .align(Alignment.CenterStart)
                .background(
                    Brush.horizontalGradient(
                        0f to Color.Black.copy(alpha = 0.42f),
                        0.32f to Color.White.copy(alpha = 0.14f),
                        0.55f to Color.Black.copy(alpha = 0.12f),
                        1f to Color.Transparent
                    )
                )
        )

        // Subtle cover masthead & publisher strip
        if (showTitleOverlay) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp, vertical = 7.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    // Publisher corner box
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(3.dp))
                            .background(Color(0xE6141418))
                            .border(0.75.dp, Color.White.copy(alpha = 0.3f), RoundedCornerShape(3.dp))
                            .padding(horizontal = 5.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = comic.licenseType.shortLabel,
                            color = Color(0xFFFBF6EA),
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        )
                    }

                    if (showFreeStamp) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(3.dp))
                                .background(ComicVermilion)
                                .padding(horizontal = 5.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "FREE",
                                color = Color.White,
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.6.sp
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = comic.title.uppercase(),
                        color = Color(0xFFFFFDF8),
                        fontFamily = BebasNeueFamily,
                        fontSize = 18.sp,
                        lineHeight = 17.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        letterSpacing = 0.6.sp
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = comic.publisher.uppercase(),
                            color = Color(0xFFE6DEC8),
                            fontFamily = PlusJakartaSansFamily,
                            fontSize = 7.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.6.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        // Mini faux-barcode corner patch
                        Box(
                            modifier = Modifier
                                .padding(start = 4.dp)
                                .width(18.dp)
                                .height(10.dp)
                                .background(Color(0xFFFBF6EA), RoundedCornerShape(1.dp))
                                .padding(1.dp)
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                var x = 0f
                                val bars = floatArrayOf(1.2f, 0.7f, 1.5f, 0.8f, 1.0f, 1.4f, 0.7f, 1.1f)
                                bars.forEachIndexed { idx, w ->
                                    if (x < size.width) {
                                        drawRect(
                                            color = Color(0xFF141418),
                                            topLeft = Offset(x, 0f),
                                            size = Size(w.coerceAtMost(size.width - x), size.height)
                                        )
                                    }
                                    x += w + if (idx % 2 == 0) 1.0f else 1.5f
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun IllustratedCanvasCover(
    motif: CoverMotif,
    primary: Color,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        drawRect(
            brush = Brush.verticalGradient(
                0f to primary,
                0.65f to primary.copy(alpha = 0.85f),
                1f to Color(0xFF0A0B0F)
            )
        )

        // Subtle halftone grid overlay
        drawHalftoneDots(
            color = Color.White.copy(alpha = 0.06f),
            step = w / 16f,
            radius = w / 140f,
            maxY = h * 0.65f
        )

        when (motif) {
            CoverMotif.ARCTIC_SIGNAL -> {
                // Aurora ribbons
                drawPath(
                    path = Path().apply {
                        moveTo(0f, h * 0.28f)
                        cubicTo(w * 0.3f, h * 0.14f, w * 0.6f, h * 0.42f, w, h * 0.22f)
                        lineTo(w, h * 0.36f)
                        cubicTo(w * 0.65f, h * 0.54f, w * 0.3f, h * 0.26f, 0f, h * 0.42f)
                        close()
                    },
                    brush = Brush.horizontalGradient(
                        listOf(accent.copy(alpha = 0.1f), accent.copy(alpha = 0.65f), Color(0xFF3DD68C).copy(alpha = 0.4f))
                    )
                )
                // Polar moon
                drawCircle(Color(0xFFEAF6F8), radius = w * 0.11f, center = Offset(w * 0.72f, h * 0.24f))
                // Jagged ice ridge
                drawPath(
                    path = Path().apply {
                        moveTo(0f, h * 0.70f)
                        lineTo(w * 0.24f, h * 0.52f)
                        lineTo(w * 0.45f, h * 0.63f)
                        lineTo(w * 0.74f, h * 0.46f)
                        lineTo(w, h * 0.66f)
                        lineTo(w, h)
                        lineTo(0f, h)
                        close()
                    },
                    color = Color(0xFF0A1622)
                )
                // Radio tower + signal rings
                val tx = w * 0.48f
                val ty = h * 0.38f
                drawLine(Color(0xFFDBEAF0), Offset(tx, ty), Offset(tx - w * 0.06f, h * 0.68f), strokeWidth = 3f)
                drawLine(Color(0xFFDBEAF0), Offset(tx, ty), Offset(tx + w * 0.06f, h * 0.68f), strokeWidth = 3f)
                drawCircle(accent, radius = w * 0.025f, center = Offset(tx, ty))
                for (r in 1..3) {
                    drawCircle(
                        accent.copy(alpha = 0.55f - r * 0.15f),
                        radius = w * 0.06f * r,
                        center = Offset(tx, ty),
                        style = Stroke(width = 2.5f)
                    )
                }
            }

            CoverMotif.CLOCKWORK_MANOR -> {
                // Full vintage moon
                drawCircle(accent.copy(alpha = 0.85f), radius = w * 0.26f, center = Offset(w * 0.5f, h * 0.38f))
                drawCircle(primary.copy(alpha = 0.35f), radius = w * 0.22f, center = Offset(w * 0.5f, h * 0.38f), style = Stroke(2f))
                // Clockwork gear teeth
                val cx = w * 0.5f
                val cy = h * 0.38f
                for (i in 0 until 12) {
                    val angle = i * (2 * PI / 12)
                    val x1 = cx + cos(angle).toFloat() * w * 0.24f
                    val y1 = cy + sin(angle).toFloat() * w * 0.24f
                    val x2 = cx + cos(angle).toFloat() * w * 0.32f
                    val y2 = cy + sin(angle).toFloat() * w * 0.32f
                    drawLine(accent, Offset(x1, y1), Offset(x2, y2), strokeWidth = 5f)
                }
                // Clock hands
                drawLine(Color(0xFF141418), Offset(cx, cy), Offset(cx, cy - w * 0.16f), strokeWidth = 4f)
                drawLine(Color(0xFF141418), Offset(cx, cy), Offset(cx + w * 0.11f, cy + w * 0.04f), strokeWidth = 3f)
                // Manor silhouette
                drawRect(Color(0xFF120C09), topLeft = Offset(w * 0.18f, h * 0.54f), size = Size(w * 0.64f, h * 0.46f))
                drawPath(
                    path = Path().apply {
                        moveTo(w * 0.36f, h * 0.54f)
                        lineTo(w * 0.5f, h * 0.36f)
                        lineTo(w * 0.64f, h * 0.54f)
                        close()
                    },
                    color = Color(0xFF120C09)
                )
                // Lit amber windows
                drawRect(accent, topLeft = Offset(w * 0.28f, h * 0.62f), size = Size(w * 0.08f, h * 0.09f))
                drawRect(accent, topLeft = Offset(w * 0.64f, h * 0.62f), size = Size(w * 0.08f, h * 0.09f))
            }

            CoverMotif.MIDNIGHT_DINER -> {
                // Warm pendant glow
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(accent.copy(alpha = 0.72f), Color.Transparent),
                        center = Offset(w * 0.5f, h * 0.44f),
                        radius = w * 0.52f
                    ),
                    radius = w * 0.52f,
                    center = Offset(w * 0.5f, h * 0.44f)
                )
                // Diner booth window frame
                drawRoundRect(
                    color = Color(0xFF172322),
                    topLeft = Offset(w * 0.12f, h * 0.22f),
                    size = Size(w * 0.76f, h * 0.46f),
                    cornerRadius = CornerRadius(16f, 16f),
                    style = Stroke(width = 8f)
                )
                // Crescent moon outside window
                drawCircle(Color(0xFFFFF3D1), radius = w * 0.09f, center = Offset(w * 0.70f, h * 0.32f))
                drawCircle(primary, radius = w * 0.075f, center = Offset(w * 0.73f, h * 0.30f))
                // Coffee mug on counter
                drawRoundRect(
                    color = Color(0xFFFBF6EA),
                    topLeft = Offset(w * 0.38f, h * 0.54f),
                    size = Size(w * 0.24f, h * 0.14f),
                    cornerRadius = CornerRadius(8f, 8f)
                )
                drawCircle(Color(0xFFFBF6EA), radius = w * 0.055f, center = Offset(w * 0.63f, h * 0.60f), style = Stroke(5f))
                // Steam curls
                for (i in 0..2) {
                    val sx = w * (0.43f + i * 0.07f)
                    drawPath(
                        path = Path().apply {
                            moveTo(sx, h * 0.52f)
                            cubicTo(sx - 10f, h * 0.46f, sx + 12f, h * 0.42f, sx, h * 0.35f)
                        },
                        color = Color(0xFFFFF3D1).copy(alpha = 0.7f),
                        style = Stroke(3f)
                    )
                }
                // Countertop
                drawRect(Color(0xFF121C1C), topLeft = Offset(0f, h * 0.68f), size = Size(w, h * 0.32f))
            }

            CoverMotif.PULP_SKY_ACE -> {
                // Vintage sunburst speed rays
                val sun = Offset(w * 0.5f, h * 0.55f)
                for (i in 0 until 14) {
                    val a1 = (i * 25.7f) * (PI / 180f)
                    val a2 = (i * 25.7f + 11f) * (PI / 180f)
                    drawPath(
                        path = Path().apply {
                            moveTo(sun.x, sun.y)
                            lineTo(sun.x + cos(a1).toFloat() * w * 1.4f, sun.y + sin(a1).toFloat() * w * 1.4f)
                            lineTo(sun.x + cos(a2).toFloat() * w * 1.4f, sun.y + sin(a2).toFloat() * w * 1.4f)
                            close()
                        },
                        color = Color(0xFFF6C25B).copy(alpha = 0.35f)
                    )
                }
                // Stylized clouds
                drawCircle(Color(0xFFFBF6EA), w * 0.18f, Offset(w * 0.22f, h * 0.70f))
                drawCircle(Color(0xFFFBF6EA), w * 0.22f, Offset(w * 0.52f, h * 0.72f))
                drawCircle(Color(0xFFFBF6EA), w * 0.19f, Offset(w * 0.84f, h * 0.70f))
                // Vintage red biplane climbing
                rotate(-22f, pivot = Offset(w * 0.5f, h * 0.44f)) {
                    drawRoundRect(accent, Offset(w * 0.22f, h * 0.41f), Size(w * 0.56f, h * 0.045f), CornerRadius(8f, 8f))
                    drawRoundRect(Color(0xFFFBF6EA), Offset(w * 0.26f, h * 0.47f), Size(w * 0.48f, h * 0.032f), CornerRadius(8f, 8f))
                    drawRect(accent, Offset(w * 0.46f, h * 0.34f), Size(w * 0.08f, h * 0.19f))
                    drawCircle(Color(0xFF141418), w * 0.025f, Offset(w * 0.50f, h * 0.44f))
                }
            }

            CoverMotif.HARBOR_GHOST -> {
                // Foggy teal beam sweep
                drawPath(
                    path = Path().apply {
                        moveTo(w * 0.5f, h * 0.28f)
                        lineTo(w * 1.0f, h * 0.14f)
                        lineTo(w * 1.0f, h * 0.48f)
                        close()
                    },
                    brush = Brush.horizontalGradient(
                        listOf(Color(0xFFFFF3C4).copy(alpha = 0.85f), Color.Transparent),
                        startX = w * 0.48f,
                        endX = w
                    )
                )
                // Lighthouse silhouette
                drawPath(
                    path = Path().apply {
                        moveTo(w * 0.42f, h * 0.66f)
                        lineTo(w * 0.46f, h * 0.30f)
                        lineTo(w * 0.54f, h * 0.30f)
                        lineTo(w * 0.58f, h * 0.66f)
                        close()
                    },
                    color = Color(0xFFECE6D8)
                )
                drawRect(accent, Offset(w * 0.45f, h * 0.40f), Size(w * 0.10f, h * 0.07f))
                drawRect(accent, Offset(w * 0.435f, h * 0.54f), Size(w * 0.13f, h * 0.06f))
                drawRect(Color(0xFF141418), Offset(w * 0.445f, h * 0.26f), Size(w * 0.11f, h * 0.05f))
                // Ocean waves
                drawRect(Color(0xFF0E1D24), Offset(0f, h * 0.65f), Size(w, h * 0.35f))
                for (i in 0..3) {
                    val y = h * (0.70f + i * 0.06f)
                    drawLine(
                        Color(0xFF7CA4B4).copy(alpha = 0.35f),
                        Offset(w * 0.1f * i, y),
                        Offset(w * (0.45f + i * 0.14f), y),
                        strokeWidth = 2.5f
                    )
                }
            }

            CoverMotif.MECHA_GARAGE -> {
                // Hazard diagonal stripes at bottom
                for (i in -2..6) {
                    val x = i * w * 0.18f
                    drawPath(
                        path = Path().apply {
                            moveTo(x, h * 0.72f)
                            lineTo(x + w * 0.09f, h * 0.72f)
                            lineTo(x - w * 0.02f, h * 0.80f)
                            lineTo(x - w * 0.11f, h * 0.80f)
                            close()
                        },
                        color = accent.copy(alpha = 0.75f)
                    )
                }
                // Mecha shoulder & head silhouette
                drawPath(
                    path = Path().apply {
                        moveTo(w * 0.18f, h * 0.68f)
                        lineTo(w * 0.24f, h * 0.36f)
                        lineTo(w * 0.38f, h * 0.30f)
                        lineTo(w * 0.44f, h * 0.22f)
                        lineTo(w * 0.56f, h * 0.22f)
                        lineTo(w * 0.62f, h * 0.30f)
                        lineTo(w * 0.76f, h * 0.36f)
                        lineTo(w * 0.82f, h * 0.68f)
                        close()
                    },
                    color = Color(0xFF151820)
                )
                // Glowing visor slit
                drawRoundRect(
                    color = accent,
                    topLeft = Offset(w * 0.40f, h * 0.32f),
                    size = Size(w * 0.20f, h * 0.032f),
                    cornerRadius = CornerRadius(4f, 4f)
                )
                // Antenna fins
                drawLine(accent, Offset(w * 0.5f, h * 0.28f), Offset(w * 0.30f, h * 0.16f), strokeWidth = 5f)
                drawLine(accent, Offset(w * 0.5f, h * 0.28f), Offset(w * 0.70f, h * 0.16f), strokeWidth = 5f)
                // Chest reactor core
                drawCircle(accent, radius = w * 0.075f, center = Offset(w * 0.5f, h * 0.53f))
                drawCircle(Color(0xFFFFFDF8), radius = w * 0.04f, center = Offset(w * 0.5f, h * 0.53f))
            }

            else -> Unit
        }
    }
}

fun DrawScope.drawHalftoneDots(
    color: Color,
    step: Float,
    radius: Float,
    maxY: Float = size.height
) {
    if (step <= 1f || radius <= 0.2f) return
    var y = step * 0.5f
    var row = 0
    while (y < maxY) {
        var x = if (row % 2 == 0) step * 0.5f else step
        while (x < size.width) {
            drawCircle(color = color, radius = radius, center = Offset(x, y))
            x += step
        }
        y += step
        row++
    }
}
