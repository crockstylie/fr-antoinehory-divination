package fr.antoinehory.divination.domain.divination.charms

import fr.antoinehory.divination.domain.divination.spatial.CastMatOutcome
import fr.antoinehory.divination.domain.divination.spatial.CastObjectsOnMatUseCase
import fr.antoinehory.divination.domain.divination.spatial.MatZoneConfig
import fr.antoinehory.divination.domain.model.EntropySnapshot
import javax.inject.Inject
import kotlin.random.Random

/**
 * Pure Kotlin use case handling spatial charm throws on the 4 [CharmMatType] mats
 * using the shared [CastObjectsOnMatUseCase] physics engine (`faceDownProbability = 0.15f`).
 */
class CastCharmsUseCase @Inject constructor(
    private val castObjectsOnMatUseCase: CastObjectsOnMatUseCase
) {

    fun castOnMat(
        spread: CharmSpreadType,
        allowFaceDown: Boolean,
        random: Random,
        entropySnapshot: EntropySnapshot
    ): CastMatOutcome<CharmSymbol> {
        val matType = requireNotNull(spread.matType) {
            "Expected spatial spread, got ${spread.name}"
        }

        val selectedCharms: List<CharmSymbol> = when (spread) {
            CharmSpreadType.SELF_CONCENTRIC -> {
                val companions = CharmSymbol.NON_SIGNIFIER_CHARMS
                    .shuffled(random)
                    .take(spread.symbolCount - 1)
                listOf(CharmSymbol.SIGNIFIER_RING) + companions
            }
            else -> CharmSymbol.ALL_CHARMS
                .shuffled(random)
                .take(spread.symbolCount)
        }

        val config = configForMat(matType)
        return castObjectsOnMatUseCase(
            objects = selectedCharms,
            random = random,
            entropySnapshot = entropySnapshot,
            config = config,
            allowFaceDown = allowFaceDown,
            allowPartialOverlap = true,
            faceDownProbability = FACE_DOWN_PROBABILITY
        )
    }

    fun configForMat(matType: CharmMatType): MatZoneConfig = when (matType) {
        CharmMatType.SELF_CONCENTRIC -> MatZoneConfig(
            heartRadius = 0.42f,
            activeRadius = 0.78f,
            outerRadius = 1.00f,
            clusterDistance = 0.28f,
            overlapDistance = 0.12f,
            maxCoord = 1.12f,
            centerGravity = 0.74f,
            minSpacing = 0.14f
        )
        CharmMatType.TIMELINE_BANDS -> MatZoneConfig(
            heartRadius = 0.33f,
            activeRadius = 0.72f,
            outerRadius = 1.00f,
            clusterDistance = 0.28f,
            overlapDistance = 0.12f,
            maxCoord = 1.02f,
            centerGravity = 0.70f,
            minSpacing = 0.15f
        )
        CharmMatType.LIFE_QUADRANTS -> MatZoneConfig(
            heartRadius = 0.28f,
            activeRadius = 0.74f,
            outerRadius = 1.00f,
            clusterDistance = 0.28f,
            overlapDistance = 0.12f,
            maxCoord = 1.08f,
            centerGravity = 0.76f,
            minSpacing = 0.14f
        )
        CharmMatType.ZODIAC_WHEEL_12 -> MatZoneConfig(
            heartRadius = 0.36f,
            activeRadius = 0.78f,
            outerRadius = 1.00f,
            clusterDistance = 0.28f,
            overlapDistance = 0.12f,
            maxCoord = 1.08f,
            centerGravity = 0.78f,
            minSpacing = 0.14f
        )
    }

    companion object {
        const val FACE_DOWN_PROBABILITY = 0.15f
    }
}
