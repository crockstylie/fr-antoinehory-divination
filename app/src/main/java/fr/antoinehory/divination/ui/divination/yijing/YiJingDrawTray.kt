package fr.antoinehory.divination.ui.divination.yijing

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import fr.antoinehory.divination.R
import fr.antoinehory.divination.domain.divination.yijing.YiJingCastLineOutcome
import fr.antoinehory.divination.domain.divination.yijing.YiJingMethod
import fr.antoinehory.divination.domain.divination.yijing.YiJingSpreadType
import fr.antoinehory.divination.domain.divination.yijing.YiJingTrigram
import fr.antoinehory.divination.domain.model.EntropyTrigger
import fr.antoinehory.divination.ui.common.MysticCard
import fr.antoinehory.divination.ui.common.MysticStatusPill
import fr.antoinehory.divination.ui.common.ThrowMotionMath
import fr.antoinehory.divination.ui.common.feedback.LocalOrakniumFeedback
import fr.antoinehory.divination.ui.common.feedback.OrakniumHapticCue
import fr.antoinehory.divination.ui.common.rememberActiveShakeWave
import fr.antoinehory.divination.ui.common.rememberCastTimeline
import fr.antoinehory.divination.ui.common.rememberReducedMotionEnabled
import fr.antoinehory.divination.ui.divination.OracleIntentionGuidanceCard
import fr.antoinehory.divination.ui.theme.OrakniumBackground
import fr.antoinehory.divination.ui.theme.OrakniumCyan
import fr.antoinehory.divination.ui.theme.OrakniumEmerald
import fr.antoinehory.divination.ui.theme.OrakniumGold
import fr.antoinehory.divination.ui.theme.OrakniumSurface
import fr.antoinehory.divination.ui.theme.OrakniumSurfaceElevated
import fr.antoinehory.divination.ui.theme.OrakniumTextPrimary
import fr.antoinehory.divination.ui.theme.OrakniumTextSecondary
import kotlin.math.hypot

/**
 * Interactive Yi Jing line-casting arena supporting both Three Coins and 49 Yarrow Stalks,
 * Step-by-Step Tap/Shake casts (with touch coordinate/duration entropy) and Lightning reveal,
 * building the 6-line hexagram live from bottom to top.
 */
