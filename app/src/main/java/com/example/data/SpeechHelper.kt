package com.example.data

import android.content.Context
import android.speech.tts.TextToSpeech
import android.util.Log
import java.util.Locale

class SpeechHelper(context: Context) {
    private var tts: TextToSpeech? = null
    private var isReady = false

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            isReady = (status == TextToSpeech.SUCCESS)
            if (!isReady) {
                Log.w("SpeechHelper", "TextToSpeech initialization failed with status $status")
            }
        }
    }

    fun speak(text: String, localeTag: String) {
        val engine = tts ?: return
        if (!isReady || text.isBlank()) return
        try {
            val locale = Locale.forLanguageTag(localeTag)
            val availability = engine.isLanguageAvailable(locale)
            if (availability >= TextToSpeech.LANG_AVAILABLE) {
                engine.language = locale
            } else {
                engine.language = Locale.forLanguageTag("en-IN")
            }
            engine.setSpeechRate(0.88f)
            engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "bhasha_${System.currentTimeMillis()}")
        } catch (e: Exception) {
            Log.w("SpeechHelper", "Failed to speak text: ${e.message}")
        }
    }

    fun release() {
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (_: Exception) {
        }
        tts = null
    }
}
