package fr.antoinehory.divination.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fr.antoinehory.divination.R
import fr.antoinehory.divination.data.backup.BackupRestoreMode
import fr.antoinehory.divination.data.model.InteractionMode
import fr.antoinehory.divination.data.model.displayNameResourceId
import fr.antoinehory.divination.domain.audio.ChillSoundCue
import fr.antoinehory.divination.ui.common.AppScaffold
import fr.antoinehory.divination.ui.common.HubDestination
import fr.antoinehory.divination.ui.common.MysticCard
import fr.antoinehory.divination.ui.common.feedback.LocalOrakniumFeedback
import fr.antoinehory.divination.ui.common.feedback.OrakniumHapticCue
import fr.antoinehory.divination.ui.divination.astrology.AstroProfileSheet
import fr.antoinehory.divination.ui.theme.DivinationAppTheme
import fr.antoinehory.divination.ui.theme.OrakniumBackground
import fr.antoinehory.divination.ui.theme.OrakniumCyan
import fr.antoinehory.divination.ui.theme.OrakniumEmerald
import fr.antoinehory.divination.ui.theme.OrakniumError
import fr.antoinehory.divination.ui.theme.OrakniumGold
import fr.antoinehory.divination.ui.theme.OrakniumSurfaceElevated
import fr.antoinehory.divination.ui.theme.OrakniumTextPrimary
import fr.antoinehory.divination.ui.theme.OrakniumTextSecondary
import fr.antoinehory.divination.viewmodels.BackupUiStatus
import fr.antoinehory.divination.viewmodels.ClearStatsTarget
import fr.antoinehory.divination.viewmodels.InteractionDetectViewModel
import fr.antoinehory.divination.viewmodels.SettingsViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Composable screen for application settings, organized into clear sections (UX-2.5, Lot R1.4).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onNavigateBack: () -> Unit,
    onNavigateToHub: (HubDestination) -> Unit = {},
    interactionViewModel: InteractionDetectViewModel = hiltViewModel(),
    settingsViewModel: SettingsViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val interactionPrefs by interactionViewModel.interactionPreferences.collectAsStateWithLifecycle()
    val isShakeAvailable by interactionViewModel.isShakeAvailable.collectAsStateWithLifecycle()

    val showClearConfirmationDialog by settingsViewModel.showClearConfirmationDialog.collectAsStateWithLifecycle()
    val selectedClearTarget by settingsViewModel.selectedClearTarget.collectAsStateWithLifecycle()
    val profiles by settingsViewModel.profiles.collectAsStateWithLifecycle()
    val citySearchResults by settingsViewModel.citySearchResults.collectAsStateWithLifecycle()
    val backupStatus by settingsViewModel.backupStatus.collectAsStateWithLifecycle()
    val pendingBackupRestore by settingsViewModel.pendingBackupRestore.collectAsStateWithLifecycle()

    var expandedGameSelection by rememberSaveable { mutableStateOf(false) }
    var showProfileSheet by rememberSaveable { mutableStateOf(false) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            settingsViewModel.exportBackup { json ->
                withContext(Dispatchers.IO) {
                    runCatching {
                        context.contentResolver.openOutputStream(uri)?.bufferedWriter(Charsets.UTF_8)?.use { writer ->
                            writer.write(json)
                        } != null
                    }.getOrDefault(false)
                }
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            settingsViewModel.inspectBackupFromReader {
                withContext(Dispatchers.IO) {
                    runCatching {
                        context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { reader ->
                            reader.readText()
                        }
                    }.getOrNull()
                }
            }
        }
    }

    if (showProfileSheet) {
        AstroProfileSheet(
            profiles = profiles,
            citySearchResults = citySearchResults,
            onSearchCities = settingsViewModel::searchCities,
            onSaveProfile = settingsViewModel::saveProfile,
            onDeleteProfile = settingsViewModel::deleteProfile,
            onSetPrimaryProfile = settingsViewModel::setPrimaryProfile,
            onDismiss = { showProfileSheet = false }
        )
    }

    pendingBackupRestore?.let { pending ->
        val bundle = pending.bundle
        AlertDialog(
            onDismissRequest = settingsViewModel::dismissPendingRestore,
            containerColor = OrakniumSurfaceElevated,
            title = {
                Text(
                    text = stringResource(id = R.string.settings_backup_import_dialog_title),
                    color = OrakniumGold,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(
                            id = R.string.settings_backup_import_dialog_summary_fmt,
                            bundle.divinationReadings.size,
                            bundle.launchLogs.size,
                            bundle.diceSets.size,
                            bundle.userProfiles.size
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = OrakniumTextPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(id = R.string.settings_backup_import_mode_label),
                        style = MaterialTheme.typography.labelLarge,
                        color = OrakniumCyan,
                        fontWeight = FontWeight.SemiBold
                    )
                    SettingRadioItem(
                        title = stringResource(id = R.string.settings_backup_mode_merge),
                        subtitle = stringResource(id = R.string.settings_backup_mode_merge_desc),
                        selected = pending.selectedMode == BackupRestoreMode.MERGE,
                        onClick = { settingsViewModel.selectRestoreMode(BackupRestoreMode.MERGE) }
                    )
                    SettingRadioItem(
                        title = stringResource(id = R.string.settings_backup_mode_replace),
                        subtitle = stringResource(id = R.string.settings_backup_mode_replace_desc),
                        selected = pending.selectedMode == BackupRestoreMode.REPLACE,
                        onClick = { settingsViewModel.selectRestoreMode(BackupRestoreMode.REPLACE) }
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = settingsViewModel::confirmPendingRestore) {
                    Text(
                        text = stringResource(id = R.string.settings_backup_import_confirm),
                        color = OrakniumGold,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = settingsViewModel::dismissPendingRestore) {
                    Text(
                        text = stringResource(id = R.string.cancel),
                        color = OrakniumTextSecondary
                    )
                }
            }
        )
    }

    val allGamesOptionText = stringResource(id = R.string.settings_all_games_option)
    val placeholderText = stringResource(id = R.string.settings_select_game_placeholder)

    val displayedTextInDropdown = when (val target = selectedClearTarget) {
        ClearStatsTarget.None -> placeholderText
        ClearStatsTarget.AllGames -> allGamesOptionText
        is ClearStatsTarget.SpecificGame -> stringResource(id = target.gameType.displayNameResourceId)
    }

    if (showClearConfirmationDialog) {
        val (title, message) = when (val target = selectedClearTarget) {
            ClearStatsTarget.None -> "" to ""
            ClearStatsTarget.AllGames ->
                stringResource(id = R.string.settings_clear_stats_for_all_games_dialog_title) to
                    stringResource(id = R.string.settings_clear_stats_for_all_games_dialog_message)
            is ClearStatsTarget.SpecificGame -> {
                val gameName = stringResource(id = target.gameType.displayNameResourceId)
                stringResource(id = R.string.settings_clear_stats_for_game_dialog_title, gameName) to
                    stringResource(id = R.string.settings_clear_stats_for_game_dialog_message, gameName)
            }
        }

        AlertDialog(
            onDismissRequest = { settingsViewModel.onDismissClearConfirmationDialog() },
            containerColor = OrakniumSurfaceElevated,
            title = { Text(title, color = OrakniumGold) },
            text = { Text(message, color = OrakniumTextPrimary) },
            confirmButton = {
                TextButton(onClick = { settingsViewModel.onConfirmClearSelectedStats() }) {
                    Text(
                        stringResource(id = R.string.settings_clear_stats_dialog_confirm),
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { settingsViewModel.onDismissClearConfirmationDialog() }) {
                    Text(stringResource(id = R.string.cancel), color = OrakniumGold)
                }
            }
        )
    }

    AppScaffold(
        title = stringResource(id = R.string.settings_screen_title),
        canNavigateBack = false,
        onNavigateBack = onNavigateBack,
        hubDestination = HubDestination.SETTINGS,
        onNavigateToHub = onNavigateToHub
    ) { paddingValues ->
        val gesturesCard: @Composable () -> Unit = {
            MysticCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 20.dp,
                contentPadding = PaddingValues(18.dp)
            ) {
                Text(
                    text = stringResource(id = R.string.settings_section_gestures),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = OrakniumGold,
                    modifier = Modifier.padding(bottom = 10.dp)
                )
                val interactionOptions = listOf(
                    Triple(
                        InteractionMode.TAP,
                        stringResource(R.string.settings_interaction_mode_tap),
                        stringResource(R.string.settings_interaction_tap_desc)
                    ),
                    Triple(
                        InteractionMode.SHAKE,
                        stringResource(R.string.settings_interaction_mode_shake),
                        stringResource(R.string.settings_interaction_shake_desc)
                    )
                )
                interactionOptions.forEach { (mode, label, description) ->
                    val isEnabled = when (mode) {
                        InteractionMode.SHAKE -> isShakeAvailable
                        InteractionMode.TAP -> true
                    }
                    SettingRadioItem(
                        title = label,
                        subtitle = description,
                        selected = interactionPrefs.activeInteractionMode == mode,
                        onClick = {
                            if (isEnabled) {
                                interactionViewModel.setActiveInteractionMode(mode)
                            }
                        },
                        enabled = isEnabled
                    )
                }
                if (!isShakeAvailable) {
                    Text(
                        stringResource(id = R.string.settings_interaction_mode_shake_unavailable),
                        style = MaterialTheme.typography.bodySmall,
                        color = OrakniumTextSecondary,
                        modifier = Modifier.padding(start = 12.dp, top = 6.dp)
                    )
                }

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 12.dp),
                    color = OrakniumGold.copy(alpha = 0.16f)
                )

                val feedback = LocalOrakniumFeedback.current
                SettingSensorySwitchItem(
                    icon = Icons.Outlined.Vibration,
                    title = stringResource(id = R.string.settings_haptic_title),
                    subtitle = stringResource(id = R.string.settings_haptic_desc),
                    checked = interactionPrefs.hapticEnabled,
                    onCheckedChange = { enabled ->
                        interactionViewModel.setHapticEnabled(enabled)
                        if (enabled) {
                            feedback.previewHaptic(OrakniumHapticCue.REVEAL)
                        }
                    },
                    onPreviewClick = {
                        feedback.previewHaptic(OrakniumHapticCue.REVEAL)
                    }
                )
                Spacer(modifier = Modifier.height(6.dp))
                SettingSensorySwitchItem(
                    icon = Icons.AutoMirrored.Outlined.VolumeUp,
                    title = stringResource(id = R.string.settings_sound_title),
                    subtitle = stringResource(id = R.string.settings_sound_desc),
                    checked = interactionPrefs.soundEnabled,
                    onCheckedChange = { enabled ->
                        interactionViewModel.setSoundEnabled(enabled)
                        if (enabled) {
                            feedback.previewSound(ChillSoundCue.ORACLE_REVEAL)
                        }
                    },
                    onPreviewClick = {
                        feedback.previewSound(ChillSoundCue.ORACLE_REVEAL)
                    }
                )
            }
        }

        val profilesCard: @Composable () -> Unit = {
            MysticCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 20.dp,
                borderColor = OrakniumCyan.copy(alpha = 0.3f),
                contentPadding = PaddingValues(18.dp)
            ) {
                Text(
                    text = stringResource(id = R.string.settings_section_profiles),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = OrakniumGold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(id = R.string.settings_profiles_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = OrakniumTextSecondary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (profiles.isEmpty()) {
                        stringResource(id = R.string.settings_profiles_empty)
                    } else {
                        stringResource(id = R.string.settings_profiles_count_fmt, profiles.size)
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = OrakniumCyan,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedButton(
                    onClick = { showProfileSheet = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, OrakniumGold.copy(alpha = 0.6f)),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = stringResource(id = R.string.settings_profiles_manage_button),
                        color = OrakniumGold,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        val backupCard: @Composable () -> Unit = {
            val isBackupWorking = backupStatus == BackupUiStatus.Working
            MysticCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 20.dp,
                borderColor = OrakniumGold.copy(alpha = 0.35f),
                contentPadding = PaddingValues(18.dp)
            ) {
                Text(
                    text = stringResource(id = R.string.settings_section_backup),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = OrakniumGold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(id = R.string.settings_backup_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = OrakniumTextSecondary
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            settingsViewModel.clearBackupStatus()
                            val stamp = SimpleDateFormat("yyyyMMdd-HHmm", Locale.US).format(Date())
                            exportLauncher.launch("oraknium-backup-$stamp.json")
                        },
                        enabled = !isBackupWorking,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, OrakniumGold.copy(alpha = 0.65f)),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = stringResource(id = R.string.settings_backup_export_button),
                            color = OrakniumGold,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 2,
                            textAlign = TextAlign.Center
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            settingsViewModel.clearBackupStatus()
                            importLauncher.launch(arrayOf("application/json", "text/plain"))
                        },
                        enabled = !isBackupWorking,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, OrakniumCyan.copy(alpha = 0.65f)),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = stringResource(id = R.string.settings_backup_import_button),
                            color = OrakniumCyan,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 2,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                when (val status = backupStatus) {
                    BackupUiStatus.Idle -> Unit
                    BackupUiStatus.Working -> {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CircularProgressIndicator(
                                color = OrakniumGold,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = stringResource(id = R.string.settings_backup_working),
                                style = MaterialTheme.typography.bodySmall,
                                color = OrakniumTextSecondary
                            )
                        }
                    }
                    is BackupUiStatus.ExportSuccess -> {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = stringResource(
                                id = R.string.settings_backup_export_success,
                                status.readingsCount,
                                status.logsCount
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = OrakniumEmerald
                        )
                    }
                    BackupUiStatus.ExportError -> {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = stringResource(id = R.string.settings_backup_export_error),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = OrakniumError
                        )
                    }
                    BackupUiStatus.ImportInvalid -> {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = stringResource(id = R.string.settings_backup_import_invalid),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = OrakniumError
                        )
                    }
                    is BackupUiStatus.ImportUnsupportedVersion -> {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = stringResource(
                                id = R.string.settings_backup_import_unsupported_version,
                                status.schemaVersion
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = OrakniumError
                        )
                    }
                    is BackupUiStatus.ImportSuccess -> {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = stringResource(
                                id = R.string.settings_backup_import_success_fmt,
                                status.summary.divinationReadingsRestored,
                                status.summary.launchLogsRestored,
                                status.summary.diceSetsRestored,
                                status.summary.userProfilesRestored
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = OrakniumEmerald
                        )
                    }
                }
            }
        }

        val dataHistoryCard: @Composable () -> Unit = {
            MysticCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 20.dp,
                contentPadding = PaddingValues(18.dp)
            ) {
                Text(
                    stringResource(id = R.string.settings_section_data),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = OrakniumGold,
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                Text(
                    stringResource(id = R.string.settings_clear_stats_for_game_title),
                    style = MaterialTheme.typography.bodyMedium,
                    color = OrakniumTextSecondary,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                ExposedDropdownMenuBox(
                    expanded = expandedGameSelection,
                    onExpandedChange = { expandedGameSelection = it },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = displayedTextInDropdown,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(stringResource(id = R.string.settings_game_to_clear_label)) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedGameSelection) },
                        modifier = Modifier
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth(),
                        textStyle = MaterialTheme.typography.bodyMedium,
                        colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                    )
                    ExposedDropdownMenu(
                        expanded = expandedGameSelection,
                        onDismissRequest = { expandedGameSelection = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text(allGamesOptionText) },
                            onClick = {
                                settingsViewModel.onClearTargetSelected(ClearStatsTarget.AllGames)
                                expandedGameSelection = false
                            },
                            contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                        )
                        settingsViewModel.availableGameTypes.forEach { gameType ->
                            DropdownMenuItem(
                                text = { Text(stringResource(id = gameType.displayNameResourceId)) },
                                onClick = {
                                    settingsViewModel.onClearTargetSelected(ClearStatsTarget.SpecificGame(gameType))
                                    expandedGameSelection = false
                                },
                                contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = { settingsViewModel.onClearSelectedStatsClicked() },
                    enabled = selectedClearTarget != ClearStatsTarget.None,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Text(
                        stringResource(id = R.string.settings_clear_stats_for_selected_game_button),
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .consumeWindowInsets(paddingValues),
            contentAlignment = Alignment.TopCenter
        ) {
            val isWide = maxWidth >= 760.dp
            Box(
                modifier = Modifier
                    .widthIn(max = 1040.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            gesturesCard()
                            profilesCard()
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            backupCard()
                            dataHistoryCard()
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        gesturesCard()
                        profilesCard()
                        backupCard()
                        dataHistoryCard()
                    }
                }
            }
        }
    }
}

