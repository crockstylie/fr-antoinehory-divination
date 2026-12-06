package fr.antoinehory.divination.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fr.antoinehory.divination.R
import fr.antoinehory.divination.data.model.InteractionMode
import fr.antoinehory.divination.data.model.displayNameResourceId
import fr.antoinehory.divination.ui.common.AppScaffold
import fr.antoinehory.divination.ui.theme.DivinationAppTheme
import fr.antoinehory.divination.viewmodels.ClearStatsTarget
import fr.antoinehory.divination.viewmodels.InteractionDetectViewModel
import fr.antoinehory.divination.viewmodels.SettingsViewModel

/**
 * Composable screen for application settings.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onNavigateBack: () -> Unit,
    interactionViewModel: InteractionDetectViewModel = hiltViewModel(),
    settingsViewModel: SettingsViewModel = hiltViewModel()
) {
    val interactionPrefs by interactionViewModel.interactionPreferences.collectAsStateWithLifecycle()
    val isShakeAvailable by interactionViewModel.isShakeAvailable.collectAsStateWithLifecycle()

    val showClearConfirmationDialog by settingsViewModel.showClearConfirmationDialog.collectAsStateWithLifecycle()
    val selectedClearTarget by settingsViewModel.selectedClearTarget.collectAsStateWithLifecycle()

    var expandedGameSelection by remember { mutableStateOf(false) }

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
            title = { Text(title) },
            text = { Text(message) },
            confirmButton = {
                TextButton(onClick = { settingsViewModel.onConfirmClearSelectedStats() }) {
                    Text(stringResource(id = R.string.settings_clear_stats_dialog_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { settingsViewModel.onDismissClearConfirmationDialog() }) {
                    Text(stringResource(id = R.string.cancel))
                }
            }
        )
    }

    AppScaffold(
        title = stringResource(id = R.string.settings_screen_title),
        canNavigateBack = true,
        onNavigateBack = onNavigateBack
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .consumeWindowInsets(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Text(
                stringResource(id = R.string.settings_interaction_mode_title),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(top = 8.dp, bottom = 16.dp)
            )
            val interactionOptions = listOf(
                InteractionMode.TAP to stringResource(R.string.settings_interaction_mode_tap),
                InteractionMode.SHAKE to stringResource(R.string.settings_interaction_mode_shake)
            )
            interactionOptions.forEach { (mode, label) ->
                val isEnabled = when (mode) {
                    InteractionMode.SHAKE -> isShakeAvailable
                    InteractionMode.TAP -> true
                }
                SettingRadioItem(
                    title = label,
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
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 8.dp)
                )
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

            Text(
                stringResource(id = R.string.settings_data_management_title),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            Text(
                stringResource(id = R.string.settings_clear_stats_for_game_title),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(bottom = 8.dp)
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

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = { settingsViewModel.onClearSelectedStatsClicked() },
                enabled = selectedClearTarget != ClearStatsTarget.None,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            ) {
                Text(stringResource(id = R.string.settings_clear_stats_for_selected_game_button))
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun SettingRadioItem(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(
                enabled = enabled,
                onClick = onClick,
                role = Role.RadioButton
            )
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            selected = selected,
            onClick = null,
            enabled = enabled,
            modifier = Modifier.size(24.dp)
        )
        Spacer(Modifier.width(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
            modifier = Modifier.weight(1f)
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
