package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.ui.components.StickerIconButton
import com.example.ui.components.StickerIconKind
import com.example.ui.theme.PicoCobalt
import com.example.ui.theme.PicoLime
import com.example.ui.theme.PicoMagenta
import com.example.ui.theme.PicoboomTheme
import com.example.viewmodel.MainGameMode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.sin

enum class AudioMood {
    HOME_PARTY,
    ARCADE_ENERGETIC,
    COZY_CHILL,
    MYSTERY_SUSPENSE,
    TENSION_FAST,
    VICTORY_FANFARE
}

enum class SfxKind {
    MASCOT_BOUNCE,
    UI_TAP,
    VARIATION_SWIPE,
    CARD_FLIP,
    TIMER_TICK,
    TIMER_URGENT,
    TWIST_REVEAL,
    SCORE_UP,
    WIN_FANFARE,
    BUZZER_BOOM
}

fun MainGameMode.defaultAudioMood(): AudioMood = when (this) {
    MainGameMode.DEEP_TALKS,
    MainGameMode.HUGOT -> AudioMood.COZY_CHILL

    MainGameMode.DECRYPTO,
    MainGameMode.SECRET_COUNCIL,
    MainGameMode.MYSTERY_HEIST,
    MainGameMode.PARANOIA,
    MainGameMode.CODENAMES,
    MainGameMode.INSIDER -> AudioMood.MYSTERY_SUSPENSE

    MainGameMode.TRUTH_OR_DARE,
    MainGameMode.WAVELENGTH,
    MainGameMode.JUST_ONE,
    MainGameMode.MONIKERS,
    MainGameMode.TELESTRATIONS,
    MainGameMode.SO_CLOVER,
    MainGameMode.CHARADES,
    MainGameMode.COMEDY_GOD,
    MainGameMode.MOST_LIKELY_TO,
    MainGameMode.COLOR_HUNT,
    MainGameMode.HOLE_IN_THE_WALL,
    MainGameMode.TIK_TIK_BANANA -> AudioMood.ARCADE_ENERGETIC
}

data class AudioControlsState(
    val soundEnabled: Boolean = true,
    val musicEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val onToggleSound: () -> Unit = {},
    val onToggleMusic: () -> Unit = {},
    val onToggleAllMuted: () -> Unit = {}
)

val LocalPartyAudio = compositionLocalOf { PartyAudioEngine.NoOp }
val LocalAudioControls = compositionLocalOf { AudioControlsState() }

private data class ActiveSfxVoice(
    val kind: SfxKind,
    var ageSec: Double = 0.0,
    val durationSec: Double
)

class PartyAudioEngine(private val isNoOp: Boolean = false) {
    companion object {
        val NoOp = PartyAudioEngine(isNoOp = true)

        @Volatile
        var sharedInstance: PartyAudioEngine? = null

        private const val SAMPLE_RATE = 22050
        private const val CHUNK_SAMPLES = 512
        private const val TWO_PI = 2.0 * PI

        private val PARTY_CHORDS = arrayOf(
            doubleArrayOf(261.63, 329.63, 392.00, 493.88), // Cmaj7
            doubleArrayOf(220.00, 261.63, 329.63, 392.00), // Am7
            doubleArrayOf(174.61, 220.00, 261.63, 349.23), // Fmaj7
            doubleArrayOf(196.00, 246.94, 293.66, 392.00)  // G6
        )

        private val ARCADE_LEAD = doubleArrayOf(
            523.25, 659.25, 783.99, 659.25,
            880.00, 783.99, 659.25, 587.33,
            523.25, 587.33, 659.25, 783.99,
            1046.50, 783.99, 659.25, 523.25
        )

        private val COZY_CHORDS = arrayOf(
            doubleArrayOf(261.63, 329.63, 392.00, 493.88),
            doubleArrayOf(246.94, 293.66, 369.99, 440.00),
            doubleArrayOf(220.00, 261.63, 329.63, 392.00),
            doubleArrayOf(174.61, 220.00, 261.63, 329.63)
        )

        private val MYSTERY_BASS = doubleArrayOf(
            130.81, 0.0, 155.56, 130.81,
            196.00, 0.0, 185.00, 155.56,
            130.81, 0.0, 146.83, 155.56,
            174.61, 155.56, 146.83, 123.47
        )

        private val VICTORY_NOTES = doubleArrayOf(
            523.25, 659.25, 783.99, 1046.50,
            783.99, 880.00, 1046.50, 1318.51
        )
    }

