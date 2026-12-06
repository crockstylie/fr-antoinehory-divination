package fr.antoinehory.divination.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import fr.antoinehory.divination.R
import fr.antoinehory.divination.data.database.dao.DiceSetDao
import fr.antoinehory.divination.data.database.entity.LaunchLog
import fr.antoinehory.divination.data.model.DiceSet
import fr.antoinehory.divination.data.model.DiceType
import fr.antoinehory.divination.data.model.GameType
import fr.antoinehory.divination.data.repository.LaunchLogRepository
import fr.antoinehory.divination.data.repository.UserPreferencesRepository
import fr.antoinehory.divination.domain.entropy.EntropyCollector
import fr.antoinehory.divination.domain.entropy.FallbackEntropyCollector
import fr.antoinehory.divination.domain.model.EntropySnapshot
import fr.antoinehory.divination.domain.model.EntropyTrigger
import fr.antoinehory.divination.domain.usecase.RollDiceSetUseCase
import fr.antoinehory.divination.ui.common.StringProvider
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.random.Random

/**
 * Represents the result of a single die roll within a dice set.
 */
data class IndividualDiceRollResult(
    val diceType: DiceType,
    val value: Int,
    val configIndex: Int,
    val rollIndex: Int,
    val isLocked: Boolean = false
)

/**
 * ViewModel for the dice rolling screen.
 */
