package com.uzbekgames.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.uzbekgames.app.data.AppSettings
import com.uzbekgames.app.data.DisplayMode
import com.uzbekgames.app.data.Word
import com.uzbekgames.app.ui.theme.LocalSettings

/**
 * Как показывать слово при выбранном режиме отображения.
 *
 * Режим выбирается в настройках или прямо на экране настройки партии:
 * «Кириллица + Lotin» (по умолчанию), «только слова» и «только латиница» —
 * так можно учить узбекский без подсказок, которые мешают запоминать.
 */
object WordDisplay {

    /** Основной текст карточки или варианта ответа. */
    fun main(word: Word, mode: DisplayMode): String =
        main(word.hanzi, word.pinyin, mode)

    /** Основной текст, когда слово и латиница лежат отдельно. */
    fun main(hanzi: String, pinyin: String, mode: DisplayMode): String = when {
        mode == DisplayMode.PINYIN_ONLY && pinyin.isNotBlank() -> pinyin
        else -> hanzi
    }

    /** Подпись под основным текстом (латиница под словом). */
    fun sub(word: Word, mode: DisplayMode): String? = sub(word.hanzi, word.pinyin, mode)

    fun sub(hanzi: String, pinyin: String, mode: DisplayMode): String? = when {
        mode != DisplayMode.BOTH -> null
        pinyin.isBlank() -> null
        pinyin == hanzi -> null
        else -> pinyin
    }

    /** Показывать ли латиница рядом с словом. */
    fun showsPinyin(mode: DisplayMode): Boolean = mode == DisplayMode.BOTH

    /** Показывать ли сам слово. */
    fun showsHanzi(mode: DisplayMode): Boolean = mode != DisplayMode.PINYIN_ONLY
}

/**
 * Текущие настройки приложения внутри композиции. Именно `collectAsState`,
 * а не `settings.settings`: экран сразу перерисовывается, когда пользователь
 * переключил режим отображения или озвучку.
 */
@Composable
fun rememberAppSettings(): AppSettings {
    val store = LocalSettings.current
    val settings by store.state.collectAsState()
    return settings
}