@Composable
fun YiJingDrawTray(
    method: YiJingMethod,
    castOutcomes: List<YiJingCastLineOutcome>,
    isAutoCasting: Boolean,
    isTransitioning: Boolean,
    isShakeModeActive: Boolean,
    onCastNextLine: (EntropyTrigger) -> Unit,
    modifier: Modifier = Modifier
) {
    val spread = YiJingSpreadType.fromMethod(method)
    val currentIndex = castOutcomes.size.coerceAtMost(5)
    val lastOutcome = castOutcomes.lastOrNull()
    val lowerTrigram = if (castOutcomes.size >= 3) {
        YiJingTrigram.fromLines(
            line1Yang = castOutcomes[0].lineValue.isYang,
            line2Yang = castOutcomes[1].lineValue.isYang,
            line3Yang = castOutcomes[2].lineValue.isYang
        )
    } else {
        null
    }

    val statusText = when {
        isAutoCasting -> stringResource(id = R.string.yijing_drawing_lightning_progress)
        isShakeModeActive -> stringResource(id = R.string.yijing_drawing_shake_instruction)
        else -> stringResource(id = R.string.yijing_drawing_tap_instruction)
    }
    val statusIcon = when {
        isAutoCasting -> Icons.Outlined.Bolt
        isShakeModeActive -> Icons.Outlined.Vibration
        else -> Icons.Outlined.AutoAwesome
    }
    val statusAccent = if (isShakeModeActive || isAutoCasting) OrakniumCyan else OrakniumGold

    val tapAccessibilityLabel = stringResource(id = R.string.yijing_drawing_tap_instruction)
    val canTapArena = !isAutoCasting && !isTransitioning && castOutcomes.size < 6

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        MysticStatusPill(
            text = statusText,
            icon = statusIcon,
            accentColor = statusAccent
        )

        OracleIntentionGuidanceCard(
            guidanceText = stringResource(id = spread.intentionRes),
            guidanceKey = "YIJING_${method.name}"
        )

        MysticCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 18.dp,
            borderColor = OrakniumGold.copy(alpha = 0.42f),
            contentPadding = PaddingValues(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(
                        id = R.string.yijing_drawing_progress_fmt,
                        (castOutcomes.size + 1).coerceAtMost(6)
                    ),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = OrakniumCyan
                )
                YiJingLineProgressDots(filledCount = castOutcomes.size)
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(
                    id = R.string.yijing_drawing_line_prompt_fmt,
                    currentIndex + 1,
                    stringResource(id = yiJingSlotTitleRes(currentIndex))
                ),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = OrakniumGold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = stringResource(id = yiJingSlotDescriptionRes(currentIndex)),
                style = MaterialTheme.typography.bodySmall,
                color = OrakniumTextSecondary
            )

            AnimatedVisibility(
                visible = lowerTrigram != null,
                enter = fadeIn()
            ) {
                if (lowerTrigram != null) {
                    Column {
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = OrakniumSurfaceElevated,
                            border = BorderStroke(1.dp, OrakniumEmerald.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = stringResource(
                                    id = R.string.yijing_lower_trigram_revealed_fmt,
                                    lowerTrigram.unicode,
                                    stringResource(id = lowerTrigram.nameRes)
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = OrakniumEmerald,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }
        }

        // Interactive Hexagram Building Arena (Tap captures touch X/Y & duration for entropy)
        val arenaShape = RoundedCornerShape(22.dp)
        val arenaPressScale = remember { Animatable(1f) }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(arenaShape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            OrakniumSurfaceElevated.copy(alpha = 0.92f),
                            OrakniumSurface.copy(alpha = 0.96f)
                        )
                    )
                )
                .border(
                    BorderStroke(
                        width = 1.5.dp,
                        color = if (canTapArena) OrakniumGold.copy(alpha = 0.55f) else OrakniumCyan.copy(alpha = 0.45f)
                    ),
                    shape = arenaShape
                )
                .semantics {
                    role = Role.Button
                    contentDescription = tapAccessibilityLabel
                }
                .pointerInput(canTapArena, castOutcomes.size) {
                    if (!canTapArena) return@pointerInput
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val downTime = down.uptimeMillis
                        val up = waitForUpOrCancellation()
                        if (up != null) {
                            val moveDistance = hypot(
                                (up.position.x - down.position.x).toDouble(),
                                (up.position.y - down.position.y).toDouble()
                            )
                            if (moveDistance < 48.0) {
                                val duration = (up.uptimeMillis - downTime).coerceAtLeast(1L)
                                onCastNextLine(
                                    EntropyTrigger(
                                        triggeredByShake = false,
                                        touchX = up.position.x,
                                        touchY = up.position.y,
                                        pressDurationMs = duration
                                    )
                                )
                            }
                        }
                    }
                }
                .graphicsLayer {
                    scaleX = arenaPressScale.value
                    scaleY = arenaPressScale.value
                }
                .padding(horizontal = 20.dp, vertical = 18.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Live 6-line hexagram built bottom-to-top
                YiJingHexagramCanvas(
                    lines = List(6) { index -> castOutcomes.getOrNull(index)?.lineValue },
                    showGhostSlots = true,
                    showMutantMarkers = true,
                    modifier = Modifier.size(width = 168.dp, height = 148.dp)
                )

                // Latest line cast visual feedback (3 Coins or 49 Yarrow Stalks)
                if (lastOutcome != null) {
                    LatestLineCastBanner(
                        method = method,
                        outcome = lastOutcome,
                        castCount = castOutcomes.size,
                        isCasting = isAutoCasting || isTransitioning
                    )
                } else {
                    IdleMethodPrompt(
                        method = method,
                        isCasting = isAutoCasting || isTransitioning
                    )
                }
            }
        }
    }
}

@Composable
private fun IdleMethodPrompt(
    method: YiJingMethod,
    isCasting: Boolean
) {
    val reducedMotion = rememberReducedMotionEnabled()
    val shakeWave = rememberActiveShakeWave(
        isActive = isCasting,
        reducedMotion = reducedMotion,
        cycleDurationMs = 360
    )

    Row(
        modifier = Modifier.graphicsLayer {
            val w = ThrowMotionMath.dampedShakeWave(shakeWave.value, 5f)
            translationX = w * 10f
            translationY = -kotlin.math.abs(w) * 14f
        },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (method == YiJingMethod.THREE_COINS) {
            repeat(3) { index ->
                Image(
                    painter = painterResource(
                        id = if (index % 2 == 0) R.drawable.ic_yijing_coin_yang else R.drawable.ic_yijing_coin_yin
                    ),
                    contentDescription = null,
                    modifier = Modifier
                        .size(34.dp)
                        .graphicsLayer {
                            if (isCasting && !reducedMotion) {
                                rotationX = shakeWave.value * 360f
                                rotationZ = ThrowMotionMath.dampedShakeWave(shakeWave.value, 6f) * 20f
                            }
                        }
                )
            }
        } else {
            Icon(
                painter = painterResource(id = R.drawable.ic_yijing_stalks),
                contentDescription = null,
                tint = OrakniumGold,
                modifier = Modifier
                    .size(38.dp)
                    .graphicsLayer {
                        if (isCasting && !reducedMotion) {
                            rotationZ = ThrowMotionMath.dampedShakeWave(shakeWave.value, 6f) * 16f
                        }
                    }
            )
        }
    }
}

