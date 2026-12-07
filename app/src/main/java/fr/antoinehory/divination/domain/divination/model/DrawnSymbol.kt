package fr.antoinehory.divination.domain.divination.model

import fr.antoinehory.divination.domain.model.EntropySnapshot

/**
 * Represents a single symbol drawn without replacement into a specific [SpreadSlot],
 * along with its orientation and cryptographic [EntropySnapshot].
 */
data class DrawnSymbol<out T : OracleSymbol>(
    val symbol: T,
    val slot: SpreadSlot,
    val isReversed: Boolean,
    val drawOrder: Int,
    val entropySnapshot: EntropySnapshot,
    val spatialX: Float? = null,
    val spatialY: Float? = null,
    val spatialZone: String? = null,
    val spatialAngleDeg: Float? = null,
    val spatialLayerIndex: Int? = null
)
