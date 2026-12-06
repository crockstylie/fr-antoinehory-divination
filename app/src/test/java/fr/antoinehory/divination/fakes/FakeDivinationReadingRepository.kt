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
        seedHex: String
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
            timestamp = Date()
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

    override suspend fun getReadingById(id: Long): DivinationReadingEntity? =
        readingsFlow.value.firstOrNull { it.id == id }

    override suspend fun deleteReadingsBySystem(system: DivinationSystem) {
        readingsFlow.value = readingsFlow.value.filterNot { it.systemType == system.name }
    }

    override suspend fun deleteAllReadings() {
        readingsFlow.value = emptyList()
    }
}
