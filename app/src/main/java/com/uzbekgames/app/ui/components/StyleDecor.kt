package com.uzbekgames.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.uzbekgames.app.R
import com.uzbekgames.app.ui.theme.CG
import com.uzbekgames.app.ui.theme.CgPaletteState
import kotlin.math.sin
import kotlin.random.Random

/* =========================================================================
 *  Украшения стилевых наборов (см. data/StylePack).
 *
 *  «Самарканд» использует детальную иллюстрацию, а не старый
 *  пиксельный силуэт: дракон медленно проплывает над фонариками и монетами.
 *
 *  «Розовый клевер» — гладкий розовый сад: большие клеверные силуэты и
 *  листья, которые плавно кружатся по экрану. Всё лежит под UI-контентом.
 * ========================================================================= */

/** Секунды с момента появления слоя — общий «таймер» для анимаций. */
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

/** Спрайты, которые сыплются в стиле «Самарканд». */
val ChinaFallingSprites: List<PixelSprite> = listOf(CoinSprite, KnotSprite, SparkSprite, CoinSprite)

/* -------------------------- Узбекское наследие -------------------------- */

/**
 * Пиксельная миниатюра узбекского дворика: бирюзовый купол, мозаичные
 * восьмиконечные звёзды, сюзане, плов и кумган. Все элементы рисуются
 * из PixelSprite и не требуют внешних картинок.
 */
@Composable
fun ChinaDragonLayer(modifier: Modifier = Modifier, alpha: Float = 1f) {
    val t = rememberFrameSeconds()
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val d = density
        val domeHeight = 88f * d
        val domeWidth = domeHeight * UzbekDomeSprite.aspect
        drawSprite(
            UzbekDomeSprite,
            androidx.compose.ui.geometry.Offset((w - domeWidth) / 2f, 12f * d + sin(t * 0.7f) * 2f * d),
            domeHeight,
            0.82f * alpha
        )
        // Мозаичные бордюры по бокам.
        for (i in 0..5) {
            val y = h * (0.27f + i * 0.105f)
            val x = if (i % 2 == 0) 10f * d else w - 30f * d
            drawSprite(SuzaniSprite, androidx.compose.ui.geometry.Offset(x, y), 20f * d, 0.48f * alpha)
            drawSprite(SuzaniSprite, androidx.compose.ui.geometry.Offset(w - x - 20f * d, y + 24f * d), 16f * d, 0.38f * alpha)
        }
        // Плов и чайная посуда — маленькие узнаваемые детали у нижнего края.
        val foodH = 29f * d
        drawSprite(PlovSprite, androidx.compose.ui.geometry.Offset(w * 0.18f, h * 0.78f), foodH, 0.68f * alpha)
        drawSprite(KumganSprite, androidx.compose.ui.geometry.Offset(w * 0.72f, h * 0.76f), foodH, 0.60f * alpha)
        // Золотые искры вокруг купола.
        repeat(8) { i ->
            val angle = i * 0.785398f + t * 0.12f
            val x = w / 2f + kotlin.math.cos(angle) * w * 0.36f
            val y = h * 0.25f + kotlin.math.sin(angle) * h * 0.12f
            drawSprite(StarSprite, androidx.compose.ui.geometry.Offset(x, y), 7f * d, (0.35f + 0.2f * sin(t + i)) * alpha)
        }
    }
    PixelPetalLayer(
        modifier = modifier,
        count = 13,
        alpha = 0.62f * alpha,
        sprites = UzbekFallingSprites
    )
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
