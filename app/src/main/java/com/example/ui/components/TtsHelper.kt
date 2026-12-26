package com.example.ui.components

import android.content.Context
import android.speech.tts.TextToSpeech
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import java.util.Locale

private const val TAG = "MiskitoTts"

class MiskitoTtsHelper(context: Context) {
    private var tts: TextToSpeech? = null
    private var ready = false

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val engine = tts
                val niLocale = Locale.Builder().setLanguage("es").setRegion("NI").build()
                val res = engine?.setLanguage(niLocale)
                if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                    engine?.setLanguage(Locale.forLanguageTag("es-ES"))
                }
                ready = true
            } else {
                Log.w(TAG, "TextToSpeech init failed with status=$status")
            }
        }
    }

    /**
     * Speaks Spanish naturally, or reads Miskito text/phonetic guide slowly using Spanish
     * vowel-consonant phonetics as an honest approximation (Android lacks a native Miskito voice).
     */
    fun speak(text: String, isMiskito: Boolean): Boolean {
        val clean = text.trim()
        if (!ready || clean.isEmpty()) return false
        tts?.setSpeechRate(if (isMiskito) 0.78f else 0.96f)
        tts?.setPitch(1.0f)
        tts?.speak(clean, TextToSpeech.QUEUE_FLUSH, null, "miskito_${System.currentTimeMillis()}")
        return true
    }

    fun stop() {
        tts?.stop()
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        ready = false
    }
}

@Composable
fun rememberMiskitoTts(): MiskitoTtsHelper {
    val context = LocalContext.current
    val helper = remember(context) { MiskitoTtsHelper(context) }
    DisposableEffect(helper) {
        onDispose {
            helper.shutdown()
        }
    }
    return helper
}
