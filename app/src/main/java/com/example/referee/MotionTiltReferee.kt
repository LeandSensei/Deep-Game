package com.example.referee

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import kotlin.math.sqrt

enum class MotionGesture {
    TILT_FORWARD_CORRECT,
    TILT_BACK_PASS,
    SHAKE_ACTION
}

data class MotionRefereeState(
    val sensorAvailable: Boolean = true,
    val lastGesture: MotionGesture? = null,
    val lastGestureTimestampMs: Long = 0L
)

/**
 * 100% offline Motion & Tilt Referee using SensorManager accelerometer/gyroscope.
 * - Forward nod (z < -6.8f) -> TILT_FORWARD_CORRECT
 * - Backward tilt (z > 6.8f) -> TILT_BACK_PASS
 * - Sudden shake (magnitude > 19.5 m/s^2) -> SHAKE_ACTION
 * Includes cooldown debouncing and crisp haptic pulses.
 */
@Composable
fun rememberMotionTiltReferee(
    enabled: Boolean,
    detectTilt: Boolean = true,
    detectShake: Boolean = true,
    hapticsEnabled: Boolean = true,
    tiltCooldownMs: Long = 950L,
    shakeCooldownMs: Long = 800L,
    shakeThreshold: Float = 19.5f,
    onGesture: (MotionGesture) -> Unit
): MotionRefereeState {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val latestOnGesture by rememberUpdatedState(onGesture)

    val sensorManager = remember(context) {
        context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    }
    val accel = remember(sensorManager) {
        sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    }

    var state by remember(accel) {
        mutableStateOf(MotionRefereeState(sensorAvailable = accel != null))
    }
    var lastTiltMs by remember { mutableLongStateOf(0L) }
    var lastShakeMs by remember { mutableLongStateOf(0L) }
    var tiltReady by remember { mutableStateOf(true) }

    DisposableEffect(enabled, detectTilt, detectShake, accel, hapticsEnabled) {
        if (!enabled || accel == null || sensorManager == null) {
            return@DisposableEffect onDispose { }
        }
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                val values = event?.values ?: return
                if (values.size < 3) return
                val x = values[0]
                val y = values[1]
                val z = values[2]
                val now = System.currentTimeMillis()

                if (detectTilt) {
                    if (z in -4.2f..4.2f) {
                        tiltReady = true
                    } else if (tiltReady && now - lastTiltMs > tiltCooldownMs) {
                        if (z < -6.8f) {
                            tiltReady = false
                            lastTiltMs = now
                            if (hapticsEnabled) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            }
                            state = state.copy(
                                lastGesture = MotionGesture.TILT_FORWARD_CORRECT,
                                lastGestureTimestampMs = now
                            )
                            latestOnGesture(MotionGesture.TILT_FORWARD_CORRECT)
                            return
                        } else if (z > 6.8f) {
                            tiltReady = false
                            lastTiltMs = now
                            if (hapticsEnabled) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            state = state.copy(
                                lastGesture = MotionGesture.TILT_BACK_PASS,
                                lastGestureTimestampMs = now
                            )
                            latestOnGesture(MotionGesture.TILT_BACK_PASS)
                            return
                        }
                    }
                }

                if (detectShake) {
                    val magnitude = sqrt(x * x + y * y + z * z)
                    if (magnitude > shakeThreshold && now - lastShakeMs > shakeCooldownMs) {
                        lastShakeMs = now
                        if (hapticsEnabled) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        }
                        state = state.copy(
                            lastGesture = MotionGesture.SHAKE_ACTION,
                            lastGestureTimestampMs = now
                        )
                        latestOnGesture(MotionGesture.SHAKE_ACTION)
                    }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        sensorManager.registerListener(listener, accel, SensorManager.SENSOR_DELAY_UI)
        onDispose {
            sensorManager.unregisterListener(listener)
        }
    }

    return state
}
