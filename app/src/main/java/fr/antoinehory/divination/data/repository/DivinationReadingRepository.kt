package fr.antoinehory.divination.data.repository

import fr.antoinehory.divination.data.database.entity.DivinationReadingEntity
import fr.antoinehory.divination.data.database.entity.DrawnItemRecord
import fr.antoinehory.divination.domain.divination.model.DivinationReading
import fr.antoinehory.divination.domain.divination.model.DivinationSystem
import fr.antoinehory.divination.domain.divination.model.OracleSymbol
import kotlinx.coroutines.flow.Flow

/**
 * Repository contract for persisting and retrieving spread-based divination readings.
 */
interface DivinationReadingRepository {

    suspend fun <T : OracleSymbol> saveReading(
        reading: DivinationReading<T>,
        seedHex: String
    ): Long

    fun getRecentReadings(system: DivinationSystem, limit: Int): Flow<List<DivinationReadingEntity>>

    fun getAllReadings(system: DivinationSystem): Flow<List<DivinationReadingEntity>>

    fun getAllReadingsAllSystems(): Flow<List<DivinationReadingEntity>>

    suspend fun getReadingById(id: Long): DivinationReadingEntity?

    suspend fun deleteReadingsBySystem(system: DivinationSystem)

    suspend fun deleteAllReadings()
}

/**
 * Helper to map a [DivinationReading] to [DivinationReadingEntity] records.
 */
fun <T : OracleSymbol> DivinationReading<T>.toDrawnItemRecords(): List<DrawnItemRecord> =
    drawnSymbols.map { drawn ->
        DrawnItemRecord(
            symbolId = drawn.symbol.id,
            slotIndex = drawn.slot.index,
            isReversed = drawn.isReversed,
            x = drawn.spatialX,
            y = drawn.spatialY,
            zone = drawn.spatialZone,
            angleDeg = drawn.spatialAngleDeg,
            layerIndex = drawn.spatialLayerIndex
        )
    }
