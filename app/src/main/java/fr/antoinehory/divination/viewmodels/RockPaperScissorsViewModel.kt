package fr.antoinehory.divination.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import fr.antoinehory.divination.R
import fr.antoinehory.divination.data.model.GameType
import fr.antoinehory.divination.data.repository.LaunchLogRepository
import fr.antoinehory.divination.domain.entropy.EntropyCollector
import fr.antoinehory.divination.domain.entropy.FallbackEntropyCollector
import fr.antoinehory.divination.domain.model.EntropyTrigger
import fr.antoinehory.divination.domain.usecase.GetRpsOutcomeUseCase
import fr.antoinehory.divination.ui.common.StringProvider
import fr.antoinehory.divination.ui.screens.rps.RockPaperScissorsUiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.random.Random

/**
 * Represents the possible outcomes of a Rock-Paper-Scissors game.
 */
enum class RPSOutcome { ROCK, PAPER, SCISSORS }

/**
 * ViewModel for the Rock-Paper-Scissors game screen.
 */
@HiltViewModel
class RockPaperScissorsViewModel internal constructor(
    private val stringProvider: StringProvider,
    private val launchLogRepository: LaunchLogRepository,
    private val getRpsOutcomeUseCase: GetRpsOutcomeUseCase,
    private val entropyCollector: EntropyCollector,
    private val processingDelayMs: Long,
    private val randomOverride: Random?
) : ViewModel() {

    internal constructor(
        stringProvider: StringProvider,
        launchLogRepository: LaunchLogRepository,
        getRpsOutcomeUseCase: GetRpsOutcomeUseCase,
        processingDelayMs: Long,
        random: Random
    ) : this(
        stringProvider = stringProvider,
        launchLogRepository = launchLogRepository,
        getRpsOutcomeUseCase = getRpsOutcomeUseCase,
        entropyCollector = FallbackEntropyCollector(),
        processingDelayMs = processingDelayMs,
        randomOverride = random
    )

    @Inject
    constructor(
        stringProvider: StringProvider,
        launchLogRepository: LaunchLogRepository,
        getRpsOutcomeUseCase: GetRpsOutcomeUseCase,
        entropyCollector: EntropyCollector
    ) : this(
        stringProvider = stringProvider,
        launchLogRepository = launchLogRepository,
        getRpsOutcomeUseCase = getRpsOutcomeUseCase,
        entropyCollector = entropyCollector,
        processingDelayMs = PROCESSING_DELAY_MS,
        randomOverride = null
    )

    private val _uiState = MutableStateFlow(
        RockPaperScissorsUiState(
            currentMessage = stringProvider.getString(R.string.rps_initial_prompt_generic)
        )
    )
    val uiState: StateFlow<RockPaperScissorsUiState> = _uiState.asStateFlow()

    companion object {
        internal const val PROCESSING_DELAY_MS = 650L
        private const val MAX_RECENT_LOGS = 10
    }

    init {
        viewModelScope.launch {
            launchLogRepository.getRecentLogsByGameType(GameType.ROCK_PAPER_SCISSORS, MAX_RECENT_LOGS)
                .collect { logs ->
                    _uiState.update { it.copy(recentLogs = logs) }
                }
        }
    }

    fun playGame(trigger: EntropyTrigger = EntropyTrigger()) {
        if (_uiState.value.isProcessing) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isProcessing = true,
                    currentMessage = stringProvider.getString(R.string.rps_processing_message),
                    rpsOutcome = null,
                    playTrigger = it.playTrigger + 1
                )
            }
            val seedOutcome = entropyCollector.captureSeed(trigger)
            if (processingDelayMs > 0) {
                delay(processingDelayMs)
            }

            val effectiveRandom = randomOverride ?: seedOutcome.random
            val outcome = getRpsOutcomeUseCase(effectiveRandom)
            val message = when (outcome) {
                RPSOutcome.ROCK -> stringProvider.getString(R.string.rps_result_rock)
                RPSOutcome.PAPER -> stringProvider.getString(R.string.rps_result_paper)
                RPSOutcome.SCISSORS -> stringProvider.getString(R.string.rps_result_scissors)
            }

            _uiState.update {
                it.copy(
                    isProcessing = false,
                    rpsOutcome = outcome,
                    currentMessage = message,
                    lastEntropySnapshot = seedOutcome.snapshot
                )
            }

            launchLogRepository.insertLog(GameType.ROCK_PAPER_SCISSORS, outcome.name)
        }
    }
}
