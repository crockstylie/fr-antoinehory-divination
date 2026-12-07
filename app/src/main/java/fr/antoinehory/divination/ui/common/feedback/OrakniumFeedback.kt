package fr.antoinehory.divination.ui.common.feedback

import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalView
import fr.antoinehory.divination.data.model.InteractionPreferences
import fr.antoinehory.divination.domain.audio.ChillAudioPlayer
import fr.antoinehory.divination.domain.audio.ChillSoundCue

/**
 * Tactile micro-feedback cues mapped to native Android [HapticFeedbackConstants] (Lot R2.2).
 */
enum class OrakniumHapticCue {
    /** Crisp acknowledgement when shake detection or ritual trigger fires. */
    SHAKE_TRIGGER,
    /** Subtle tick when selecting a symbol, card, stone, or die. */
    SELECT,
    /** Light mechanical click when locking/unlocking dice or toggling options. */
    LOCK_TOGGLE,
    /** Confirmatory completion pulse when the final oracle reading is revealed. */
    REVEAL
}

/**
 * Unified sensory feedback controller coordinating native [HapticFeedbackConstants]
 * and the procedural chill [ChillAudioPlayer].
 */
@Immutable
class OrakniumFeedbackController(
    private val view: View?,
    private val audioPlayer: ChillAudioPlayer?,
    val hapticEnabled: Boolean,
    val soundEnabled: Boolean
) {
    /**
     * Triggers optional [haptic] and [sound] cues according to active user preferences.
     */
    fun perform(
        haptic: OrakniumHapticCue? = null,
        sound: ChillSoundCue? = null
    ) {
        if (haptic != null && hapticEnabled) {
            performNativeHaptic(haptic)
        }
        if (sound != null && soundEnabled) {
            audioPlayer?.play(sound)
        }
    }

    /**
     * Immediately triggers a quick haptic preview regardless of current toggle state.
     */
    fun previewHaptic(haptic: OrakniumHapticCue = OrakniumHapticCue.REVEAL) {
        performNativeHaptic(haptic)
    }

    /**
     * Immediately triggers a quick chill audio preview regardless of current toggle state.
     */
    fun previewSound(sound: ChillSoundCue = ChillSoundCue.ORACLE_REVEAL) {
        audioPlayer?.play(sound)
    }

    private fun performNativeHaptic(cue: OrakniumHapticCue) {
        val targetView = view ?: return
        val constant = when (cue) {
            OrakniumHapticCue.SHAKE_TRIGGER -> HapticFeedbackConstants.CONTEXT_CLICK
            OrakniumHapticCue.SELECT -> HapticFeedbackConstants.CLOCK_TICK
            OrakniumHapticCue.LOCK_TOGGLE -> HapticFeedbackConstants.VIRTUAL_KEY
            OrakniumHapticCue.REVEAL -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                HapticFeedbackConstants.CONFIRM
            } else {
                HapticFeedbackConstants.CONTEXT_CLICK
            }
        }
        targetView.performHapticFeedback(constant)
    }

    companion object {
        val NoOp = OrakniumFeedbackController(
            view = null,
            audioPlayer = null,
            hapticEnabled = false,
            soundEnabled = false
        )
    }
}

val LocalOrakniumFeedback = staticCompositionLocalOf { OrakniumFeedbackController.NoOp }

/**
 * Provides [LocalOrakniumFeedback] to the Compose hierarchy and stops active audio on disposal.
 */
@Composable
fun ProvideOrakniumFeedback(
    audioPlayer: ChillAudioPlayer?,
    preferences: InteractionPreferences,
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    val controller = remember(
        view,
        audioPlayer,
        preferences.hapticEnabled,
        preferences.soundEnabled
    ) {
        OrakniumFeedbackController(
            view = view,
            audioPlayer = audioPlayer,
            hapticEnabled = preferences.hapticEnabled,
            soundEnabled = preferences.soundEnabled
        )
    }

    DisposableEffect(audioPlayer) {
        onDispose {
            audioPlayer?.stopAll()
        }
    }

    CompositionLocalProvider(LocalOrakniumFeedback provides controller) {
        content()
    }
}
