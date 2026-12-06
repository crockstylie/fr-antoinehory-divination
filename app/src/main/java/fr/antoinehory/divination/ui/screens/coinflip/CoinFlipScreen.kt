package fr.antoinehory.divination.ui.screens.coinflip

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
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
import fr.antoinehory.divination.ui.common.GameHistoryDisplay
import fr.antoinehory.divination.ui.theme.DivinationAppTheme
import fr.antoinehory.divination.viewmodels.CoinFace
import fr.antoinehory.divination.viewmodels.CoinFlipViewModel
import fr.antoinehory.divination.viewmodels.InteractionDetectViewModel

/**
 * Composable function for the Coin Flip game screen.
 */
@Composable
fun CoinFlipScreen(
    onNavigateBack: () -> Unit,
    interactionViewModel: InteractionDetectViewModel = hiltViewModel(),
    coinFlipViewModel: CoinFlipViewModel = hiltViewModel(),
    onNavigateToStats: (GameType) -> Unit,
    onNavigateToInfo: () -> Unit
) {
    val uiState by coinFlipViewModel.uiState.collectAsStateWithLifecycle()
    val interactionPrefs by interactionViewModel.interactionPreferences.collectAsStateWithLifecycle()
    val isShakeAvailable by interactionViewModel.isShakeAvailable.collectAsStateWithLifecycle()

    LifecycleResumeEffect(interactionViewModel) {
        interactionViewModel.setDetectionActive(true)
        onPauseOrDispose {
            interactionViewModel.setDetectionActive(false)
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    val currentIsFlipping by rememberUpdatedState(uiState.isFlipping)
    LaunchedEffect(interactionViewModel, coinFlipViewModel, lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            interactionViewModel.interactionTriggered.collect {
                if (!currentIsFlipping) {
                    coinFlipViewModel.performCoinFlip()
                }
            }
        }
    }

    val imageAlpha by animateFloatAsState(
        targetValue = if (uiState.isFlipping || uiState.coinFace == null) 0f else 1f,
        animationSpec = tween(durationMillis = 300, delayMillis = if (uiState.isFlipping) 0 else 100),
        label = "coinImageAlpha"
    )
    val textAlpha by animateFloatAsState(
        targetValue = if (uiState.isFlipping && uiState.coinFace == null) 0.6f else 1f,
        animationSpec = tween(durationMillis = 300),
        label = "coinTextAlpha"
    )

    AppScaffold(
        title = stringResource(id = R.string.coin_flip_screen_title),
        canNavigateBack = true,
        onNavigateBack = onNavigateBack,
        bottomBar = {
            BottomAppNavigationBar(
                onSettingsClick = {},
                onStatsClick = { onNavigateToStats(GameType.COIN_FLIP) },
                onInfoClick = onNavigateToInfo,
                showSettingsButton = false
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
                        if (!uiState.isFlipping && interactionPrefs.activeInteractionMode == InteractionMode.TAP) {
                            interactionViewModel.userTappedScreen()
                        }
                    }
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            val initialGenericMessage = stringResource(id = R.string.coin_flip_initial_prompt_generic)
            val noShakeInteractionPossible =
                interactionPrefs.activeInteractionMode == InteractionMode.SHAKE && !isShakeAvailable

            if (noShakeInteractionPossible && uiState.message == initialGenericMessage) {
                Text(
                    text = stringResource(id = R.string.coin_flip_no_interaction_method_active),
                    style = MaterialTheme.typography.labelMedium,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Box(
                modifier = Modifier.size(150.dp),
                contentAlignment = Alignment.Center
            ) {
                if (uiState.coinFace != null && !uiState.isFlipping) {
                    val drawableRes = if (uiState.coinFace == CoinFace.HEADS) R.drawable.ic_heads else R.drawable.ic_tails
                    val contentDesc = if (uiState.coinFace == CoinFace.HEADS) {
                        stringResource(R.string.coin_flip_result_heads_image_description)
                    } else {
                        stringResource(R.string.coin_flip_result_tails_image_description)
                    }

                    Image(
                        painter = painterResource(id = drawableRes),
                        contentDescription = contentDesc,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer { alpha = imageAlpha }
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = uiState.message,
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.graphicsLayer { alpha = textAlpha }
            )

            GameHistoryDisplay(
                recentLogs = uiState.recentLogs,
                gameType = GameType.COIN_FLIP
            )

            Spacer(modifier = Modifier.height(16.dp))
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