    @Volatile
    private var unlocked = false

    @Volatile
    private var soundEnabled = true

    @Volatile
    private var musicEnabled = true

    @Volatile
    private var lifecyclePaused = false

    @Volatile
    private var currentMood = AudioMood.HOME_PARTY

    @Volatile
    private var currentTension = 0f

    private val activeSfx = CopyOnWriteArrayList<ActiveSfxVoice>()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val trackLock = Any()

    @Volatile
    private var engineJob: Job? = null

    @Volatile
    private var audioTrack: AudioTrack? = null

    private var beatClock = 0.0
    private var lastTickPlayedSec = -10.0

    fun configure(soundEnabled: Boolean, musicEnabled: Boolean) {
        if (isNoOp) return
        this.soundEnabled = soundEnabled
        this.musicEnabled = musicEnabled
        if (!soundEnabled) {
            activeSfx.clear()
        }
        if (!soundEnabled && !musicEnabled) {
            pauseOutput()
        } else {
            ensureRunningIfNeeded()
        }
    }

    fun updateScene(mood: AudioMood, tensionLevel: Float = 0f) {
        if (isNoOp) return
        currentMood = mood
        currentTension = tensionLevel.coerceIn(0f, 1f)
    }

    fun unlockFromUserInteraction() {
        if (isNoOp) return
        if (unlocked && engineJob?.isActive == true) return
        unlocked = true
        ensureRunningIfNeeded()
    }

    fun setLifecyclePaused(paused: Boolean) {
        if (isNoOp) return
        lifecyclePaused = paused
        if (paused) {
            pauseOutput()
        } else {
            ensureRunningIfNeeded()
        }
    }

    fun playSfx(kind: SfxKind) {
        if (isNoOp || !soundEnabled) return
        if (!unlocked) {
            unlocked = true
        }
        val nowMs = System.currentTimeMillis() / 1000.0
        if ((kind == SfxKind.TIMER_TICK || kind == SfxKind.TIMER_URGENT) && (nowMs - lastTickPlayedSec) < 0.09) {
            return
        }
        if (kind == SfxKind.TIMER_TICK || kind == SfxKind.TIMER_URGENT) {
            lastTickPlayedSec = nowMs
        }
        // Cap simultaneous polyphony to keep mixing ultra crisp and glitch-free
        while (activeSfx.size > 10) {
            activeSfx.removeAt(0)
        }
        val duration = when (kind) {
            SfxKind.MASCOT_BOUNCE -> 0.22
            SfxKind.UI_TAP -> 0.075
            SfxKind.VARIATION_SWIPE -> 0.14
            SfxKind.CARD_FLIP -> 0.16
            SfxKind.TIMER_TICK -> 0.06
            SfxKind.TIMER_URGENT -> 0.11
            SfxKind.TWIST_REVEAL -> 0.42
            SfxKind.SCORE_UP -> 0.28
            SfxKind.WIN_FANFARE -> 0.65
            SfxKind.BUZZER_BOOM -> 0.48
        }
        activeSfx.add(ActiveSfxVoice(kind = kind, ageSec = 0.0, durationSec = duration))
        ensureRunningIfNeeded()
    }

    private fun pauseOutput() {
        synchronized(trackLock) {
            runCatching { audioTrack?.pause() }
        }
    }

