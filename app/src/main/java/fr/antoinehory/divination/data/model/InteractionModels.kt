package fr.antoinehory.divination.data.model;

/**
 * Defines the available modes for user interaction to trigger actions in some games.
 */
enum class InteractionMode {
    /** Interaction is triggered by shaking the device. */
    SHAKE,
    /** Interaction is triggered by tapping the screen. */
    TAP
}

/**
 * Represents the user's preferred interaction and sensory feedback settings.
 *
 * @property activeInteractionMode The currently active [InteractionMode] selected by the user.
 * @property hapticEnabled Whether native tactile haptic micro-feedback is enabled.
 * @property soundEnabled Whether procedural chill audio cues are enabled.
 */
data class InteractionPreferences(
    val activeInteractionMode: InteractionMode = InteractionMode.TAP,
    val hapticEnabled: Boolean = true,
    val soundEnabled: Boolean = true
)

