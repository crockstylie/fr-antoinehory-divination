package fr.antoinehory.divination.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import fr.antoinehory.divination.data.database.entity.UserProfileEntity
import fr.antoinehory.divination.data.model.GameType
import fr.antoinehory.divination.data.repository.DivinationReadingRepository
import fr.antoinehory.divination.data.repository.LaunchLogRepository
import fr.antoinehory.divination.data.repository.OfflineCityRepository
import fr.antoinehory.divination.data.repository.UserProfileRepository
import fr.antoinehory.divination.di.AppDispatchers
import fr.antoinehory.divination.domain.divination.astrology.OfflineCity
import fr.antoinehory.divination.domain.divination.model.DivinationSystem
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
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
    private val divinationReadingRepository: DivinationReadingRepository?,
    private val userProfileRepository: UserProfileRepository? = null,
    private val offlineCityRepository: OfflineCityRepository? = null,
    private val dispatchers: AppDispatchers? = null
) : ViewModel() {

    internal constructor(launchLogRepository: LaunchLogRepository) : this(
        launchLogRepository = launchLogRepository,
        divinationReadingRepository = null,
        userProfileRepository = null,
        offlineCityRepository = null,
        dispatchers = null
    )

    private val _showClearConfirmationDialog = MutableStateFlow(false)
    val showClearConfirmationDialog: StateFlow<Boolean> = _showClearConfirmationDialog.asStateFlow()

    private val _selectedClearTarget = MutableStateFlow<ClearStatsTarget>(ClearStatsTarget.None)
    val selectedClearTarget: StateFlow<ClearStatsTarget> = _selectedClearTarget.asStateFlow()

    private val _profiles = MutableStateFlow<List<UserProfileEntity>>(emptyList())
    val profiles: StateFlow<List<UserProfileEntity>> = _profiles.asStateFlow()

    private val _citySearchResults = MutableStateFlow<List<OfflineCity>>(emptyList())
    val citySearchResults: StateFlow<List<OfflineCity>> = _citySearchResults.asStateFlow()

    private var citySearchJob: Job? = null

    val availableGameTypes: List<GameType> = GameType.entries

    init {
        if (userProfileRepository != null) {
            viewModelScope.launch {
                userProfileRepository.getAllProfiles().collect { list ->
                    _profiles.value = list
                }
            }
        }
    }

    fun searchCities(query: String) {
        citySearchJob?.cancel()
        val repo = offlineCityRepository ?: return
        if (query.isBlank()) {
            _citySearchResults.value = emptyList()
            return
        }
        citySearchJob = viewModelScope.launch {
            val results = if (dispatchers != null) {
                withContext(dispatchers.io) { repo.searchCities(query) }
            } else {
                repo.searchCities(query)
            }
            _citySearchResults.value = results
        }
    }

    fun saveProfile(entity: UserProfileEntity) {
        val repo = userProfileRepository ?: return
        viewModelScope.launch {
            repo.saveProfile(entity)
        }
    }

    fun deleteProfile(profileId: Long) {
        val repo = userProfileRepository ?: return
        viewModelScope.launch {
            repo.deleteProfile(profileId)
        }
    }

    fun setPrimaryProfile(profileId: Long) {
        val repo = userProfileRepository ?: return
        viewModelScope.launch {
            repo.setPrimaryProfile(profileId)
        }
    }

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
                        GameType.ASTROLOGY -> divinationReadingRepository?.deleteReadingsBySystem(DivinationSystem.ASTROLOGY)
                        GameType.NUMEROLOGY -> divinationReadingRepository?.deleteReadingsBySystem(DivinationSystem.NUMEROLOGY)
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
