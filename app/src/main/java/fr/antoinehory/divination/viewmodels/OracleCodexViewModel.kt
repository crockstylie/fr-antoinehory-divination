package fr.antoinehory.divination.viewmodels

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import fr.antoinehory.divination.domain.divination.codex.GetOracleCodexCatalogUseCase
import fr.antoinehory.divination.domain.divination.codex.OracleCodexCatalog
import fr.antoinehory.divination.domain.divination.model.DivinationSystem
import fr.antoinehory.divination.navigation.AppDestinations
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

/**
 * UI state for the modular encyclopedic Codex screen ([fr.antoinehory.divination.ui.divination.codex.OracleCodexScreen]).
 */
data class OracleCodexUiState(
    val catalog: OracleCodexCatalog,
    val searchQuery: String = "",
    val selectedCategoryId: String? = null,
    val selectedEntryId: String? = null,
    val isLoreExpanded: Boolean = false
)

/**
 * ViewModel powering the modular Codex screen for any [DivinationSystem].
 */
@HiltViewModel
class OracleCodexViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    getOracleCodexCatalogUseCase: GetOracleCodexCatalogUseCase
) : ViewModel() {

    private val system: DivinationSystem = savedStateHandle
        .get<String>(AppDestinations.ORACLE_CODEX_SYSTEM_ARG)
        ?.let { raw -> runCatching { DivinationSystem.valueOf(raw) }.getOrNull() }
        ?: DivinationSystem.RUNES

    private val _uiState = MutableStateFlow(
        OracleCodexUiState(catalog = getOracleCodexCatalogUseCase(system))
    )
    val uiState: StateFlow<OracleCodexUiState> = _uiState.asStateFlow()

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun onSelectCategory(categoryId: String?) {
        _uiState.update { state ->
            val next = if (state.selectedCategoryId == categoryId) null else categoryId
            state.copy(selectedCategoryId = next)
        }
    }

    fun onToggleLoreExpanded() {
        _uiState.update { it.copy(isLoreExpanded = !it.isLoreExpanded) }
    }

    fun onOpenEntry(entryId: String) {
        _uiState.update { it.copy(selectedEntryId = entryId) }
    }

    fun onDismissEntry() {
        _uiState.update { it.copy(selectedEntryId = null) }
    }
}
