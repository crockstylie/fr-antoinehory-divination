package fr.antoinehory.divination.domain.audio

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import kotlin.math.abs
import org.junit.Test

class ChillPcmSynthesizerTest {

    @Test
    fun synthesize_producesNonEmptyClickFreeWarmBuffersForAllCues() {
        ChillSoundCue.entries.forEach { cue ->
            val pcm = ChillPcmSynthesizer.synthesize(cue)
            assertTrue("Buffer for $cue should be non-empty", pcm.size > 1000)
            assertEquals("First sample for $cue must be 0 to avoid clicks", 0, pcm.first().toInt())
            assertEquals("Last sample for $cue must be 0 to avoid clicks", 0, pcm.last().toInt())

            val maxAbs = pcm.maxOf { abs(it.toInt()) }
            assertTrue("Buffer for $cue must have audible energy (max=$maxAbs)", maxAbs in 1_500..30_000)
        }
    }

    @Test
    fun synthesize_isDeterministicAcrossCalls() {
        ChillSoundCue.entries.forEach { cue ->
            val first = ChillPcmSynthesizer.synthesize(cue)
            val second = ChillPcmSynthesizer.synthesize(cue)
            assertArrayEquals("Synthesis for $cue should be deterministic", first, second)
        }
    }
}