@HiltViewModel
class DiceRollViewModel internal constructor(
    private val stringProvider: StringProvider,
    private val launchLogRepository: LaunchLogRepository,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val diceSetDao: DiceSetDao,
    private val rollDiceSetUseCase: RollDiceSetUseCase,
    private val entropyCollector: EntropyCollector,
    private val rollAnimationDelayMs: Long,
    private val randomOverride: Random?
) : ViewModel() {

    internal constructor(
        stringProvider: StringProvider,
        launchLogRepository: LaunchLogRepository,
        userPreferencesRepository: UserPreferencesRepository,
        diceSetDao: DiceSetDao,
        rollDiceSetUseCase: RollDiceSetUseCase,
        rollAnimationDelayMs: Long,
        random: Random
    ) : this(
        stringProvider = stringProvider,
        launchLogRepository = launchLogRepository,
        userPreferencesRepository = userPreferencesRepository,
        diceSetDao = diceSetDao,
        rollDiceSetUseCase = rollDiceSetUseCase,
        entropyCollector = FallbackEntropyCollector(),
        rollAnimationDelayMs = rollAnimationDelayMs,
        randomOverride = random
    )

    @Inject
    constructor(
        stringProvider: StringProvider,
        launchLogRepository: LaunchLogRepository,
        userPreferencesRepository: UserPreferencesRepository,
        diceSetDao: DiceSetDao,
        rollDiceSetUseCase: RollDiceSetUseCase,
        entropyCollector: EntropyCollector
    ) : this(
        stringProvider = stringProvider,
        launchLogRepository = launchLogRepository,
        userPreferencesRepository = userPreferencesRepository,
        diceSetDao = diceSetDao,
        rollDiceSetUseCase = rollDiceSetUseCase,
        entropyCollector = entropyCollector,
        rollAnimationDelayMs = ROLL_ANIMATION_DELAY_MS,
        randomOverride = null
    )

    companion object {
        internal const val ROLL_ANIMATION_DELAY_MS = 220L
        private const val MAX_RECENT_LOGS = 5
    }

    private val _currentMessage = MutableStateFlow(
        stringProvider.getString(R.string.dice_initial_prompt_generic)
    )
    val currentMessage: StateFlow<String> = _currentMessage.asStateFlow()

    private val _isRolling = MutableStateFlow(false)
    val isRolling: StateFlow<Boolean> = _isRolling.asStateFlow()

    private val _activeDiceSet = MutableStateFlow<DiceSet?>(null)
    val activeDiceSet: StateFlow<DiceSet?> = _activeDiceSet.asStateFlow()

    val allDiceSets: StateFlow<List<DiceSet>> = diceSetDao.getAllDiceSets()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _diceResults = MutableStateFlow<List<IndividualDiceRollResult>>(emptyList())
    val diceResults: StateFlow<List<IndividualDiceRollResult>> = _diceResults.asStateFlow()

    val hasLockedDice: StateFlow<Boolean> = _diceResults.map { results ->
        results.any { it.isLocked }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    private val _totalRollValue = MutableStateFlow<Int?>(null)
    val totalRollValue: StateFlow<Int?> = _totalRollValue.asStateFlow()

    private val _recentLogs = MutableStateFlow<List<LaunchLog>>(emptyList())
    val recentLogs: StateFlow<List<LaunchLog>> = _recentLogs.asStateFlow()

    private val _lastEntropySnapshot = MutableStateFlow<EntropySnapshot?>(null)
    val lastEntropySnapshot: StateFlow<EntropySnapshot?> = _lastEntropySnapshot.asStateFlow()

    private val _rollTrigger = MutableStateFlow(0)
    val rollTrigger: StateFlow<Int> = _rollTrigger.asStateFlow()

    init {
        viewModelScope.launch {
            launchLogRepository.getRecentLogsByGameType(GameType.DICE_ROLL, MAX_RECENT_LOGS)
                .collect { logs ->
                    _recentLogs.value = logs
                }
        }
        viewModelScope.launch {
            userPreferencesRepository.activeDiceSetIdFlow.collectLatest { setId ->
                if (setId != null) {
                    diceSetDao.getDiceSetById(setId).collectLatest { set ->
                        _activeDiceSet.value = set
                        _diceResults.value = emptyList()
                        _totalRollValue.value = null
                        _currentMessage.value = if (set == null) {
                            stringProvider.getString(R.string.error_active_set_not_found)
                        } else {
                            stringProvider.getString(R.string.dice_prompt_with_set, set.name)
                        }
                    }
                } else {
                    _activeDiceSet.value = null
                    _diceResults.value = emptyList()
                    _totalRollValue.value = null
                    _currentMessage.value = stringProvider.getString(R.string.error_no_active_set)
                }
            }
        }
    }

    fun toggleLockState(indexInResults: Int) {
        if (indexInResults < 0 || indexInResults >= _diceResults.value.size) return

        val currentResults = _diceResults.value
        val resultToToggle = currentResults[indexInResults]
        val updatedResult = resultToToggle.copy(isLocked = !resultToToggle.isLocked)

        val newResultsList = currentResults.toMutableList()
        newResultsList[indexInResults] = updatedResult
        _diceResults.value = newResultsList
    }

    fun unlockAllDice() {
        if (_diceResults.value.any { it.isLocked }) {
            _diceResults.value = _diceResults.value.map { it.copy(isLocked = false) }
        }
    }

    fun performRoll(trigger: EntropyTrigger = EntropyTrigger()) {
        if (_isRolling.value) return

        val activeSet = _activeDiceSet.value
        if (activeSet == null || (activeSet.diceConfigs.isEmpty() && _diceResults.value.isEmpty())) {
            _currentMessage.value = stringProvider.getString(R.string.error_cannot_roll_no_set_or_config)
            return
        }

        viewModelScope.launch {
            _isRolling.value = true
            _rollTrigger.value += 1
            val previousResults = _diceResults.value
            val seedOutcome = entropyCollector.captureSeed(trigger)

            if (rollAnimationDelayMs > 0) {
                if (previousResults.isNotEmpty() && previousResults.any { !it.isLocked }) {
                    _diceResults.value = previousResults.map { if (it.isLocked) it else it.copy(value = 0) }
                    delay(rollAnimationDelayMs)
                } else if (previousResults.isEmpty()) {
                    _diceResults.value = emptyList()
                    delay(rollAnimationDelayMs)
                }
            }

            val effectiveRandom = randomOverride ?: seedOutcome.random
            val outcome = rollDiceSetUseCase(
                diceConfigs = activeSet.diceConfigs,
                previousResults = previousResults,
                random = effectiveRandom
            )

            _diceResults.value = outcome.results
            _totalRollValue.value = outcome.totalSum
            _lastEntropySnapshot.value = seedOutcome.snapshot
            _currentMessage.value = stringProvider.getString(R.string.results_for_set, activeSet.name)

            val logSummary = "Rolled ${activeSet.name}. Total: ${outcome.totalSum}.\nDetails: ${outcome.logSummaryDetails}"
            launchLogRepository.insertLog(GameType.DICE_ROLL, logSummary)

            _isRolling.value = false
        }
    }

    fun selectActiveDiceSet(diceSetId: Long) {
        if (_isRolling.value || diceSetId <= 0L || _activeDiceSet.value?.id == diceSetId) return
        viewModelScope.launch {
            userPreferencesRepository.setActiveDiceSetId(diceSetId)
        }
    }

    fun clearRoll() {
        _diceResults.value = emptyList()
        _totalRollValue.value = null
        _currentMessage.value = _activeDiceSet.value?.let {
            stringProvider.getString(R.string.dice_prompt_with_set, it.name)
        } ?: stringProvider.getString(R.string.error_no_active_set)
    }
}
