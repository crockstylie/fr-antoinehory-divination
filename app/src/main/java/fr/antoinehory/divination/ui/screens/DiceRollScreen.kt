package fr.antoinehory.divination.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Casino
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import fr.antoinehory.divination.R
import fr.antoinehory.divination.data.model.DiceSet
import fr.antoinehory.divination.data.model.GameType
import fr.antoinehory.divination.data.model.InteractionMode
import fr.antoinehory.divination.domain.audio.ChillSoundCue
import fr.antoinehory.divination.ui.common.AppScaffold
import fr.antoinehory.divination.ui.common.EntropyBadgeChip
import fr.antoinehory.divination.ui.common.EntropyTraceDialog
import fr.antoinehory.divination.ui.common.GameHistoryDisplay
import fr.antoinehory.divination.ui.common.MysticCard
import fr.antoinehory.divination.ui.common.MysticIconBadge
import fr.antoinehory.divination.ui.common.MysticStatusPill
import fr.antoinehory.divination.ui.common.captureArenaTapEntropy
import fr.antoinehory.divination.ui.common.feedback.LocalOrakniumFeedback
import fr.antoinehory.divination.ui.common.feedback.OrakniumHapticCue
import fr.antoinehory.divination.ui.components.OrakniumDiceCanvas
import fr.antoinehory.divination.ui.theme.DivinationAppTheme
import fr.antoinehory.divination.ui.theme.OrakniumCyan
import fr.antoinehory.divination.ui.theme.OrakniumEmerald
import fr.antoinehory.divination.ui.theme.OrakniumGold
import fr.antoinehory.divination.ui.theme.OrakniumSurface
import fr.antoinehory.divination.ui.theme.OrakniumSurfaceElevated
import fr.antoinehory.divination.ui.theme.OrakniumTextPrimary
import fr.antoinehory.divination.ui.theme.OrakniumTextSecondary
import fr.antoinehory.divination.viewmodels.DiceRollViewModel
import fr.antoinehory.divination.viewmodels.InteractionDetectViewModel

/**
 * Composable screen for the Dice Roll game with polyhedral Canvas dice, locking,
 * 1-tap quick dice-set picker sheet, and SHA-256 entropy trace (Lot UX-2.2).
 */
