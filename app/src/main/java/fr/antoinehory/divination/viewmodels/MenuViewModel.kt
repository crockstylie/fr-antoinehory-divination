package fr.antoinehory.divination.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import fr.antoinehory.divination.data.model.GameType
import fr.antoinehory.divination.data.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for the main hub ([MenuScreen]), managing last-used module quick access and pinned tiles.
 */
@HiltViewModel
class MenuViewModel @Inject constructor(
    private val userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {

    val lastUsedGameType: StateFlow<GameType?> = userPreferencesRepository.lastUsedGameTypeFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    val pinnedGameTypes: StateFlow<Set<GameType>> = userPreferencesRepository.pinnedGameTypesFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptySet()
        )

    fun onModuleOpened(gameType: GameType) {
        viewModelScope.launch {
            userPreferencesRepository.setLastUsedGameType(gameType)
        }
    }

    fun onTogglePin(gameType: GameType) {
        viewModelScope.launch {
            userPreferencesRepository.togglePinnedGameType(gameType)
        }
    }
}
