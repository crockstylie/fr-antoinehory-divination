package fr.antoinehory.divination.domain.audio

import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.tanh

/**
 * Sound cues available in the procedural chill audio palette (Lot R2.1).
 */
enum class ChillSoundCue {
    /** Warm pentatonic singing bowl & crystalline shimmer for final oracle revelations. */
    ORACLE_REVEAL,
    /** Soft parchment whisper & gentle crystal overtone for drawing/flipping a card, rune, or line. */
    CARD_DRAW,
    /** Soft wooden/ivory multi-tap tumble for dice & astragalus rolls. */
    DICE_IMPACT,
    /** Felt-mat mineral/shell landing for lithomancy stones, charms, or cowries. */
    STONE_CAST,
    /** Hollow bamboo / temple wood resonance for Kau Cim Qiantong & Jiaobei blocks. */
    WOOD_CLACK,
    /** Subtle soft pentatonic pluck for selection, lock toggle, or quick settings preview. */
    UI_SELECT
}

/**
 * Pure-Kotlin procedural 16-bit mono PCM synthesizer producing warm, click-free,
 * low-fatigue "chill" soundscapes without any external audio assets.
 */
object ChillPcmSynthesizer {

    const val SAMPLE_RATE_HZ: Int = 24_000
    private const val TWO_PI: Double = 2.0 * PI

    /**
     * Synthesizes a 16-bit signed PCM mono buffer for the requested [cue].
     * First and last samples are guaranteed to be zero via raised-sine boundary envelopes.
     */
    fun synthesize(cue: ChillSoundCue): ShortArray = when (cue) {
        ChillSoundCue.ORACLE_REVEAL -> synthesizeOracleReveal()
        ChillSoundCue.CARD_DRAW -> synthesizeCardDraw()
        ChillSoundCue.DICE_IMPACT -> synthesizeDiceImpact()
        ChillSoundCue.STONE_CAST -> synthesizeStoneCast()
        ChillSoundCue.WOOD_CLACK -> synthesizeWoodClack()
        ChillSoundCue.UI_SELECT -> synthesizeUiSelect()
    }

