package fr.antoinehory.divination.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Casino
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import fr.antoinehory.divination.R
import fr.antoinehory.divination.data.model.GameType
import fr.antoinehory.divination.data.model.InteractionMode
import fr.antoinehory.divination.ui.common.AppScaffold
import fr.antoinehory.divination.ui.common.BottomAppNavigationBar
import fr.antoinehory.divination.ui.common.EntropyBadgeChip
import fr.antoinehory.divination.ui.common.EntropyTraceDialog
import fr.antoinehory.divination.ui.common.GameHistoryDisplay
import fr.antoinehory.divination.ui.common.MysticCard
import fr.antoinehory.divination.ui.common.MysticIconBadge
import fr.antoinehory.divination.ui.common.MysticStatusPill
import fr.antoinehory.divination.ui.common.captureArenaTapEntropy
import fr.antoinehory.divination.ui.components.OrakniumDiceCanvas
import fr.antoinehory.divination.ui.theme.DivinationAppTheme
import fr.antoinehory.divination.ui.theme.OrakniumCyan
import fr.antoinehory.divination.ui.theme.OrakniumEmerald
import fr.antoinehory.divination.ui.theme.OrakniumGold
import fr.antoinehory.divination.ui.theme.OrakniumTextPrimary
import fr.antoinehory.divination.ui.theme.OrakniumTextSecondary
import fr.antoinehory.divination.viewmodels.DiceRollViewModel
import fr.antoinehory.divination.viewmodels.InteractionDetectViewModel