@Composable
fun SettingRadioItem(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    enabled: Boolean = true
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(
                enabled = enabled,
                onClick = onClick,
                role = Role.RadioButton
            )
            .padding(vertical = 10.dp, horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            selected = selected,
            onClick = null,
            enabled = enabled,
            colors = RadioButtonDefaults.colors(
                selectedColor = OrakniumGold,
                unselectedColor = OrakniumTextSecondary
            ),
            modifier = Modifier.size(22.dp)
        )
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = if (enabled) OrakniumTextPrimary else OrakniumTextSecondary.copy(alpha = 0.4f)
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (enabled) OrakniumTextSecondary else OrakniumTextSecondary.copy(alpha = 0.35f)
                )
            }
        }
    }
}

@Composable
private fun SettingSensorySwitchItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    onPreviewClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(
                role = Role.Switch,
                onClick = { onCheckedChange(!checked) }
            )
            .padding(vertical = 8.dp, horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onPreviewClick,
            modifier = Modifier.size(36.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = stringResource(id = R.string.settings_sensory_preview_desc),
                tint = if (checked) OrakniumGold else OrakniumTextSecondary
            )
        }
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = OrakniumTextPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = OrakniumTextSecondary
            )
        }
        Spacer(Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = OrakniumBackground,
                checkedTrackColor = OrakniumGold,
                uncheckedThumbColor = OrakniumTextSecondary,
                uncheckedTrackColor = OrakniumSurfaceElevated,
                uncheckedBorderColor = OrakniumTextSecondary.copy(alpha = 0.45f)
            )
        )
    }
}

@Preview(showBackground = true, name = "Settings Screen Portrait")
@Composable
fun SettingsScreenPreview() {
    DivinationAppTheme {
        Text("SettingsScreen Preview - ViewModel dependent")
    }
}
