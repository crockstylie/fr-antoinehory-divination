package fr.antoinehory.divination.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fr.antoinehory.divination.R
import fr.antoinehory.divination.data.model.DiceConfig
import fr.antoinehory.divination.data.model.DiceSet
import fr.antoinehory.divination.data.model.DiceType
import fr.antoinehory.divination.ui.common.AppScaffold
import fr.antoinehory.divination.ui.common.DiceSetItemCard
import fr.antoinehory.divination.ui.theme.DivinationAppTheme
import fr.antoinehory.divination.ui.theme.OrakniumGold
import fr.antoinehory.divination.ui.theme.OrakniumSurfaceElevated
import fr.antoinehory.divination.ui.theme.OrakniumTextPrimary
import fr.antoinehory.divination.ui.theme.OrakniumTextSecondary
import fr.antoinehory.divination.viewmodels.DiceSetViewModel

/**
 * Composable screen for managing user-created dice sets.
 */
@Composable
fun DiceSetManagementScreen(
    onNavigateBack: () -> Unit,
    onNavigateToCreateSet: () -> Unit,
    onLaunchSet: (DiceSet) -> Unit,
    onNavigateToEditSet: (diceSetId: String) -> Unit,
    diceSetViewModel: DiceSetViewModel = hiltViewModel()
) {
    val diceSets by diceSetViewModel.allDiceSets.collectAsStateWithLifecycle()
    val diceSetToDeleteConfirm by diceSetViewModel.diceSetToDeleteConfirm.collectAsStateWithLifecycle()
    val diceSetToCopyConfirm by diceSetViewModel.diceSetToCopyConfirm.collectAsStateWithLifecycle()
    val diceSetToSetActiveConfirm by diceSetViewModel.diceSetToSetActiveConfirm.collectAsStateWithLifecycle()

    AppScaffold(
        title = stringResource(id = R.string.dice_set_management_screen_title),
        canNavigateBack = true,
        onNavigateBack = onNavigateBack,
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToCreateSet,
                shape = CircleShape,
                containerColor = OrakniumGold,
                contentColor = Color(0xFF1A0A00)
            ) {
                Icon(Icons.Filled.Add, contentDescription = stringResource(id = R.string.dice_set_create_new_set_desc))
            }
        }
    ) { paddingValues ->
        if (diceSets.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .consumeWindowInsets(paddingValues)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    stringResource(id = R.string.dice_set_no_sets_available),
                    style = MaterialTheme.typography.bodyLarge,
                    color = OrakniumTextSecondary
                )
            }
        } else {
            val layoutDirection = LocalLayoutDirection.current
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .consumeWindowInsets(paddingValues),
                contentPadding = PaddingValues(
                    start = 14.dp + paddingValues.calculateStartPadding(layoutDirection),
                    top = 12.dp + paddingValues.calculateTopPadding(),
                    end = 14.dp + paddingValues.calculateEndPadding(layoutDirection),
                    bottom = 88.dp + paddingValues.calculateBottomPadding()
                )
            ) {
                items(
                    items = diceSets,
                    key = { it.id },
                    contentType = { "dice_set" }
                ) { diceSet ->
                    DiceSetItemCard(
                        diceSet = diceSet,
                        onLaunch = { diceSetViewModel.requestSetActiveConfirmation(diceSet) },
                        onToggleFavorite = { diceSetViewModel.toggleFavoriteStatus(diceSet) },
                        onEdit = { onNavigateToEditSet(diceSet.id.toString()) },
                        onDelete = { diceSetViewModel.requestDeleteConfirmation(diceSet) },
                        onCopy = { diceSetViewModel.requestCopyConfirmation(diceSet) }
                    )
                }
            }
        }

        diceSetToDeleteConfirm?.let { setToBeDeleted ->
            AlertDialog(
                onDismissRequest = { diceSetViewModel.cancelDeleteConfirmation() },
                containerColor = OrakniumSurfaceElevated,
                title = { Text(stringResource(R.string.delete_dice_set_confirmation_title), color = OrakniumGold) },
                text = { Text(stringResource(R.string.delete_dice_set_confirmation_message, setToBeDeleted.name), color = OrakniumTextPrimary) },
                confirmButton = {
                    TextButton(onClick = { diceSetViewModel.deleteDiceSet(setToBeDeleted) }) {
                        Text(stringResource(R.string.confirm_delete), color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { diceSetViewModel.cancelDeleteConfirmation() }) {
                        Text(stringResource(R.string.cancel), color = OrakniumGold)
                    }
                }
            )
        }

        diceSetToCopyConfirm?.let { setToBeCopied ->
            val diceConfigsString = remember(setToBeCopied.diceConfigs) {
                setToBeCopied.diceConfigs.joinToString(", ") { "${it.count}x ${it.diceType.displayName}" }
            }
            AlertDialog(
                onDismissRequest = { diceSetViewModel.cancelCopyConfirmation() },
                containerColor = OrakniumSurfaceElevated,
                title = { Text(stringResource(R.string.copy_dice_set_confirmation_title), color = OrakniumGold) },
                text = { Text(stringResource(R.string.copy_dice_set_confirmation_message, setToBeCopied.name, diceConfigsString), color = OrakniumTextPrimary) },
                confirmButton = {
                    TextButton(onClick = { diceSetViewModel.confirmAndCopyDiceSet(setToBeCopied) }) {
                        Text(stringResource(R.string.confirm_copy), color = OrakniumGold, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { diceSetViewModel.cancelCopyConfirmation() }) {
                        Text(stringResource(R.string.cancel), color = OrakniumTextSecondary)
                    }
                }
            )
        }

        diceSetToSetActiveConfirm?.let { setToBeActivated ->
            AlertDialog(
                onDismissRequest = { diceSetViewModel.cancelSetActiveConfirmation() },
                containerColor = OrakniumSurfaceElevated,
                title = { Text(stringResource(R.string.set_active_dice_set_confirmation_title), color = OrakniumGold) },
                text = {
                    Text(
                        stringResource(
                            R.string.set_active_dice_set_confirmation_message,
                            setToBeActivated.name
                        ),
                        color = OrakniumTextPrimary
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            diceSetViewModel.confirmSetActiveDiceSet(setToBeActivated)
                            onLaunchSet(setToBeActivated)
                        }
                    ) {
                        Text(stringResource(R.string.confirm_set_active), color = OrakniumGold, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { diceSetViewModel.cancelSetActiveConfirmation() }) {
                        Text(stringResource(R.string.cancel), color = OrakniumTextSecondary)
                    }
                }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DiceSetManagementScreenPreview() {
    val previewSets = listOf(
        DiceSet(
            id = 1,
            name = "Aventure Quotidienne",
            diceConfigs = listOf(
                DiceConfig(diceType = DiceType.D20, count = 1),
                DiceConfig(diceType = DiceType.D6, count = 2)
            ),
            isFavorite = true
        ),
        DiceSet(
            id = 2,
            name = "Dégâts Feu",
            diceConfigs = listOf(
                DiceConfig(diceType = DiceType.D8, count = 3),
                DiceConfig(diceType = DiceType.D4, count = 1)
            )
        )
    )
    DivinationAppTheme {
        AppScaffold(
            title = "Gérer les Sets (Aperçu)",
            canNavigateBack = true,
            onNavigateBack = {},
            floatingActionButton = {
                FloatingActionButton(onClick = {}) {
                    Icon(Icons.Filled.Add, contentDescription = "Créer un set")
                }
            }
        ) { paddingValues ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                contentPadding = PaddingValues(bottom = 80.dp)
            ) {
                items(previewSets, key = { it.id }, contentType = { "dice_set" }) { diceSet ->
                    DiceSetItemCard(
                        diceSet = diceSet,
                        onLaunch = { },
                        onToggleFavorite = { },
                        onEdit = { },
                        onDelete = { },
                        onCopy = { }
                    )
                }
            }
        }
    }
}
