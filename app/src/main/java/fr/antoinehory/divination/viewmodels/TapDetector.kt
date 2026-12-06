package fr.antoinehory.divination.viewmodels

import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Component responsible for detecting and signaling tap interactions on the screen.
 */
@Singleton
class TapDetector @Inject constructor() {

    private val _interactionDetected = MutableSharedFlow<InteractionEvent>(
        replay = 0,
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )

    val interactionDetected: SharedFlow<InteractionEvent> = _interactionDetected.asSharedFlow()

    fun onScreenTapped(
        touchX: Float = 0f,
        touchY: Float = 0f,
        pressDurationMs: Long = 0L
    ) {
        _interactionDetected.tryEmit(
            TapEvent(
                touchX = touchX,
                touchY = touchY,
                pressDurationMs = pressDurationMs
            )
        )
    }

    fun completeInteractionProcessing() {
        // Reserved for future use
    }

    fun registerListener() {
        // Reserved for future use
    }

    fun unregisterListener() {
        // Reserved for future use
    }
}
