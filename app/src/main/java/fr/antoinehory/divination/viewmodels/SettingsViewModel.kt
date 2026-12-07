package fr.antoinehory.divination.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import fr.antoinehory.divination.data.model.GameType
import fr.antoinehory.divination.data.repository.DivinationReadingRepository
import fr.antoinehory.divination.data.repository.LaunchLogRepository
import fr.antoinehory.divination.domain.divination.model.DivinationSystem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Unambiguous target for clearing statistics on [SettingsScreen].
 */
sealed interface ClearStatsTarget {
    data object None : ClearStatsTarget
    data object AllGames : ClearStatsTarget
    data class SpecificGame(val gameType: GameType) : ClearStatsTarget
}

/**
 * ViewModel for the settings screen.
 */
@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val launchLogRepository: LaunchLogRepository,
    private val divinationReadingRepository: DivinationReadingRepository?
) : ViewModel() {

    internal constructor(launchLogRepository: LaunchLogRepository) : this(
        launchLogRepository = launchLogRepository,
        divinationReadingRepository = null
    )

    private val _showClearConfirmationDialog = MutableStateFlow(false)
    val showClearConfirmationDialog: StateFlow<Boolean> = _showClearConfirmationDialog.asStateFlow()

    private val _selectedClearTarget = MutableStateFlow<ClearStatsTarget>(ClearStatsTarget.None)
    val selectedClearTarget: StateFlow<ClearStatsTarget> = _selectedClearTarget.asStateFlow()

    val availableGameTypes: List<GameType> = GameType.entries

    fun onClearTargetSelected(target: ClearStatsTarget) {
        _selectedClearTarget.value = target
    }

    fun onClearSelectedStatsClicked() {
        if (_selectedClearTarget.value != ClearStatsTarget.None) {
            _showClearConfirmationDialog.value = true
        }
    }

    fun onConfirmClearSelectedStats() {
        val target = _selectedClearTarget.value
        _showClearConfirmationDialog.value = false
        _selectedClearTarget.value = ClearStatsTarget.None

        viewModelScope.launch {
            when (target) {
                ClearStatsTarget.None -> Unit
                ClearStatsTarget.AllGames -> {
                    launchLogRepository.deleteAllLogs()
                    divinationReadingRepository?.deleteAllReadings()
                }
                is ClearStatsTarget.SpecificGame -> {
                    launchLogRepository.deleteLogsByGameType(target.gameType)
                    when (target.gameType) {
                        GameType.RUNES -> divinationReadingRepository?.deleteReadingsBySystem(DivinationSystem.RUNES)
                        GameType.TAROT -> divinationReadingRepository?.deleteReadingsBySystem(DivinationSystem.TAROT)
                        GameType.YIJING -> divinationReadingRepository?.deleteReadingsBySystem(DivinationSystem.YIJING)
                        GameType.LITHOMANCY -> divinationReadingRepository?.deleteReadingsBySystem(DivinationSystem.LITHOMANCY)
                        GameType.CHARM_CASTING -> divinationReadingRepository?.deleteReadingsBySystem(DivinationSystem.CHARM_CASTING)
                        GameType.CONCHYOMANCY -> divinationReadingRepository?.deleteReadingsBySystem(DivinationSystem.CONCHYOMANCY)
                        GameType.ASTRAGALOMANCY -> divinationReadingRepository?.deleteReadingsBySystem(DivinationSystem.ASTRAGALOMANCY)
                        GameType.KAU_CIM -> divinationReadingRepository?.deleteReadingsBySystem(DivinationSystem.KAU_CIM)
                        else -> Unit
                    }
                }
            }
        }
    }

    fun onDismissClearConfirmationDialog() {
        _showClearConfirmationDialog.value = false
    }
}