    private fun ensureRunningIfNeeded() {
        if (isNoOp || lifecyclePaused || !unlocked) return
        if (!soundEnabled && !musicEnabled) return
        if (!musicEnabled && activeSfx.isEmpty()) return
        synchronized(trackLock) {
            runCatching {
                val track = audioTrack
                if (track != null && track.playState != AudioTrack.PLAYSTATE_PLAYING) {
                    track.play()
                }
            }
            if (engineJob?.isActive == true) return

            engineJob = scope.launch {
            val minBuf = AudioTrack.getMinBufferSize(
                SAMPLE_RATE,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(CHUNK_SAMPLES * 4)

            val track = runCatching {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(SAMPLE_RATE)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBuf)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
            }.getOrNull() ?: return@launch

            synchronized(trackLock) {
                if (!isActive) {
                    runCatching { track.release() }
                    return@launch
                }
                audioTrack = track
                runCatching { track.play() }
            }

            val buffer = ShortArray(CHUNK_SAMPLES)
            val dt = 1.0 / SAMPLE_RATE
            var noiseSeed = 1337u

            try {
                while (isActive) {
                    val shouldIdle = lifecyclePaused ||
                        (!soundEnabled && !musicEnabled) ||
                        (!musicEnabled && activeSfx.isEmpty())
                    if (shouldIdle) {
                        synchronized(trackLock) {
                            if (track.playState == AudioTrack.PLAYSTATE_PLAYING) {
                                runCatching { track.pause() }
                            }
                        }
                        kotlinx.coroutines.delay(40)
                        continue
                    }
                    synchronized(trackLock) {
                        if (track.playState != AudioTrack.PLAYSTATE_PLAYING) {
                            runCatching { track.play() }
                        }
                    }

                    val mood = currentMood
                    val tension = currentTension
                    val bpm = when (mood) {
                        AudioMood.HOME_PARTY -> 114.0
                        AudioMood.ARCADE_ENERGETIC -> 124.0 + tension * 32.0
                        AudioMood.COZY_CHILL -> 84.0 + tension * 14.0
                        AudioMood.MYSTERY_SUSPENSE -> 100.0 + tension * 28.0
                        AudioMood.TENSION_FAST -> 148.0 + tension * 26.0
                        AudioMood.VICTORY_FANFARE -> 132.0
                    }
                    val stepPerSample = (bpm / 60.0) * 2.0 * dt // eighth-note steps

                    for (i in 0 until CHUNK_SAMPLES) {
                        beatClock += stepPerSample
                        val stepIndex = beatClock.toInt()
                        val stepFrac = beatClock - stepIndex

                        // Fast deterministic PRNG for light percussion
                        noiseSeed = noiseSeed * 1664525u + 1013904223u
                        val whiteNoise = ((noiseSeed shr 16).toInt() and 0xFFFF) / 32768.0 - 1.0

                        var bgmSample = 0.0
                        if (musicEnabled) {
                            bgmSample = synthesizeBgmSample(
                                mood = mood,
                                tension = tension,
                                stepIndex = stepIndex,
                                stepFrac = stepFrac,
                                beatClock = beatClock,
                                noise = whiteNoise
                            )
                        }

                        var sfxSample = 0.0
                        if (soundEnabled && activeSfx.isNotEmpty()) {
                            val iter = activeSfx.iterator()
                            while (iter.hasNext()) {
                                val voice = iter.next()
                                if (voice.ageSec >= voice.durationSec) {
                                    activeSfx.remove(voice)
                                    continue
                                }
                                sfxSample += synthesizeSfxSample(voice, whiteNoise)
                                voice.ageSec += dt
                            }
                        }

                        val mixed = (bgmSample * 0.24 + sfxSample * 0.45).coerceIn(-0.95, 0.95)
                        buffer[i] = (mixed * 32767.0).toInt().toShort()
                    }

                    val written = runCatching { track.write(buffer, 0, CHUNK_SAMPLES) }.getOrDefault(-1)
                    if (written < 0) {
                        kotlinx.coroutines.delay(50)
                    }
                }
            } finally {
                synchronized(trackLock) {
                    if (audioTrack === track) {
                        audioTrack = null
                        runCatching {
                            track.stop()
                            track.release()
                        }
                    }
                }
            }
            }
        }
    }

