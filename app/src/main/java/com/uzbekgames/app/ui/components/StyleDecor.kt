package com.uzbekgames.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/* =========================================================================
 * Uzbek heritage: smooth vector ornament inspired by Samarkand tilework
 * and suzani embroidery. Kept deliberately close to the screen edges.
 * ========================================================================= */

@Composable
private fun rememberFrameSeconds(): Float {
    var timeSec by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) {
        val startNanos = withFrameNanos { it }
        while (true) {
            withFrameNanos { now -> timeSec = (now - startNanos) / 1_000_000_000f }
        }
    }
    return timeSec
}

/** Animated, restrained Uzbek ornament layer. alpha is user-adjustable. */
@Composable
fun ChinaDragonLayer(modifier: Modifier = Modifier, alpha: Float = 0.42f) {
    val t = rememberFrameSeconds()
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val d = density
        val teal = Color(0xFF39C7C2)
        val deepTeal = Color(0xFF168F91)
        val gold = Color(0xFFD9AE62)
        val ivory = Color(0xFFF0DDB5)
        val pulse = 0.88f + 0.12f * sin(t * 0.55f)

        // Fine rails along the outer edges; the central reading area stays clear.
        val railAlpha = alpha * 0.22f * pulse
        drawLine(teal.copy(alpha = railAlpha), Offset(12f * d, h * 0.16f), Offset(12f * d, h * 0.84f), 1.1f * d)
        drawLine(teal.copy(alpha = railAlpha), Offset(w - 12f * d, h * 0.16f), Offset(w - 12f * d, h * 0.84f), 1.1f * d)
        drawLine(gold.copy(alpha = railAlpha * 0.8f), Offset(20f * d, h * 0.16f), Offset(20f * d, h * 0.84f), 0.55f * d)
        drawLine(gold.copy(alpha = railAlpha * 0.8f), Offset(w - 20f * d, h * 0.16f), Offset(w - 20f * d, h * 0.84f), 0.55f * d)

        // Four embroidered rosettes at the corners, with a slow breathing shimmer.
        val corners = listOf(
            Offset(34f * d, h * 0.19f), Offset(w - 34f * d, h * 0.19f),
            Offset(34f * d, h * 0.81f), Offset(w - 34f * d, h * 0.81f)
        )
        corners.forEachIndexed { index, center ->
            val breathe = 0.82f + 0.18f * sin(t * 0.7f + index * 1.3f)
            rotate(sin(t * 0.16f + index) * 3.5f, center) {
                drawSuzaniRosette(center, 18f * d, teal, gold, ivory, alpha * breathe)
            }
        }

        // A restrained eight-point tile medallion at the top, not behind text.
        val medallion = Offset(w * 0.5f, h * 0.105f + sin(t * 0.45f) * 2f * d)
        drawEightPointStar(medallion, 24f * d, teal, gold, alpha * (0.48f + 0.08f * sin(t)))
        drawCircle(gold.copy(alpha = alpha * 0.48f), 3.2f * d, medallion)
        drawCircle(teal.copy(alpha = alpha * 0.28f), 30f * d, medallion, style = Stroke(0.7f * d))

        // Small alternating diamonds down the side rails.
        for (i in 0..5) {
            val y = h * (0.29f + i * 0.085f)
            val offset = if (i % 2 == 0) 0f else 7f * d
            drawTileDiamond(Offset(12f * d, y + offset), 4.5f * d, gold, alpha * 0.36f)
            drawTileDiamond(Offset(w - 12f * d, y + offset), 4.5f * d, gold, alpha * 0.36f)
        }

        // Subtle floating embroidery sparks; their motion is slow and low contrast.
        repeat(7) { i ->
            val phase = t * 0.22f + i * 0.91f
            val x = w * (0.12f + (i % 3) * 0.38f) + sin(phase) * 5f * d
            val y = h * (0.24f + i * 0.085f) + cos(phase) * 4f * d
            drawCircle(ivory.copy(alpha = alpha * (0.12f + 0.08f * (sin(phase) + 1f))), 1.4f * d, Offset(x, y))
        }

        // A light lower border recalls a suzani vine without crowding controls.
        val vine = Path().apply {
            moveTo(w * 0.24f, h * 0.91f)
            cubicTo(w * 0.36f, h * 0.885f, w * 0.40f, h * 0.94f, w * 0.5f, h * 0.91f)
            cubicTo(w * 0.60f, h * 0.88f, w * 0.64f, h * 0.935f, w * 0.76f, h * 0.91f)
        }
        drawPath(vine, gold.copy(alpha = alpha * 0.22f), style = Stroke(0.9f * d))
        drawSuzaniRosette(Offset(w * 0.5f, h * 0.91f), 7f * d, teal, gold, ivory, alpha * 0.36f)
    }
}