/**
 * Composable screen for the Dice Roll game with polyhedral Canvas dice, locking, and SHA-256 entropy trace.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DiceRollScreen(
    onNavigateBack: () -> Unit,
    interactionViewModel: InteractionDetectViewModel = hiltViewModel(),
    diceRollViewModel: DiceRollViewModel = hiltViewModel(),
    onNavigateToStats: (GameType) -> Unit,
    onNavigateToDiceSetManagement: () -> Unit,
    onNavigateToInfo: () -> Unit
) {
    val currentMessage by diceRollViewModel.currentMessage.collectAsStateWithLifecycle()
    val activeDiceSet by diceRollViewModel.activeDiceSet.collectAsStateWithLifecycle()
    val diceResults by diceRollViewModel.diceResults.collectAsStateWithLifecycle()
    val isRolling by diceRollViewModel.isRolling.collectAsStateWithLifecycle()
    val recentLogs by diceRollViewModel.recentLogs.collectAsStateWithLifecycle()
    val totalRollValue by diceRollViewModel.totalRollValue.collectAsStateWithLifecycle()
    val hasLockedDice by diceRollViewModel.hasLockedDice.collectAsStateWithLifecycle()
    val lastEntropySnapshot by diceRollViewModel.lastEntropySnapshot.collectAsStateWithLifecycle()
    val rollTrigger by diceRollViewModel.rollTrigger.collectAsStateWithLifecycle()

    val interactionPrefs by interactionViewModel.interactionPreferences.collectAsStateWithLifecycle()
    val isShakeAvailable by interactionViewModel.isShakeAvailable.collectAsStateWithLifecycle()
    var showEntropyDialog by remember { mutableStateOf(false) }

    LifecycleResumeEffect(interactionViewModel) {
        interactionViewModel.setDetectionActive(true)
        onPauseOrDispose {
            interactionViewModel.setDetectionActive(false)
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    val currentIsRolling by rememberUpdatedState(isRolling)
    LaunchedEffect(interactionViewModel, diceRollViewModel, lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            interactionViewModel.interactionTriggered.collect { event ->
                if (!currentIsRolling) {
                    diceRollViewModel.performRoll(event.toEntropyTrigger())
                }
            }
        }
    }

    val resultsAlpha by animateFloatAsState(
        targetValue = if (isRolling && diceResults.any { !it.isLocked && it.value == 0 }) 0.45f else 1f,
        animationSpec = tween(durationMillis = 240),
        label = "diceResultsAlpha"
    )

    val tapEnabled = !isRolling && interactionPrefs.activeInteractionMode == InteractionMode.TAP

    if (showEntropyDialog) {
        lastEntropySnapshot?.let { snapshot ->
            EntropyTraceDialog(
                snapshot = snapshot,
                onDismiss = { showEntropyDialog = false }
            )
        }
    }

    AppScaffold(
        title = stringResource(id = R.string.dice_roll_screen_title) + (activeDiceSet?.name?.let { " • $it" } ?: ""),
        canNavigateBack = true,
        onNavigateBack = onNavigateBack,
        bottomBar = {
            BottomAppNavigationBar(
                onSettingsClick = onNavigateToDiceSetManagement,
                onStatsClick = { onNavigateToStats(GameType.DICE_ROLL) },
                onInfoClick = onNavigateToInfo
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .captureArenaTapEntropy(enabled = tapEnabled) { x, y, durationMs ->
                    interactionViewModel.userTappedScreen(
                        touchX = x,
                        touchY = y,
                        pressDurationMs = durationMs
                    )
                }
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MysticStatusPill(
                    text = if (interactionPrefs.activeInteractionMode == InteractionMode.SHAKE && isShakeAvailable) {
                        stringResource(id = R.string.settings_interaction_mode_shake)
                    } else {
                        stringResource(id = R.string.settings_interaction_mode_tap)
                    },
                    icon = if (interactionPrefs.activeInteractionMode == InteractionMode.SHAKE && isShakeAvailable) {
                        Icons.Outlined.Vibration
                    } else {
                        Icons.Outlined.AutoAwesome
                    },
                    accentColor = if (interactionPrefs.activeInteractionMode == InteractionMode.SHAKE && isShakeAvailable) {
                        OrakniumCyan
                    } else {
                        OrakniumGold
                    }
                )
            }

            if (interactionPrefs.activeInteractionMode == InteractionMode.SHAKE && !isShakeAvailable) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = stringResource(id = R.string.dice_accelerometer_not_available_ui_message),
                    style = MaterialTheme.typography.labelMedium,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (hasLockedDice && diceResults.isNotEmpty()) {
                OutlinedButton(
                    onClick = { diceRollViewModel.unlockAllDice() },
                    modifier = Modifier.padding(bottom = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.LockOpen,
                        contentDescription = null,
                        tint = OrakniumEmerald,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(id = R.string.unlock_all_dice_button),
                        color = OrakniumEmerald
                    )
                }
            }

            if (diceResults.isNotEmpty()) {
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                        .graphicsLayer { alpha = resultsAlpha },
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    maxItemsInEachRow = 4
                ) {
                    diceResults.forEachIndexed { index, result ->
                        OrakniumDiceCanvas(
                            result = result,
                            index = index,
                            rollTrigger = rollTrigger,
                            onClick = { idx -> diceRollViewModel.toggleLockState(idx) }
                        )
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .size(132.dp)
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    MysticIconBadge(size = 96.dp, accentColor = OrakniumGold) {
                        Icon(
                            imageVector = Icons.Outlined.Casino,
                            contentDescription = null,
                            tint = OrakniumGold,
                            modifier = Modifier.size(48.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            MysticCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 20.dp,
                borderColor = OrakniumGold.copy(alpha = 0.45f),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp)
            ) {
                totalRollValue?.let { total ->
                    Text(
                        text = stringResource(R.string.total_roll_value_format, total),
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold,
                        color = OrakniumGold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer { alpha = resultsAlpha }
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                }
                Text(
                    text = if (isRolling) stringResource(R.string.dice_rolling_message) else currentMessage,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (isRolling) OrakniumTextSecondary else OrakniumTextPrimary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (lastEntropySnapshot != null) {
                Spacer(modifier = Modifier.height(12.dp))
                EntropyBadgeChip(
                    snapshot = lastEntropySnapshot,
                    onClick = { showEntropyDialog = true }
                )
            }

            GameHistoryDisplay(recentLogs = recentLogs, gameType = GameType.DICE_ROLL)
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DiceRollScreenPreview() {
    DivinationAppTheme {
        Text("DiceRollScreen Preview - ViewModel dependent")
    }
}
