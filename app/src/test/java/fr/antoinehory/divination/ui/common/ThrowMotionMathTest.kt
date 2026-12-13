package fr.antoinehory.divination.ui.common

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ThrowMotionMathTest {

    @Test
    fun staggerProgress_singleItem_clampsDirectly() {
        assertEquals(0f, ThrowMotionMath.staggerProgress(-0.2f, index = 0, count = 1), 0.0001f)
        assertEquals(0.5f, ThrowMotionMath.staggerProgress(0.5f, index = 0, count = 1), 0.0001f)
        assertEquals(1f, ThrowMotionMath.staggerProgress(1.4f, index = 0, count = 1), 0.0001f)
    }

    @Test
    fun staggerProgress_multipleItems_delaysLaterIndicesAndFinishesAtOne() {
        val first = ThrowMotionMath.staggerProgress(0.3f, index = 0, count = 5, maxDelayFraction = 0.4f)
        val last = ThrowMotionMath.staggerProgress(0.3f, index = 4, count = 5, maxDelayFraction = 0.4f)
        assertTrue("First item should already be moving at 0.3", first > 0.4f)
        assertEquals("Last item should still be waiting before delayFraction", 0f, last, 0.0001f)
        assertEquals(1f, ThrowMotionMath.staggerProgress(1f, index = 4, count = 5, maxDelayFraction = 0.4f), 0.0001f)
    }

    @Test
    fun parabolicArcOffset_zeroAtEndsAndPeakAtMidpoint() {
        assertEquals(0f, ThrowMotionMath.parabolicArcOffset(0f, peakPx = 80f), 0.0001f)
        assertEquals(-80f, ThrowMotionMath.parabolicArcOffset(0.5f, peakPx = 80f), 0.0001f)
        assertEquals(0f, ThrowMotionMath.parabolicArcOffset(1f, peakPx = 80f), 0.0001f)
    }

    @Test
    fun dampedShakeWave_zeroAtBoundariesAndOscillatesInside() {
        assertEquals(0f, ThrowMotionMath.dampedShakeWave(0f), 0.0001f)
        assertEquals(0f, ThrowMotionMath.dampedShakeWave(1f), 0.001f)
        val samples = (1..19).map { ThrowMotionMath.dampedShakeWave(it / 20f) }
        assertTrue("Wave should oscillate positive", samples.any { it > 0.2f })
        assertTrue("Wave should oscillate negative", samples.any { it < -0.2f })
    }

    @Test
    fun ballisticScale_expandsInFlightAndSettlesAtOne() {
        val start = ThrowMotionMath.ballisticScale(0f, startScale = 0.35f, apexBoost = 0.24f)
        val mid = ThrowMotionMath.ballisticScale(0.36f, startScale = 0.35f, apexBoost = 0.24f)
        val end = ThrowMotionMath.ballisticScale(1f, startScale = 0.35f, apexBoost = 0.24f)
        assertEquals(0.35f, start, 0.0001f)
        assertTrue("Mid-flight scale should expand above startScale", mid > start + 0.3f)
        assertEquals(1f, end, 0.0001f)
    }

    @Test
    fun impactBounceOffset_zeroBeforeLandingAndAtRest() {
        assertEquals(0f, ThrowMotionMath.impactBounceOffset(0f, bounceHeightPx = 14f), 0.0001f)
        assertEquals(0f, ThrowMotionMath.impactBounceOffset(0.5f, bounceHeightPx = 14f), 0.0001f)
        val bounce = ThrowMotionMath.impactBounceOffset(0.86f, bounceHeightPx = 14f)
        assertTrue("Should bounce upward (negative Y) after impact", bounce < -1f)
        assertEquals(0f, ThrowMotionMath.impactBounceOffset(1f, bounceHeightPx = 14f), 0.001f)
    }

    @Test
    fun easeOutCubic_isMonotonicAndClamped() {
        assertEquals(0f, ThrowMotionMath.easeOutCubic(-1f), 0.0001f)
        assertEquals(1f, ThrowMotionMath.easeOutCubic(2f), 0.0001f)
        val q1 = ThrowMotionMath.easeOutCubic(0.25f)
        val q2 = ThrowMotionMath.easeOutCubic(0.5f)
        val q3 = ThrowMotionMath.easeOutCubic(0.75f)
        assertTrue(q1 > 0.25f && q1 < q2 && q2 < q3 && q3 < 1f)
    }

    @Test
    fun connectorFadeAlpha_hiddenUntilThresholdThenRampsToOne() {
        assertEquals(0f, ThrowMotionMath.connectorFadeAlpha(0f, startFraction = 0.68f), 0.0001f)
        assertEquals(0f, ThrowMotionMath.connectorFadeAlpha(0.68f, startFraction = 0.68f), 0.0001f)
        assertEquals(0.5f, ThrowMotionMath.connectorFadeAlpha(0.84f, startFraction = 0.68f), 0.0001f)
        assertEquals(1f, ThrowMotionMath.connectorFadeAlpha(1f, startFraction = 0.68f), 0.0001f)
    }

    @Test
    fun signedSeedFactor_isDeterministicAndBounded() {
        val a = ThrowMotionMath.signedSeedFactor(42)
        val b = ThrowMotionMath.signedSeedFactor(42)
        assertEquals(a, b, 0.00001f)
        (-50..50).forEach { seed ->
            val v = ThrowMotionMath.signedSeedFactor(seed)
            assertTrue("Seed $seed out of bounds: $v", v in -1f..1f)
        }
    }

    @Test
    fun decayingSpin_startsAtTotalAngleAndSettlesAtZero() {
        assertEquals(360f, ThrowMotionMath.decayingSpin(0f, totalTurnsDeg = 360f, direction = 1f), 0.0001f)
        assertEquals(-540f, ThrowMotionMath.decayingSpin(0f, totalTurnsDeg = 540f, direction = -1f), 0.0001f)
        assertEquals(0f, ThrowMotionMath.decayingSpin(1f, totalTurnsDeg = 540f, direction = -1f), 0.0001f)
    }

    @Test
    fun agitationPhaseCos_matchesUnitCircle() {
        assertEquals(1f, ThrowMotionMath.agitationPhaseCos(0f), 0.0001f)
        assertEquals(-1f, ThrowMotionMath.agitationPhaseCos(0.5f), 0.0001f)
        assertEquals(1f, ThrowMotionMath.agitationPhaseCos(1f), 0.0001f)
    }
}
