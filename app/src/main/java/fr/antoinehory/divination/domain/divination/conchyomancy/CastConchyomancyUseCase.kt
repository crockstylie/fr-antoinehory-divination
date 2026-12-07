package fr.antoinehory.divination.domain.divination.conchyomancy

import fr.antoinehory.divination.domain.divination.spatial.CastMatOutcome
import fr.antoinehory.divination.domain.divination.spatial.CastObjectItem
import fr.antoinehory.divination.domain.divination.spatial.CastObjectsOnMatUseCase
import fr.antoinehory.divination.domain.divination.spatial.MatZoneConfig
import fr.antoinehory.divination.domain.model.EntropySnapshot
import javax.inject.Inject
import kotlin.random.Random

/**
 * Pure Kotlin use case executing cowrie casts for Obi (4), Cross (8), and Merindinlogun (16 on *Ate* mat),
 * delegating 2D mat projection & cluster analysis to the shared [CastObjectsOnMatUseCase].
 */
class CastConchyomancyUseCase @Inject constructor(
    private val castObjectsOnMatUseCase: CastObjectsOnMatUseCase
) {

    fun castObiFour(
        random: Random,
        entropySnapshot: EntropySnapshot
    ): CastMatOutcome<CowrieToken> = castObjectsOnMatUseCase(
        objects = CowrieToken.FOUR,
        random = random,
        entropySnapshot = entropySnapshot,
        config = OBI_MAT_CONFIG,
        allowFaceDown = true,
        allowPartialOverlap = false,
        faceDownProbability = COWRIE_CLOSED_PROBABILITY
    )

    fun castCrossEight(
        random: Random
    ): List<CastObjectItem<CowrieToken>> {
        return CowrieToken.EIGHT.mapIndexed { index, token ->
            val isClosed = random.nextFloat() < COWRIE_CLOSED_PROBABILITY
            val (baseX, baseY) = when (index) {
                0 -> -0.14f to -0.66f
                1 -> 0.14f to -0.66f
                2 -> -0.14f to 0.66f
                3 -> 0.14f to 0.66f
                4 -> -0.68f to -0.14f
                5 -> -0.68f to 0.14f
                6 -> 0.68f to -0.14f
                else -> 0.68f to 0.14f
            }
            val jitterX = (random.nextFloat() - 0.5f) * 0.08f
            val jitterY = (random.nextFloat() - 0.5f) * 0.08f
            val x = (baseX + jitterX).coerceIn(-0.95f, 0.95f)
            val y = (baseY + jitterY).coerceIn(-0.95f, 0.95f)
            val radius = kotlin.math.hypot(x, y)
            CastObjectItem(
                symbol = token,
                x = x,
                y = y,
                radius = radius,
                zone = castObjectsOnMatUseCase.classifyZone(radius, ATE_MAT_CONFIG),
                angleDeg = random.nextFloat() * 360f,
                isFaceDown = isClosed,
                layerIndex = index
            )
        }
    }

    fun castOduSixteenOnMat(
        random: Random,
        entropySnapshot: EntropySnapshot
    ): CastMatOutcome<CowrieToken> = castObjectsOnMatUseCase(
        objects = CowrieToken.ALL_SIXTEEN,
        random = random,
        entropySnapshot = entropySnapshot,
        config = ATE_MAT_CONFIG,
        allowFaceDown = true,
        allowPartialOverlap = true,
        faceDownProbability = COWRIE_CLOSED_PROBABILITY
    )

    companion object {
        const val COWRIE_CLOSED_PROBABILITY = 0.50f

        /**
         * Woven *Ate* mat zone config:
         * - Inner circle (*Vie personnelle*, `r <= 0.62`): [MatZone.HEART]
         * - Outer ring (*Influences externes*, `0.62 < r <= 1.0`): [MatZone.ACTIVE] / [MatZone.PERIPHERY]
         * - Off-mat (`r > 1.0`): [MatZone.OUTSIDE]
         */
        val ATE_MAT_CONFIG = MatZoneConfig(
            heartRadius = 0.62f,
            activeRadius = 0.88f,
            outerRadius = 1.00f,
            clusterDistance = 0.28f,
            overlapDistance = 0.14f,
            maxCoord = 1.10f,
            centerGravity = 0.72f,
            minSpacing = 0.13f
        )

        val OBI_MAT_CONFIG = MatZoneConfig(
            heartRadius = 0.48f,
            activeRadius = 0.82f,
            outerRadius = 1.00f,
            clusterDistance = 0.30f,
            overlapDistance = 0.14f,
            maxCoord = 0.82f,
            centerGravity = 0.65f,
            minSpacing = 0.24f
        )
    }
}
