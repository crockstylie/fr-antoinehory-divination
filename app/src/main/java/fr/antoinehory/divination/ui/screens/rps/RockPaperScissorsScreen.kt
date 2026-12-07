package fr.antoinehory.divination.ui.screens.rps

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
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
import fr.antoinehory.divination.ui.common.MysticIconBadge
import fr.antoinehory.divination.ui.common.MysticStatusPill
import fr.antoinehory.divination.ui.common.captureArenaTapEntropy
import fr.antoinehory.divination.ui.common.feedback.LocalOrakniumFeedback
import fr.antoinehory.divination.ui.common.feedback.OrakniumHapticCue
import fr.antoinehory.divination.ui.theme.DivinationAppTheme
import fr.antoinehory.divination.ui.theme.OrakniumCyan
import fr.antoinehory.divination.ui.theme.OrakniumGold
import fr.antoinehory.divination.ui.theme.OrakniumTextPrimary
import fr.antoinehory.divination.ui.theme.OrakniumTextSecondary
import fr.antoinehory.divination.ui.theme.OrakniumVioletGlow
import fr.antoinehory.divination.viewmodels.InteractionDetectViewModel
import fr.antoinehory.divination.viewmodels.RPSOutcome
import fr.antoinehory.divination.viewmodels.RockPaperScissorsViewModel

/**
 * Composable screen for the Rock Paper Scissors game with arcane triad arena & SHA-256 entropy trace.
 */
