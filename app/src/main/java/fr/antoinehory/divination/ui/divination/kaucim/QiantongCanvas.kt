package fr.antoinehory.divination.ui.divination.kaucim

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import fr.antoinehory.divination.R
import fr.antoinehory.divination.domain.divination.kaucim.JiaobeiThrowOutcome
import fr.antoinehory.divination.ui.common.ThrowMotionMath
import fr.antoinehory.divination.ui.common.feedback.LocalOrakniumFeedback
import fr.antoinehory.divination.ui.common.feedback.OrakniumHapticCue
import fr.antoinehory.divination.ui.common.rememberActiveShakeWave
import fr.antoinehory.divination.ui.common.rememberCastTimeline
import fr.antoinehory.divination.ui.common.rememberReducedMotionEnabled

/**
 * Animated visual of the bamboo Qiantong cylinder (`ic_kau_cim_tube`) with gentle temple sway,
 * vigorous vertical/angular shaking during draws, and visual emergence of the chosen bamboo stick
 * (`ic_kau_cim_stick`) out of the cylinder mouth (`graphicsLayer`, 60 fps, ADR-032).
 */
@Composable
fun QiantongTubeVisual(
    isShaking: Boolean,
    modifier: Modifier = Modifier
) {
    val reducedMotion = rememberReducedMotionEnabled()
    val infiniteTransition = rememberInfiniteTransition(label = "QiantongSway")
    val idleTilt by infiniteTransition.animateFloat(
        initialValue = -2.5f,
        targetValue = 2.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "QiantongIdleTilt"
    )
    val shakeWave = rememberActiveShakeWave(
        isActive = isShaking,
        reducedMotion = reducedMotion,
        cycleDurationMs = 360
    )
    val stickEmergence = rememberCastTimeline(
        triggerKey = isShaking,
        animate = isShaking,
        reducedMotion = reducedMotion,
        durationMs = 360
    )

    Box(
        modifier = modifier.size(144.dp),
        contentAlignment = Alignment.Center
    ) {
        // Chosen bamboo stick emerging smoothly from the top of the cylinder while shaking
        Image(
            painter = painterResource(id = R.drawable.ic_kau_cim_stick),
            contentDescription = null,
            modifier = Modifier
                .size(56.dp)
                .graphicsLayer {
                    val p = if (isShaking) stickEmergence.value else 0f
                    val eased = ThrowMotionMath.easeOutCubic(p)
                    alpha = if (isShaking) (p * 3.5f).coerceIn(0f, 1f) else 0f
                    translationY = -10f - eased * 94f
                    translationX = ThrowMotionMath.dampedShakeWave(shakeWave.value, 5f) * 8f
                    rotationZ = -8f + ThrowMotionMath.dampedShakeWave(shakeWave.value, 4.5f) * 14f
                    val s = 0.85f + eased * 0.25f
                    scaleX = s
                    scaleY = s
                }
        )

        Image(
            painter = painterResource(id = R.drawable.ic_kau_cim_tube),
            contentDescription = stringResource(id = R.string.a11y_qiantong_tube),
            modifier = Modifier
                .size(124.dp)
                .graphicsLayer {
                    if (isShaking && !reducedMotion) {
                        val w = ThrowMotionMath.dampedShakeWave(shakeWave.value, 6f)
                        rotationZ = w * 18f
                        translationX = w * 10f
                        translationY = -kotlin.math.abs(ThrowMotionMath.agitationPhaseCos(shakeWave.value * 2f)) * 18f
                    } else {
                        rotationZ = if (reducedMotion) 0f else idleTilt
                        translationY = 0f
                    }
                }
        )
    }
}

/**
 * Visual pair of crescent Jiaobei moon blocks showing flat Yang (`ic_kau_cim_jiaobei_yang`)
 * and curved Yin (`ic_kau_cim_jiaobei_yin`) orientations with parabolic bell-arc toss,
 * multi-turn spin, and staggered landing bounce (`graphicsLayer`, 60 fps, ADR-032).
 */
