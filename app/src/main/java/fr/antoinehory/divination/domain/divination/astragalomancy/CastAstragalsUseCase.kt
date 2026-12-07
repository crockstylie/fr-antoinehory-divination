package fr.antoinehory.divination.domain.divination.astragalomancy

import fr.antoinehory.divination.domain.entropy.FallbackEntropyCollector
import fr.antoinehory.divination.domain.model.EntropySnapshot
import fr.antoinehory.divination.domain.model.EntropyTrigger
import javax.inject.Inject
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

/**
 * Single cast astragal with its landed face and normalized 2D coordinates on the marble table.
 */
data class CastAstragalToken(
    val slotIndex: Int,
    val face: AstragalFace,
    val x: Float,
    val y: Float,
    val angleDeg: Float
)

/**
 * Complete result of a single Astragalomancy cast, prior to oracular table lookup.
 */
data class AstragalCastOutcome(
    val spread: AstragalSpreadType,
    val realisticPhysics: Boolean,
    val tokens: List<CastAstragalToken>,
    val entropySnapshot: EntropySnapshot
) {
    val facesInOrder: List<AstragalFace> get() = tokens.map { it.face }
    val sortedFaces: List<AstragalFace> get() = tokens.map { it.face }.sortedBy { it.value }
}

/**
 * Pure Kotlin use case throwing 4 or 5 antique astragals with either:
 * - Authentic anatomical probabilities (`10% Chios 1 / 40% Hyptios 3 / 40% Pranes 4 / 10% Koos 6`), or
 * - Equiprobable (`25%` each),
 * driven by SHA-256 hardware/gesture entropy.
 */
class CastAstragalsUseCase @Inject constructor() {

    operator fun invoke(
        spread: AstragalSpreadType,
        realisticPhysics: Boolean = true,
        entropySnapshot: EntropySnapshot? = null,
        randomOverride: Random? = null
    ): AstragalCastOutcome {
        val resolvedSnapshot = entropySnapshot
            ?: FallbackEntropyCollector().captureSeed(EntropyTrigger()).snapshot
        val rng = randomOverride ?: Random(resolvedSnapshot.seed)

        val count = spread.symbolCount
        val placedPositions = mutableListOf<Pair<Float, Float>>()

        val tokens = List(count) { index ->
            val face = rollSingleAstragal(realisticPhysics, rng)
            val (px, py) = pickNonOverlappingSpot(
                index = index,
                total = count,
                placed = placedPositions,
                rng = rng
            )
            placedPositions.add(px to py)
            val angleDeg = (rng.nextFloat() * 64f) - 32f
            CastAstragalToken(
                slotIndex = index,
                face = face,
                x = px,
                y = py,
                angleDeg = angleDeg
            )
        }

        return AstragalCastOutcome(
            spread = spread,
            realisticPhysics = realisticPhysics,
            tokens = tokens,
            entropySnapshot = resolvedSnapshot
        )
    }

    private fun rollSingleAstragal(realisticPhysics: Boolean, rng: Random): AstragalFace {
        val u = rng.nextDouble()
        return if (realisticPhysics) {
            when {
                u < 0.10 -> AstragalFace.CHIOS_1
                u < 0.50 -> AstragalFace.HYPTIOS_3
                u < 0.90 -> AstragalFace.PRANES_4
                else -> AstragalFace.KOOS_6
            }
        } else {
            when {
                u < 0.25 -> AstragalFace.CHIOS_1
                u < 0.50 -> AstragalFace.HYPTIOS_3
                u < 0.75 -> AstragalFace.PRANES_4
                else -> AstragalFace.KOOS_6
            }
        }
    }

    private fun pickNonOverlappingSpot(
        index: Int,
        total: Int,
        placed: List<Pair<Float, Float>>,
        rng: Random
    ): Pair<Float, Float> {
        val baseAngle = (index.toDouble() / total.coerceAtLeast(1).toDouble()) * 2.0 * PI
        repeat(16) { attempt ->
            val angleJitter = (rng.nextDouble() - 0.5) * 0.65
            val angle = baseAngle + angleJitter
            val radius = if (total == 5 && index == 0) {
                0.08f + rng.nextFloat() * 0.12f
            } else {
                0.34f + rng.nextFloat() * 0.34f
            }
            val cx = (cos(angle) * radius).toFloat().coerceIn(-0.74f, 0.74f)
            val cy = (sin(angle) * radius).toFloat().coerceIn(-0.74f, 0.74f)
            val minDist = 0.32f - (attempt * 0.01f)
            if (placed.all { (ox, oy) -> hypot(cx - ox, cy - oy) >= minDist }) {
                return cx to cy
            }
        }
        val fallbackAngle = baseAngle + 0.3
        val fallbackR = 0.50f
        return (cos(fallbackAngle) * fallbackR).toFloat() to (sin(fallbackAngle) * fallbackR).toFloat()
    }
}