    private fun synthesizeBgmSample(
        mood: AudioMood,
        tension: Float,
        stepIndex: Int,
        stepFrac: Double,
        beatClock: Double,
        noise: Double
    ): Double {
        val chordIdx = (stepIndex / 8) % 4
        val noteEnv = exp(-stepFrac * (if (mood == AudioMood.COZY_CHILL) 2.2 else 4.2))
        val timeSec = beatClock * 0.25

        return when (mood) {
            AudioMood.COZY_CHILL -> {
                val chord = COZY_CHORDS[chordIdx]
                val pad = (
                    sin(TWO_PI * chord[0] * timeSec * 1.1) +
                        0.6 * sin(TWO_PI * chord[1] * timeSec * 1.1) +
                        0.5 * sin(TWO_PI * chord[2] * timeSec * 1.1) +
                        0.4 * sin(TWO_PI * chord[3] * timeSec * 1.1)
                    ) * 0.24
                val bellFreq = chord[(stepIndex % 4)] * 2.0
                val bell = if (stepIndex % 2 == 0) sin(TWO_PI * bellFreq * timeSec) * noteEnv * 0.22 else 0.0
                pad + bell
            }

            AudioMood.MYSTERY_SUSPENSE -> {
                val bassFreq = MYSTERY_BASS[stepIndex % MYSTERY_BASS.size]
                val bass = if (bassFreq > 0.0) {
                    val f = bassFreq * (1.0 + tension * 0.06)
                    val s = sin(TWO_PI * f * timeSec)
                    (s + 0.35 * sin(TWO_PI * f * 2.0 * timeSec)) * exp(-stepFrac * 5.0) * 0.42
                } else 0.0
                val tick = if (stepIndex % 2 == 1) noise * exp(-stepFrac * 24.0) * (0.12 + tension * 0.14) else 0.0
                val shimmer = if (stepIndex % 4 == 2) sin(TWO_PI * 622.25 * timeSec) * exp(-stepFrac * 7.0) * 0.14 else 0.0
                bass + tick + shimmer
            }

            AudioMood.TENSION_FAST -> {
                val pulseFreq = 220.0 * (1.0 + (stepIndex % 4) * 0.12 + tension * 0.2)
                val synth = triangleWave(TWO_PI * pulseFreq * timeSec) * exp(-stepFrac * 6.5) * 0.35
                val kick = if (stepIndex % 2 == 0) sin(TWO_PI * (110.0 - stepFrac * 55.0) * timeSec) * exp(-stepFrac * 12.0) * 0.42 else 0.0
                val hat = noise * exp(-stepFrac * 26.0) * 0.16
                synth + kick + hat
            }

            AudioMood.VICTORY_FANFARE -> {
                val leadFreq = VICTORY_NOTES[stepIndex % VICTORY_NOTES.size]
                val chord = PARTY_CHORDS[chordIdx]
                val chordPad = (sin(TWO_PI * chord[0] * timeSec) + sin(TWO_PI * chord[2] * timeSec)) * 0.16
                val lead = (sin(TWO_PI * leadFreq * timeSec) + 0.3 * sin(TWO_PI * leadFreq * 2.0 * timeSec)) * noteEnv * 0.34
                val shaker = if (stepIndex % 2 == 1) noise * exp(-stepFrac * 18.0) * 0.08 else 0.0
                chordPad + lead + shaker
            }

            AudioMood.HOME_PARTY,
            AudioMood.ARCADE_ENERGETIC -> {
                val chord = PARTY_CHORDS[chordIdx]
                val bassFreq = chord[0] * 0.5
                val pitchBoost = 1.0 + (if (mood == AudioMood.ARCADE_ENERGETIC) tension * 0.06 else 0.0)
                val bass = if (stepIndex % 2 == 0) {
                    sin(TWO_PI * bassFreq * pitchBoost * timeSec) * exp(-stepFrac * 6.0) * 0.36
                } else 0.0
                val leadFreq = ARCADE_LEAD[stepIndex % ARCADE_LEAD.size] * pitchBoost
                val lead = triangleWave(TWO_PI * leadFreq * timeSec) * noteEnv * 0.26
                val hat = if (stepIndex % 2 == 1) noise * exp(-stepFrac * 24.0) * 0.09 else 0.0
                bass + lead + hat
            }
        }
    }

