package fr.antoinehory.divination.fakes

import fr.antoinehory.divination.data.database.dao.AllGameLaunchStats
import fr.antoinehory.divination.data.database.dao.GameLaunchCount
import fr.antoinehory.divination.data.database.entity.LaunchLog
import fr.antoinehory.divination.data.model.GameType
import fr.antoinehory.divination.data.repository.LaunchLogRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import java.util.Date

/**
 * In-memory [LaunchLogRepository] fake for unit tests.
 */
class FakeLaunchLogRepository(
    initialLogs: List<LaunchLog> = emptyList()
) : LaunchLogRepository {

    private var nextId = (initialLogs.maxOfOrNull { it.id } ?: 0L) + 1L
    private val logsFlow = MutableStateFlow(initialLogs)

    val currentLogs: List<LaunchLog>
        get() = logsFlow.value

    override suspend fun insertLog(gameType: GameType, result: String) {
        val log = LaunchLog(
            id = nextId++,
            gameType = gameType,
            result = result,
            timestamp = Date()
        )
        logsFlow.value = listOf(log) + logsFlow.value
    }

    override fun getAllLogs(): Flow<List<LaunchLog>> =
        logsFlow.map { it.sortedByDescending { log -> log.timestamp } }

    override fun getLogsByGameType(gameType: GameType): Flow<List<LaunchLog>> =
        logsFlow.map { list ->
            list.filter { it.gameType == gameType }.sortedByDescending { it.timestamp }
        }

    override suspend fun getLogsPaged(limit: Int, offset: Int): List<LaunchLog> =
        logsFlow.value
            .sortedWith(compareByDescending<LaunchLog> { it.timestamp.time }.thenByDescending { it.id })
            .drop(offset.coerceAtLeast(0))
            .take(limit.coerceAtLeast(0))

    override suspend fun getLogsByGameTypePaged(
        gameType: GameType,
        limit: Int,
        offset: Int
    ): List<LaunchLog> =
        logsFlow.value
            .filter { it.gameType == gameType }
            .sortedWith(compareByDescending<LaunchLog> { it.timestamp.time }.thenByDescending { it.id })
            .drop(offset.coerceAtLeast(0))
            .take(limit.coerceAtLeast(0))

    override fun observeTotalLogsCount(): Flow<Int> =
        logsFlow.map { it.size }

    override fun observeLogsCountByGameType(gameType: GameType): Flow<Int> =
        logsFlow.map { list -> list.count { it.gameType == gameType } }

    override fun getRecentLogsByGameType(gameType: GameType, count: Int): Flow<List<LaunchLog>> =
        logsFlow.map { list ->
            list.filter { it.gameType == gameType }
                .sortedByDescending { it.timestamp }
                .take(count)
        }

    override fun getLaunchCountsByGameType(gameType: GameType): Flow<List<GameLaunchCount>> =
        logsFlow.map { list ->
            list.filter { it.gameType == gameType }
                .groupBy { it.result }
                .map { (result, items) -> GameLaunchCount(result = result, count = items.size) }
        }

    override fun getAllGameLaunchCounts(): Flow<List<AllGameLaunchStats>> =
        logsFlow.map { list ->
            list.groupBy { it.gameType to it.result }
                .map { (key, items) ->
                    AllGameLaunchStats(gameType = key.first, result = key.second, count = items.size)
                }
        }

    override suspend fun deleteLogsByGameType(gameType: GameType) {
        logsFlow.value = logsFlow.value.filterNot { it.gameType == gameType }
    }

    override suspend fun deleteAllLogs() {
        logsFlow.value = emptyList()
    }
}
