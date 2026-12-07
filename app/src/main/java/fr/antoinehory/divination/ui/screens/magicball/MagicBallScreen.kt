package fr.antoinehory.divination.ui.screens.magicball

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import fr.antoinehory.divination.R
import fr.antoinehory.divination.data.model.GameType
import fr.antoinehory.divination.data.model.InteractionMode
import fr.antoinehory.divination.domain.audio.ChillSoundCue
import fr.antoinehory.divination.ui.common.AppScaffold
import fr.antoinehory.divination.ui.common.EntropyBadgeChip
import fr.antoinehory.divination.ui.common.EntropyTraceDialog
import fr.antoinehory.divination.ui.common.GameHistoryDisplay
import fr.antoinehory.divination.ui.common.MysticCard
import fr.antoinehory.divination.ui.common.MysticStatusPill
import fr.antoinehory.divination.ui.common.captureArenaTapEntropy
import fr.antoinehory.divination.ui.common.feedback.LocalOrakniumFeedback
import fr.antoinehory.divination.ui.common.feedback.OrakniumHapticCue
import fr.antoinehory.divination.ui.components.MysticEightBallCanvas
import fr.antoinehory.divination.ui.theme.DivinationAppTheme
import fr.antoinehory.divination.ui.theme.OrakniumCyan
import fr.antoinehory.divination.ui.theme.OrakniumGold
import fr.antoinehory.divination.ui.theme.OrakniumTextPrimary
import fr.antoinehory.divination.ui.theme.OrakniumTextSecondary
import fr.antoinehory.divination.viewmodels.InteractionDetectViewModel
import fr.antoinehory.divination.viewmodels.MagicBallViewModel

/**
 * Composable screen for the Magic 8-Ball game.
 */
@Composable
fun MagicBallScreen(
    onNavigateBack: () -> Unit,
    interactionViewModel: InteractionDetectViewModel = hiltViewModel(),
    magicBallViewModel: MagicBallViewModel = hiltViewModel(),
    onNavigateToStats: (GameType) -> Unit
) {
    val uiState by magicBallViewModel.uiState.collectAsStateWithLifecycle()
    val interactionPrefs by interactionViewModel.interactionPreferences.collectAsStateWithLifecycle()
    val isShakeAvailable by interactionViewModel.isShakeAvailable.collectAsStateWithLifecycle()
    var showEntropyDialog by rememberSaveable { mutableStateOf(false) }

    LifecycleResumeEffect(interactionViewModel) {
        interactionViewModel.setDetectionActive(true)
        onPauseOrDispose {
            interactionViewModel.setDetectionActive(false)
        }
    }

    val feedback = LocalOrakniumFeedback.current
    var wasPredicting by remember { mutableStateOf(false) }
    LaunchedEffect(uiState.isPredicting) {
        if (wasPredicting && !uiState.isPredicting) {
            feedback.perform(haptic = OrakniumHapticCue.REVEAL, sound = ChillSoundCue.ORACLE_REVEAL)
        }
        wasPredicting = uiState.isPredicting
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    val currentIsPredicting by rememberUpdatedState(uiState.isPredicting)
    val currentFeedback by rememberUpdatedState(feedback)
    LaunchedEffect(interactionViewModel, magicBallViewModel, lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            interactionViewModel.interactionTriggered.collect { event ->
                if (!currentIsPredicting) {
                    val trigger = event.toEntropyTrigger()
                    currentFeedback.perform(
                        haptic = if (trigger.triggeredByShake) OrakniumHapticCue.SHAKE_TRIGGER else OrakniumHapticCue.SELECT,
                        sound = ChillSoundCue.UI_SELECT
                    )
                    magicBallViewModel.getNewPrediction(trigger)
                }
            }
        }
    }

    val textAlpha by animateFloatAsState(
        targetValue = if (uiState.isPredicting) 0.55f else 1.0f,
        animationSpec = tween(durationMillis = 280),
        label = "textAlphaMagicBall"
    )

    val textColor by animateColorAsState(
        targetValue = if (uiState.isPredicting) OrakniumTextSecondary else OrakniumTextPrimary,
        animationSpec = tween(durationMillis = 280),
        label = "textColorMagicBall"
    )

    val initialGenericMessage = stringResource(id = R.string.magic_ball_initial_prompt_generic)
    val noShakeInteractionPossible =
        interactionPrefs.activeInteractionMode == InteractionMode.SHAKE && !isShakeAvailable
    val tapEnabled = !uiState.isPredicting && interactionPrefs.activeInteractionMode == InteractionMode.TAP

    if (showEntropyDialog) {
        uiState.lastEntropySnapshot?.let { snapshot ->
            EntropyTraceDialog(
                snapshot = snapshot,
                onDismiss = { showEntropyDialog = false }
            )
        }
    }

    AppScaffold(
        title = stringResource(id = R.string.magic_ball_screen_title),
        canNavigateBack = true,
        onNavigateBack = onNavigateBack,
        actions = {
            IconButton(onClick = { onNavigateToStats(GameType.MAGIC_EIGHT_BALL) }) {
                Icon(
                    imageVector = Icons.Outlined.Insights,
                    contentDescription = stringResource(id = R.string.game_stats_icon_description),
                    tint = OrakniumGold
                )
            }
        }
    ) { paddingValues ->
        val statusPill: @Composable () -> Unit = {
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

        val ballVisual: @Composable () -> Unit = {
            MysticEightBallCanvas(
                isPredicting = uiState.isPredicting,
                hasPrediction = uiState.lastEntropySnapshot != null,
                predictionTrigger = uiState.predictionTrigger,
                size = 224.dp
            )
        }

        val resultPane: @Composable () -> Unit = {
            MysticCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 22.dp,
                borderColor = if (uiState.isPredicting) OrakniumCyan.copy(alpha = 0.5f) else OrakniumGold.copy(alpha = 0.45f),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp)
            ) {
                Text(
                    text = uiState.responseText,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    color = textColor,
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer { alpha = textAlpha }
                )
            }

            if (uiState.lastEntropySnapshot != null) {
                Spacer(modifier = Modifier.height(12.dp))
                EntropyBadgeChip(
                    snapshot = uiState.lastEntropySnapshot,
                    onClick = { showEntropyDialog = true }
                )
            }

            if (noShakeInteractionPossible && uiState.responseText == initialGenericMessage) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = stringResource(id = R.string.magic_ball_no_interaction_method_active),
                    style = MaterialTheme.typography.labelMedium,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.error
                )
            }

            GameHistoryDisplay(
                recentLogs = uiState.recentLogs,
                gameType = GameType.MAGIC_EIGHT_BALL
            )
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
                        .padding(horizontal = 24.dp, vertical = 16.dp),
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
                        statusPill()
                        Spacer(modifier = Modifier.height(18.dp))
                        ballVisual()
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
                        .padding(horizontal = 24.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    statusPill()
                    Spacer(modifier = Modifier.height(18.dp))
                    ballVisual()
                    Spacer(modifier = Modifier.height(18.dp))
                    resultPane()
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

@Preview(showBackground = true, name = "MagicBallScreen - Idle")
@Composable
fun MagicBallScreenPreviewIdle() {
    DivinationAppTheme {
        MysticEightBallCanvas(
            isPredicting = false,
            hasPrediction = false,
            predictionTrigger = 0
        )
    }
}
