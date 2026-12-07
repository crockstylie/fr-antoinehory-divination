package fr.antoinehory.divination.ui.divination

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import fr.antoinehory.divination.data.repository.DivinationReadingRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * UI state for editing the Personal Grimoire fields (question, personal note, favorite flag)
 * attached to a persisted [fr.antoinehory.divination.data.database.entity.DivinationReadingEntity].
 */
data class GrimoireEntryUiState(
    val readingId: Long? = null,
    val questionInput: String = "",
    val noteInput: String = "",
    val isFavorite: Boolean = false,
    val hasUnsavedChanges: Boolean = false,
    val justSaved: Boolean = false
)

/**
 * Shared ViewModel managing Grimoire edits on any completed or replayed reading.
 */
@HiltViewModel
@OptIn(ExperimentalCoroutinesApi::class)
class GrimoireEntryViewModel @Inject constructor(
    private val divinationReadingRepository: DivinationReadingRepository
) : ViewModel() {

    private val activeReadingId = MutableStateFlow<Long?>(null)
    private var lastObservedReadingId: Long? = null

    private val _uiState = MutableStateFlow(GrimoireEntryUiState())
    val uiState: StateFlow<GrimoireEntryUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            activeReadingId
                .flatMapLatest { id ->
                    if (id == null || id <= 0L) {
                        flowOf(null)
                    } else {
                        divinationReadingRepository.observeReadingById(id)
                    }
                }
                .collect { entity ->
                    if (entity == null) {
                        lastObservedReadingId = null
                        _uiState.value = GrimoireEntryUiState()
                    } else if (entity.id != lastObservedReadingId) {
                        lastObservedReadingId = entity.id
                        _uiState.value = GrimoireEntryUiState(
                            readingId = entity.id,
                            questionInput = entity.questionText,
                            noteInput = entity.personalNote,
                            isFavorite = entity.isFavorite,
                            hasUnsavedChanges = false,
                            justSaved = false
                        )
                    } else {
                        _uiState.update { current ->
                            if (current.hasUnsavedChanges) {
                                current.copy(isFavorite = entity.isFavorite)
                            } else {
                                current.copy(
                                    questionInput = entity.questionText,
                                    noteInput = entity.personalNote,
                                    isFavorite = entity.isFavorite
                                )
                            }
                        }
                    }
                }
        }
    }

    fun bindReading(readingId: Long?) {
        val normalized = readingId?.takeIf { it > 0L }
        if (activeReadingId.value == normalized) return
        activeReadingId.value = normalized
    }

    fun updateQuestion(question: String) {
        _uiState.update { current ->
            if (current.readingId == null) current
            else current.copy(
                questionInput = question,
                hasUnsavedChanges = true,
                justSaved = false
            )
        }
    }

    fun updateNote(note: String) {
        _uiState.update { current ->
            if (current.readingId == null) current
            else current.copy(
                noteInput = note,
                hasUnsavedChanges = true,
                justSaved = false
            )
        }
    }

    fun saveNoteAndQuestion() {
        val current = _uiState.value
        val id = current.readingId ?: return
        val trimmedQuestion = current.questionInput.trim()
        val trimmedNote = current.noteInput.trim()
        viewModelScope.launch {
            divinationReadingRepository.updateQuestionAndNote(
                id = id,
                questionText = trimmedQuestion,
                personalNote = trimmedNote
            )
            _uiState.update {
                it.copy(
                    questionInput = trimmedQuestion,
                    noteInput = trimmedNote,
                    hasUnsavedChanges = false,
                    justSaved = true
                )
            }
        }
    }

    fun toggleFavorite() {
        val current = _uiState.value
        val id = current.readingId ?: return
        val nextFavorite = !current.isFavorite
        _uiState.update { it.copy(isFavorite = nextFavorite) }
        viewModelScope.launch {
            divinationReadingRepository.updateFavorite(id = id, isFavorite = nextFavorite)
        }
    }
}
