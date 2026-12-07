package fr.antoinehory.divination.domain.usecase

import fr.antoinehory.divination.data.database.entity.LaunchLog
import fr.antoinehory.divination.data.model.GameType
import javax.inject.Inject

/**
 * Raw aggregated statistic entry before localization.
 */
data class RawStatEntry(
    val gameType: GameType,
    val resultKey: String,
    val count: Int,
    val percentage: Float
)

/**
 * Raw global share entry before localization.
 */
data class RawGlobalShareEntry(
    val gameType: GameType,
    val totalPlaysForGame: Int,
    val sharePercentage: Float
)

/**
 * Result of computing game statistics from launch logs.
 */
data class ComputedStats(
    val totalPlays: Int,
    val statEntries: List<RawStatEntry>,
    val globalShares: List<RawGlobalShareEntry>,
    val fullHistoryLogs: List<LaunchLog>
)

/**
 * Pure domain use case that aggregates launch logs into statistics and global distributions.
 */
class ComputeGameStatsUseCase @Inject constructor() {

    private val diceSetNameRegex = Regex("Rolled\\s(.*?)(?:\\.\\sTotal:|\\sTotal:)")

    operator fun invoke(
        allLogs: List<LaunchLog>,
        specificGameType: GameType?,
        unknownDiceSetLabel: String
    ): ComputedStats {
        val relevantLogs = if (specificGameType != null) {
            allLogs.filter { it.gameType == specificGameType }
        } else {
            allLogs
        }

        val statEntries = mutableListOf<RawStatEntry>()
        val groupedByGameType = relevantLogs.groupBy { it.gameType }

        groupedByGameType.forEach { (gameType, logsForGameType) ->
            val totalForGame = logsForGameType.size
            if (gameType == GameType.DICE_ROLL) {
                val diceSetCounts = mutableMapOf<String, Int>()
                logsForGameType.forEach { log ->
                    val match = diceSetNameRegex.find(log.result)
                    val setName = match?.groups?.get(1)?.value?.trim()
                        ?.takeIf { it.isNotEmpty() }
                        ?: unknownDiceSetLabel
                    diceSetCounts[setName] = (diceSetCounts[setName] ?: 0) + 1
                }
                diceSetCounts.forEach { (setName, count) ->
                    val percentage = if (totalForGame > 0) (count.toFloat() / totalForGame.toFloat()) * 100f else 0f
                    statEntries.add(
                        RawStatEntry(
                            gameType = GameType.DICE_ROLL,
                            resultKey = setName,
                            count = count,
                            percentage = percentage
                        )
                    )
                }
            } else if (
                gameType == GameType.RUNES ||
                gameType == GameType.TAROT ||
                gameType == GameType.YIJING ||
                gameType == GameType.LITHOMANCY ||
                gameType == GameType.CHARM_CASTING ||
                gameType == GameType.CONCHYOMANCY ||
                gameType == GameType.ASTRAGALOMANCY ||
                gameType == GameType.KAU_CIM ||
                gameType == GameType.ASTROLOGY ||
                gameType == GameType.NUMEROLOGY
            ) {
                val spreadCounts = mutableMapOf<String, Int>()
                logsForGameType.forEach { log ->
                    val spreadKey = log.result.substringBefore(':').trim().ifEmpty { log.result }
                    spreadCounts[spreadKey] = (spreadCounts[spreadKey] ?: 0) + 1
                }
                spreadCounts.forEach { (spreadKey, count) ->
                    val percentage = if (totalForGame > 0) (count.toFloat() / totalForGame.toFloat()) * 100f else 0f
                    statEntries.add(
                        RawStatEntry(
                            gameType = gameType,
                            resultKey = spreadKey,
                            count = count,
                            percentage = percentage
                        )
                    )
                }
            } else {
                logsForGameType.groupBy { it.result }.forEach { (resultKey, matchingLogs) ->
                    val count = matchingLogs.size
                    val percentage = if (totalForGame > 0) (count.toFloat() / totalForGame.toFloat()) * 100f else 0f
                    statEntries.add(
                        RawStatEntry(
                            gameType = gameType,
                            resultKey = resultKey,
                            count = count,
                            percentage = percentage
                        )
                    )
                }
            }
        }

        val globalShares = if (specificGameType == null && allLogs.isNotEmpty()) {
            val grandTotal = allLogs.size.toFloat()
            allLogs.groupBy { it.gameType }
                .map { (gameType, logsForGame) ->
                    RawGlobalShareEntry(
                        gameType = gameType,
                        totalPlaysForGame = logsForGame.size,
                        sharePercentage = (logsForGame.size.toFloat() / grandTotal) * 100f
                    )
                }
                .sortedByDescending { it.sharePercentage }
        } else {
            emptyList()
        }

        val fullHistoryLogs = if (specificGameType != null) {
            relevantLogs.sortedByDescending { it.timestamp }
        } else {
            emptyList()
        }

        return ComputedStats(
            totalPlays = relevantLogs.size,
            statEntries = statEntries,
            globalShares = globalShares,
            fullHistoryLogs = fullHistoryLogs
        )
    }
}
