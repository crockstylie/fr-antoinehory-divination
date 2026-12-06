package fr.antoinehory.divination.domain.entropy

import fr.antoinehory.divination.domain.model.EntropyRawSample
import fr.antoinehory.divination.domain.model.EntropyTrigger
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pure JVM tests for Neon5K-inspired SHA-256 entropy seeding ([EntropySeedGenerator] & [FallbackEntropyCollector]).
 */
class EntropySeedGeneratorTest {

    private fun sampleBase(
        nanoTime: Long = 987654321L,
        gyroX: Float? = 0.012f,
        gyroY: Float? = -0.004f,
        gyroZ: Float? = 0.198f,
        accelX: Float? = 0.11f,
        accelY: Float? = 9.78f,
        accelZ: Float? = -0.05f,
        triggeredByShake: Boolean = false
    ) = EntropyRawSample(
        gyroX = gyroX,
        gyroY = gyroY,
        gyroZ = gyroZ,
        accelX = accelX,
        accelY = accelY,
        accelZ = accelZ,
        epochMillis = 1_750_000_000_000L,
        nanoTime = nanoTime,
        uptimeNanos = 123_456_789L,
        touchX = 412.5f,
        touchY = 890.0f,
        pressDurationMs = 42L,
        rollCounter = 7,
        batteryLevel = 88,
        secureSaltHex = "DEADBEEF",
        triggeredByShake = triggeredByShake
    )

    @Test
    fun identicalSampleProducesIdenticalSeedHashAndSequence() {
        val sample = sampleBase()
        val a = EntropySeedGenerator.generateSeededRandom(sample)
        val b = EntropySeedGenerator.generateSeededRandom(sample)

        assertEquals(a.snapshot.fullHashHex, b.snapshot.fullHashHex)
        assertEquals(a.snapshot.shortHashHex, b.snapshot.shortHashHex)
        assertEquals(a.snapshot.seed, b.snapshot.seed)
        assertEquals(64, a.snapshot.fullHashHex.length)
        assertTrue(a.snapshot.shortHashHex.startsWith("#"))
        assertEquals(7, a.snapshot.shortHashHex.length)

        repeat(20) {
            assertEquals(a.random.nextInt(1, 21), b.random.nextInt(1, 21))
        }
    }

    @Test
    fun oneNanosecondChangeCausesAvalancheInHashAndSeed() {
        val s1 = sampleBase(nanoTime = 987654321L)
        val s2 = sampleBase(nanoTime = 987654322L)

        val out1 = EntropySeedGenerator.generateSeededRandom(s1)
        val out2 = EntropySeedGenerator.generateSeededRandom(s2)

        assertNotEquals(out1.snapshot.fullHashHex, out2.snapshot.fullHashHex)
        assertNotEquals(out1.snapshot.seed, out2.snapshot.seed)
    }

    @Test
    fun missingSensorsAreReportedCleanlyInSnapshot() {
        val sample = sampleBase(
            gyroX = null,
            gyroY = null,
            gyroZ = null,
            accelX = null,
            accelY = null,
            accelZ = null,
            triggeredByShake = true
        )
        val out = EntropySeedGenerator.generateSeededRandom(sample)

        assertFalse(out.snapshot.hasGyroscope)
        assertFalse(out.snapshot.hasAccelerometer)
        assertNull(out.snapshot.gyroSummary)
        assertNull(out.snapshot.accelSummary)
        assertTrue(out.snapshot.triggeredByShake)
        assertEquals("DEADBEEF", out.snapshot.saltHex)
        assertEquals(7, out.snapshot.rollCounter)
    }

    @Test
    fun fallbackCollectorGeneratesUniqueSeedsAndUniformDistributionBounds() {
        val collector = FallbackEntropyCollector()
        val hashes = mutableSetOf<String>()
        val d6Counts = IntArray(6)

        val draws = 1_200
        for (i in 1..draws) {
            val outcome = collector.captureSeed(
                EntropyTrigger(
                    touchX = (i % 400).toFloat(),
                    touchY = (i % 800).toFloat(),
                    pressDurationMs = 18L + (i % 15),
                    triggeredByShake = i % 5 == 0
                )
            )
            assertEquals(i, outcome.snapshot.rollCounter)
            hashes.add(outcome.snapshot.fullHashHex)
            val roll = outcome.random.nextInt(1, 7)
            assertTrue(roll in 1..6)
            d6Counts[roll - 1]++
        }

        // Every draw should have a unique SHA-256 hash
        assertEquals(draws, hashes.size)

        // Expected ~200 per face; generous chi-bounds [120, 280] ensure non-degenerate distribution
        for (count in d6Counts) {
            assertTrue("D6 face count $count out of expected uniform bounds", count in 120..280)
        }
    }
}