private fun DrawScope.drawSuzaniRosette(
    center: Offset,
    radius: Float,
    teal: Color,
    gold: Color,
    ivory: Color,
    alpha: Float
) {
    repeat(8) { index ->
        val angle = index * 45f
        rotate(angle, center) {
            val petal = Path().apply {
                moveTo(center.x, center.y - radius * 0.24f)
                cubicTo(center.x - radius * 0.16f, center.y - radius * 0.56f,
                    center.x - radius * 0.12f, center.y - radius * 0.98f,
                    center.x, center.y - radius)
                cubicTo(center.x + radius * 0.12f, center.y - radius * 0.98f,
                    center.x + radius * 0.16f, center.y - radius * 0.56f,
                    center.x, center.y - radius * 0.24f)
                close()
            }
            drawPath(petal, teal.copy(alpha = alpha * 0.38f))
            drawPath(petal, gold.copy(alpha = alpha * 0.62f), style = Stroke(radius * 0.055f))
        }
    }
    drawCircle(ivory.copy(alpha = alpha * 0.7f), radius * 0.17f, center)
    drawCircle(gold.copy(alpha = alpha * 0.75f), radius * 0.30f, center, style = Stroke(radius * 0.045f))
}

private fun DrawScope.drawEightPointStar(center: Offset, radius: Float, teal: Color, gold: Color, alpha: Float) {
    val path = Path()
    for (i in 0 until 16) {
        val angle = Math.PI * i / 8.0 - Math.PI / 2.0
        val r = if (i % 2 == 0) radius else radius * 0.56f
        val point = Offset(center.x + cos(angle).toFloat() * r, center.y + sin(angle).toFloat() * r)
        if (i == 0) path.moveTo(point.x, point.y) else path.lineTo(point.x, point.y)
    }
    path.close()
    drawPath(path, teal.copy(alpha = alpha * 0.42f))
    drawPath(path, gold.copy(alpha = alpha * 0.82f), style = Stroke(1.1f * density))
}

private fun DrawScope.drawTileDiamond(center: Offset, radius: Float, color: Color, alpha: Float) {
    val path = Path().apply {
        moveTo(center.x, center.y - radius)
        lineTo(center.x + radius, center.y)
        lineTo(center.x, center.y + radius)
        lineTo(center.x - radius, center.y)
        close()
    }
    drawPath(path, color.copy(alpha = alpha * 0.22f))
    drawPath(path, color.copy(alpha = alpha), style = Stroke(0.8f * density))
}

/* ------------------------------ Розовый клевер ----------------------------- */

private data class CloverLeaf(
    val x: Float,
    val start: Float,
    val speed: Float,
    val drift: Float,
    val size: Float,
    val rotation: Float,
    val alpha: Float
)

/**
 * Непиксельный розовый сад клевера: крупные прозрачные клеверы на фоне и
 * 22 плавно падающих листа. Скорость низкая, поэтому стиль не мешает чтению.
 */