@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun DiceRollScreen(
    onNavigateBack: () -> Unit,
    interactionViewModel: InteractionDetectViewModel = hiltViewModel(),
    diceRollViewModel: DiceRollViewModel = hiltViewModel(),
    onNavigateToStats: (GameType) -> Unit,
    onNavigateToDiceSetManagement: () -> Unit
) {
    val currentMessage by diceRollViewModel.currentMessage.collectAsStateWithLifecycle()
    val activeDiceSet by diceRollViewModel.activeDiceSet.collectAsStateWithLifecycle()
    val allDiceSets by diceRollViewModel.allDiceSets.collectAsStateWithLifecycle()
    val diceResults by diceRollViewModel.diceResults.collectAsStateWithLifecycle()
    val isRolling by diceRollViewModel.isRolling.collectAsStateWithLifecycle()
    val recentLogs by diceRollViewModel.recentLogs.collectAsStateWithLifecycle()
    val totalRollValue by diceRollViewModel.totalRollValue.collectAsStateWithLifecycle()
    val hasLockedDice by diceRollViewModel.hasLockedDice.collectAsStateWithLifecycle()
    val lastEntropySnapshot by diceRollViewModel.lastEntropySnapshot.collectAsStateWithLifecycle()
    val rollTrigger by diceRollViewModel.rollTrigger.collectAsStateWithLifecycle()

    val interactionPrefs by interactionViewModel.interactionPreferences.collectAsStateWithLifecycle()
    val isShakeAvailable by interactionViewModel.isShakeAvailable.collectAsStateWithLifecycle()
    var showEntropyDialog by rememberSaveable { mutableStateOf(false) }
    var showQuickPickerSheet by rememberSaveable { mutableStateOf(false) }

    LifecycleResumeEffect(interactionViewModel) {
        interactionViewModel.setDetectionActive(true)
        onPauseOrDispose {
            interactionViewModel.setDetectionActive(false)
        }
    }

    val feedback = LocalOrakniumFeedback.current
    var wasRolling by remember { mutableStateOf(false) }
    LaunchedEffect(isRolling) {
        if (wasRolling && !isRolling) {
            feedback.perform(haptic = OrakniumHapticCue.REVEAL)
        }
        wasRolling = isRolling
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    val currentIsRolling by rememberUpdatedState(isRolling)
    val currentFeedback by rememberUpdatedState(feedback)
    LaunchedEffect(interactionViewModel, diceRollViewModel, lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            interactionViewModel.interactionTriggered.collect { event ->
                if (!currentIsRolling) {
                    val trigger = event.toEntropyTrigger()
                    currentFeedback.perform(
                        haptic = if (trigger.triggeredByShake) OrakniumHapticCue.SHAKE_TRIGGER else OrakniumHapticCue.SELECT,
                        sound = ChillSoundCue.DICE_IMPACT
                    )
                    diceRollViewModel.performRoll(trigger)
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

    if (showQuickPickerSheet) {
        DiceSetQuickPickerSheet(
            diceSets = allDiceSets,
            activeDiceSetId = activeDiceSet?.id,
            onSelectSet = { set ->
                diceRollViewModel.selectActiveDiceSet(set.id)
                showQuickPickerSheet = false
            },
            onManageSets = {
                showQuickPickerSheet = false
                onNavigateToDiceSetManagement()
            },
            onDismiss = { showQuickPickerSheet = false }
        )
    }

    AppScaffold(
        title = stringResource(id = R.string.dice_roll_screen_title),
        canNavigateBack = true,
        onNavigateBack = onNavigateBack,
        actions = {
            IconButton(onClick = onNavigateToDiceSetManagement) {
                Icon(
                    imageVector = Icons.Outlined.Tune,
                    contentDescription = stringResource(id = R.string.dice_manage_sets_desc),
                    tint = OrakniumGold
                )
            }
            IconButton(onClick = { onNavigateToStats(GameType.DICE_ROLL) }) {
                Icon(
                    imageVector = Icons.Outlined.Insights,
                    contentDescription = stringResource(id = R.string.game_stats_icon_description),
                    tint = OrakniumGold
                )
            }
        }
    ) { paddingValues ->
        val topControlsAndDicePane: @Composable () -> Unit = {
            DiceSetSelectorPill(
                activeDiceSet = activeDiceSet,
                enabled = !isRolling,
                onClick = { showQuickPickerSheet = true }
            )

            Spacer(modifier = Modifier.height(10.dp))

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
                        color = OrakniumEmerald,
                        maxLines = 2,
                        textAlign = TextAlign.Center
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
                            onClick = { idx ->
                                feedback.perform(
                                    haptic = OrakniumHapticCue.LOCK_TOGGLE,
                                    sound = ChillSoundCue.UI_SELECT
                                )
                                diceRollViewModel.toggleLockState(idx)
                            }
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
        }

        val resultPane: @Composable () -> Unit = {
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
        }

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .consumeWindowInsets(paddingValues)
                .captureArenaTapEntropy(enabled = tapEnabled) { x, y, durationMs ->
                    interactionViewModel.userTappedScreen(
                        touchX = x,
                        touchY = y,
                        pressDurationMs = durationMs
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            if (maxWidth >= 600.dp) {
                Row(
                    modifier = Modifier
                        .widthIn(max = 1040.dp)
                        .fillMaxSize()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier
                            .weight(0.45f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        topControlsAndDicePane()
                    }
                    Column(
                        modifier = Modifier
                            .weight(0.55f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        resultPane()
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    topControlsAndDicePane()
                    Spacer(modifier = Modifier.height(14.dp))
                    resultPane()
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
private fun DiceSetSelectorPill(
    activeDiceSet: DiceSet?,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val label = if (activeDiceSet != null) {
        val summary = activeDiceSet.summaryDisplay
        if (summary.isNotBlank()) "${activeDiceSet.name} • $summary" else activeDiceSet.name
    } else {
        stringResource(id = R.string.dice_pick_set_prompt)
    }

    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = OrakniumSurfaceElevated.copy(alpha = 0.92f),
        border = BorderStroke(1.dp, OrakniumGold.copy(alpha = 0.55f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Casino,
                contentDescription = null,
                tint = OrakniumGold,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = OrakniumTextPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false)
            )
            Icon(
                imageVector = Icons.Filled.KeyboardArrowDown,
                contentDescription = stringResource(id = R.string.dice_quick_picker_title),
                tint = OrakniumGold,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DiceSetQuickPickerSheet(
    diceSets: List<DiceSet>,
    activeDiceSetId: Long?,
    onSelectSet: (DiceSet) -> Unit,
    onManageSets: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val sortedSets = remember(diceSets) {
        diceSets.sortedWith(compareByDescending<DiceSet> { it.isFavorite }.thenBy { it.name.lowercase() })
    }
    val listState = rememberLazyListState()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = OrakniumSurfaceElevated,
        contentColor = OrakniumTextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
        ) {
            Text(
                text = stringResource(id = R.string.dice_quick_picker_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = OrakniumGold
            )
            Spacer(modifier = Modifier.height(12.dp))

            if (sortedSets.isEmpty()) {
                Text(
                    text = stringResource(id = R.string.dice_quick_picker_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = OrakniumTextSecondary,
                    modifier = Modifier.padding(vertical = 16.dp)
                )
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 320.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(
                        items = sortedSets,
                        key = { it.id },
                        contentType = { "quick_picker_set" }
                    ) { set ->
                        val isActive = set.id == activeDiceSetId
                        Surface(
                            onClick = { onSelectSet(set) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = if (isActive) OrakniumSurface else OrakniumSurface.copy(alpha = 0.55f),
                            border = BorderStroke(
                                width = if (isActive) 1.5.dp else 1.dp,
                                color = if (isActive) OrakniumGold else OrakniumGold.copy(alpha = 0.22f)
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        if (set.isFavorite) {
                                            Icon(
                                                imageVector = Icons.Filled.Favorite,
                                                contentDescription = null,
                                                tint = OrakniumGold,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                        Text(
                                            text = set.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (isActive) OrakniumGold else OrakniumTextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    if (set.summaryDisplay.isNotBlank()) {
                                        Text(
                                            text = set.summaryDisplay,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = OrakniumTextSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                if (isActive) {
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = stringResource(id = R.string.dice_set_active_badge),
                                        tint = OrakniumGold,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = OrakniumGold.copy(alpha = 0.16f))
            Spacer(modifier = Modifier.height(14.dp))

            Button(
                onClick = onManageSets,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = OrakniumGold,
                    contentColor = Color(0xFF1A0A00)
                )
            ) {
                Icon(
                    imageVector = Icons.Outlined.Tune,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(id = R.string.dice_quick_picker_manage_button),
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    textAlign = TextAlign.Center
                )
            }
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
