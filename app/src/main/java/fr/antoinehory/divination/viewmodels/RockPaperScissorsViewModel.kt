package fr.antoinehory.divination.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import fr.antoinehory.divination.R
import fr.antoinehory.divination.data.model.GameType
import fr.antoinehory.divination.data.repository.LaunchLogRepository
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
    private val processingDelayMs: Long,
    private val random: Random
) : ViewModel() {

    @Inject
    constructor(
        stringProvider: StringProvider,
        launchLogRepository: LaunchLogRepository,
        getRpsOutcomeUseCase: GetRpsOutcomeUseCase
    ) : this(
        stringProvider = stringProvider,
        launchLogRepository = launchLogRepository,
        getRpsOutcomeUseCase = getRpsOutcomeUseCase,
        processingDelayMs = PROCESSING_DELAY_MS,
        random = Random.Default
    )

    private val _uiState = MutableStateFlow(
        RockPaperScissorsUiState(
            currentMessage = stringProvider.getString(R.string.rps_initial_prompt_generic)
        )
    )
    val uiState: StateFlow<RockPaperScissorsUiState> = _uiState.asStateFlow()

    companion object {
        internal const val PROCESSING_DELAY_MS = 700L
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

    fun playGame() {
        if (_uiState.value.isProcessing) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isProcessing = true,
                    currentMessage = stringProvider.getString(R.string.rps_processing_message),
                    rpsOutcome = null
                )
            }
            if (processingDelayMs > 0) {
                delay(processingDelayMs)
            }

            val outcome = getRpsOutcomeUseCase(random)
            val message = when (outcome) {
                RPSOutcome.ROCK -> stringProvider.getString(R.string.rps_result_rock)
                RPSOutcome.PAPER -> stringProvider.getString(R.string.rps_result_paper)
                RPSOutcome.SCISSORS -> stringProvider.getString(R.string.rps_result_scissors)
            }

            _uiState.update {
                it.copy(
                    isProcessing = false,
                    rpsOutcome = outcome,
                    currentMessage = message
                )
            }

            launchLogRepository.insertLog(GameType.ROCK_PAPER_SCISSORS, outcome.name)
        }
    }
}
