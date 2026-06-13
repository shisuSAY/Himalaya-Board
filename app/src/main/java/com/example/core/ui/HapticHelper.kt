package com.example.core.ui

import android.content.Context
import android.media.AudioAttributes
import android.os.Build
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.util.Log

/**
 * Types of game events requiring specialized haptic feedback.
 */
enum class GameHapticEvent {
    DICE_ROLL,      // Tactile rumble resembling physical dice tumbling
    MOVE_SUCCESS,   // Crisp, swift click confirming a valid move
    GAME_WIN,       // Harmonious double-pulse celebration
    GAME_LOSE,      // Low-frequency descending buzz signaling defeat
    UI_CLICK,       // Subtly soft tick for UI interactions
    ERROR_INVALID   // Dual high-intensity warning pulses
}

/**
 * Shared utility adhering to modern Android haptic standards.
 * Dynamically adapts execution based on Android SDK level to provide the highest fidelity
 * hardware response.
 */
object HapticHelper {
    private const val TAG = "HapticHelper"

    /**
     * Obtains the correct Vibrator instance depending on the system version.
     */
    private fun getVibrator(context: Context): Vibrator? {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vibratorManager?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to resolve Vibrator service", e)
            null
        }
    }

    /**
     * Main shared function to trigger haptic feedback corresponding to any game event.
     */
    fun trigger(context: Context, event: GameHapticEvent) {
        val vibrator = getVibrator(context) ?: return
        if (!vibrator.hasVibrator()) {
            return
        }

        try {
            // Setup modern attributes tailored to game event sonification
            val audioAttributes = AudioAttributes.Builder()
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .setUsage(AudioAttributes.USAGE_GAME)
                .build()

            val vibrationAttributes = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                VibrationAttributes.Builder()
                    .setUsage(VibrationAttributes.USAGE_MEDIA)
                    .build()
            } else {
                null
            }

            when (event) {
                GameHapticEvent.UI_CLICK -> {
                    // Delicate modern tick
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        val effect = VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK)
                        vibrateWithAttributes(vibrator, effect, audioAttributes, vibrationAttributes)
                    } else {
                        @Suppress("DEPRECATION")
                        vibrator.vibrate(10)
                    }
                }
                GameHapticEvent.MOVE_SUCCESS -> {
                    // Crisp standard click
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        val effect = VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK)
                        vibrateWithAttributes(vibrator, effect, audioAttributes, vibrationAttributes)
                    } else {
                        @Suppress("DEPRECATION")
                        vibrator.vibrate(25)
                    }
                }
                GameHapticEvent.DICE_ROLL -> {
                    // Sophisticated tumbling simulation: small tactile taps slowing down
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        // Timings representing standard tumbling deceleration:
                        // on, off, on, off...
                        val timings = longArrayOf(0, 15, 60, 15, 90, 12, 130, 12, 180, 10, 240, 10)
                        val amplitudes = intArrayOf(0, 180, 0, 140, 0, 110, 0, 85, 0, 60, 0, 45)
                        
                        val effect = VibrationEffect.createWaveform(timings, amplitudes, -1)
                        vibrateWithAttributes(vibrator, effect, audioAttributes, vibrationAttributes)
                    } else {
                        @Suppress("DEPRECATION")
                        vibrator.vibrate(longArrayOf(0, 20, 80, 20, 150, 15), -1)
                    }
                }
                GameHapticEvent.GAME_WIN -> {
                    // High fidelity celebratory double pulse
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        val effect = VibrationEffect.createPredefined(VibrationEffect.EFFECT_DOUBLE_CLICK)
                        vibrateWithAttributes(vibrator, effect, audioAttributes, vibrationAttributes)
                    } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        val timings = longArrayOf(0, 100, 80, 150)
                        val amplitudes = intArrayOf(0, 255, 0, 255)
                        val effect = VibrationEffect.createWaveform(timings, amplitudes, -1)
                        vibrateWithAttributes(vibrator, effect, audioAttributes, null)
                    } else {
                        @Suppress("DEPRECATION")
                        vibrator.vibrate(longArrayOf(0, 100, 80, 150), -1)
                    }
                }
                GameHapticEvent.GAME_LOSE -> {
                    // Descending sorrow ripple
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        val timings = longArrayOf(0, 150, 50, 150, 50, 250)
                        val amplitudes = intArrayOf(0, 180, 0, 110, 0, 60)
                        val effect = VibrationEffect.createWaveform(timings, amplitudes, -1)
                        vibrateWithAttributes(vibrator, effect, audioAttributes, vibrationAttributes)
                    } else {
                        @Suppress("DEPRECATION")
                        vibrator.vibrate(longArrayOf(0, 150, 50, 150, 50, 250), -1)
                    }
                }
                GameHapticEvent.ERROR_INVALID -> {
                    // Alerting buzzer style double strike
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        val timings = longArrayOf(0, 80, 60, 80)
                        val amplitudes = intArrayOf(0, 220, 0, 220)
                        val effect = VibrationEffect.createWaveform(timings, amplitudes, -1)
                        vibrateWithAttributes(vibrator, effect, audioAttributes, vibrationAttributes)
                    } else {
                        @Suppress("DEPRECATION")
                        vibrator.vibrate(longArrayOf(0, 80, 60, 80), -1)
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error executing haptic event: ${event.name}", e)
        }
    }

    /**
     * Route vibration with correct SDK 33+ or SDK 29+ attribute frameworks.
     */
    private fun vibrateWithAttributes(
        vibrator: Vibrator,
        effect: VibrationEffect,
        audioAttributes: AudioAttributes,
        vibrationAttributes: Any?
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && vibrationAttributes is VibrationAttributes) {
            vibrator.vibrate(effect, vibrationAttributes)
        } else {
            vibrator.vibrate(effect, audioAttributes)
        }
    }
}
