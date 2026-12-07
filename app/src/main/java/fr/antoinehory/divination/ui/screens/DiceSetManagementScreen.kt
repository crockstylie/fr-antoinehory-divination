package fr.antoinehory.divination.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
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
 * Composable screen for managing user-created dice sets with 1-tap activation,
 * 1-tap duplication, and delete confirmation (Lot UX-2.3).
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
    val activeDiceSetId by diceSetViewModel.activeDiceSetId.collectAsStateWithLifecycle()
    val diceSetToDeleteConfirm by diceSetViewModel.diceSetToDeleteConfirm.collectAsStateWithLifecycle()
    val gridState = rememberLazyGridState()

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
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .consumeWindowInsets(paddingValues),
                contentAlignment = Alignment.TopCenter
            ) {
                val columns = if (maxWidth >= 680.dp) 2 else 1

                LazyVerticalGrid(
                    columns = GridCells.Fixed(columns),
                    state = gridState,
                    modifier = Modifier
                        .widthIn(max = 1040.dp)
                        .fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 14.dp + paddingValues.calculateStartPadding(layoutDirection),
                        top = 12.dp + paddingValues.calculateTopPadding(),
                        end = 14.dp + paddingValues.calculateEndPadding(layoutDirection),
                        bottom = 88.dp + paddingValues.calculateBottomPadding()
                    ),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        items = diceSets,
                        key = { it.id },
                        contentType = { "dice_set" }
                    ) { diceSet ->
                        DiceSetItemCard(
                            diceSet = diceSet,
                            isActive = diceSet.id == activeDiceSetId,
                            onLaunch = {
                                diceSetViewModel.activateDiceSet(diceSet)
                                onLaunchSet(diceSet)
                            },
                            onToggleFavorite = { diceSetViewModel.toggleFavoriteStatus(diceSet) },
                            onEdit = { onNavigateToEditSet(diceSet.id.toString()) },
                            onDelete = { diceSetViewModel.requestDeleteConfirmation(diceSet) },
                            onCopy = { diceSetViewModel.confirmAndCopyDiceSet(diceSet) }
                        )
                    }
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
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                contentPadding = PaddingValues(bottom = 80.dp)
            ) {
                items(previewSets, key = { it.id }, contentType = { "dice_set" }) { diceSet ->
                    DiceSetItemCard(
                        diceSet = diceSet,
                        isActive = diceSet.id == 1L,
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
