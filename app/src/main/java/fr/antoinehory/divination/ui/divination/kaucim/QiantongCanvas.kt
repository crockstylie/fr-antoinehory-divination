package fr.antoinehory.divination.ui.divination.kaucim

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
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

/**
 * Animated visual of the bamboo Qiantong cylinder (`ic_kau_cim_tube`) with gentle temple sway
 * and amplified shaking when a stick is actively being shaken out.
 */
@Composable
fun QiantongTubeVisual(
    isShaking: Boolean,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "QiantongSway")
    val idleTilt by infiniteTransition.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "QiantongIdleTilt"
    )
    val activeTilt by infiniteTransition.animateFloat(
        initialValue = -14f,
        targetValue = 14f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 110, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "QiantongActiveTilt"
    )
    val liftY by animateFloatAsState(
        targetValue = if (isShaking) -12f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "QiantongLift"
    )

    Box(
        modifier = modifier.size(136.dp),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_kau_cim_tube),
            contentDescription = stringResource(id = R.string.a11y_qiantong_tube),
            modifier = Modifier
                .size(124.dp)
                .graphicsLayer {
                    rotationZ = if (isShaking) activeTilt else idleTilt
                    translationY = liftY
                }
        )
    }
}

/**
 * Visual pair of crescent Jiaobei moon blocks showing flat Yang (`ic_kau_cim_jiaobei_yang`)
 * and curved Yin (`ic_kau_cim_jiaobei_yin`) orientations.
 */
@Composable
fun JiaobeiBlocksVisual(
    outcome: JiaobeiThrowOutcome?,
    isTossing: Boolean,
    modifier: Modifier = Modifier
) {
    val firstYang = outcome?.firstBlockYang ?: true
    val secondYang = outcome?.secondBlockYang ?: false

    val spinDeg by animateFloatAsState(
        targetValue = if (isTossing) 180f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "JiaobeiTossSpin"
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
                    rotationZ = -18f + spinDeg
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
                    rotationZ = 18f - spinDeg
                }
        )
    }
}