@Composable
private fun LatestLineCastBanner(
    method: YiJingMethod,
    outcome: YiJingCastLineOutcome,
    castCount: Int,
    isCasting: Boolean
) {
    val reducedMotion = rememberReducedMotionEnabled()
    val feedback = LocalOrakniumFeedback.current
    val castProgress = rememberCastTimeline(
        triggerKey = castCount,
        animate = !isCasting,
        reducedMotion = reducedMotion,
        durationMs = 580,
        onImpact = { feedback.perform(haptic = OrakniumHapticCue.SELECT) }
    )
    val accent = if (outcome.lineValue.isMutant) OrakniumCyan else OrakniumGold

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (method == YiJingMethod.THREE_COINS && outcome.coinValues.size == 3) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                outcome.coinValues.forEachIndexed { idx, coinVal ->
                    val spinDir = if (idx % 2 == 0) 1f else -1f
                    Image(
                        painter = painterResource(
                            id = if (coinVal == 3) R.drawable.ic_yijing_coin_yang else R.drawable.ic_yijing_coin_yin
                        ),
                        contentDescription = null,
                        modifier = Modifier
                            .size(36.dp)
                            .graphicsLayer {
                                val p = ThrowMotionMath.staggerProgress(castProgress.value, idx, 3, 0.32f)
                                translationY = ThrowMotionMath.parabolicArcOffset(p, 52f) +
                                    ThrowMotionMath.impactBounceOffset(p, 10f)
                                rotationX = (1f - ThrowMotionMath.easeOutCubic(p)) * 540f * spinDir
                                rotationZ = ThrowMotionMath.decayingSpin(p, 180f, spinDir)
                                val s = ThrowMotionMath.ballisticScale(p, startScale = 0.65f, apexBoost = 0.25f)
                                scaleX = s
                                scaleY = s
                            }
                    )
                }
            }
            Text(
                text = stringResource(
                    id = R.string.yijing_coins_cast_fmt,
                    outcome.coinValues[0],
                    outcome.coinValues[1],
                    outcome.coinValues[2],
                    outcome.lineValue.numericValue
                ),
                style = MaterialTheme.typography.labelMedium,
                color = OrakniumTextSecondary,
                modifier = Modifier.graphicsLayer {
                    alpha = ThrowMotionMath.connectorFadeAlpha(castProgress.value, startFraction = 0.45f)
                }
            )
        } else if (outcome.stalkRemainders.size == 3) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Animated split of the yarrow stalk bundle into left & right halves before settling
                Icon(
                    painter = painterResource(id = R.drawable.ic_yijing_stalks),
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier
                        .size(28.dp)
                        .graphicsLayer {
                            val p = castProgress.value
                            val spread = kotlin.math.sin(p * Math.PI.toFloat()) * 16f
                            translationX = -spread
                            rotationZ = -spread * 0.8f
                        }
                )
                Icon(
                    painter = painterResource(id = R.drawable.ic_yijing_stalks),
                    contentDescription = null,
                    tint = accent.copy(alpha = 0.85f),
                    modifier = Modifier
                        .size(28.dp)
                        .graphicsLayer {
                            val p = castProgress.value
                            val spread = kotlin.math.sin(p * Math.PI.toFloat()) * 16f
                            translationX = spread
                            rotationZ = spread * 0.8f
                        }
                )
                Text(
                    text = stringResource(
                        id = R.string.yijing_yarrow_cast_fmt,
                        outcome.stalkRemainders[0],
                        outcome.stalkRemainders[1],
                        outcome.stalkRemainders[2],
                        outcome.lineValue.numericValue
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = OrakniumTextSecondary,
                    modifier = Modifier.graphicsLayer {
                        alpha = ThrowMotionMath.connectorFadeAlpha(castProgress.value, startFraction = 0.45f)
                    }
                )
            }
        }

        Surface(
            modifier = Modifier.graphicsLayer {
                val a = ThrowMotionMath.connectorFadeAlpha(castProgress.value, startFraction = 0.35f)
                alpha = a
                val s = 0.88f + a * 0.12f
                scaleX = s
                scaleY = s
            },
            shape = RoundedCornerShape(50),
            color = OrakniumBackground.copy(alpha = 0.72f),
            border = BorderStroke(1.dp, accent.copy(alpha = 0.65f))
        ) {
            Text(
                text = stringResource(id = outcome.lineValue.labelRes),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = accent,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
            )
        }
    }
}

@Composable
private fun YiJingLineProgressDots(filledCount: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        for (i in 0 until 6) {
            val isFilled = i < filledCount
            Box(
                modifier = Modifier
                    .size(9.dp)
                    .clip(CircleShape)
                    .background(if (isFilled) OrakniumGold else OrakniumTextSecondary.copy(alpha = 0.25f))
            )
        }
    }
}
