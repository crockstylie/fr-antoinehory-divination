package fr.antoinehory.divination.viewmodels

import fr.antoinehory.divination.data.database.entity.DivinationReadingEntity
import fr.antoinehory.divination.di.AppDispatchers
import fr.antoinehory.divination.domain.divination.model.DivinationSystem
import fr.antoinehory.divination.fakes.FakeDivinationReadingRepository
import fr.antoinehory.divination.fakes.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.util.Date

@OptIn(ExperimentalCoroutinesApi::class)
class OracleJournalViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private fun testDispatchers(): AppDispatchers {
        val d = mainDispatcherRule.testDispatcher
        return AppDispatchers(io = d, default = d, main = d)
    }

    private fun sampleReading(
        id: Long,
        system: DivinationSystem = DivinationSystem.RUNES,
        question: String = "",
        note: String = "",
        isFavorite: Boolean = false,
        timestampMs: Long = id * 1000L
    ) = DivinationReadingEntity(
        id = id,
        systemType = system.name,
        spreadId = if (system == DivinationSystem.TAROT) "THREE_CARDS" else "DAILY_ONE",
        allowReversals = true,
        drawnItemsJson = "[]",
        dominantGroup = "FREYR",
        fluidityLevel = "FLOWING",
        seedHex = "SEED$id",
        timestamp = Date(timestampMs),
        questionText = question,
        personalNote = note,
        isFavorite = isFavorite
    )

    @Test
    fun paginatesReadingsAndLoadsMoreCleanly() = runTest {
        val readings = (1L..25L).map { idx -> sampleReading(id = idx) }
        val repo = FakeDivinationReadingRepository(readings)
        val vm = OracleJournalViewModel(repo, testDispatchers())

        val initial = vm.uiState.value
        assertFalse(initial.isLoading)
        assertEquals(25, initial.totalMatchingCount)
        assertEquals(OracleJournalViewModel.PAGE_SIZE, initial.readings.size)
        assertTrue(initial.hasMore)

        vm.loadMore()

        val afterMore = vm.uiState.value
        assertEquals(25, afterMore.readings.size)
        assertFalse(afterMore.hasMore)
    }

    @Test
    fun filtersBySystemFavoritesAndSearchQuery() = runTest {
        val repo = FakeDivinationReadingRepository(
            listOf(
                sampleReading(1L, DivinationSystem.RUNES, question = "Work change", isFavorite = true),
                sampleReading(2L, DivinationSystem.TAROT, note = "Clarified career path", isFavorite = false),
                sampleReading(3L, DivinationSystem.TAROT, question = "Travel", isFavorite = true)
            )
        )
        val vm = OracleJournalViewModel(repo, testDispatchers())

        vm.selectSystem(DivinationSystem.TAROT)
        assertEquals(2, vm.uiState.value.readings.size)
        assertEquals(DivinationSystem.TAROT, vm.uiState.value.selectedSystem)

        vm.toggleFavoritesOnly()
        assertEquals(1, vm.uiState.value.readings.size)
        assertEquals(3L, vm.uiState.value.readings.first().id)

        vm.toggleFavoritesOnly()
        vm.selectSystem(null)
        vm.updateSearchQuery("career")
        assertEquals(1, vm.uiState.value.readings.size)
        assertEquals(2L, vm.uiState.value.readings.first().id)
    }

    @Test
    fun togglesFavoriteAndDeletesWithConfirmation() = runTest {
        val first = sampleReading(10L, isFavorite = false)
        val second = sampleReading(11L, isFavorite = true)
        val repo = FakeDivinationReadingRepository(listOf(first, second))
        val vm = OracleJournalViewModel(repo, testDispatchers())

        vm.toggleFavorite(first)
        assertTrue(repo.getReadingById(10L)?.isFavorite == true)

        vm.toggleFavoritesOnly()
        assertEquals(2, vm.uiState.value.readings.size)

        vm.toggleFavorite(second.copy(isFavorite = true))
        assertEquals(1, vm.uiState.value.readings.size)
        assertFalse(repo.getReadingById(11L)?.isFavorite == true)

        vm.requestDeleteReading(vm.uiState.value.readings.first())
        assertEquals(10L, vm.uiState.value.pendingDeleteReading?.id)

        vm.confirmDeleteReading()
        assertNull(vm.uiState.value.pendingDeleteReading)
        assertNull(repo.getReadingById(10L))
    }
}
