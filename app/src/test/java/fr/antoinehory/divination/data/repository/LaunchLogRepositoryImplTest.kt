package fr.antoinehory.divination.data.repository

import fr.antoinehory.divination.data.database.dao.AllGameLaunchStats
import fr.antoinehory.divination.data.database.dao.GameLaunchCount
import fr.antoinehory.divination.data.database.dao.LaunchLogDao
import fr.antoinehory.divination.data.database.entity.LaunchLog
import fr.antoinehory.divination.data.model.GameType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LaunchLogRepositoryImplTest {

    private class FakeLaunchLogDao : LaunchLogDao {
        private var nextId = 1L
        private val logs = MutableStateFlow<List<LaunchLog>>(emptyList())

        override suspend fun insertLog(log: LaunchLog) {
            val assignedId = if (log.id == 0L) nextId++ else log.id
            logs.value = listOf(log.copy(id = assignedId)) + logs.value.filterNot { it.id == assignedId }
        }

        override suspend fun insertLogs(logs: List<LaunchLog>) {
            logs.forEach { insertLog(it) }
        }

        override fun getAllLogs(): Flow<List<LaunchLog>> = logs

        override suspend fun getAllLogsOnce(): List<LaunchLog> =
            logs.value.sortedWith(compareByDescending<LaunchLog> { it.timestamp.time }.thenByDescending { it.id })

        override suspend fun getLogsPaged(limit: Int, offset: Int): List<LaunchLog> =
            getAllLogsOnce().drop(offset.coerceAtLeast(0)).take(limit.coerceAtLeast(0))

        override suspend fun getLogsByGameTypePaged(
            gameType: GameType,
            limit: Int,
            offset: Int
        ): List<LaunchLog> =
            getAllLogsOnce()
                .filter { it.gameType == gameType }
                .drop(offset.coerceAtLeast(0))
                .take(limit.coerceAtLeast(0))

        override fun observeTotalLogsCount(): Flow<Int> = logs.map { it.size }

        override fun observeLogsCountByGameType(gameType: GameType): Flow<Int> =
            logs.map { list -> list.count { it.gameType == gameType } }

        override fun getLogsByGameType(gameType: GameType): Flow<List<LaunchLog>> =
            logs.map { list -> list.filter { it.gameType == gameType } }

        override fun getRecentLogsByGameType(gameType: GameType, count: Int): Flow<List<LaunchLog>> =
            logs.map { list -> list.filter { it.gameType == gameType }.take(count) }

        override fun getLaunchCountsByGameType(gameType: GameType): Flow<List<GameLaunchCount>> =
            logs.map { list ->
                list.filter { it.gameType == gameType }
                    .groupBy { it.result }
                    .map { (res, items) -> GameLaunchCount(res, items.size) }
            }

        override fun getAllGameLaunchCounts(): Flow<List<AllGameLaunchStats>> =
            logs.map { list ->
                list.groupBy { it.gameType to it.result }
                    .map { (k, items) -> AllGameLaunchStats(k.first, k.second, items.size) }
            }

        override suspend fun deleteLogsByGameType(gameType: GameType) {
            logs.value = logs.value.filterNot { it.gameType == gameType }
        }

        override suspend fun deleteAllLogs() {
            logs.value = emptyList()
        }
    }

    @Test
    fun insertQueryAndDelete_delegatesToDaoCorrectly() = runTest {
        val dao = FakeLaunchLogDao()
        val repository = LaunchLogRepositoryImpl(dao)

        repository.insertLog(GameType.COIN_FLIP, "HEADS")
        repository.insertLog(GameType.COIN_FLIP, "TAILS")
        repository.insertLog(GameType.ROCK_PAPER_SCISSORS, "ROCK")

        assertEquals(3, repository.getAllLogs().first().size)
        assertEquals(2, repository.getLogsByGameType(GameType.COIN_FLIP).first().size)
        assertEquals(1, repository.getRecentLogsByGameType(GameType.COIN_FLIP, 1).first().size)
        assertEquals(2, repository.getLaunchCountsByGameType(GameType.COIN_FLIP).first().size)
        assertEquals(3, repository.getAllGameLaunchCounts().first().size)

        repository.deleteLogsByGameType(GameType.COIN_FLIP)
        assertTrue(repository.getLogsByGameType(GameType.COIN_FLIP).first().isEmpty())
        assertEquals(1, repository.getAllLogs().first().size)

        repository.deleteAllLogs()
        assertTrue(repository.getAllLogs().first().isEmpty())
    }
}
