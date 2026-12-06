package fr.antoinehory.divination.viewmodels

import fr.antoinehory.divination.domain.model.EntropyTrigger

/**
 * Represents a user interaction event within the application.
 */
sealed interface InteractionEvent {
    fun toEntropyTrigger(): EntropyTrigger
}

/**
 * Represents a shake gesture detected by the device's accelerometer.
 */
data object ShakeEvent : InteractionEvent {
    override fun toEntropyTrigger(): EntropyTrigger = EntropyTrigger(triggeredByShake = true)
}

/**
 * Represents a tap gesture on the screen, carrying touch coordinates and press duration for SHA-256 entropy.
 */
data class TapEvent(
    val touchX: Float = 0f,
    val touchY: Float = 0f,
    val pressDurationMs: Long = 0L
) : InteractionEvent {
    override fun toEntropyTrigger(): EntropyTrigger = EntropyTrigger(
        touchX = touchX,
        touchY = touchY,
        pressDurationMs = pressDurationMs,
        triggeredByShake = false
    )
}
