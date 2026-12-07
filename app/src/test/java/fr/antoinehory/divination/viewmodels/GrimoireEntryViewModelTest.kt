package fr.antoinehory.divination.viewmodels

import fr.antoinehory.divination.data.database.entity.DivinationReadingEntity
import fr.antoinehory.divination.domain.divination.model.DivinationSystem
import fr.antoinehory.divination.fakes.FakeDivinationReadingRepository
import fr.antoinehory.divination.fakes.MainDispatcherRule
import fr.antoinehory.divination.ui.divination.GrimoireEntryViewModel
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
class GrimoireEntryViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun bindsReadingEditsAndPersistsQuestionNotesAndFavorite() = runTest {
        val repo = FakeDivinationReadingRepository(
            listOf(
                DivinationReadingEntity(
                    id = 42L,
                    systemType = DivinationSystem.TAROT.name,
                    spreadId = "CROSS_FIVE",
                    allowReversals = true,
                    drawnItemsJson = "[]",
                    dominantGroup = "MAJOR",
                    fluidityLevel = "FLOWING",
                    seedHex = "DEAD",
                    timestamp = Date(1000L),
                    questionText = "Initial Q",
                    personalNote = "Initial Note",
                    isFavorite = false
                )
            )
        )
        val vm = GrimoireEntryViewModel(repo)

        assertNull(vm.uiState.value.readingId)

        vm.bindReading(42L)
        assertEquals(42L, vm.uiState.value.readingId)
        assertEquals("Initial Q", vm.uiState.value.questionInput)
        assertEquals("Initial Note", vm.uiState.value.noteInput)
        assertFalse(vm.uiState.value.isFavorite)

        vm.updateQuestion("  Refined question  ")
        vm.updateNote("  Deep reflection  ")
        assertTrue(vm.uiState.value.hasUnsavedChanges)

        vm.toggleFavorite()
        assertTrue(vm.uiState.value.isFavorite)
        assertTrue(repo.getReadingById(42L)?.isFavorite == true)
        assertEquals("  Refined question  ", vm.uiState.value.questionInput)

        vm.saveNoteAndQuestion()
        assertFalse(vm.uiState.value.hasUnsavedChanges)
        assertTrue(vm.uiState.value.justSaved)
        assertEquals("Refined question", repo.getReadingById(42L)?.questionText)
        assertEquals("Deep reflection", repo.getReadingById(42L)?.personalNote)

        vm.bindReading(null)
        assertNull(vm.uiState.value.readingId)
    }
}
