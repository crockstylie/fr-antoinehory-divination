package fr.antoinehory.divination.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import fr.antoinehory.divination.data.database.dao.DiceSetDao
import fr.antoinehory.divination.data.database.dao.DivinationReadingDao
import fr.antoinehory.divination.data.database.dao.LaunchLogDao
import fr.antoinehory.divination.data.database.dao.UserProfileDao
import fr.antoinehory.divination.data.database.entity.DivinationReadingEntity
import fr.antoinehory.divination.data.database.entity.LaunchLog
import fr.antoinehory.divination.data.database.entity.UserProfileEntity
import fr.antoinehory.divination.data.database.util.DateConverter
import fr.antoinehory.divination.data.database.util.DiceConfigListConverter
import fr.antoinehory.divination.data.database.util.GameTypeConverter
import fr.antoinehory.divination.data.model.DiceSet

/**
 * The main Room database class for the application.
 *
 * Includes non-destructive migrations from v1 -> v2 -> v3 -> v4 -> v5 -> v6 to preserve user
 * launch logs, custom dice sets, divination readings (with Grimoire notes/favorites), and local
 * birth profiles.
 */
@Database(
    entities = [
        LaunchLog::class,
        DiceSet::class,
        DivinationReadingEntity::class,
        UserProfileEntity::class,
    ],
    version = 6,
    exportSchema = true,
)
@TypeConverters(
    DateConverter::class,
    GameTypeConverter::class,
    DiceConfigListConverter::class,
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun launchLogDao(): LaunchLogDao

    abstract fun diceSetDao(): DiceSetDao

    abstract fun divinationReadingDao(): DivinationReadingDao

    abstract fun userProfileDao(): UserProfileDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `dice_sets` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `name` TEXT NOT NULL,
                        `dice_configs` TEXT NOT NULL,
                        `is_favorite` INTEGER NOT NULL,
                        `created_at` TEXT DEFAULT CURRENT_TIMESTAMP
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_launch_logs_gameType` ON `launch_logs` (`gameType`)"
                )
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `divination_readings` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `systemType` TEXT NOT NULL,
                        `spreadId` TEXT NOT NULL,
                        `allowReversals` INTEGER NOT NULL,
                        `drawnItemsJson` TEXT NOT NULL,
                        `dominantGroup` TEXT NOT NULL,
                        `fluidityLevel` TEXT NOT NULL,
                        `seedHex` TEXT NOT NULL,
                        `timestamp` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_divination_readings_systemType_timestamp` ON `divination_readings` (`systemType`, `timestamp`)"
                )
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `user_profiles` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `displayName` TEXT NOT NULL,
                        `fullBirthName` TEXT NOT NULL,
                        `birthDateIso` TEXT NOT NULL,
                        `birthTimeIso` TEXT,
                        `cityName` TEXT NOT NULL,
                        `latitude` REAL NOT NULL,
                        `longitude` REAL NOT NULL,
                        `timeZoneId` TEXT NOT NULL,
                        `isPrimary` INTEGER NOT NULL,
                        `createdAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE `divination_readings` ADD COLUMN `questionText` TEXT NOT NULL DEFAULT ''"
                )
                db.execSQL(
                    "ALTER TABLE `divination_readings` ADD COLUMN `personalNote` TEXT NOT NULL DEFAULT ''"
                )
                db.execSQL(
                    "ALTER TABLE `divination_readings` ADD COLUMN `isFavorite` INTEGER NOT NULL DEFAULT 0"
                )
            }
        }

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "divination_database",
                )
                    .addMigrations(
                        MIGRATION_1_2,
                        MIGRATION_2_3,
                        MIGRATION_3_4,
                        MIGRATION_4_5,
                        MIGRATION_5_6,
                    )
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
