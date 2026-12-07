package fr.antoinehory.divination.data.repository

import android.content.Context
import android.os.Build
import androidx.room.withTransaction
import dagger.hilt.android.qualifiers.ApplicationContext
import fr.antoinehory.divination.data.backup.BackupRestoreMode
import fr.antoinehory.divination.data.backup.ORAKNIUM_BACKUP_FORMAT_ID
import fr.antoinehory.divination.data.backup.ORAKNIUM_BACKUP_SCHEMA_VERSION
import fr.antoinehory.divination.data.backup.OrakniumBackupBundle
import fr.antoinehory.divination.data.backup.OrakniumBackupCodec
import fr.antoinehory.divination.data.database.AppDatabase
import fr.antoinehory.divination.data.database.dao.DiceSetDao
import fr.antoinehory.divination.data.database.dao.DivinationReadingDao
import fr.antoinehory.divination.data.database.dao.LaunchLogDao
import fr.antoinehory.divination.data.database.dao.UserProfileDao
import fr.antoinehory.divination.data.model.DiceType
import fr.antoinehory.divination.data.model.GameType
import fr.antoinehory.divination.di.AppDispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Room + DataStore implementation of [BackupRepository] (Lot R1.4).
 * Runs snapshots and atomic `withTransaction` restores off the main thread.
 */