@Composable
fun RockPaperScissorsScreen(
    onNavigateBack: () -> Unit,
    interactionViewModel: InteractionDetectViewModel = hiltViewModel(),
    rpsViewModel: RockPaperScissorsViewModel = hiltViewModel(),
    onNavigateToStats: (GameType) -> Unit
) {
    val uiState by rpsViewModel.uiState.collectAsStateWithLifecycle()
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
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentIsProcessing by rememberUpdatedState(uiState.isProcessing)
    val currentFeedback by rememberUpdatedState(feedback)
    LaunchedEffect(interactionViewModel, rpsViewModel, lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            interactionViewModel.interactionTriggered.collect { event ->
                if (!currentIsProcessing) {
                    val trigger = event.toEntropyTrigger()
                    currentFeedback.perform(
                        haptic = if (trigger.triggeredByShake) OrakniumHapticCue.SHAKE_TRIGGER else OrakniumHapticCue.SELECT,
                        sound = ChillSoundCue.CARD_DRAW
                    )
                    rpsViewModel.playGame(trigger)
                }
            }
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "rpsIdle")
    val triadPulse = infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "triadPulse"
    )
    val spinRotation = remember { Animatable(0f) }
    val revealScale = remember { Animatable(1f) }

    LaunchedEffect(uiState.playTrigger, uiState.isProcessing) {
        if (uiState.isProcessing) {
            spinRotation.snapTo(0f)
            spinRotation.animateTo(360f, tween(durationMillis = 600, easing = LinearEasing))
        } else if (uiState.playTrigger > 0) {
            feedback.perform(haptic = OrakniumHapticCue.REVEAL, sound = ChillSoundCue.ORACLE_REVEAL)
            spinRotation.snapTo(0f)
            revealScale.snapTo(0.75f)
            revealScale.animateTo(1f, tween(durationMillis = 280, easing = FastOutSlowInEasing))
        }
    }

    val textAlpha by animateFloatAsState(
        targetValue = if (uiState.isProcessing) 0.6f else 1f,
        animationSpec = tween(durationMillis = 260),
        label = "rpsTextAlpha"
    )

    val initialGenericMessage = stringResource(id = R.string.rps_initial_prompt_generic)
    val noShakeInteractionPossible =
        interactionPrefs.activeInteractionMode == InteractionMode.SHAKE && !isShakeAvailable
    val tapEnabled = !uiState.isProcessing && interactionPrefs.activeInteractionMode == InteractionMode.TAP

    if (showEntropyDialog) {
        uiState.lastEntropySnapshot?.let { snapshot ->
            EntropyTraceDialog(
                snapshot = snapshot,
                onDismiss = { showEntropyDialog = false }
            )
        }
    }

    AppScaffold(
        title = stringResource(id = R.string.rps_screen_title),
        canNavigateBack = true,
        onNavigateBack = onNavigateBack,
        actions = {
            IconButton(onClick = { onNavigateToStats(GameType.ROCK_PAPER_SCISSORS) }) {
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

        val rpsMedallion: @Composable () -> Unit = {
            Box(
                modifier = Modifier
                    .size(206.dp)
                    .drawWithCache {
                        val centerOffset = androidx.compose.ui.geometry.Offset(size.width / 2f, size.height / 2f)
                        val r = size.minDimension * 0.48f
                        val aura = Brush.radialGradient(
                            colors = listOf(
                                OrakniumVioletGlow.copy(alpha = 0.72f),
                                OrakniumGold.copy(alpha = 0.14f),
                                Color.Transparent
                            ),
                            center = centerOffset,
                            radius = r
                        )
                        val stroke = Stroke(width = 1.6.dp.toPx())
                        onDrawBehind {
                            drawCircle(brush = aura, radius = r, center = centerOffset)
                            drawCircle(
                                color = OrakniumGold.copy(alpha = 0.42f),
                                radius = r * 0.88f,
                                center = centerOffset,
                                style = stroke
                            )
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                val currentOutcome = uiState.rpsOutcome
                if (currentOutcome != null && !uiState.isProcessing) {
                    val painterId = when (currentOutcome) {
                        RPSOutcome.ROCK -> R.drawable.ic_rps_rock
                        RPSOutcome.PAPER -> R.drawable.ic_rps_paper
                        RPSOutcome.SCISSORS -> R.drawable.ic_rps_scissors
                    }
                    val contentDescId = when (currentOutcome) {
                        RPSOutcome.ROCK -> R.string.rps_icon_description_rock
                        RPSOutcome.PAPER -> R.string.rps_icon_description_paper
                        RPSOutcome.SCISSORS -> R.string.rps_icon_description_scissors
                    }
                    Image(
                        painter = painterResource(id = painterId),
                        contentDescription = stringResource(id = contentDescId),
                        modifier = Modifier
                            .size(132.dp)
                            .graphicsLayer {
                                scaleX = revealScale.value
                                scaleY = revealScale.value
                            }
                    )
                } else {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.graphicsLayer {
                            val s = triadPulse.value
                            scaleX = s
                            scaleY = s
                            rotationZ = if (uiState.isProcessing) spinRotation.value else 0f
                        }
                    ) {
                        MysticIconBadge(size = 56.dp, accentColor = OrakniumGold) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_rps_rock),
                                contentDescription = stringResource(R.string.rps_icon_description_rock),
                                modifier = Modifier.size(32.dp)
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                            MysticIconBadge(size = 56.dp, accentColor = OrakniumCyan) {
                                Image(
                                    painter = painterResource(id = R.drawable.ic_rps_paper),
                                    contentDescription = stringResource(R.string.rps_icon_description_paper),
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                            MysticIconBadge(size = 56.dp, accentColor = OrakniumGold) {
                                Image(
                                    painter = painterResource(id = R.drawable.ic_rps_scissors),
                                    contentDescription = stringResource(R.string.rps_icon_description_scissors),
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        val resultPane: @Composable () -> Unit = {
            MysticCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 20.dp,
                borderColor = OrakniumGold.copy(alpha = 0.45f),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp)
            ) {
                Text(
                    text = uiState.currentMessage,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = if (uiState.isProcessing) OrakniumTextSecondary else OrakniumTextPrimary,
                    textAlign = TextAlign.Center,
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

            if (noShakeInteractionPossible && uiState.currentMessage == initialGenericMessage) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = stringResource(id = R.string.rps_no_interaction_method_active),
                    style = MaterialTheme.typography.labelMedium,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.error
                )
            }

            GameHistoryDisplay(
                recentLogs = uiState.recentLogs,
                gameType = GameType.ROCK_PAPER_SCISSORS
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
                        rpsMedallion()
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
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    statusPill()
                    Spacer(modifier = Modifier.height(20.dp))
                    rpsMedallion()
                    Spacer(modifier = Modifier.height(20.dp))
                    resultPane()
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun RockPaperScissorsScreenPreview() {
    DivinationAppTheme {
        Text("RockPaperScissorsScreen Preview - ViewModel dependent")
    }
}
