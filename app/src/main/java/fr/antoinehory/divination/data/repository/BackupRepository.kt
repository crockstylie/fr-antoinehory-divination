package fr.antoinehory.divination.data.repository

import fr.antoinehory.divination.data.backup.BackupRestoreMode
import fr.antoinehory.divination.data.backup.OrakniumBackupBundle

/**
 * Result of exporting an offline JSON backup snapshot.
 */
data class BackupExportPayload(
    val json: String,
    val readingsCount: Int,
    val logsCount: Int
)

/**
 * Counts of records inserted or restored during a backup import.
 */
data class BackupRestoreSummary(
    val mode: BackupRestoreMode,
    val launchLogsRestored: Int,
    val divinationReadingsRestored: Int,
    val diceSetsRestored: Int,
    val userProfilesRestored: Int
)

/**
 * Contract for exporting and restoring full offline Oraknium backups (Lot R1.4).
 */
interface BackupRepository {
    suspend fun exportBackup(): BackupExportPayload
    suspend fun restoreBackup(bundle: OrakniumBackupBundle, mode: BackupRestoreMode): BackupRestoreSummary
}