@Singleton
class LocalBackupRepositoryImpl @Inject constructor(
    private val database: AppDatabase,
    private val launchLogDao: LaunchLogDao,
    private val divinationReadingDao: DivinationReadingDao,
    private val diceSetDao: DiceSetDao,
    private val userProfileDao: UserProfileDao,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val dispatchers: AppDispatchers,
    @param:ApplicationContext private val context: Context
) : BackupRepository {

    override suspend fun exportBackup(): BackupExportPayload = withContext(dispatchers.io) {
        val logs = launchLogDao.getAllLogsOnce()
        val readings = divinationReadingDao.getAllReadingsOnce()
        val diceSets = diceSetDao.getAllDiceSetsOnce()
        val profiles = userProfileDao.getAllProfilesOnce()
        val preferences = userPreferencesRepository.getPreferencesSnapshot()

        val bundle = OrakniumBackupBundle(
            format = ORAKNIUM_BACKUP_FORMAT_ID,
            schemaVersion = ORAKNIUM_BACKUP_SCHEMA_VERSION,
            exportedAtEpochMs = System.currentTimeMillis(),
            appVersionName = readAppVersionName(),
            preferences = preferences,
            launchLogs = logs,
            divinationReadings = readings,
            diceSets = diceSets,
            userProfiles = profiles
        )
        BackupExportPayload(
            json = OrakniumBackupCodec.encode(bundle),
            readingsCount = readings.size,
            logsCount = logs.size
        )
    }

    override suspend fun restoreBackup(
        bundle: OrakniumBackupBundle,
        mode: BackupRestoreMode
    ): BackupRestoreSummary = withContext(dispatchers.io) {
        when (mode) {
            BackupRestoreMode.REPLACE -> restoreReplace(bundle)
            BackupRestoreMode.MERGE -> restoreMerge(bundle)
        }
    }

    private suspend fun restoreReplace(bundle: OrakniumBackupBundle): BackupRestoreSummary {
        val normalizedProfiles = normalizeSinglePrimary(bundle.userProfiles)

        database.withTransaction {
            launchLogDao.deleteAllLogs()
            divinationReadingDao.deleteAllReadings()
            diceSetDao.deleteAllDiceSets()
            userProfileDao.deleteAllProfiles()

            if (bundle.launchLogs.isNotEmpty()) {
                launchLogDao.insertLogs(bundle.launchLogs)
            }
            if (bundle.divinationReadings.isNotEmpty()) {
                divinationReadingDao.insertReadings(bundle.divinationReadings)
            }
            if (bundle.diceSets.isNotEmpty()) {
                diceSetDao.insertAll(bundle.diceSets)
            }
            if (normalizedProfiles.isNotEmpty()) {
                userProfileDao.insertProfiles(normalizedProfiles)
            }
        }

        userPreferencesRepository.restorePreferences(bundle.preferences, replaceAll = true)

        return BackupRestoreSummary(
            mode = BackupRestoreMode.REPLACE,
            launchLogsRestored = bundle.launchLogs.size,
            divinationReadingsRestored = bundle.divinationReadings.size,
            diceSetsRestored = bundle.diceSets.size,
            userProfilesRestored = normalizedProfiles.size
        )
    }

    private suspend fun restoreMerge(bundle: OrakniumBackupBundle): BackupRestoreSummary {
        var logsInserted = 0
        var readingsInserted = 0
        var diceSetsInserted = 0
        var profilesInserted = 0

        database.withTransaction {
            val existingLogs = launchLogDao.getAllLogsOnce()
                .mapTo(HashSet()) { LogDedupeKey(it.gameType, it.result, it.timestamp.time) }
            val newLogs = bundle.launchLogs
                .filter { LogDedupeKey(it.gameType, it.result, it.timestamp.time) !in existingLogs }
                .map { it.copy(id = 0L) }
            if (newLogs.isNotEmpty()) {
                launchLogDao.insertLogs(newLogs)
                logsInserted = newLogs.size
            }

            val existingReadings = divinationReadingDao.getAllReadingsOnce()
                .mapTo(HashSet()) {
                    ReadingDedupeKey(it.systemType, it.spreadId, it.timestamp.time, it.drawnItemsJson)
                }
            val newReadings = bundle.divinationReadings
                .filter {
                    ReadingDedupeKey(it.systemType, it.spreadId, it.timestamp.time, it.drawnItemsJson) !in existingReadings
                }
                .map { it.copy(id = 0L) }
            if (newReadings.isNotEmpty()) {
                divinationReadingDao.insertReadings(newReadings)
                readingsInserted = newReadings.size
            }

            val existingSets = diceSetDao.getAllDiceSetsOnce()
                .mapTo(HashSet()) {
                    DiceSetDedupeKey(
                        it.name.trim().lowercase(),
                        it.diceConfigs.map { cfg -> cfg.diceType to cfg.count }
                    )
                }
            val newSets = bundle.diceSets
                .filter {
                    DiceSetDedupeKey(
                        it.name.trim().lowercase(),
                        it.diceConfigs.map { cfg -> cfg.diceType to cfg.count }
                    ) !in existingSets
                }
                .map { it.copy(id = 0L) }
            if (newSets.isNotEmpty()) {
                diceSetDao.insertAll(newSets)
                diceSetsInserted = newSets.size
            }

            val currentProfiles = userProfileDao.getAllProfilesOnce()
            val hasExistingPrimary = currentProfiles.any { it.isPrimary }
            val existingProfileKeys = currentProfiles
                .mapTo(HashSet()) { ProfileDedupeKey(it.displayName.trim().lowercase(), it.birthDateIso, it.birthTimeIso) }
            val candidateProfiles = bundle.userProfiles
                .filter {
                    ProfileDedupeKey(it.displayName.trim().lowercase(), it.birthDateIso, it.birthTimeIso) !in existingProfileKeys
                }
            val newProfiles = if (hasExistingPrimary) {
                candidateProfiles.map { it.copy(id = 0L, isPrimary = false) }
            } else {
                normalizeSinglePrimary(candidateProfiles).map { it.copy(id = 0L) }
            }
            if (newProfiles.isNotEmpty()) {
                userProfileDao.insertProfiles(newProfiles)
                profilesInserted = newProfiles.size
            }
        }

        userPreferencesRepository.restorePreferences(bundle.preferences, replaceAll = false)

        return BackupRestoreSummary(
            mode = BackupRestoreMode.MERGE,
            launchLogsRestored = logsInserted,
            divinationReadingsRestored = readingsInserted,
            diceSetsRestored = diceSetsInserted,
            userProfilesRestored = profilesInserted
        )
    }

    private fun normalizeSinglePrimary(
        profiles: List<fr.antoinehory.divination.data.database.entity.UserProfileEntity>
    ): List<fr.antoinehory.divination.data.database.entity.UserProfileEntity> {
        var foundPrimary = false
        return profiles.map { profile ->
            if (profile.isPrimary) {
                if (!foundPrimary) {
                    foundPrimary = true
                    profile
                } else {
                    profile.copy(isPrimary = false)
                }
            } else {
                profile
            }
        }
    }

    @Suppress("DEPRECATION")
    private fun readAppVersionName(): String = runCatching {
        val packageInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.packageManager.getPackageInfo(
                context.packageName,
                android.content.pm.PackageManager.PackageInfoFlags.of(0L)
            )
        } else {
            context.packageManager.getPackageInfo(context.packageName, 0)
        }
        packageInfo.versionName.orEmpty()
    }.getOrDefault("")

    private data class LogDedupeKey(
        val gameType: GameType,
        val result: String,
        val timestampMs: Long
    )

    private data class ReadingDedupeKey(
        val systemType: String,
        val spreadId: String,
        val timestampMs: Long,
        val drawnItemsJson: String
    )

    private data class DiceSetDedupeKey(
        val normalizedName: String,
        val configs: List<Pair<DiceType, Int>>
    )

    private data class ProfileDedupeKey(
        val normalizedName: String,
        val birthDateIso: String,
        val birthTimeIso: String?
    )
}
