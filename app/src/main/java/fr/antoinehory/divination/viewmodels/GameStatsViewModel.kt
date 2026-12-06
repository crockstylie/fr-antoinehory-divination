package fr.antoinehory.divination.viewmodels

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import fr.antoinehory.divination.R
import fr.antoinehory.divination.data.database.entity.LaunchLog
import fr.antoinehory.divination.data.model.GameType
import fr.antoinehory.divination.data.model.displayNameResourceId
import fr.antoinehory.divination.data.repository.LaunchLogRepository
import fr.antoinehory.divination.domain.divination.runes.RuneSpreadType
import fr.antoinehory.divination.domain.usecase.ComputeGameStatsUseCase
import fr.antoinehory.divination.navigation.AppDestinations
import fr.antoinehory.divination.ui.common.StringProvider
import fr.antoinehory.divination.ui.divination.runes.titleRes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Represents a single statistical item for a game result.
 */
data class StatItem(
    val gameType: GameType,
    val resultKey: String,
    val displayResult: String,
    val count: Int,
    val percentage: Float
)

/**
 * Encapsulates all data required to display game statistics on a screen.
 */
data class GameStatsData(
    val title: String,
    val totalPlays: Int,
    val statItems: List<StatItem>,
    val isEmpty: Boolean = statItems.isEmpty() && totalPlays == 0
)

/**
 * Represents the share of plays for a specific game type in the global statistics.
 */
data class GameGlobalShareEntry(
    val gameType: GameType,
    val gameDisplayName: String,
    val totalPlaysForGame: Int,
    val sharePercentage: Float
)

/**
 * ViewModel responsible for loading, processing, and providing game statistics.
 */
@HiltViewModel
class GameStatsViewModel @Inject constructor(
    private val stringProvider: StringProvider,
    private val launchLogRepository: LaunchLogRepository,
    private val computeGameStatsUseCase: ComputeGameStatsUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val specificGameType: GameType? = savedStateHandle
        .get<String>(AppDestinations.STATS_GAME_TYPE_ARG)
        ?.let { runCatching { GameType.valueOf(it) }.getOrNull() }

    private val _statsData = MutableStateFlow<GameStatsData?>(null)
    val statsData: StateFlow<GameStatsData?> = _statsData.asStateFlow()

    private val _globalGameSharesData = MutableStateFlow<List<GameGlobalShareEntry>>(emptyList())
    val globalGameSharesData: StateFlow<List<GameGlobalShareEntry>> = _globalGameSharesData.asStateFlow()

    private val _fullHistoryLogs = MutableStateFlow<List<LaunchLog>>(emptyList())
    val fullHistoryLogs: StateFlow<List<LaunchLog>> = _fullHistoryLogs.asStateFlow()

    init {
        loadStats()
    }

    private fun loadStats() {
        viewModelScope.launch {
            val screenTitle = if (specificGameType != null) {
                stringProvider.getString(
                    R.string.stats_screen_title_specific,
                    stringProvider.getString(specificGameType.displayNameResourceId)
                )
            } else {
                stringProvider.getString(R.string.stats_screen_title_global)
            }
            val unknownSetLabel = stringProvider.getString(R.string.stats_unknown_dice_set)

            launchLogRepository.getAllLogs().collectLatest { allLogs ->
                val computed = computeGameStatsUseCase(
                    allLogs = allLogs,
                    specificGameType = specificGameType,
                    unknownDiceSetLabel = unknownSetLabel
                )

                val localizedStatItems = computed.statEntries
                    .map { entry ->
                        StatItem(
                            gameType = entry.gameType,
                            resultKey = entry.resultKey,
                            displayResult = getDisplayStringForResult(entry.gameType, entry.resultKey),
                            count = entry.count,
                            percentage = entry.percentage
                        )
                    }
                    .sortedWith(compareBy({ it.gameType.name }, { -it.count }, { it.displayResult }))

                _statsData.value = GameStatsData(
                    title = screenTitle,
                    totalPlays = computed.totalPlays,
                    statItems = localizedStatItems
                )

                _globalGameSharesData.value = computed.globalShares.map { share ->
                    GameGlobalShareEntry(
                        gameType = share.gameType,
                        gameDisplayName = stringProvider.getString(share.gameType.displayNameResourceId),
                        totalPlaysForGame = share.totalPlaysForGame,
                        sharePercentage = share.sharePercentage
                    )
                }

                _fullHistoryLogs.value = computed.fullHistoryLogs
            }
        }
    }

    private fun getDisplayStringForResult(gameType: GameType, resultKey: String): String {
        return when (gameType) {
            GameType.COIN_FLIP -> when (resultKey) {
                "HEADS" -> stringProvider.getString(R.string.coin_flip_result_heads)
                "TAILS" -> stringProvider.getString(R.string.coin_flip_result_tails)
                else -> resultKey
            }
            GameType.MAGIC_EIGHT_BALL -> {
                val index = resultKey.toIntOrNull()
                if (index != null) {
                    val possibleAnswers = stringProvider.getStringArray(R.array.magic_ball_possible_answers)
                    possibleAnswers.getOrNull(index) ?: resultKey
                } else if (resultKey == "FALLBACK") {
                    val fallbackDisplay = stringProvider.getString(R.string.magic_ball_default_answer_if_empty)
                    fallbackDisplay.ifBlank { stringProvider.getString(R.string.stats_fallback_answer_display) }
                } else {
                    resultKey
                }
            }
            GameType.DICE_ROLL -> resultKey
            GameType.ROCK_PAPER_SCISSORS -> when (resultKey) {
                RPSOutcome.ROCK.name -> stringProvider.getString(R.string.rps_result_rock)
                RPSOutcome.PAPER.name -> stringProvider.getString(R.string.rps_result_paper)
                RPSOutcome.SCISSORS.name -> stringProvider.getString(R.string.rps_result_scissors)
                else -> resultKey
            }
            GameType.RUNES -> {
                val spread = RuneSpreadType.fromId(resultKey)
                if (spread != null) {
                    stringProvider.getString(spread.titleRes)
                } else {
                    resultKey
                }
            }
        }
    }
}
