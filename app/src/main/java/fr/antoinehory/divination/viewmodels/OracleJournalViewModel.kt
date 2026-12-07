package fr.antoinehory.divination.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import fr.antoinehory.divination.data.database.entity.DivinationReadingEntity
import fr.antoinehory.divination.data.repository.DivinationReadingRepository
import fr.antoinehory.divination.di.AppDispatchers
import fr.antoinehory.divination.domain.divination.model.DivinationSystem
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * UI state for the unified, paginated Oracle Journal screen (Lot R1.2).
 */
data class OracleJournalUiState(
    val readings: List<DivinationReadingEntity> = emptyList(),
    val totalMatchingCount: Int = 0,
    val selectedSystem: DivinationSystem? = null,
    val favoritesOnly: Boolean = false,
    val searchQuery: String = "",
    val isLoading: Boolean = true,
    val isLoadingMore: Boolean = false,
    val hasMore: Boolean = false,
    val pendingDeleteReading: DivinationReadingEntity? = null
)

private data class JournalQueryParams(
    val system: DivinationSystem? = null,
    val favoritesOnly: Boolean = false,
    val query: String = ""
)

/**
 * ViewModel powering the unified [fr.antoinehory.divination.ui.screens.OracleJournalScreen]
 * with SQLite LIMIT/OFFSET pagination, live Room count observation, filtering, search,
 * favorite toggling, and deletion.
 */
@HiltViewModel
@OptIn(ExperimentalCoroutinesApi::class)
class OracleJournalViewModel @Inject constructor(
    private val divinationReadingRepository: DivinationReadingRepository,
    private val dispatchers: AppDispatchers = AppDispatchers()
) : ViewModel() {

    companion object {
        const val PAGE_SIZE = 20
    }

    private val queryParams = MutableStateFlow(JournalQueryParams())
    private val _uiState = MutableStateFlow(OracleJournalUiState())
    val uiState: StateFlow<OracleJournalUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        viewModelScope.launch {
            queryParams
                .flatMapLatest { params ->
                    divinationReadingRepository.observeReadingsCount(
                        system = params.system,
                        favoritesOnly = params.favoritesOnly,
                        query = params.query
                    )
                }
                .collect { count ->
                    _uiState.update { state ->
                        state.copy(
                            totalMatchingCount = count,
                            hasMore = state.readings.size < count
                        )
                    }
                }
        }
        reloadFromStart(targetCount = PAGE_SIZE)
    }

    fun selectSystem(system: DivinationSystem?) {
        val next = if (_uiState.value.selectedSystem == system) null else system
        if (next == queryParams.value.system) return
        _uiState.update { it.copy(selectedSystem = next, isLoading = true) }
        queryParams.update { it.copy(system = next) }
        reloadFromStart(targetCount = PAGE_SIZE)
    }

    fun toggleFavoritesOnly() {
        val next = !queryParams.value.favoritesOnly
        _uiState.update { it.copy(favoritesOnly = next, isLoading = true) }
        queryParams.update { it.copy(favoritesOnly = next) }
        reloadFromStart(targetCount = PAGE_SIZE)
    }

    fun updateSearchQuery(query: String) {
        if (query == queryParams.value.query) return
        _uiState.update { it.copy(searchQuery = query, isLoading = true) }
        queryParams.update { it.copy(query = query) }
        reloadFromStart(targetCount = PAGE_SIZE)
    }

    fun refresh() {
        val loadedCount = _uiState.value.readings.size.coerceAtLeast(PAGE_SIZE)
        reloadFromStart(targetCount = loadedCount)
    }

    fun loadMore() {
        val current = _uiState.value
        if (current.isLoading || current.isLoadingMore || !current.hasMore) return

        val params = queryParams.value
        val offset = current.readings.size
        _uiState.update { it.copy(isLoadingMore = true) }

        viewModelScope.launch {
            val nextPage = withContext(dispatchers.io) {
                divinationReadingRepository.getReadingsPaged(
                    system = params.system,
                    favoritesOnly = params.favoritesOnly,
                    query = params.query,
                    limit = PAGE_SIZE,
                    offset = offset
                )
            }
            if (params != queryParams.value) {
                _uiState.update { it.copy(isLoadingMore = false) }
                return@launch
            }
            _uiState.update { state ->
                val merged = (state.readings + nextPage).distinctBy { it.id }
                state.copy(
                    readings = merged,
                    isLoadingMore = false,
                    hasMore = merged.size < state.totalMatchingCount && nextPage.isNotEmpty()
                )
            }
        }
    }

    fun toggleFavorite(reading: DivinationReadingEntity) {
        val nextFavorite = !reading.isFavorite
        _uiState.update { state ->
            val updatedList = if (state.favoritesOnly && !nextFavorite) {
                state.readings.filterNot { it.id == reading.id }
            } else {
                state.readings.map {
                    if (it.id == reading.id) it.copy(isFavorite = nextFavorite) else it
                }
            }
            state.copy(readings = updatedList)
        }
        viewModelScope.launch(dispatchers.io) {
            divinationReadingRepository.updateFavorite(id = reading.id, isFavorite = nextFavorite)
        }
    }

    fun requestDeleteReading(reading: DivinationReadingEntity) {
        _uiState.update { it.copy(pendingDeleteReading = reading) }
    }

    fun dismissDeleteDialog() {
        _uiState.update { it.copy(pendingDeleteReading = null) }
    }

    fun confirmDeleteReading() {
        val target = _uiState.value.pendingDeleteReading ?: return
        _uiState.update { state ->
            state.copy(
                pendingDeleteReading = null,
                readings = state.readings.filterNot { it.id == target.id }
            )
        }
        viewModelScope.launch(dispatchers.io) {
            divinationReadingRepository.deleteReadingById(target.id)
        }
    }

    private fun reloadFromStart(targetCount: Int) {
        loadJob?.cancel()
        val params = queryParams.value
        loadJob = viewModelScope.launch {
            val page = withContext(dispatchers.io) {
                divinationReadingRepository.getReadingsPaged(
                    system = params.system,
                    favoritesOnly = params.favoritesOnly,
                    query = params.query,
                    limit = targetCount,
                    offset = 0
                )
            }
            if (params != queryParams.value) return@launch
            _uiState.update { state ->
                state.copy(
                    readings = page,
                    isLoading = false,
                    isLoadingMore = false,
                    hasMore = page.size < state.totalMatchingCount
                )
            }
        }
    }
}
