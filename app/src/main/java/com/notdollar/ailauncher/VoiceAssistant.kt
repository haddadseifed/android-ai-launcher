package com.notdollar.ailauncher

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import java.util.Locale

/** Uses Android's device speech recognition and TTS; availability depends on installed Android services. */
class VoiceAssistant(private val context: Context, private val showReply: (String) -> Unit) {
    private var recognizer: SpeechRecognizer? = null
    private var tts: TextToSpeech? = null
    private val handler = Handler(Looper.getMainLooper())
    private var timedOut = false
    init { tts = TextToSpeech(context) { status ->
        if (status == TextToSpeech.SUCCESS) {
            val preferred = Locale.getDefault().takeIf { it.language == "ar" || it.language == "en" } ?: Locale.ENGLISH
            val available = tts?.setLanguage(preferred) ?: TextToSpeech.LANG_NOT_SUPPORTED
            if (available == TextToSpeech.LANG_NOT_SUPPORTED || available == TextToSpeech.LANG_MISSING_DATA) tts?.language = Locale.ENGLISH
        }
    } }
    fun listen() {
        timedOut = false
        if (!SpeechRecognizer.isRecognitionAvailable(context)) { reply(context.getString(R.string.speech_unavailable)); return }
        try {
            recognizer?.destroy(); recognizer = SpeechRecognizer.createSpeechRecognizer(context)
            recognizer?.setRecognitionListener(object : RecognitionListener {
                override fun onResults(results: Bundle?) {
                    handler.removeCallbacksAndMessages(null)
                    val heard = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()
                    reply(if (heard.isBlank()) context.getString(R.string.did_not_hear) else context.getString(R.string.heard_you, heard))
                }
                override fun onError(error: Int) {
                    handler.removeCallbacksAndMessages(null)
                    if (timedOut) return
                    reply(context.getString(if (error == SpeechRecognizer.ERROR_NETWORK || error == SpeechRecognizer.ERROR_NETWORK_TIMEOUT) R.string.speech_no_network else R.string.speech_error))
                }
                override fun onReadyForSpeech(params: Bundle?) = Unit
                override fun onBeginningOfSpeech() = Unit
                override fun onRmsChanged(rmsdB: Float) = Unit
                override fun onBufferReceived(buffer: ByteArray?) = Unit
                override fun onEndOfSpeech() = Unit
                override fun onPartialResults(partialResults: Bundle?) = Unit
                override fun onEvent(eventType: Int, params: Bundle?) = Unit
            })
            val language = Locale.getDefault().takeIf { it.language == "ar" || it.language == "en" } ?: Locale.ENGLISH
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM).putExtra(RecognizerIntent.EXTRA_LANGUAGE, language).putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, language.toLanguageTag())
            recognizer?.startListening(intent)
            handler.postDelayed({ if (!timedOut) { timedOut = true; recognizer?.cancel(); reply(context.getString(R.string.speech_timeout)) } }, 15000)
        } catch (_: Exception) { reply(context.getString(R.string.speech_unavailable)) }
    }
    private fun reply(text: String) { showReply(text); tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "notdollar-reply") }
    fun destroy() { handler.removeCallbacksAndMessages(null); recognizer?.destroy(); recognizer = null; tts?.shutdown(); tts = null }
}
