package fr.antoinehory.divination

import android.content.Context
import androidx.room.Room
import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import fr.antoinehory.divination.data.database.AppDatabase
import fr.antoinehory.divination.data.database.entity.LaunchLog
import fr.antoinehory.divination.data.model.DiceConfig
import fr.antoinehory.divination.data.model.DiceSet
import fr.antoinehory.divination.data.model.DiceType
import fr.antoinehory.divination.data.model.GameType
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.util.Date

@RunWith(AndroidJUnit4::class)
class AppDatabaseInstrumentedTest {

    @get:Rule
    val migrationHelper: MigrationTestHelper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        AppDatabase::class.java
    )

    private lateinit var context: Context
    private lateinit var database: AppDatabase

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun launchLogDao_insertQueryStatsAndDelete() = runBlocking {
        val dao = database.launchLogDao()
        dao.insertLog(LaunchLog(gameType = GameType.COIN_FLIP, result = "HEADS", timestamp = Date(1000L)))
        dao.insertLog(LaunchLog(gameType = GameType.COIN_FLIP, result = "TAILS", timestamp = Date(2000L)))
        dao.insertLog(LaunchLog(gameType = GameType.ROCK_PAPER_SCISSORS, result = "ROCK", timestamp = Date(3000L)))

        val all = dao.getAllLogs().first()
        assertEquals(3, all.size)
        assertEquals(GameType.ROCK_PAPER_SCISSORS, all.first().gameType)

        val coinRecent = dao.getRecentLogsByGameType(GameType.COIN_FLIP, 1).first()
        assertEquals(1, coinRecent.size)
        assertEquals("TAILS", coinRecent.first().result)

        val coinCounts = dao.getLaunchCountsByGameType(GameType.COIN_FLIP).first()
        assertEquals(2, coinCounts.size)

        dao.deleteLogsByGameType(GameType.COIN_FLIP)
        assertTrue(dao.getLogsByGameType(GameType.COIN_FLIP).first().isEmpty())
        assertEquals(1, dao.getAllLogs().first().size)

        dao.deleteAllLogs()
        assertTrue(dao.getAllLogs().first().isEmpty())
    }

    @Test
    fun diceSetDao_crudFavoritesAndOrdering() = runBlocking {
        val dao = database.diceSetDao()
        val id1 = dao.insert(
            DiceSet(
                name = "Zeta",
                diceConfigs = listOf(DiceConfig(diceType = DiceType.D6, count = 2)),
                isFavorite = false
            )
        )
        val id2 = dao.insert(
            DiceSet(
                name = "Alpha",
                diceConfigs = listOf(DiceConfig(diceType = DiceType.D20, count = 1)),
                isFavorite = true
            )
        )

        val all = dao.getAllDiceSets().first()
        assertEquals(listOf(id2, id1), all.map { it.id })

        val loaded = dao.getDiceSetByIdBlocking(id1)
        assertNotNull(loaded)
        assertEquals("Zeta", loaded?.name)
        assertEquals(DiceType.D6, loaded?.diceConfigs?.first()?.diceType)

        dao.updateFavoriteStatus(id1, true)
        assertEquals(2, dao.getFavoriteDiceSets().first().size)

        dao.deleteById(id1)
        assertNull(dao.getDiceSetByIdBlocking(id1))
    }

    @Test
    fun migrate_2_to_3_preservesDataAndAddsGameTypeIndex() {
        val dbName = "oraknium_migration_2_to_3.db"
        migrationHelper.createDatabase(dbName, 2).apply {
            execSQL(
                """
                INSERT INTO launch_logs (gameType, result, timestamp)
                VALUES ('COIN_FLIP', 'HEADS', 1700000000000)
                """.trimIndent()
            )
            execSQL(
                """
                INSERT INTO dice_sets (name, dice_configs, is_favorite)
                VALUES ('Starter', 'D6:2', 1)
                """.trimIndent()
            )
            close()
        }

        val migrated = migrationHelper.runMigrationsAndValidate(
            dbName,
            3,
            true,
            AppDatabase.MIGRATION_2_3
        )

        migrated.query("SELECT gameType, result FROM launch_logs").use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals("COIN_FLIP", cursor.getString(0))
            assertEquals("HEADS", cursor.getString(1))
        }
        migrated.query("SELECT name, dice_configs, is_favorite FROM dice_sets").use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals("Starter", cursor.getString(0))
            assertEquals("D6:2", cursor.getString(1))
            assertEquals(1, cursor.getInt(2))
        }
        migrated.query("PRAGMA index_list('launch_logs')").use { cursor ->
            var foundIndex = false
            while (cursor.moveToNext()) {
                if (cursor.getString(1) == "index_launch_logs_gameType") {
                    foundIndex = true
                }
            }
            assertTrue(foundIndex)
        }
        migrated.close()
    }

    @Test
    fun migrate_1_to_2_and_3_preservesLegacyLogsAndOpensCleanlyWithRoom() = runBlocking {
        val dbName = "oraknium_migration_1_to_3.db"
        context.deleteDatabase(dbName)

        // Schema v1 never exported 1.json; create a genuine SQLite v1 launch_logs table manually.
        val factory = FrameworkSQLiteOpenHelperFactory()
        val helper = factory.create(
            SupportSQLiteOpenHelper.Configuration.builder(context)
                .name(dbName)
                .callback(object : SupportSQLiteOpenHelper.Callback(1) {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        db.execSQL(
                            """
                            CREATE TABLE IF NOT EXISTS `launch_logs` (
                                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                                `gameType` TEXT NOT NULL,
                                `result` TEXT NOT NULL,
                                `timestamp` INTEGER NOT NULL
                            )
                            """.trimIndent()
                        )
                    }

                    override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
                })
                .build()
        )
        helper.writableDatabase.apply {
            execSQL(
                "INSERT INTO launch_logs (gameType, result, timestamp) VALUES ('MAGIC_EIGHT_BALL', 'Yes', 1690000000000)"
            )
            close()
        }
        helper.close()

        val upgradedDb = Room.databaseBuilder(context, AppDatabase::class.java, dbName)
            .addMigrations(AppDatabase.MIGRATION_1_2, AppDatabase.MIGRATION_2_3)
            .allowMainThreadQueries()
            .build()

        try {
            val logs = upgradedDb.launchLogDao().getAllLogs().first()
            assertEquals(1, logs.size)
            assertEquals(GameType.MAGIC_EIGHT_BALL, logs.first().gameType)
            assertEquals("Yes", logs.first().result)

            val insertedId = upgradedDb.diceSetDao().insert(
                DiceSet(name = "Migrated Set", diceConfigs = listOf(DiceConfig(diceType = DiceType.D10, count = 1)))
            )
            assertTrue(insertedId > 0L)
        } finally {
            upgradedDb.close()
            context.deleteDatabase(dbName)
        }
    }
}
