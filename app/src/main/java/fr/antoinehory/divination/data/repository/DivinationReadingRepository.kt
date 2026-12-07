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
        seedHex: String,
        questionText: String = "",
        personalNote: String = "",
        isFavorite: Boolean = false
    ): Long

    fun getRecentReadings(system: DivinationSystem, limit: Int): Flow<List<DivinationReadingEntity>>

    fun getAllReadings(system: DivinationSystem): Flow<List<DivinationReadingEntity>>

    fun getAllReadingsAllSystems(): Flow<List<DivinationReadingEntity>>

    suspend fun getReadingsPaged(
        system: DivinationSystem? = null,
        favoritesOnly: Boolean = false,
        query: String = "",
        limit: Int,
        offset: Int
    ): List<DivinationReadingEntity>

    fun observeReadingsCount(
        system: DivinationSystem? = null,
        favoritesOnly: Boolean = false,
        query: String = ""
    ): Flow<Int>

    suspend fun getReadingById(id: Long): DivinationReadingEntity?

    fun observeReadingById(id: Long): Flow<DivinationReadingEntity?>

    suspend fun updateQuestionAndNote(id: Long, questionText: String, personalNote: String)

    suspend fun updateFavorite(id: Long, isFavorite: Boolean)

    suspend fun deleteReadingById(id: Long)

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
