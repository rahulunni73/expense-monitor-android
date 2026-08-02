package com.lazycoder.expensemonitor.voice

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext

/** Wraps [SpeechRecognizer] for a single tap-to-start/tap-to-stop capture session.
 * Deliberately not a Hilt singleton or ViewModel field — this app's ViewModels never hold
 * a Context, and a SpeechRecognizer is single-use per capture, tied to this Composable's
 * lifecycle via [rememberVoiceRecognizerState]. */
class VoiceRecognizerState(private val context: Context) {
    var isListening by mutableStateOf(false)
        private set
    var partialText by mutableStateOf("")
        private set
    var errorMessage by mutableStateOf<String?>(null)
        private set

    private var recognizer: SpeechRecognizer? = null
    private var onFinalResult: ((String) -> Unit)? = null

    fun start(onResult: (String) -> Unit) {
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            errorMessage = "Voice input isn't available on this device."
            return
        }
        onFinalResult = onResult
        partialText = ""
        errorMessage = null
        recognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
            setRecognitionListener(listener)
            startListening(captureIntent())
        }
        isListening = true
    }

    /** Tap-to-stop — spec explicitly rules out silence-auto-stop, so this is the only
     * normal way a capture session ends besides an error. */
    fun stop() {
        recognizer?.stopListening()
    }

    fun cancel() {
        recognizer?.cancel()
        release()
    }

    private fun release() {
        recognizer?.destroy()
        recognizer = null
        isListening = false
    }

    private fun captureIntent(): Intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        // A preference, not a requirement — the system transparently falls back to
        // server-assisted recognition if on-device isn't available for the locale.
        putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
        // Best-effort suppression of the recognizer's own built-in silence-timeout, so
        // listening only stops via an explicit stop()/cancel() call, per spec. Not a
        // guaranteed contract across every OEM speech-service implementation.
        putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 60_000L)
        putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, 60_000L)
    }

    private val listener = object : RecognitionListener {
        override fun onReadyForSpeech(params: Bundle?) = Unit
        override fun onBeginningOfSpeech() = Unit
        override fun onRmsChanged(rmsdB: Float) = Unit
        override fun onBufferReceived(buffer: ByteArray?) = Unit
        override fun onEndOfSpeech() = Unit
        override fun onEvent(eventType: Int, params: Bundle?) = Unit

        override fun onPartialResults(partialResults: Bundle) {
            partialResults.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                ?.firstOrNull()
                ?.let { partialText = it }
        }

        override fun onResults(results: Bundle) {
            val text = results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()
            release()
            if (text.isNotBlank()) onFinalResult?.invoke(text) else errorMessage = "Didn't catch that — try again."
        }

        override fun onError(error: Int) {
            release()
            errorMessage = "Didn't catch that — try again."
        }
    }
}

@Composable
fun rememberVoiceRecognizerState(): VoiceRecognizerState {
    val context = LocalContext.current
    val state = remember { VoiceRecognizerState(context) }
    DisposableEffect(Unit) {
        onDispose { state.cancel() }
    }
    return state
}
