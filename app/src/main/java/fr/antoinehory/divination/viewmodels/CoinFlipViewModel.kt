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
import fr.antoinehory.divination.domain.usecase.GetCoinFlipResultUseCase
import fr.antoinehory.divination.ui.common.StringProvider
import fr.antoinehory.divination.ui.screens.coinflip.CoinFlipUiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.random.Random

/**
 * ViewModel for the Coin Flip game screen.
 */
@HiltViewModel
class CoinFlipViewModel internal constructor(
    private val stringProvider: StringProvider,
    private val launchLogRepository: LaunchLogRepository,
    private val getCoinFlipResultUseCase: GetCoinFlipResultUseCase,
    private val entropyCollector: EntropyCollector,
    private val flipAnimationDelayMs: Long,
    private val randomOverride: Random?
) : ViewModel() {

    internal constructor(
        stringProvider: StringProvider,
        launchLogRepository: LaunchLogRepository,
        getCoinFlipResultUseCase: GetCoinFlipResultUseCase,
        flipAnimationDelayMs: Long,
        random: Random
    ) : this(
        stringProvider = stringProvider,
        launchLogRepository = launchLogRepository,
        getCoinFlipResultUseCase = getCoinFlipResultUseCase,
        entropyCollector = FallbackEntropyCollector(),
        flipAnimationDelayMs = flipAnimationDelayMs,
        randomOverride = random
    )

    @Inject
    constructor(
        stringProvider: StringProvider,
        launchLogRepository: LaunchLogRepository,
        getCoinFlipResultUseCase: GetCoinFlipResultUseCase,
        entropyCollector: EntropyCollector
    ) : this(
        stringProvider = stringProvider,
        launchLogRepository = launchLogRepository,
        getCoinFlipResultUseCase = getCoinFlipResultUseCase,
        entropyCollector = entropyCollector,
        flipAnimationDelayMs = FLIP_ANIMATION_DELAY_MS,
        randomOverride = null
    )

    private val _uiState = MutableStateFlow(
        CoinFlipUiState(message = stringProvider.getString(R.string.coin_flip_initial_prompt_generic))
    )
    val uiState: StateFlow<CoinFlipUiState> = _uiState.asStateFlow()

    companion object {
        internal const val FLIP_ANIMATION_DELAY_MS = 900L
        private const val MAX_RECENT_LOGS = 10
    }

    init {
        viewModelScope.launch {
            launchLogRepository.getRecentLogsByGameType(GameType.COIN_FLIP, MAX_RECENT_LOGS)
                .collect { logs ->
                    _uiState.update { it.copy(recentLogs = logs) }
                }
        }
    }

    fun performCoinFlip(trigger: EntropyTrigger = EntropyTrigger()) {
        if (_uiState.value.isFlipping) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isFlipping = true,
                    message = stringProvider.getString(R.string.coin_flip_flipping_message),
                    flipTrigger = it.flipTrigger + 1
                )
            }

            val seedOutcome = entropyCollector.captureSeed(trigger)
            if (flipAnimationDelayMs > 0) {
                delay(flipAnimationDelayMs)
            }
            val effectiveRandom = randomOverride ?: seedOutcome.random
            val resultFace = getCoinFlipResultUseCase(effectiveRandom)
            val resultMessage = if (resultFace == CoinFace.HEADS) {
                stringProvider.getString(R.string.coin_flip_result_heads)
            } else {
                stringProvider.getString(R.string.coin_flip_result_tails)
            }

            _uiState.update {
                it.copy(
                    isFlipping = false,
                    coinFace = resultFace,
                    message = resultMessage,
                    lastEntropySnapshot = seedOutcome.snapshot
                )
            }

            launchLogRepository.insertLog(
                gameType = GameType.COIN_FLIP,
                result = resultFace.name
            )
        }
    }
}

/**
 * Represents the possible faces of a coin.
 */
enum class CoinFace {
    HEADS,
    TAILS
}
