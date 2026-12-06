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
import fr.antoinehory.divination.domain.usecase.PickMagicBallAnswerUseCase
import fr.antoinehory.divination.ui.common.StringProvider
import fr.antoinehory.divination.ui.screens.magicball.MagicBallUiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.random.Random

/**
 * ViewModel for the Magic 8-Ball game screen.
 */
@HiltViewModel
class MagicBallViewModel internal constructor(
    private val stringProvider: StringProvider,
    private val launchLogRepository: LaunchLogRepository,
    private val pickMagicBallAnswerUseCase: PickMagicBallAnswerUseCase,
    private val entropyCollector: EntropyCollector,
    private val predictionDelayMs: Long,
    private val randomOverride: Random?
) : ViewModel() {

    internal constructor(
        stringProvider: StringProvider,
        launchLogRepository: LaunchLogRepository,
        pickMagicBallAnswerUseCase: PickMagicBallAnswerUseCase,
        predictionDelayMs: Long,
        random: Random
    ) : this(
        stringProvider = stringProvider,
        launchLogRepository = launchLogRepository,
        pickMagicBallAnswerUseCase = pickMagicBallAnswerUseCase,
        entropyCollector = FallbackEntropyCollector(),
        predictionDelayMs = predictionDelayMs,
        randomOverride = random
    )

    @Inject
    constructor(
        stringProvider: StringProvider,
        launchLogRepository: LaunchLogRepository,
        pickMagicBallAnswerUseCase: PickMagicBallAnswerUseCase,
        entropyCollector: EntropyCollector
    ) : this(
        stringProvider = stringProvider,
        launchLogRepository = launchLogRepository,
        pickMagicBallAnswerUseCase = pickMagicBallAnswerUseCase,
        entropyCollector = entropyCollector,
        predictionDelayMs = PREDICTION_DELAY_MS,
        randomOverride = null
    )

    val possibleAnswers: List<String> by lazy {
        stringProvider.getStringArray(R.array.magic_ball_possible_answers)
    }

    private val _uiState = MutableStateFlow(
        MagicBallUiState(
            responseText = stringProvider.getString(R.string.magic_ball_initial_prompt_generic)
        )
    )
    val uiState: StateFlow<MagicBallUiState> = _uiState.asStateFlow()

    companion object {
        internal const val PREDICTION_DELAY_MS = 950L
        private const val MAX_RECENT_LOGS = 10
    }

    init {
        viewModelScope.launch {
            launchLogRepository.getRecentLogsByGameType(GameType.MAGIC_EIGHT_BALL, MAX_RECENT_LOGS)
                .collect { logs ->
                    _uiState.update { it.copy(recentLogs = logs) }
                }
        }
    }

    fun getNewPrediction(trigger: EntropyTrigger = EntropyTrigger()) {
        if (_uiState.value.isPredicting) return

        val previousResponse = _uiState.value.responseText
        val shufflingMessage = stringProvider.getString(R.string.magic_ball_shuffling_message)
        val initialMessage = stringProvider.getString(R.string.magic_ball_initial_prompt_generic)
        val defaultAnswerIfEmpty = stringProvider.getString(R.string.magic_ball_default_answer_if_empty)

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isPredicting = true,
                    responseText = shufflingMessage,
                    predictionTrigger = it.predictionTrigger + 1
                )
            }
            val seedOutcome = entropyCollector.captureSeed(trigger)
            if (predictionDelayMs > 0) {
                delay(predictionDelayMs)
            }

            val effectiveRandom = randomOverride ?: seedOutcome.random
            val newResponse = pickMagicBallAnswerUseCase(
                possibleAnswers = possibleAnswers,
                currentResponse = previousResponse,
                shufflingMessage = shufflingMessage,
                initialMessage = initialMessage,
                defaultAnswerIfEmpty = defaultAnswerIfEmpty,
                random = effectiveRandom
            )

            _uiState.update {
                it.copy(
                    isPredicting = false,
                    responseText = newResponse,
                    lastEntropySnapshot = seedOutcome.snapshot
                )
            }

            launchLogRepository.insertLog(GameType.MAGIC_EIGHT_BALL, newResponse)
        }
    }
}
