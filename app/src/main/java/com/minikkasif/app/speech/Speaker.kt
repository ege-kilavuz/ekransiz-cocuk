package com.minikkasif.app.speech

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

/** Küçük bir TTS sarmalayıcısı. Türkçe yoksa İngilizceye düşer. */
object Speaker {

    private var tts: TextToSpeech? = null
    private var ready = false
    private var pendingText: String? = null

    fun speak(context: Context, text: String) {
        val message = text.trim()
        if (message.isEmpty()) return

        if (isReady()) {
            tts?.speak(message, TextToSpeech.QUEUE_FLUSH, null, UTTERANCE_ID)
            return
        }

        pendingText = message
        if (tts != null) return

        tts = TextToSpeech(context.applicationContext) { status ->
            if (status != TextToSpeech.SUCCESS) return@TextToSpeech
            val language = tts?.setLanguage(Locale("tr", "TR"))
            if (language == TextToSpeech.LANG_MISSING_DATA ||
                language == TextToSpeech.LANG_NOT_SUPPORTED
            ) {
                tts?.setLanguage(Locale.US)
            }
            ready = true
            pendingText?.let {
                tts?.speak(it, TextToSpeech.QUEUE_FLUSH, null, UTTERANCE_ID)
                pendingText = null
            }
        }
    }

    fun shutdown() {
        pendingText = null
        ready = false
        tts?.stop()
        tts?.shutdown()
        tts = null
    }

    private fun isReady(): Boolean = ready && tts != null

    private const val UTTERANCE_ID = "ekransiz_voice"
}