@Composable
fun JiaobeiBlocksVisual(
    outcome: JiaobeiThrowOutcome?,
    isTossing: Boolean,
    modifier: Modifier = Modifier
) {
    val firstYang = outcome?.firstBlockYang ?: true
    val secondYang = outcome?.secondBlockYang ?: false
    val reducedMotion = rememberReducedMotionEnabled()
    val feedback = LocalOrakniumFeedback.current

    val tossWave = rememberActiveShakeWave(
        isActive = isTossing,
        reducedMotion = reducedMotion,
        cycleDurationMs = 360
    )
    val landProgress = rememberCastTimeline(
        triggerKey = outcome,
        animate = outcome != null && !isTossing,
        reducedMotion = reducedMotion,
        durationMs = 640,
        onImpact = { feedback.perform(haptic = OrakniumHapticCue.SELECT) }
    )

    val outcomeLabel = outcome?.let { stringResource(id = it.result.nameRes) } ?: "—"
    val blocksDesc = stringResource(id = R.string.a11y_jiaobei_blocks_fmt, outcomeLabel)

    Row(
        modifier = modifier.semantics(mergeDescendants = true) {
            contentDescription = blocksDesc
        },
        horizontalArrangement = Arrangement.spacedBy(18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(
                id = if (firstYang) R.drawable.ic_kau_cim_jiaobei_yang else R.drawable.ic_kau_cim_jiaobei_yin
            ),
            contentDescription = null,
            modifier = Modifier
                .size(74.dp)
                .graphicsLayer {
                    if (isTossing && !reducedMotion) {
                        val w = ThrowMotionMath.dampedShakeWave(tossWave.value, 4.5f)
                        translationY = -44f + ThrowMotionMath.agitationPhaseCos(tossWave.value * 2f) * 18f
                        translationX = w * 8f
                        rotationZ = -18f + tossWave.value * 360f
                        rotationX = tossWave.value * 360f
                    } else {
                        val p = ThrowMotionMath.staggerProgress(landProgress.value, 0, 2, 0.25f)
                        translationY = ThrowMotionMath.parabolicArcOffset(p, 56f) +
                            ThrowMotionMath.impactBounceOffset(p, 14f)
                        rotationZ = -18f + ThrowMotionMath.decayingSpin(p, 240f, -1f)
                        val s = ThrowMotionMath.ballisticScale(p, startScale = 0.65f, apexBoost = 0.22f)
                        scaleX = s
                        scaleY = s
                    }
                }
        )
        Image(
            painter = painterResource(
                id = if (secondYang) R.drawable.ic_kau_cim_jiaobei_yang else R.drawable.ic_kau_cim_jiaobei_yin
            ),
            contentDescription = null,
            modifier = Modifier
                .size(74.dp)
                .graphicsLayer {
                    if (isTossing && !reducedMotion) {
                        val w = ThrowMotionMath.dampedShakeWave(tossWave.value, 5f)
                        translationY = -48f - ThrowMotionMath.agitationPhaseCos(tossWave.value * 2f) * 18f
                        translationX = -w * 8f
                        rotationZ = 18f - tossWave.value * 360f
                        rotationX = -tossWave.value * 360f
                    } else {
                        val p = ThrowMotionMath.staggerProgress(landProgress.value, 1, 2, 0.25f)
                        translationY = ThrowMotionMath.parabolicArcOffset(p, 62f) +
                            ThrowMotionMath.impactBounceOffset(p, 16f)
                        rotationZ = 18f + ThrowMotionMath.decayingSpin(p, 260f, 1f)
                        val s = ThrowMotionMath.ballisticScale(p, startScale = 0.65f, apexBoost = 0.22f)
                        scaleX = s
                        scaleY = s
                    }
                }
        )
    }
}