    private fun synthesizeSfxSample(voice: ActiveSfxVoice, noise: Double): Double {
        val t = voice.ageSec
        val p = (t / voice.durationSec).coerceIn(0.0, 1.0)
        return when (voice.kind) {
            SfxKind.MASCOT_BOUNCE -> {
                // Cute rising rubbery boing + chirp
                val freq = 340.0 + 480.0 * sin(p * PI * 0.85)
                val env = (1.0 - p) * exp(-p * 3.0)
                sin(TWO_PI * freq * t) * env * 0.85
            }

            SfxKind.UI_TAP -> {
                val freq = 760.0 - 240.0 * p
                val env = exp(-p * 7.5)
                sin(TWO_PI * freq * t) * env * 0.65
            }

            SfxKind.VARIATION_SWIPE -> {
                val freq = 420.0 + 520.0 * p
                val env = sin(p * PI) * (1.0 - p * 0.4)
                (triangleWave(TWO_PI * freq * t) * 0.65 + noise * 0.12) * env * 0.75
            }

            SfxKind.CARD_FLIP -> {
                val freq = 300.0 + 600.0 * p
                val env = exp(-p * 5.0)
                (sin(TWO_PI * freq * t) * 0.55 + noise * exp(-p * 12.0) * 0.35) * env * 0.8
            }

            SfxKind.TIMER_TICK -> {
                val env = exp(-p * 10.0)
                sin(TWO_PI * 1040.0 * t) * env * 0.6
            }

            SfxKind.TIMER_URGENT -> {
                val env = exp(-p * 7.0)
                val freq = if (p < 0.5) 1180.0 else 1480.0
                (sin(TWO_PI * freq * t) + 0.4 * triangleWave(TWO_PI * freq * 1.5 * t)) * env * 0.8
            }

            SfxKind.TWIST_REVEAL -> {
                val freq = when {
                    p < 0.33 -> 523.25
                    p < 0.66 -> 659.25
                    else -> 987.77
                }
                val env = exp(-((p * 3.0) % 1.0) * 3.5) * (1.0 - p * 0.3)
                (sin(TWO_PI * freq * t) + 0.35 * sin(TWO_PI * freq * 2.0 * t)) * env * 0.8
            }

            SfxKind.SCORE_UP -> {
                val freq = if (p < 0.45) 587.33 else 880.00
                val env = exp(-p * 4.5)
                sin(TWO_PI * freq * t) * env * 0.85
            }

            SfxKind.WIN_FANFARE -> {
                val idx = (p * 4.0).toInt().coerceIn(0, 3)
                val notes = doubleArrayOf(523.25, 659.25, 783.99, 1046.50)
                val freq = notes[idx]
                val env = (1.0 - p * 0.5) * exp(-((p * 4.0) % 1.0) * 2.6)
                (sin(TWO_PI * freq * t) + 0.3 * triangleWave(TWO_PI * freq * 2.0 * t)) * env * 0.9
            }

            SfxKind.BUZZER_BOOM -> {
                val freq = 155.0 - 75.0 * p
                val env = exp(-p * 3.2)
                val saw = (sin(TWO_PI * freq * t) + 0.6 * sin(TWO_PI * freq * 1.5 * t)) * 0.5
                (saw + noise * 0.45 * exp(-p * 5.0)) * env * 0.9
            }
        }
    }

    private fun triangleWave(phase: Double): Double {
        val norm = (phase / TWO_PI) % 1.0
        val wrapped = if (norm < 0.0) norm + 1.0 else norm
        return 1.0 - 4.0 * abs(wrapped - 0.5)
    }

    fun release() {
        if (isNoOp) return
        synchronized(trackLock) {
            engineJob?.cancel()
            engineJob = null
            val track = audioTrack
            audioTrack = null
            runCatching {
                track?.stop()
                track?.release()
            }
        }
    }
}

@Composable
fun PartyAudioEffect(
    mood: AudioMood,
    tensionLevel: Float = 0f
) {
    val engine = LocalPartyAudio.current
    SideEffect {
        engine.updateScene(mood, tensionLevel)
    }
}

@Composable
fun HeaderMuteButton(
    modifier: Modifier = Modifier,
    containerColor: Color? = null,
    sizeDp: Int = 44
) {
    val controls = LocalAudioControls.current
    val audio = LocalPartyAudio.current
    val themeColors = PicoboomTheme.colors
    val isMuted = !controls.soundEnabled && !controls.musicEnabled
    val resolvedContainer = containerColor ?: if (isMuted) {
        PicoMagenta.copy(alpha = 0.92f)
    } else {
        themeColors.panelBg
    }

    StickerIconButton(
        iconKind = if (isMuted) StickerIconKind.SPEAKER_MUTED else StickerIconKind.SPEAKER_SOUND,
        contentDescription = if (isMuted) "Unmute audio" else "Mute audio",
        onClick = {
            audio.unlockFromUserInteraction()
            controls.onToggleAllMuted()
            if (isMuted) {
                audio.playSfx(SfxKind.UI_TAP)
            }
        },
        containerColor = resolvedContainer,
        iconColor = if (isMuted) Color.White else if (controls.musicEnabled) PicoLime else PicoCobalt,
        size = sizeDp.dp,
        hapticsEnabled = controls.hapticsEnabled,
        modifier = modifier.size(48.dp),
        testTag = "header_mute_toggle_button"
    )
}