@Composable
fun CloverGardenLayer(modifier: Modifier = Modifier, alpha: Float = 1f) {
    val t = rememberFrameSeconds()
    val leaves = remember {
        val random = Random(4040)
        List(22) {
            CloverLeaf(
                x = random.nextFloat(),
                start = random.nextFloat(),
                speed = 0.030f + random.nextFloat() * 0.052f,
                drift = 0.018f + random.nextFloat() * 0.038f,
                size = 12f + random.nextFloat() * 22f,
                rotation = -60f + random.nextFloat() * 120f,
                alpha = 0.20f + random.nextFloat() * 0.35f
            )
        }
    }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val d = density

        // Большие размытые «четырёхлистники» статично украшают сад.
        val backgroundClovers = listOf(
            Triple(0.08f, 0.22f, 52f), Triple(0.88f, 0.16f, 44f),
            Triple(0.13f, 0.76f, 58f), Triple(0.88f, 0.69f, 64f),
            Triple(0.50f, 0.50f, 34f)
        )
        backgroundClovers.forEachIndexed { index, (fx, fy, radius) ->
            rotate(sin(t * 0.24f + index) * 6f, androidx.compose.ui.geometry.Offset(fx * w, fy * h)) {
                drawClover(
                    center = androidx.compose.ui.geometry.Offset(fx * w, fy * h),
                    radius = radius * d,
                    fill = Color(0xFFFFB5D9).copy(alpha = 0.09f * alpha),
                    outline = Color(0xFFF472B6).copy(alpha = 0.16f * alpha)
                )
            }
        }

        leaves.forEach { leaf ->
            val progress = (leaf.start + t * leaf.speed) % 1f
            val y = progress * (h + 120f * d) - 60f * d
            val x = leaf.x * w + sin(t * 0.62f + leaf.start * 8f) * leaf.drift * w
            val fade = when {
                progress < 0.09f -> progress / 0.09f
                progress > 0.90f -> (1f - progress) / 0.10f
                else -> 1f
            }
            rotate(
                degrees = leaf.rotation + sin(t * 0.9f + leaf.start * 7f) * 30f,
                pivot = androidx.compose.ui.geometry.Offset(x, y)
            ) {
                drawClover(
                    center = androidx.compose.ui.geometry.Offset(x, y),
                    radius = leaf.size * d,
                    fill = Color(0xFFFFA8D1).copy(alpha = leaf.alpha * fade * alpha),
                    outline = Color(0xFFE754A3).copy(alpha = leaf.alpha * 0.85f * fade * alpha)
                )
            }
        }
    }
}

/** Четырёхлистник из плавных листьев-сердец: не пиксельный, хорошо виден на розовом фоне. */
private fun DrawScope.drawClover(
    center: androidx.compose.ui.geometry.Offset,
    radius: Float,
    fill: Color,
    outline: Color
) {
    val leafRadius = radius * 0.58f
    val distance = radius * 0.43f
    listOf(
        androidx.compose.ui.geometry.Offset(0f, -distance),
        androidx.compose.ui.geometry.Offset(distance, 0f),
        androidx.compose.ui.geometry.Offset(0f, distance),
        androidx.compose.ui.geometry.Offset(-distance, 0f)
    ).forEach { offset ->
        drawCircle(fill, leafRadius, center + offset)
        drawCircle(outline, leafRadius, center + offset, style = androidx.compose.ui.graphics.drawscope.Stroke(width = radius * 0.07f))
    }
    drawCircle(Color(0xFFFFD5E8).copy(alpha = fill.alpha), radius * 0.22f, center)
    drawLine(
        color = outline,
        start = center + androidx.compose.ui.geometry.Offset(radius * 0.18f, radius * 0.50f),
        end = center + androidx.compose.ui.geometry.Offset(radius * 0.66f, radius * 1.05f),
        strokeWidth = radius * 0.10f
    )
}
