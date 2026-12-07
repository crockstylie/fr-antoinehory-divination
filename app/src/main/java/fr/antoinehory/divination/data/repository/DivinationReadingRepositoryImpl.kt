package fr.antoinehory.divination.data.repository

import fr.antoinehory.divination.data.database.dao.DivinationReadingDao
import fr.antoinehory.divination.data.database.entity.DivinationReadingEntity
import fr.antoinehory.divination.data.database.entity.DrawnItemsJsonCodec
import fr.antoinehory.divination.domain.divination.model.DivinationReading
import fr.antoinehory.divination.domain.divination.model.DivinationSystem
import fr.antoinehory.divination.domain.divination.model.OracleSymbol
import kotlinx.coroutines.flow.Flow
import java.util.Date
import javax.inject.Inject

/**
 * Room-backed implementation of [DivinationReadingRepository].
 */
class DivinationReadingRepositoryImpl @Inject constructor(
    private val divinationReadingDao: DivinationReadingDao
) : DivinationReadingRepository {

    override suspend fun <T : OracleSymbol> saveReading(
        reading: DivinationReading<T>,
        seedHex: String,
        questionText: String,
        personalNote: String,
        isFavorite: Boolean
    ): Long {
        val entity = DivinationReadingEntity(
            systemType = reading.system.name,
            spreadId = reading.spread.id,
            allowReversals = reading.allowReversals,
            drawnItemsJson = DrawnItemsJsonCodec.encode(reading.toDrawnItemRecords()),
            dominantGroup = reading.synthesis.dominantGroupKey,
            fluidityLevel = reading.synthesis.fluidityLevel.name,
            seedHex = seedHex,
            timestamp = Date(),
            questionText = questionText,
            personalNote = personalNote,
            isFavorite = isFavorite
        )
        return divinationReadingDao.insertReading(entity)
    }

    override fun getRecentReadings(
        system: DivinationSystem,
        limit: Int
    ): Flow<List<DivinationReadingEntity>> {
        return divinationReadingDao.getRecentReadingsBySystem(system.name, limit)
    }

    override fun getAllReadings(system: DivinationSystem): Flow<List<DivinationReadingEntity>> {
        return divinationReadingDao.getAllReadingsBySystem(system.name)
    }

    override fun getAllReadingsAllSystems(): Flow<List<DivinationReadingEntity>> {
        return divinationReadingDao.getAllReadings()
    }

    override suspend fun getReadingsPaged(
        system: DivinationSystem?,
        favoritesOnly: Boolean,
        query: String,
        limit: Int,
        offset: Int
    ): List<DivinationReadingEntity> {
        return divinationReadingDao.getReadingsPaged(
            systemType = system?.name,
            favoritesOnly = favoritesOnly,
            query = query.trim(),
            limit = limit,
            offset = offset
        )
    }

    override fun observeReadingsCount(
        system: DivinationSystem?,
        favoritesOnly: Boolean,
        query: String
    ): Flow<Int> {
        return divinationReadingDao.observeReadingsCount(
            systemType = system?.name,
            favoritesOnly = favoritesOnly,
            query = query.trim()
        )
    }

    override suspend fun getReadingById(id: Long): DivinationReadingEntity? {
        return divinationReadingDao.getReadingById(id)
    }

    override fun observeReadingById(id: Long): Flow<DivinationReadingEntity?> {
        return divinationReadingDao.observeReadingById(id)
    }

    override suspend fun updateQuestionAndNote(
        id: Long,
        questionText: String,
        personalNote: String
    ) {
        divinationReadingDao.updateQuestionAndNote(
            id = id,
            questionText = questionText,
            personalNote = personalNote
        )
    }

    override suspend fun updateFavorite(id: Long, isFavorite: Boolean) {
        divinationReadingDao.updateFavorite(id = id, isFavorite = isFavorite)
    }

    override suspend fun deleteReadingById(id: Long) {
        divinationReadingDao.deleteReadingById(id)
    }

    override suspend fun deleteReadingsBySystem(system: DivinationSystem) {
        divinationReadingDao.deleteReadingsBySystem(system.name)
    }

    override suspend fun deleteAllReadings() {
        divinationReadingDao.deleteAllReadings()
    }
}
