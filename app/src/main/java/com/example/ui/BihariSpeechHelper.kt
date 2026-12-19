package com.example.ui

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import java.util.Locale

class BihariSpeechHelper(
    context: Context,
    private val onSpeakingStateChanged: (String?) -> Unit
) {
    private var tts: TextToSpeech? = null
    private var isReady = false

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val indianLocale = Locale.Builder().setLanguage("hi").setRegion("IN").build()
                val result = tts?.setLanguage(indianLocale)
                if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                    tts?.language = Locale.getDefault()
                }
                tts?.setSpeechRate(0.96f)
                tts?.setPitch(0.98f)
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        onSpeakingStateChanged(utteranceId)
                    }

                    override fun onDone(utteranceId: String?) {
                        onSpeakingStateChanged(null)
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        onSpeakingStateChanged(null)
                    }

                    override fun onError(utteranceId: String?, errorCode: Int) {
                        onSpeakingStateChanged(null)
                    }
                })
                isReady = true
            }
        }
    }

    fun speak(messageId: String, rawText: String) {
        if (!isReady) return
        val cleanText = rawText
            .substringBefore("\n\n(Sample response")
            .substringBefore("\n\n(सैंपल")
            .trim()
        if (cleanText.isEmpty()) return
        tts?.speak(cleanText, TextToSpeech.QUEUE_FLUSH, null, messageId)
    }

    fun stop() {
        tts?.stop()
        onSpeakingStateChanged(null)
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
    }
}
