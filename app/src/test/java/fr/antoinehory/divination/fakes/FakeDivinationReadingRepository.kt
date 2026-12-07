package fr.antoinehory.divination.fakes

import fr.antoinehory.divination.data.database.entity.DivinationReadingEntity
import fr.antoinehory.divination.data.database.entity.DrawnItemsJsonCodec
import fr.antoinehory.divination.data.repository.DivinationReadingRepository
import fr.antoinehory.divination.data.repository.toDrawnItemRecords
import fr.antoinehory.divination.domain.divination.model.DivinationReading
import fr.antoinehory.divination.domain.divination.model.DivinationSystem
import fr.antoinehory.divination.domain.divination.model.OracleSymbol
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import java.util.Date

/**
 * In-memory [DivinationReadingRepository] fake for unit tests.
 */
class FakeDivinationReadingRepository(
    initialReadings: List<DivinationReadingEntity> = emptyList()
) : DivinationReadingRepository {

    private var nextId = (initialReadings.maxOfOrNull { it.id } ?: 0L) + 1L
    private val readingsFlow = MutableStateFlow(initialReadings)

    val currentReadings: List<DivinationReadingEntity>
        get() = readingsFlow.value

    override suspend fun <T : OracleSymbol> saveReading(
        reading: DivinationReading<T>,
        seedHex: String,
        questionText: String,
        personalNote: String,
        isFavorite: Boolean
    ): Long {
        val id = nextId++
        val entity = DivinationReadingEntity(
            id = id,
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
        readingsFlow.value = listOf(entity) + readingsFlow.value
        return id
    }

    override fun getRecentReadings(system: DivinationSystem, limit: Int): Flow<List<DivinationReadingEntity>> =
        readingsFlow.map { list ->
            list.filter { it.systemType == system.name }
                .sortedByDescending { it.timestamp }
                .take(limit)
        }

    override fun getAllReadings(system: DivinationSystem): Flow<List<DivinationReadingEntity>> =
        readingsFlow.map { list ->
            list.filter { it.systemType == system.name }
                .sortedByDescending { it.timestamp }
        }

    override fun getAllReadingsAllSystems(): Flow<List<DivinationReadingEntity>> =
        readingsFlow.map { list ->
            list.sortedByDescending { it.timestamp }
        }

    override suspend fun getReadingsPaged(
        system: DivinationSystem?,
        favoritesOnly: Boolean,
        query: String,
        limit: Int,
        offset: Int
    ): List<DivinationReadingEntity> =
        filterReadings(readingsFlow.value, system, favoritesOnly, query)
            .sortedWith(compareByDescending<DivinationReadingEntity> { it.timestamp.time }.thenByDescending { it.id })
            .drop(offset.coerceAtLeast(0))
            .take(limit.coerceAtLeast(0))

    override fun observeReadingsCount(
        system: DivinationSystem?,
        favoritesOnly: Boolean,
        query: String
    ): Flow<Int> =
        readingsFlow.map { list ->
            filterReadings(list, system, favoritesOnly, query).size
        }

    override suspend fun getReadingById(id: Long): DivinationReadingEntity? =
        readingsFlow.value.firstOrNull { it.id == id }

    override fun observeReadingById(id: Long): Flow<DivinationReadingEntity?> =
        readingsFlow.map { list -> list.firstOrNull { it.id == id } }

    override suspend fun updateQuestionAndNote(
        id: Long,
        questionText: String,
        personalNote: String
    ) {
        readingsFlow.value = readingsFlow.value.map { entity ->
            if (entity.id == id) {
                entity.copy(questionText = questionText, personalNote = personalNote)
            } else {
                entity
            }
        }
    }

    override suspend fun updateFavorite(id: Long, isFavorite: Boolean) {
        readingsFlow.value = readingsFlow.value.map { entity ->
            if (entity.id == id) entity.copy(isFavorite = isFavorite) else entity
        }
    }

    override suspend fun deleteReadingById(id: Long) {
        readingsFlow.value = readingsFlow.value.filterNot { it.id == id }
    }

    override suspend fun deleteReadingsBySystem(system: DivinationSystem) {
        readingsFlow.value = readingsFlow.value.filterNot { it.systemType == system.name }
    }

    override suspend fun deleteAllReadings() {
        readingsFlow.value = emptyList()
    }

    private fun filterReadings(
        list: List<DivinationReadingEntity>,
        system: DivinationSystem?,
        favoritesOnly: Boolean,
        query: String
    ): List<DivinationReadingEntity> {
        val needle = query.trim().lowercase()
        return list.filter { entity ->
            val matchesSystem = system == null || entity.systemType == system.name
            val matchesFav = !favoritesOnly || entity.isFavorite
            val matchesQuery = needle.isEmpty() ||
                entity.questionText.lowercase().contains(needle) ||
                entity.personalNote.lowercase().contains(needle) ||
                entity.spreadId.lowercase().contains(needle) ||
                entity.drawnItemsJson.lowercase().contains(needle) ||
                entity.seedHex.lowercase().contains(needle) ||
                entity.dominantGroup.lowercase().contains(needle)
            matchesSystem && matchesFav && matchesQuery
        }
    }
}
