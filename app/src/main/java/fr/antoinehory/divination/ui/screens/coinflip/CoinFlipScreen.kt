package fr.antoinehory.divination.ui.screens.coinflip

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.runtime.derivedStateOf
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
import fr.antoinehory.divination.viewmodels.CoinFace
import fr.antoinehory.divination.viewmodels.CoinFlipViewModel
import fr.antoinehory.divination.viewmodels.InteractionDetectViewModel
import kotlin.math.PI
import kotlin.math.sin

/**
 * Composable function for the Coin Flip game screen with 3D coin flip physics and SHA-256 entropy trace.
 */
@Composable
fun CoinFlipScreen(
    onNavigateBack: () -> Unit,
    interactionViewModel: InteractionDetectViewModel = hiltViewModel(),
    coinFlipViewModel: CoinFlipViewModel = hiltViewModel(),
    onNavigateToStats: (GameType) -> Unit
) {
    val uiState by coinFlipViewModel.uiState.collectAsStateWithLifecycle()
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
    val currentIsFlipping by rememberUpdatedState(uiState.isFlipping)
    val currentFeedback by rememberUpdatedState(feedback)
    LaunchedEffect(interactionViewModel, coinFlipViewModel, lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            interactionViewModel.interactionTriggered.collect { event ->
                if (!currentIsFlipping) {
                    val trigger = event.toEntropyTrigger()
                    currentFeedback.perform(
                        haptic = if (trigger.triggeredByShake) OrakniumHapticCue.SHAKE_TRIGGER else OrakniumHapticCue.SELECT,
                        sound = ChillSoundCue.CARD_DRAW
                    )
                    coinFlipViewModel.performCoinFlip(trigger)
                }
            }
        }
    }

    val flipRotation = remember { Animatable(0f) }
    val flipArcProgress = remember { Animatable(0f) }
    val landingScale = remember { Animatable(1f) }

    LaunchedEffect(uiState.flipTrigger, uiState.isFlipping) {
        if (uiState.isFlipping) {
            flipRotation.snapTo(0f)
            flipArcProgress.snapTo(0f)
            flipArcProgress.animateTo(1f, tween(durationMillis = 860, easing = LinearEasing))
        } else if (uiState.flipTrigger > 0) {
            feedback.perform(haptic = OrakniumHapticCue.REVEAL, sound = ChillSoundCue.STONE_CAST)
            flipRotation.snapTo(0f)
            flipArcProgress.snapTo(0f)
            landingScale.snapTo(1.1f)
            landingScale.animateTo(1f, tween(durationMillis = 240, easing = FastOutSlowInEasing))
        }
    }

    LaunchedEffect(uiState.flipTrigger, uiState.isFlipping) {
        if (uiState.isFlipping) {
            flipRotation.animateTo(1080f, tween(durationMillis = 860, easing = FastOutSlowInEasing))
        }
    }

    val isBackSideDuringFlip by remember {
        derivedStateOf {
            val norm = ((flipRotation.value % 360f) + 360f) % 360f
            norm in 90f..270f
        }
    }

    val textAlpha by animateFloatAsState(
        targetValue = if (uiState.isFlipping) 0.6f else 1f,
        animationSpec = tween(durationMillis = 260),
        label = "coinTextAlpha"
    )

    val initialGenericMessage = stringResource(id = R.string.coin_flip_initial_prompt_generic)
    val noShakeInteractionPossible =
        interactionPrefs.activeInteractionMode == InteractionMode.SHAKE && !isShakeAvailable
    val tapEnabled = !uiState.isFlipping && interactionPrefs.activeInteractionMode == InteractionMode.TAP

    if (showEntropyDialog) {
        uiState.lastEntropySnapshot?.let { snapshot ->
            EntropyTraceDialog(
                snapshot = snapshot,
                onDismiss = { showEntropyDialog = false }
            )
        }
    }

    AppScaffold(
        title = stringResource(id = R.string.coin_flip_screen_title),
        canNavigateBack = true,
        onNavigateBack = onNavigateBack,
        actions = {
            IconButton(onClick = { onNavigateToStats(GameType.COIN_FLIP) }) {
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

        val coinPedestal: @Composable () -> Unit = {
            Box(
                modifier = Modifier
                    .size(204.dp)
                    .drawWithCache {
                        val centerOffset = androidx.compose.ui.geometry.Offset(size.width / 2f, size.height / 2f)
                        val r = size.minDimension * 0.48f
                        val aura = Brush.radialGradient(
                            colors = listOf(
                                OrakniumGold.copy(alpha = 0.24f),
                                OrakniumVioletGlow.copy(alpha = 0.5f),
                                Color.Transparent
                            ),
                            center = centerOffset,
                            radius = r
                        )
                        val ringStroke = Stroke(width = 1.4.dp.toPx())
                        onDrawBehind {
                            drawCircle(brush = aura, radius = r, center = centerOffset)
                            drawCircle(
                                color = OrakniumGold.copy(alpha = 0.35f),
                                radius = r * 0.88f,
                                center = centerOffset,
                                style = ringStroke
                            )
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                val displayedFace = when {
                    uiState.isFlipping -> if (isBackSideDuringFlip) CoinFace.TAILS else CoinFace.HEADS
                    uiState.coinFace != null -> uiState.coinFace
                    else -> CoinFace.HEADS
                }
                val drawableRes = if (displayedFace == CoinFace.HEADS) R.drawable.ic_heads else R.drawable.ic_tails
                val contentDesc = if (displayedFace == CoinFace.HEADS) {
                    stringResource(R.string.coin_flip_result_heads_image_description)
                } else {
                    stringResource(R.string.coin_flip_result_tails_image_description)
                }
                val isIdleBeforeFirstFlip = uiState.coinFace == null && !uiState.isFlipping

                Image(
                    painter = painterResource(id = drawableRes),
                    contentDescription = contentDesc,
                    modifier = Modifier
                        .size(152.dp)
                        .graphicsLayer {
                            val angle = if (uiState.isFlipping) flipRotation.value else 0f
                            rotationY = angle
                            cameraDistance = 12f * density
                            translationY = if (uiState.isFlipping) {
                                -sin(flipArcProgress.value * PI).toFloat() * 34.dp.toPx()
                            } else {
                                0f
                            }
                            val baseScale = if (uiState.isFlipping) 1.05f else landingScale.value
                            scaleX = if (uiState.isFlipping && isBackSideDuringFlip) -baseScale else baseScale
                            scaleY = baseScale
                            alpha = if (isIdleBeforeFirstFlip) 0.55f else 1f
                        }
                )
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
                    text = uiState.message,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = if (uiState.isFlipping) OrakniumTextSecondary else OrakniumTextPrimary,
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

            if (noShakeInteractionPossible && uiState.message == initialGenericMessage) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = stringResource(id = R.string.coin_flip_no_interaction_method_active),
                    style = MaterialTheme.typography.labelMedium,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.error
                )
            }

            GameHistoryDisplay(
                recentLogs = uiState.recentLogs,
                gameType = GameType.COIN_FLIP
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
                        Spacer(modifier = Modifier.height(20.dp))
                        coinPedestal()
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
                    Spacer(modifier = Modifier.height(22.dp))
                    coinPedestal()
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
fun CoinFlipScreenPreview() {
    DivinationAppTheme {
        Text("CoinFlipScreen Preview - ViewModel dependent")
    }
}
