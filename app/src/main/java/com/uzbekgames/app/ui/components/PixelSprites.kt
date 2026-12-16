package com.uzbekgames.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.Dp
import com.uzbekgames.app.ui.theme.CG
import com.uzbekgames.app.ui.theme.FuchsiaGlow
import com.uzbekgames.app.ui.theme.RoyalPurple
import com.uzbekgames.app.ui.theme.VividPurple

/**
 * Пиксель-арт приложения. Спрайты — это обычные строки: один символ = один
 * «пиксель», точка = прозрачный. Рисуются квадратиками на Canvas, поэтому
 * выглядят честно пиксельно на любом экране и не требуют картинок.
 */
data class PixelSprite(
    val rows: List<String>,
    val tint: Color? = null
) {
    val cols: Int get() = rows.maxOfOrNull { it.length } ?: 0

    val height: Int get() = rows.size

    /** Пропорции спрайта (ширина / высота) — чтобы не искажать рисунок. */
    val aspect: Float get() = if (height == 0) 1f else cols.toFloat() / height.toFloat()
}

/** Палитра пиксель-арта: одна буква — один цвет. */
private fun pixelColor(char: Char): Color = when (char) {
    'k' -> CG.pixelInk
    'w' -> CG.pixelWhite
    'p' -> CG.pixelPetal
    'P' -> CG.pixelPetalDark
    's' -> CG.pixelBlush
    'l' -> CG.pixelLeaf
    'y' -> CG.pixelGold
    'b' -> CG.pixelSky
    'r' -> CG.pixelLantern
    'v' -> VividPurple
    'd' -> RoyalPurple
    'f' -> FuchsiaGlow
    else -> CG.pixelInk
}

fun spriteOf(rows: List<String>, tint: Color? = null) = PixelSprite(rows, tint)

/* ------------------------------- Спрайты ------------------------------- */

/** Лепесток сакуры. */
val PetalSprite = PixelSprite(
    listOf(
        "....y....",
        ".bblylbb.",
        ".blyyylb.",
        "..ylbly..",
        "yyybwbyyy",
        "..ylbly..",
        ".blyyylb.",
        ".bblylbb.",
        "....y...."
    )
)

/** Цветок сакуры — для уголков и заголовков. */
val SakuraSprite = PixelSprite(
    listOf(
        "....y....",
        ".bblylbb.",
        ".blyyylb.",
        "..ylbly..",
        "yyybwbyyy",
        "..ylbly..",
        ".blyyylb.",
        ".bblylbb.",
        "....y...."
    )
)

/** Искрящаяся звёздочка. */
val StarSprite = PixelSprite(
    listOf(
        "...y...",
        "..yyy..",
        ".yyyyy.",
        "yyyyyyy",
        ".yyyyy.",
        ".y.y.y."
    )
)

/** Сердечко — например, для любимых слов. */
val HeartSprite = PixelSprite(
    listOf(
        ".pp.pp.",
        "ppppppp",
        "ppppppp",
        ".ppppp.",
        "..ppp..",
        "...p..."
    )
)

/** Милый котик-талисман. */
val CatSprite = PixelSprite(
    listOf(
        "..k......k..",
        ".kkk....kkk.",
        ".kkkkkkkkkk.",
        "kkkkkkkkkkkk",
        "kwwkkkkkkwwk",
        "kwkkkkkkkkwk",
        "kkkkkkkkkkkk",
        "kskkkkkkkksk",
        "kkkkkppkkkkk",
        "kkkkppppkkkk",
        ".kkkkkkkkkk."
    )
)

/** Узбекский фонарик. */
val LanternSprite = PixelSprite(
    listOf(
        "....y....",
        ".bblylbb.",
        ".blyyylb.",
        "..ylbly..",
        "yyybwbyyy",
        "..ylbly..",
        ".blyyylb.",
        ".bblylbb.",
        "....y...."
    )
)

/** Ворота-тории — для дневной темы. */
val ToriiSprite = PixelSprite(
    listOf(
        "....y....",
        ".bblylbb.",
        ".blyyylb.",
        "..ylbly..",
        "yyybwbyyy",
        "..ylbly..",
        ".blyyylb.",
        ".bblylbb.",
        "....y...."
    )
)

/** Панда — маленький попутчик. */
val PandaSprite = PixelSprite(
    listOf(
        ".kk.....kk.",
        "kkk.....kkk",
        ".kkkkkkkkk.",
        "kkkkkkkkkkk",
        "kkwwkkkwwkk",
        "kkwbkkkwbkk",
        "kkkkkkkkkkk",
        "kkkkpppkkkk",
        ".kkkkkkkkk."
    )
)

/** Пузырьковый чай (бабл-ти). */
val BobaSprite = PixelSprite(
    listOf(
        "..kkkkk..",
        "..kwwwk..",
        ".kwyyywk.",
        ".kwyyywk.",
        ".kwyyywk.",
        ".kwyyywk.",
        ".kwyyywk.",
        ".kwyyywk.",
        ".kwkkkwk.",
        ".kwkkkwk.",
        "..kkkkk.."
    )
)

/** Облачко. */
val CloudSprite = PixelSprite(
    listOf(
        "...www...",
        "..wwwww..",
        ".wwwwwww.",
        "wwwwwwwww",
        ".wwwwwww."
    )
)

/** Четырёхлучевая искра. */
val SparkSprite = PixelSprite(
    listOf(
        "..w..",
        ".www.",
        "wwwww",
        ".www.",
        "..w.."
    )
)


/* ------------------------ Спрайты стилевых наборов ------------------------ */

/**
 * Детальные иллюстрации Кловерушки и дракона лежат в drawable/:
 * они намеренно не пиксельные, поэтому не описываются символьными спрайтами.
 */

