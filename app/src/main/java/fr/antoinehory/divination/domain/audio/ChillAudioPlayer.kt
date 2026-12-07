package fr.antoinehory.divination.domain.audio

/**
 * Pure-Kotlin abstraction for playing procedural chill audio cues (Lot R2.1).
 */
interface ChillAudioPlayer {
    /**
     * Pre-computes PCM buffers in the background so initial playback has zero latency.
     */
    fun prewarm()

    /**
     * Plays the given [cue] asynchronously if system audio policy permits.
     */
    fun play(cue: ChillSoundCue)

    /**
     * Immediately stops and releases any active audio buffers.
     */
    fun stopAll()
}
