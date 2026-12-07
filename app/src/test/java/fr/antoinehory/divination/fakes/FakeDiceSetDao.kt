package fr.antoinehory.divination.fakes

import fr.antoinehory.divination.data.database.dao.DiceSetDao
import fr.antoinehory.divination.data.model.DiceSet
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/**
 * In-memory [DiceSetDao] fake for ViewModel unit tests.
 */
class FakeDiceSetDao(
    initialSets: List<DiceSet> = emptyList()
) : DiceSetDao {

    private var nextId = (initialSets.maxOfOrNull { it.id } ?: 0L) + 1L
    private val setsFlow = MutableStateFlow(initialSets)

    val currentSets: List<DiceSet>
        get() = setsFlow.value

    override suspend fun insert(diceSet: DiceSet): Long {
        val assignedId = if (diceSet.id == 0L) nextId++ else diceSet.id
        val stored = diceSet.copy(id = assignedId)
        val filtered = setsFlow.value.filterNot { it.id == assignedId }
        setsFlow.value = filtered + stored
        return assignedId
    }

    override suspend fun insertAll(diceSets: List<DiceSet>) {
        diceSets.forEach { insert(it) }
    }

    override suspend fun getAllDiceSetsOnce(): List<DiceSet> =
        setsFlow.value.sortedWith(
            compareByDescending<DiceSet> { it.isFavorite }.thenBy { it.name }.thenBy { it.id }
        )

    override suspend fun deleteAllDiceSets() {
        setsFlow.value = emptyList()
    }

    override suspend fun update(diceSet: DiceSet) {
        setsFlow.value = setsFlow.value.map { if (it.id == diceSet.id) diceSet else it }
    }

    override suspend fun delete(diceSet: DiceSet) {
        deleteById(diceSet.id)
    }

    override suspend fun deleteById(setId: Long) {
        setsFlow.value = setsFlow.value.filterNot { it.id == setId }
    }

    override fun getDiceSetById(setId: Long): Flow<DiceSet?> =
        setsFlow.map { list -> list.firstOrNull { it.id == setId } }

    override suspend fun getDiceSetByIdBlocking(id: Long): DiceSet? =
        setsFlow.value.firstOrNull { it.id == id }

    override fun getAllDiceSets(): Flow<List<DiceSet>> =
        setsFlow.map { list ->
            list.sortedWith(compareByDescending<DiceSet> { it.isFavorite }.thenBy { it.name })
        }

    override fun getFavoriteDiceSets(): Flow<List<DiceSet>> =
        setsFlow.map { list ->
            list.filter { it.isFavorite }.sortedBy { it.name }
        }

    override suspend fun updateFavoriteStatus(setId: Long, isFavorite: Boolean) {
        setsFlow.value = setsFlow.value.map {
            if (it.id == setId) it.copy(isFavorite = isFavorite) else it
        }
    }
}
