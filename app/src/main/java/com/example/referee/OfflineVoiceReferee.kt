package com.example.referee

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.core.content.ContextCompat

data class VoiceRefereeState(
    val recognitionAvailable: Boolean = false,
    val hasMicPermission: Boolean = false,
    val permissionDenied: Boolean = false,
    val isListening: Boolean = false,
    val rmsNormalized: Float = 0f,
    val lastTranscript: String = "",
    val lastForbiddenHit: String? = null
)

class VoiceRefereeController(
    val state: VoiceRefereeState,
    val requestPermission: () -> Unit,
    val startListening: () -> Unit,
    val stopListening: () -> Unit,
    val clearHit: () -> Unit
)

/**
 * 100% offline-preferring SpeechRecognizer referee for Taboo, Forbidden Word,
 * Monikers, Charades, Insider, and Tik Tik Banana rounds.
 * Automatically buzzes if any forbidden word or root word is spoken aloud.
 */
@Composable
fun rememberOfflineVoiceReferee(
    active: Boolean,
    forbiddenWords: List<String>,
    hapticsEnabled: Boolean = true,
    onForbiddenSpoken: (matchedWord: String, transcript: String) -> Unit
): VoiceRefereeController {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val latestForbidden by rememberUpdatedState(forbiddenWords)
    val latestOnForbidden by rememberUpdatedState(onForbiddenSpoken)

    val recognitionAvailable = remember(context) {
        runCatching { SpeechRecognizer.isRecognitionAvailable(context) }.getOrDefault(false)
    }

    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var permissionDenied by remember { mutableStateOf(false) }
    var userRequestedListening by remember { mutableStateOf(false) }
    var isListening by remember { mutableStateOf(false) }
    var rmsNormalized by remember { mutableStateOf(0f) }
    var lastTranscript by remember { mutableStateOf("") }
    var lastForbiddenHit by remember { mutableStateOf<String?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasPermission = granted
        if (granted) {
            permissionDenied = false
            userRequestedListening = true
        } else {
            permissionDenied = true
            userRequestedListening = false
        }
    }

    val speechRecognizer = remember(context, recognitionAvailable) {
        if (recognitionAvailable) {
            runCatching { SpeechRecognizer.createSpeechRecognizer(context) }.getOrNull()
        } else {
            null
        }
    }

    fun buildIntent(): Intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
        putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
    }

    fun safeStartListening() {
        if (speechRecognizer == null || !hasPermission || !active) return
        runCatching {
            speechRecognizer.startListening(buildIntent())
            isListening = true
        }.onFailure {
            isListening = false
        }
    }

    DisposableEffect(speechRecognizer, active, hasPermission, userRequestedListening) {
        if (speechRecognizer == null || !active || !hasPermission || !userRequestedListening) {
            isListening = false
            rmsNormalized = 0f
            runCatching { speechRecognizer?.stopListening() }
            return@DisposableEffect onDispose { }
        }

        val listener = object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                isListening = true
            }

            override fun onBeginningOfSpeech() {
                isListening = true
            }

            override fun onRmsChanged(rmsdB: Float) {
                // rmsdB typically spans -2..10
                rmsNormalized = ((rmsdB + 2f) / 12f).coerceIn(0.05f, 1f)
            }

            override fun onBufferReceived(buffer: ByteArray?) = Unit

            override fun onEndOfSpeech() {
                rmsNormalized = 0.08f
            }

            override fun onError(error: Int) {
                isListening = false
                rmsNormalized = 0f
                val shouldRestart = userRequestedListening && active && (
                    error == SpeechRecognizer.ERROR_NO_MATCH ||
                        error == SpeechRecognizer.ERROR_SPEECH_TIMEOUT ||
                        error == SpeechRecognizer.ERROR_RECOGNIZER_BUSY
                    )
                if (shouldRestart) {
                    safeStartListening()
                }
            }

            override fun onResults(results: Bundle?) {
                handleResults(results)
                if (userRequestedListening && active) {
                    safeStartListening()
                } else {
                    isListening = false
                    rmsNormalized = 0f
                }
            }

            override fun onPartialResults(partialResults: Bundle?) {
                handleResults(partialResults)
            }

            override fun onEvent(eventType: Int, params: Bundle?) = Unit

            private fun handleResults(bundle: Bundle?) {
                val matches = bundle?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION) ?: return
                val text = matches.firstOrNull()?.trim().orEmpty()
                if (text.isBlank()) return
                lastTranscript = text
                val hit = WordClueReferee.findForbiddenHit(text, latestForbidden)
                if (hit != null && hit != lastForbiddenHit) {
                    lastForbiddenHit = hit
                    if (hapticsEnabled) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    }
                    latestOnForbidden(hit, text)
                }
            }
        }

        speechRecognizer.setRecognitionListener(listener)
        safeStartListening()

        onDispose {
            isListening = false
            rmsNormalized = 0f
            runCatching { speechRecognizer.stopListening() }
        }
    }

    DisposableEffect(speechRecognizer) {
        onDispose {
            runCatching { speechRecognizer?.destroy() }
        }
    }

    return VoiceRefereeController(
        state = VoiceRefereeState(
            recognitionAvailable = recognitionAvailable,
            hasMicPermission = hasPermission,
            permissionDenied = permissionDenied,
            isListening = isListening,
            rmsNormalized = rmsNormalized,
            lastTranscript = lastTranscript,
            lastForbiddenHit = lastForbiddenHit
        ),
        requestPermission = {
            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        },
        startListening = {
            if (!hasPermission) {
                permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            } else {
                lastForbiddenHit = null
                userRequestedListening = true
            }
        },
        stopListening = {
            userRequestedListening = false
            isListening = false
            rmsNormalized = 0f
            runCatching { speechRecognizer?.stopListening() }
        },
        clearHit = {
            lastForbiddenHit = null
        }
    )
}
