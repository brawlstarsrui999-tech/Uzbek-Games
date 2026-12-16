package com.uzbekgames.app.audio

import android.content.Context
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import java.util.Locale

/**
 * Озвучка слов через системный TTS (например, Google Речевые сервисы
 * с установленным узбекским голосом).
 *
 * Если узбекского голоса в системе нет — приложение просто работает без озвучки,
 * ничего не падает.
 */
class UzbekSpeaker(context: Context) {

    private var engine: TextToSpeech? = null
    private var initStatus = TextToSpeech.ERROR

    @Volatile
    private var languageReady = false

    @Volatile
    private var speechLocale: Locale = UZBEK

    /** true, если узбекский недоступен и используется турецкий запасной голос. */
    val isUsingTurkishFallback: Boolean
        get() = languageReady && speechLocale == TURKISH

    /**
     * Уведомление о начале/конце речи: нужно, чтобы фоновая музыка
     * приглушалась, пока звучит слово.
     */
    var onSpeechStateChange: ((Boolean) -> Unit)? = null

    init {
        try {
            engine = TextToSpeech(context.applicationContext) { status ->
                initStatus = status
                if (status == TextToSpeech.SUCCESS) {
                    configureLanguage()
                    installListener()
                }
            }
        } catch (_: Throwable) {
            engine = null
        }
    }

    private fun installListener() {
        try {
            engine?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) = notifySpeech(true)

                override fun onDone(utteranceId: String?) = notifySpeech(false)

                @Deprecated("Оставлено для старых движков TTS")
                override fun onError(utteranceId: String?) = notifySpeech(false)

                override fun onError(utteranceId: String?, errorCode: Int) = notifySpeech(false)

                override fun onStop(utteranceId: String?, interrupted: Boolean) = notifySpeech(false)
            })
        } catch (_: Throwable) {
        }
    }

    private fun notifySpeech(active: Boolean) {
        try {
            onSpeechStateChange?.invoke(active)
        } catch (_: Throwable) {
        }
    }

    private fun configureLanguage() {
        val tts = engine ?: return
        languageReady = try {
            val uzbekResult = tts.setLanguage(UZBEK)
            if (isLanguageSupported(uzbekResult)) {
                speechLocale = UZBEK
                true
            } else {
                val turkishResult = tts.setLanguage(TURKISH)
                if (isLanguageSupported(turkishResult)) {
                    speechLocale = TURKISH
                    true
                } else {
                    false
                }
            }
        } catch (_: Throwable) {
            false
        }
    }

    private fun isLanguageSupported(result: Int): Boolean =
        result != TextToSpeech.LANG_MISSING_DATA &&
            result != TextToSpeech.LANG_NOT_SUPPORTED

    /** Готов ли движок (заодно лениво донастраиваем язык). */
    fun ensureReady(): Boolean {
        if (languageReady) return true
        if (initStatus != TextToSpeech.SUCCESS) return false
        configureLanguage()
        return languageReady
    }

    val isAvailable: Boolean get() = ensureReady()

    /** Произнести слово. */
    fun speak(text: String, rate: Float = 1f) {
        if (text.isBlank()) return
        if (!ensureReady()) return
        try {
            engine?.setSpeechRate(rate.coerceIn(0.5f, 1.5f))
            engine?.speak(text, TextToSpeech.QUEUE_FLUSH, Bundle(), "cg-${text.hashCode()}")
            notifySpeech(true)
        } catch (_: Throwable) {
        }
    }

    /* ------------------------- Русская озвучка ------------------------- */

    @Volatile
    private var russianReady: Boolean? = null

    /** Есть ли в системе русский голос (проверяем один раз, лениво). */
    val isRussianAvailable: Boolean
        get() {
            russianReady?.let { return it }
            if (initStatus != TextToSpeech.SUCCESS) return false
            val tts = engine ?: return false
            val ready = try {
                val result = tts.isLanguageAvailable(RUSSIAN)
                result != TextToSpeech.LANG_MISSING_DATA && result != TextToSpeech.LANG_NOT_SUPPORTED
            } catch (_: Throwable) {
                false
            }
            russianReady = ready
            return ready
        }

    /**
     * Произнести перевод по-русски (режим «Без рук»). Язык выставляется на время
     * одной фразы и сразу возвращается на узбекский: TTS запоминает язык в момент
     * постановки фразы в очередь, поэтому следующие слова звучат правильно.
     */
    fun speakRussian(text: String, rate: Float = 1f, queue: Boolean = false) {
        if (text.isBlank() || !isRussianAvailable) return
        val tts = engine ?: return
        try {
            tts.setSpeechRate(rate.coerceIn(0.5f, 1.5f))
            tts.setLanguage(RUSSIAN)
            tts.speak(
                text,
                if (queue) TextToSpeech.QUEUE_ADD else TextToSpeech.QUEUE_FLUSH,
                Bundle(),
                "cg-ru-${text.hashCode()}"
            )
            tts.setLanguage(speechLocale)
            notifySpeech(true)
        } catch (_: Throwable) {
            languageReady = false
        }
    }

    /** Узбекское слово, пауза, затем русский перевод — одной очередью. */
    fun speakPair(uzbek: String, russian: String, rate: Float = 1f, gapMillis: Long = 500L) {
        if (uzbek.isBlank()) {
            speakRussian(russian, rate)
            return
        }
        if (!ensureReady()) return
        val tts = engine ?: return
        try {
            tts.setSpeechRate(rate.coerceIn(0.5f, 1.5f))
            tts.speak(uzbek, TextToSpeech.QUEUE_FLUSH, Bundle(), "cg-uz-${uzbek.hashCode()}")
            if (russian.isNotBlank() && isRussianAvailable) {
                tts.playSilentUtterance(gapMillis, TextToSpeech.QUEUE_ADD, "cg-gap")
                speakRussian(russian, rate, queue = true)
            }
            notifySpeech(true)
        } catch (_: Throwable) {
        }
    }

    fun stop() {
        try {
            engine?.stop()
        } catch (_: Throwable) {
        }
        notifySpeech(false)
    }

    private companion object {
        val UZBEK: Locale = Locale.forLanguageTag("uz-UZ")
        val TURKISH: Locale = Locale.forLanguageTag("tr-TR")
        val RUSSIAN: Locale = Locale("ru", "RU")
    }

    fun shutdown() {
        try {
            engine?.stop()
            engine?.shutdown()
        } catch (_: Throwable) {
        }
        engine = null
        languageReady = false
        notifySpeech(false)
    }
}
