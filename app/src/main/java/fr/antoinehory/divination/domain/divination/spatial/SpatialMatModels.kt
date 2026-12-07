package fr.antoinehory.divination.domain.divination.spatial

import fr.antoinehory.divination.domain.divination.model.OracleSymbol
import fr.antoinehory.divination.domain.model.EntropySnapshot

/**
 * Concentric zone on a 2D divination casting mat (normalized radius from center `(0, 0)`).
 * Shared across spatial casting arts (D3 Lithomancy, D7 Charm Casting, D9 Conchyomancy).
 * Pure Kotlin (zero `android.*` imports).
 */
enum class MatZone(val weight: Int) {
    HEART(weight = 3),
    ACTIVE(weight = 2),
    PERIPHERY(weight = 1),
    OUTSIDE(weight = 0);

    companion object {
        fun fromName(name: String?): MatZone? =
            if (name == null) null else entries.firstOrNull { it.name == name }
    }
}

/**
 * Configurable spatial boundaries and physics thresholds for [CastObjectsOnMatUseCase].
 */
data class MatZoneConfig(
    val heartRadius: Float = 0.35f,
    val activeRadius: Float = 0.85f,
    val outerRadius: Float = 1.0f,
    val clusterDistance: Float = 0.28f,
    val overlapDistance: Float = 0.12f,
    val maxCoord: Float = 1.15f,
    val centerGravity: Float = 0.78f,
    val minSpacing: Float = 0.16f
)

/**
 * A single cast object positioned in normalized 2D mat coordinates `[-maxCoord, maxCoord]^2`.
 */
data class CastObjectItem<out T : OracleSymbol>(
    val symbol: T,
    val x: Float,
    val y: Float,
    val radius: Float,
    val zone: MatZone,
    val angleDeg: Float,
    val isFaceDown: Boolean = false,
    val layerIndex: Int = 0,
    val clusterId: Int? = null
)

/**
 * Connected group of two or more cast objects separated by less than [MatZoneConfig.clusterDistance].
 */
data class MatCluster<out T : OracleSymbol>(
    val clusterId: Int,
    val items: List<CastObjectItem<T>>,
    val minPairDistance: Float,
    val closestPair: Pair<CastObjectItem<T>, CastObjectItem<T>>
)

/**
 * Distance measurement between two cast objects on the mat.
 */
data class MatPairDistance<out T : OracleSymbol>(
    val first: CastObjectItem<T>,
    val second: CastObjectItem<T>,
    val distance: Float
)

/**
 * Complete deterministic spatial outcome produced by [CastObjectsOnMatUseCase].
 */
data class CastMatOutcome<out T : OracleSymbol>(
    val items: List<CastObjectItem<T>>,
    val clusters: List<MatCluster<T>>,
    val closestPair: MatPairDistance<T>?,
    val overlaps: List<MatPairDistance<T>>,
    val entropySnapshot: EntropySnapshot
)
