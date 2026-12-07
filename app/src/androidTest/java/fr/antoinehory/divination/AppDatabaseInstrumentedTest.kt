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
import fr.antoinehory.divination.data.database.entity.DivinationReadingEntity
import fr.antoinehory.divination.data.database.entity.LaunchLog
import fr.antoinehory.divination.data.database.entity.UserProfileEntity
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
            .addMigrations(
                AppDatabase.MIGRATION_1_2,
                AppDatabase.MIGRATION_2_3,
                AppDatabase.MIGRATION_3_4,
                AppDatabase.MIGRATION_4_5,
                AppDatabase.MIGRATION_5_6
            )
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

            val readingId = upgradedDb.divinationReadingDao().insertReading(
                DivinationReadingEntity(
                    systemType = "RUNES",
                    spreadId = "DAILY_ONE",
                    allowReversals = true,
                    drawnItemsJson = "[]",
                    dominantGroup = "FREYR",
                    fluidityLevel = "FLOWING",
                    seedHex = "DEAD1234",
                    timestamp = Date(1700000000000L)
                )
            )
            assertTrue(readingId > 0L)
        } finally {
            upgradedDb.close()
            context.deleteDatabase(dbName)
        }
    }

    @Test
    fun divinationReadingDao_insertQueryAndDelete() = runBlocking {
        val dao = database.divinationReadingDao()
        val id1 = dao.insertReading(
            DivinationReadingEntity(
                systemType = "RUNES",
                spreadId = "DAILY_ONE",
                allowReversals = true,
                drawnItemsJson = "[{\"symbolId\":\"FEHU\",\"slotIndex\":0,\"isReversed\":false}]",
                dominantGroup = "FREYR",
                fluidityLevel = "FLOWING",
                seedHex = "1234ABCD",
                timestamp = Date(1000L)
            )
        )
        val id2 = dao.insertReading(
            DivinationReadingEntity(
                systemType = "RUNES",
                spreadId = "NORNS_THREE",
                allowReversals = false,
                drawnItemsJson = "[]",
                dominantGroup = "BALANCED",
                fluidityLevel = "BALANCED",
                seedHex = "CAFEBABE",
                timestamp = Date(2000L)
            )
        )

        val recent = dao.getRecentReadingsBySystem("RUNES", 1).first()
        assertEquals(listOf(id2), recent.map { it.id })

        val loaded = dao.getReadingById(id1)
        assertNotNull(loaded)
        assertEquals("DAILY_ONE", loaded?.spreadId)

        dao.deleteReadingsBySystem("RUNES")
        assertTrue(dao.getAllReadingsBySystem("RUNES").first().isEmpty())
    }

    @Test
    fun migrate_3_to_4_preservesDataAndCreatesDivinationReadingsTable() {
        val dbName = "oraknium_migration_3_to_4.db"
        migrationHelper.createDatabase(dbName, 3).apply {
            execSQL(
                """
                INSERT INTO launch_logs (gameType, result, timestamp)
                VALUES ('COIN_FLIP', 'TAILS', 1710000000000)
                """.trimIndent()
            )
            close()
        }

        val migrated = migrationHelper.runMigrationsAndValidate(
            dbName,
            4,
            true,
            AppDatabase.MIGRATION_3_4
        )

        migrated.query("SELECT gameType, result FROM launch_logs").use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals("COIN_FLIP", cursor.getString(0))
            assertEquals("TAILS", cursor.getString(1))
        }
        migrated.query("PRAGMA index_list('divination_readings')").use { cursor ->
            var foundIndex = false
            while (cursor.moveToNext()) {
                if (cursor.getString(1) == "index_divination_readings_systemType_timestamp") {
                    foundIndex = true
                }
            }
            assertTrue(foundIndex)
        }
        migrated.close()
    }

    @Test
    fun userProfileDao_crudAndPrimarySwitching() = runBlocking {
        val dao = database.userProfileDao()
        val id1 = dao.insertProfile(
            UserProfileEntity(
                displayName = "Alice",
                fullBirthName = "Alice Lumiere",
                birthDateIso = "1992-07-18",
                birthTimeIso = "09:15",
                cityName = "Paris",
                latitude = 48.8566,
                longitude = 2.3522,
                timeZoneId = "Europe/Paris",
                isPrimary = true,
                createdAt = Date(1000L)
            )
        )
        val id2 = dao.insertProfile(
            UserProfileEntity(
                displayName = "Bob",
                birthDateIso = "1990-11-04",
                birthTimeIso = null,
                cityName = "Lyon",
                latitude = 45.7640,
                longitude = 4.8357,
                timeZoneId = "Europe/Paris",
                isPrimary = false,
                createdAt = Date(2000L)
            )
        )

        val initial = dao.getAllProfiles().first()
        assertEquals(listOf(id1, id2), initial.map { it.id })
        assertTrue(initial.first().isPrimary)

        dao.setPrimaryProfile(id2)
        val switched = dao.getAllProfiles().first()
        assertEquals(listOf(id2, id1), switched.map { it.id })
        assertTrue(dao.getProfileById(id2)?.isPrimary == true)
        assertTrue(dao.getProfileById(id1)?.isPrimary == false)

        dao.deleteProfileById(id1)
        assertNull(dao.getProfileById(id1))
        assertEquals(1, dao.getAllProfiles().first().size)
    }

    @Test
    fun migrate_4_to_5_preservesDataAndCreatesUserProfilesTable() {
        val dbName = "oraknium_migration_4_to_5.db"
        migrationHelper.createDatabase(dbName, 4).apply {
            execSQL(
                """
                INSERT INTO launch_logs (gameType, result, timestamp)
                VALUES ('COIN_FLIP', 'HEADS', 1720000000000)
                """.trimIndent()
            )
            execSQL(
                """
                INSERT INTO divination_readings (systemType, spreadId, allowReversals, drawnItemsJson, dominantGroup, fluidityLevel, seedHex, timestamp)
                VALUES ('RUNES', 'DAILY_ONE', 1, '[]', 'FREYR', 'FLOWING', 'ABCD1234', 1720000000000)
                """.trimIndent()
            )
            close()
        }

        val migrated = migrationHelper.runMigrationsAndValidate(
            dbName,
            5,
            true,
            AppDatabase.MIGRATION_4_5
        )

        migrated.query("SELECT gameType, result FROM launch_logs").use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals("COIN_FLIP", cursor.getString(0))
            assertEquals("HEADS", cursor.getString(1))
        }
        migrated.query("SELECT systemType, spreadId FROM divination_readings").use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals("RUNES", cursor.getString(0))
            assertEquals("DAILY_ONE", cursor.getString(1))
        }
        migrated.query("SELECT COUNT(*) FROM user_profiles").use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals(0, cursor.getInt(0))
        }
        migrated.close()
    }

    @Test
    fun migrate_5_to_6_preservesDataAndAddsGrimoireColumns() {
        val dbName = "oraknium_migration_5_to_6.db"
        migrationHelper.createDatabase(dbName, 5).apply {
            execSQL(
                """
                INSERT INTO divination_readings (systemType, spreadId, allowReversals, drawnItemsJson, dominantGroup, fluidityLevel, seedHex, timestamp)
                VALUES ('TAROT', 'THREE_LINE', 1, '[]', 'FIRE', 'BALANCED', 'BEEF9999', 1730000000000)
                """.trimIndent()
            )
            close()
        }

        val migrated = migrationHelper.runMigrationsAndValidate(
            dbName,
            6,
            true,
            AppDatabase.MIGRATION_5_6
        )

        migrated.query(
            "SELECT systemType, spreadId, questionText, personalNote, isFavorite FROM divination_readings"
        ).use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals("TAROT", cursor.getString(0))
            assertEquals("THREE_LINE", cursor.getString(1))
            assertEquals("", cursor.getString(2))
            assertEquals("", cursor.getString(3))
            assertEquals(0, cursor.getInt(4))
        }
        migrated.close()
    }

    @Test
    fun daoPagination_andGrimoireUpdatesWorkAcrossPages() = runBlocking {
        val logDao = database.launchLogDao()
        repeat(5) { idx ->
            logDao.insertLog(
                LaunchLog(
                    gameType = GameType.COIN_FLIP,
                    result = if (idx % 2 == 0) "HEADS" else "TAILS",
                    timestamp = Date(1000L * (idx + 1))
                )
            )
        }
        assertEquals(5, logDao.observeLogsCountByGameType(GameType.COIN_FLIP).first())
        val page1 = logDao.getLogsByGameTypePaged(GameType.COIN_FLIP, limit = 2, offset = 0)
        val page2 = logDao.getLogsByGameTypePaged(GameType.COIN_FLIP, limit = 2, offset = 2)
        val page3 = logDao.getLogsByGameTypePaged(GameType.COIN_FLIP, limit = 2, offset = 4)
        assertEquals(2, page1.size)
        assertEquals(2, page2.size)
        assertEquals(1, page3.size)
        assertTrue(page1.first().timestamp.time >= page2.first().timestamp.time)
        assertTrue(page2.first().timestamp.time >= page3.first().timestamp.time)

        val readingDao = database.divinationReadingDao()
        val id1 = readingDao.insertReading(
            DivinationReadingEntity(
                systemType = "RUNES",
                spreadId = "DAILY_ONE",
                allowReversals = true,
                drawnItemsJson = "[]",
                dominantGroup = "FREYR",
                fluidityLevel = "FLOWING",
                seedHex = "AA01",
                timestamp = Date(1000L),
                questionText = "Career path?",
                personalNote = "Clear sign",
                isFavorite = true
            )
        )
        val id2 = readingDao.insertReading(
            DivinationReadingEntity(
                systemType = "TAROT",
                spreadId = "THREE_LINE",
                allowReversals = false,
                drawnItemsJson = "[]",
                dominantGroup = "WATER",
                fluidityLevel = "BALANCED",
                seedHex = "BB02",
                timestamp = Date(2000L)
            )
        )

        readingDao.updateQuestionAndNote(id2, "Love outlook?", "Felt hopeful")
        readingDao.updateFavorite(id2, true)
        val updated2 = readingDao.getReadingById(id2)
        assertEquals("Love outlook?", updated2?.questionText)
        assertEquals("Felt hopeful", updated2?.personalNote)
        assertEquals(true, updated2?.isFavorite)

        assertEquals(2, readingDao.observeReadingsCount(null, true, "").first())
        assertEquals(1, readingDao.observeReadingsCount(null, true, "Career").first())
        val filteredPage = readingDao.getReadingsPaged(
            systemType = "TAROT",
            favoritesOnly = true,
            query = "hopeful",
            limit = 10,
            offset = 0
        )
        assertEquals(listOf(id2), filteredPage.map { it.id })
        assertNotNull(readingDao.getReadingById(id1))
    }
}