/** Старинная узбекская монета с квадратным отверстием. */
val CoinSprite = PixelSprite(
    listOf(
        "..yyyyy..",
        ".yyyyyyy.",
        "yyyyyyyyy",
        "yyykkkyyy",
        "yyyk.kyyy",
        "yyykkkyyy",
        "yyyyyyyyy",
        ".yyyyyyy.",
        "..yyyyy.."
    )
)

/** Узбекский узел (✦✦✦) с золотой серединой. */
val KnotSprite = PixelSprite(
    listOf(
        "...r...",
        "..rrr..",
        ".rryrr.",
        "rryyyrr",
        ".rryrr.",
        "..rrr..",
        ".rryrr.",
        "rryyyrr",
        ".rryrr.",
        "..rrr..",
        "...r...",
        "..r.r..",
        "..r.r.."
    )
)

/** Хлопья, которые сыплются на фон: и цветы, и искры. */
val DecorSprites: List<PixelSprite> = listOf(PetalSprite, SakuraSprite, StarSprite, SparkSprite)

/** Купол самаркандского медресе в бирюзово-золотой мозаике. */
val UzbekDomeSprite = PixelSprite(
    listOf(
        "......yyyyy......",
        "....yybbbbb yy....".replace(" ",""),
        "...ybbbbbbbbb...",
        "..ybbrbbbbbrbby..",
        ".ybbbbbbbbbbbbby.",
        ".bbbbbbbybbbbbbb.",
        ".bbbybbbbbbb ybbb".replace(" ",""),
        ".bbbbbbbbbbbbbbb.",
        "yyyyyyyyyyyyyyyyy",
        "..y..b..y..b..y.."
    )
)

/** Пиксельная тарелка плова: рис, морковь и тёмные кусочки мяса. */
val PlovSprite = PixelSprite(
    listOf(
        "....wwwwwwww....",
        "..wwwwwwwwwwww..",
        ".wwyywywwyywwww.",
        "wwywywywwywywyww",
        "wwwwrrrrrrrrwww",
        ".wwrrrrrrrrrrww.",
        "..wwwwwwwwwwww..",
        "...bbbbbbbbbb..."
    )
)

/** Геометрический мотив сюзане — красно-золотой цветок на бирюзе. */
val SuzaniSprite = PixelSprite(
    listOf(
        "...yyyyy...",
        "..yrryrry..",
        ".yrbbbrby.",
        "yrbbyy bbyr".replace(" ",""),
        "ybbbyyybbby",
        "yrbbyy bbyr".replace(" ",""),
        ".yrbbbrby.",
        "..yrryrry..",
        "...yyyyy..."
    )
)

/** Традиционный чайник-кумган. */
val KumganSprite = PixelSprite(
    listOf(
        "...yyyy....",
        "..ybbbb y..".replace(" ",""),
        ".ybbbbbbby.",
        "ybbbyyybbby",
        ".ybbbbbbby.",
        "..yyyyyyy..",
        "...y...y...",
        "..yy...yy.."
    )
)

/** Узбекские орнаменты, которыми украшен фон набора «Узбекское наследие». */
val UzbekFallingSprites: List<PixelSprite> =
    listOf(SuzaniSprite, UzbekDomeSprite, PlovSprite, KumganSprite, StarSprite)

/* ------------------------------ Отрисовка ------------------------------ */

/** Рисуем спрайт квадратиками: [heightPx] задаёт высоту, ширина — по пропорциям. */
fun DrawScope.drawSprite(
    sprite: PixelSprite,
    topLeft: Offset,
    heightPx: Float,
    alpha: Float = 1f,
    tint: Color? = null
) {
    val cols = sprite.cols
    val rows = sprite.height
    if (cols == 0 || rows == 0) return
    val cell = heightPx / rows
    val override = tint ?: sprite.tint
    sprite.rows.forEachIndexed { y, row ->
        row.forEachIndexed { x, char ->
            if (char == '.') return@forEachIndexed
            val base = override ?: pixelColor(char)
            val color = base.copy(alpha = (base.alpha * alpha).coerceIn(0f, 1f))
            drawRect(
                color = color,
                topLeft = Offset(topLeft.x + x * cell, topLeft.y + y * cell),
                size = Size(cell + 0.6f, cell + 0.6f)
            )
        }
    }
}

/**
 * Пиксельный спрайт как элемент интерфейса.
 * [size] — высота картинки, ширина считается по пропорциям.
 */
@Composable
fun PixelSpriteView(
    sprite: PixelSprite,
    size: Dp,
    modifier: Modifier = Modifier,
    alpha: Float = 1f,
    tint: Color? = null
) {
    val ratio = sprite.aspect
    Canvas(
        modifier = modifier.size(width = size * ratio, height = size)
    ) {
        drawSprite(sprite, Offset.Zero, this.size.height, alpha, tint)
    }
}

/** Спрайт, вписанный в заданную рамку (по пропорциям, по центру). */
@Composable
fun PixelSpriteFit(
    sprite: PixelSprite,
    width: Dp,
    height: Dp,
    modifier: Modifier = Modifier,
    alpha: Float = 1f,
    tint: Color? = null
) {
    Canvas(modifier = modifier.size(width = width, height = height)) {
        val byHeight = this.size.height
        val byWidth = this.size.width / sprite.aspect
        val drawHeight = minOf(byHeight, byWidth)
        val drawWidth = drawHeight * sprite.aspect
        drawSprite(
            sprite = sprite,
            topLeft = Offset(
                x = (this.size.width - drawWidth) / 2f,
                y = (this.size.height - drawHeight) / 2f
            ),
            heightPx = drawHeight,
            alpha = alpha,
            tint = tint
        )
    }
}
