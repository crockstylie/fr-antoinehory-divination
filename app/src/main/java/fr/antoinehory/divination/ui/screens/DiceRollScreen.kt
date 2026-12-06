package fr.antoinehory.divination.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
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
import fr.antoinehory.divination.ui.common.GameHistoryDisplay
import fr.antoinehory.divination.ui.theme.DivinationAppTheme
import fr.antoinehory.divination.viewmodels.DiceRollViewModel
import fr.antoinehory.divination.viewmodels.IndividualDiceRollResult
import fr.antoinehory.divination.viewmodels.InteractionDetectViewModel

/**
 * Composable screen for the Dice Roll game.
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

    val interactionPrefs by interactionViewModel.interactionPreferences.collectAsStateWithLifecycle()
    val isShakeAvailable by interactionViewModel.isShakeAvailable.collectAsStateWithLifecycle()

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
            interactionViewModel.interactionTriggered.collect {
                if (!currentIsRolling) {
                    diceRollViewModel.performRoll()
                }
            }
        }
    }

    val resultsAlpha by animateFloatAsState(
        targetValue = if (isRolling && diceResults.any { !it.isLocked && it.value == 0 }) 0.3f else 1f,
        animationSpec = tween(durationMillis = 300),
        label = "diceResultsAlpha"
    )

    AppScaffold(
        title = stringResource(id = R.string.dice_roll_screen_title) + (activeDiceSet?.name?.let { " ($it)" } ?: ""),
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
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {
                        if (!isRolling && interactionPrefs.activeInteractionMode == InteractionMode.TAP) {
                            interactionViewModel.userTappedScreen()
                        }
                    }
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (interactionPrefs.activeInteractionMode == InteractionMode.SHAKE && !isShakeAvailable) {
                Text(
                    text = stringResource(id = R.string.dice_accelerometer_not_available_ui_message),
                    style = MaterialTheme.typography.labelMedium,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (hasLockedDice && diceResults.isNotEmpty()) {
                TextButton(
                    onClick = { diceRollViewModel.unlockAllDice() },
                    modifier = Modifier.padding(bottom = 8.dp)
                ) {
                    Text(stringResource(id = R.string.unlock_all_dice_button))
                }
            } else {
                Spacer(modifier = Modifier.height(44.dp))
            }

            if (isRolling && diceResults.all { it.value == 0 && !it.isLocked } && diceResults.isNotEmpty()) {
                Text(
                    stringResource(R.string.dice_rolling_message),
                    style = MaterialTheme.typography.headlineMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .graphicsLayer { alpha = resultsAlpha }
                        .fillMaxHeight(0.3f)
                )
            } else if (diceResults.isNotEmpty()) {
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                        .graphicsLayer { alpha = resultsAlpha },
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    maxItemsInEachRow = 5
                ) {
                    diceResults.forEachIndexed { index, result ->
                        DiceResultDisplay(
                            result = result,
                            index = index,
                            onClick = { idx -> diceRollViewModel.toggleLockState(idx) },
                            modifier = Modifier.sizeIn(minWidth = 60.dp, minHeight = 60.dp)
                        )
                    }
                }
                totalRollValue?.let { total ->
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = stringResource(R.string.total_roll_value_format, total),
                        style = MaterialTheme.typography.headlineSmall,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.graphicsLayer { alpha = resultsAlpha }
                    )
                }
            } else {
                Box(modifier = Modifier.size(120.dp).fillMaxHeight(0.3f), contentAlignment = Alignment.Center) {}
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                currentMessage,
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center
            )
            if (recentLogs.isNotEmpty()) {
                HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))
            }
            GameHistoryDisplay(recentLogs = recentLogs, gameType = GameType.DICE_ROLL)
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun DiceResultDisplay(
    result: IndividualDiceRollResult,
    index: Int,
    onClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor = if (result.isLocked) {
        MaterialTheme.colorScheme.surfaceVariant
    } else {
        MaterialTheme.colorScheme.primary
    }
    val textColor = if (result.isLocked) {
        MaterialTheme.colorScheme.onSurfaceVariant
    } else {
        MaterialTheme.colorScheme.onPrimary
    }

    Box(
        modifier = modifier
            .alpha(if (result.isLocked) 0.7f else 1f)
            .clickable { onClick(index) }
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(backgroundColor, RoundedCornerShape(8.dp))
                .padding(horizontal = 8.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (result.value == 0 && !result.isLocked && result.diceType.sides > 0) {
                    buildAnnotatedString { append("...") }
                } else {
                    buildAnnotatedString {
                        withStyle(style = SpanStyle(fontWeight = FontWeight.Bold, fontSize = MaterialTheme.typography.titleMedium.fontSize)) {
                            append("${result.value}")
                        }
                        withStyle(style = SpanStyle(fontWeight = FontWeight.Normal, fontSize = MaterialTheme.typography.bodySmall.fontSize)) {
                            append("/${result.diceType.sides}")
                        }
                    }
                },
                color = textColor,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.titleMedium
            )
        }

        if (result.isLocked) {
            Icon(
                imageVector = Icons.Filled.Lock,
                contentDescription = stringResource(R.string.locked_dice_icon_description),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(18.dp)
                    .padding(2.dp),
                tint = MaterialTheme.colorScheme.primary
            )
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