    private fun synthesizeOracleReveal(): ShortArray {
        val durationMs = 680
        val count = sampleCount(durationMs)
        val out = DoubleArray(count)
        // Warm singing bowl + soft pentatonic fifth shimmer (C5 = 523.25, G5 = 783.99, D6 = 1174.66)
        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE_HZ
            val envPrimary = adsrEnvelope(t, totalSec = durationMs / 1000.0, attackSec = 0.022, decaySec = 0.22, sustainLevel = 0.35, releaseSec = 0.36)
            val shimmerStart = (t - 0.055).coerceAtLeast(0.0)
            val envShimmer = if (t < 0.055) 0.0 else adsrEnvelope(shimmerStart, totalSec = (durationMs / 1000.0) - 0.055, attackSec = 0.028, decaySec = 0.18, sustainLevel = 0.28, releaseSec = 0.30)

            val bowl = sin(TWO_PI * 432.0 * t) * 0.55 +
                sin(TWO_PI * 864.0 * t) * 0.18 * exp(-t * 3.5) +
                sin(TWO_PI * 648.0 * t) * 0.22 * exp(-t * 2.4)
            val shimmer = sin(TWO_PI * 972.0 * shimmerStart) * 0.24 +
                sin(TWO_PI * 1296.0 * shimmerStart) * 0.10 * exp(-shimmerStart * 4.5)

            out[i] = (bowl * envPrimary + shimmer * envShimmer) * 0.52
        }
        return finalizePcm(out)
    }

    private fun synthesizeCardDraw(): ShortArray {
        val durationMs = 210
        val count = sampleCount(durationMs)
        val out = DoubleArray(count)
        val rng = Xorshift32(0x5A17C0DE)
        var lpState = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE_HZ
            val envAir = adsrEnvelope(t, totalSec = 0.14, attackSec = 0.015, decaySec = 0.06, sustainLevel = 0.2, releaseSec = 0.055)
            val white = rng.nextUnitDouble()
            // Warm low-pass filtered parchment air sweep (~900 Hz)
            lpState += 0.19 * (white - lpState)
            val envTone = adsrEnvelope(t, totalSec = durationMs / 1000.0, attackSec = 0.010, decaySec = 0.08, sustainLevel = 0.15, releaseSec = 0.10)
            val tone = sin(TWO_PI * 587.33 * t) * 0.42 + sin(TWO_PI * 880.0 * t) * 0.16 * exp(-t * 14.0)
            out[i] = lpState * envAir * 0.38 + tone * envTone * 0.34
        }
        return finalizePcm(out)
    }

    private fun synthesizeDiceImpact(): ShortArray {
        val durationMs = 250
        val count = sampleCount(durationMs)
        val out = DoubleArray(count)
        val rng = Xorshift32(0x51CE7071)
        var lpState = 0.0
        val taps = doubleArrayOf(0.0, 0.064, 0.132)
        val freqs = doubleArrayOf(215.0, 185.0, 240.0)
        val gains = doubleArrayOf(0.55, 0.42, 0.30)

        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE_HZ
            lpState += 0.26 * (rng.nextUnitDouble() - lpState)
            var sum = 0.0
            for (k in taps.indices) {
                val dt = t - taps[k]
                if (dt >= 0.0) {
                    val env = adsrEnvelope(dt, totalSec = 0.085, attackSec = 0.003, decaySec = 0.035, sustainLevel = 0.12, releaseSec = 0.04)
                    val body = sin(TWO_PI * freqs[k] * dt) * 0.72 + sin(TWO_PI * (freqs[k] * 2.18) * dt) * 0.24 * exp(-dt * 45.0)
                    val clickTexture = lpState * 0.35 * exp(-dt * 55.0)
                    sum += (body + clickTexture) * env * gains[k]
                }
            }
            out[i] = sum * 0.65
        }
        return finalizePcm(out)
    }

    private fun synthesizeStoneCast(): ShortArray {
        val durationMs = 265
        val count = sampleCount(durationMs)
        val out = DoubleArray(count)
        val rng = Xorshift32(0x570AE123)
        var lpState = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE_HZ
            lpState += 0.16 * (rng.nextUnitDouble() - lpState)
            val env1 = adsrEnvelope(t, totalSec = 0.16, attackSec = 0.005, decaySec = 0.05, sustainLevel = 0.15, releaseSec = 0.09)
            val felt1 = (sin(TWO_PI * 148.0 * t) * 0.65 + sin(TWO_PI * 740.0 * t) * 0.20 * exp(-t * 22.0) + lpState * 0.28 * exp(-t * 28.0)) * env1

            val dt2 = t - 0.092
            val env2 = if (dt2 < 0.0) 0.0 else adsrEnvelope(dt2, totalSec = 0.13, attackSec = 0.005, decaySec = 0.04, sustainLevel = 0.12, releaseSec = 0.07)
            val felt2 = (sin(TWO_PI * 172.0 * dt2.coerceAtLeast(0.0)) * 0.55 + sin(TWO_PI * 910.0 * dt2.coerceAtLeast(0.0)) * 0.18 * exp(-dt2.coerceAtLeast(0.0) * 26.0)) * env2

            out[i] = (felt1 * 0.54 + felt2 * 0.34)
        }
        return finalizePcm(out)
    }

    private fun synthesizeWoodClack(): ShortArray {
        val durationMs = 235
        val count = sampleCount(durationMs)
        val out = DoubleArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE_HZ
            val env = adsrEnvelope(t, totalSec = durationMs / 1000.0, attackSec = 0.004, decaySec = 0.055, sustainLevel = 0.15, releaseSec = 0.14)
            // Hollow bamboo / temple wood modal pair
            val wood = sin(TWO_PI * 392.0 * t) * 0.58 +
                sin(TWO_PI * 659.25 * t) * 0.30 * exp(-t * 14.0) +
                sin(TWO_PI * 1046.5 * t) * 0.14 * exp(-t * 26.0)
            out[i] = wood * env * 0.52
        }
        return finalizePcm(out)
    }

    private fun synthesizeUiSelect(): ShortArray {
        val durationMs = 115
        val count = sampleCount(durationMs)
        val out = DoubleArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE_HZ
            val env = adsrEnvelope(t, totalSec = durationMs / 1000.0, attackSec = 0.006, decaySec = 0.04, sustainLevel = 0.15, releaseSec = 0.055)
            val pluck = sin(TWO_PI * 783.99 * t) * 0.55 + sin(TWO_PI * 1174.66 * t) * 0.22 * exp(-t * 25.0)
            out[i] = pluck * env * 0.36
        }
        return finalizePcm(out)
    }

    private fun sampleCount(durationMs: Int): Int =
        ((durationMs.toLong() * SAMPLE_RATE_HZ) / 1000L).toInt().coerceAtLeast(2)

    private fun adsrEnvelope(
        tSec: Double,
        totalSec: Double,
        attackSec: Double,
        decaySec: Double,
        sustainLevel: Double,
        releaseSec: Double
    ): Double {
        if (tSec <= 0.0 || tSec >= totalSec) return 0.0
        val releaseStart = (totalSec - releaseSec).coerceAtLeast(attackSec + decaySec)
        val env = when {
            tSec < attackSec -> {
                val p = (tSec / attackSec).coerceIn(0.0, 1.0)
                0.5 * (1.0 - kotlin.math.cos(PI * p))
            }
            tSec < attackSec + decaySec -> {
                val p = ((tSec - attackSec) / decaySec).coerceIn(0.0, 1.0)
                1.0 - (1.0 - sustainLevel) * p
            }
            tSec < releaseStart -> sustainLevel
            else -> {
                val p = ((tSec - releaseStart) / (totalSec - releaseStart).coerceAtLeast(1e-6)).coerceIn(0.0, 1.0)
                sustainLevel * 0.5 * (1.0 + kotlin.math.cos(PI * p))
            }
        }
        return env.coerceIn(0.0, 1.0)
    }

    private fun finalizePcm(samples: DoubleArray): ShortArray {
        val pcm = ShortArray(samples.size)
        val fadeSamples = (SAMPLE_RATE_HZ * 0.006).roundToInt().coerceAtLeast(4).coerceAtMost(samples.size / 4)
        for (i in samples.indices) {
            var edgeWindow = 1.0
            if (i < fadeSamples) {
                edgeWindow = i.toDouble() / fadeSamples
            } else if (i >= samples.size - fadeSamples) {
                edgeWindow = (samples.size - 1 - i).toDouble() / fadeSamples
            }
            val limited = tanh(samples[i] * edgeWindow)
            pcm[i] = (limited * Short.MAX_VALUE).roundToInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                .toShort()
        }
        pcm[0] = 0
        pcm[pcm.lastIndex] = 0
        return pcm
    }

    private class Xorshift32(seed: Int) {
        private var state: Int = if (seed == 0) 0x6D2B79F5 else seed
        fun nextUnitDouble(): Double {
            var x = state
            x = x xor (x shl 13)
            x = x xor (x ushr 17)
            x = x xor (x shl 5)
            state = x
            return (x.toDouble() / Int.MAX_VALUE.toDouble()).coerceIn(-1.0, 1.0)
        }
    }
}
