package com.yourapp.qurankareem.core.audio

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.Settings
import android.view.HapticFeedbackConstants
import android.view.View

/**
 * Section B.4 compliant feedback controller for the Dynamic Island player:
 * - Gates the subtle morph sound behind BOTH system ringer mode == NORMAL
 *   AND active Quran recitation NOT playing mid-verse.
 * - Falls back cleanly to subtle haptic vibration so UI sounds never interrupt recitation.
 * - Exposes [isReducedMotionEnabled] checking Android animator duration scale.
 */
object IslandFeedbackHelper {

    fun isReducedMotionEnabled(context: Context): Boolean {
        val scale = Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f
        )
        return scale == 0f
    }

    fun triggerMorphFeedback(
        context: Context,
        view: View,
        minimising: Boolean,
        isRecitationPlaying: Boolean,
        hapticsEnabled: Boolean,
        morphSoundEnabled: Boolean
    ) {
        if (hapticsEnabled) {
            triggerHaptic(context, view, minimising)
        }

        // Never play UI morph audio while Quran recitation is actively playing,
        // or when the user's phone is set to silent / vibrate.
        if (!morphSoundEnabled || isRecitationPlaying) return
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
        if (audioManager.ringerMode != AudioManager.RINGER_MODE_NORMAL) return

        // Replace ToneGenerator with a short custom raw/ogg soft thump asset when shipping.
        runCatching {
            val tone = ToneGenerator(AudioManager.STREAM_SYSTEM, 18)
            tone.startTone(if (minimising) ToneGenerator.TONE_PROP_BEEP2 else ToneGenerator.TONE_PROP_BEEP, 45)
            view.postDelayed({ tone.release() }, 90)
        }
    }

    private fun triggerHaptic(context: Context, view: View, minimising: Boolean) {
        val performed = view.performHapticFeedback(
            if (minimising) HapticFeedbackConstants.CLOCK_TICK else HapticFeedbackConstants.CONTEXT_CLICK
        )
        if (performed) return

        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        } ?: return

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val pattern = if (minimising) longArrayOf(0, 22, 18, 14) else longArrayOf(0, 18, 14, 26)
            val amps = intArrayOf(0, 120, 0, 80)
            vibrator.vibrate(VibrationEffect.createWaveform(pattern, amps, -1))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(if (minimising) 22L else 28L)
        }
    }
}
