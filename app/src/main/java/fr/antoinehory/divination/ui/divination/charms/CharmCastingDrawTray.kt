package fr.antoinehory.divination.ui.divination.charms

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
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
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
import fr.antoinehory.divination.domain.divination.charms.CharmSpreadType
import fr.antoinehory.divination.domain.divination.charms.CharmSymbol
import fr.antoinehory.divination.domain.divination.model.DrawnSymbol
import fr.antoinehory.divination.domain.model.EntropyTrigger
import fr.antoinehory.divination.ui.common.MysticCard
import fr.antoinehory.divination.ui.common.MysticStatusPill
import fr.antoinehory.divination.ui.common.ThrowMotionMath
import fr.antoinehory.divination.ui.common.rememberActiveShakeWave
import fr.antoinehory.divination.ui.common.rememberDrawEmergence
import fr.antoinehory.divination.ui.common.rememberReducedMotionEnabled
import fr.antoinehory.divination.ui.divination.OracleIntentionGuidanceCard
import fr.antoinehory.divination.ui.theme.OrakniumBackground
import fr.antoinehory.divination.ui.theme.OrakniumCyan
import fr.antoinehory.divination.ui.theme.OrakniumGold
import fr.antoinehory.divination.ui.theme.OrakniumSurface
import fr.antoinehory.divination.ui.theme.OrakniumSurfaceElevated
import fr.antoinehory.divination.ui.theme.OrakniumTextPrimary
import fr.antoinehory.divination.ui.theme.OrakniumTextSecondary
import kotlin.math.hypot

/**
 * Interactive Charm Casting ritual tray supporting both spatial mat throws and
 * sequential velvet-pouch draws with Tap & Shake SHA-256 hardware entropy.
 */
@Composable
fun CharmCastingDrawTray(
    spread: CharmSpreadType,
    drawnCharms: List<DrawnSymbol<CharmSymbol>>,
    isAnimatingReveal: Boolean,
    isShakeModeActive: Boolean,
    onCastSpatial: (EntropyTrigger) -> Unit,
    onDrawBagCharm: (EntropyTrigger) -> Unit,
    modifier: Modifier = Modifier
) {
    val isSpatial = spread.isSpatialCast
    val statusText = when {
        isSpatial && isShakeModeActive -> stringResource(id = R.string.charm_drawing_cast_shake_instruction)
        isSpatial -> stringResource(id = R.string.charm_drawing_cast_tap_instruction)
        isShakeModeActive -> stringResource(id = R.string.charm_drawing_bag_shake_instruction)
        else -> stringResource(id = R.string.charm_drawing_bag_tap_instruction)
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        MysticStatusPill(
            text = statusText,
            icon = if (isShakeModeActive) Icons.Outlined.Vibration else Icons.Outlined.AutoAwesome,
            accentColor = if (isShakeModeActive) OrakniumCyan else OrakniumGold
        )

        OracleIntentionGuidanceCard(
            guidanceText = stringResource(id = spread.intentionRes),
            guidanceKey = "CHARM_${spread.id}"
        )

        if (isSpatial) {
            SpatialCharmCastArena(
                spread = spread,
                enabled = !isAnimatingReveal,
                isShaking = isAnimatingReveal,
                tapContentDesc = statusText,
                onTriggerCast = onCastSpatial
            )
        } else {
            CharmBagDrawArena(
                spread = spread,
                drawnCharms = drawnCharms,
                enabled = !isAnimatingReveal && drawnCharms.size < spread.symbolCount,
                isShaking = isAnimatingReveal,
                tapContentDesc = statusText,
                onTriggerDraw = onDrawBagCharm
            )
        }
    }
}

@Composable
private fun SpatialCharmCastArena(
    spread: CharmSpreadType,
    enabled: Boolean,
    isShaking: Boolean,
    tapContentDesc: String,
    onTriggerCast: (EntropyTrigger) -> Unit
) {
    val arenaShape = RoundedCornerShape(24.dp)
    val reducedMotion = rememberReducedMotionEnabled()
    val shakeWave = rememberActiveShakeWave(
        isActive = isShaking,
        reducedMotion = reducedMotion,
        cycleDurationMs = 420
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(arenaShape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        OrakniumSurfaceElevated.copy(alpha = 0.94f),
                        OrakniumSurface.copy(alpha = 0.98f)
                    )
                )
            )
            .border(
                BorderStroke(
                    width = 1.6.dp,
                    color = if (enabled) OrakniumCyan.copy(alpha = 0.65f) else OrakniumGold.copy(alpha = 0.55f)
                ),
                shape = arenaShape
            )
            .semantics {
                role = Role.Button
                contentDescription = tapContentDesc
            }
            .pointerInput(enabled, spread) {
                if (!enabled) return@pointerInput
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val downTime = down.uptimeMillis
                    val up = waitForUpOrCancellation()
                    if (up != null) {
                        val moveDistance = hypot(
                            (up.position.x - down.position.x).toDouble(),
                            (up.position.y - down.position.y).toDouble()
                        )
                        if (moveDistance < 54.0) {
                            onTriggerCast(
                                EntropyTrigger(
                                    triggeredByShake = false,
                                    touchX = up.position.x,
                                    touchY = up.position.y,
                                    pressDurationMs = (up.uptimeMillis - downTime).coerceAtLeast(1L)
                                )
                            )
                        }
                    }
                }
            }
            .padding(horizontal = 20.dp, vertical = 26.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(136.dp)
                    .graphicsLayer {
                        val w = ThrowMotionMath.dampedShakeWave(shakeWave.value, 5f)
                        translationX = w * 16f
                        translationY = ThrowMotionMath.agitationPhaseCos(shakeWave.value * 2f) * if (isShaking && !reducedMotion) 6f else 0f
                        rotationZ = w * 12f
                        val scaleBump = if (isShaking && !reducedMotion) 1.04f else 1f
                        scaleX = scaleBump
                        scaleY = scaleBump
                    }
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                OrakniumCyan.copy(alpha = 0.22f),
                                OrakniumBackground.copy(alpha = 0.88f)
                            )
                        )
                    )
                    .border(2.dp, OrakniumCyan.copy(alpha = 0.62f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Image(
                            painter = painterResource(id = CharmSymbol.KEY.drawableRes),
                            contentDescription = null,
                            modifier = Modifier
                                .size(32.dp)
                                .graphicsLayer {
                                    val w = ThrowMotionMath.dampedShakeWave(shakeWave.value, 7f)
                                    translationX = w * 5f
                                    rotationZ = w * 26f
                                }
                        )
                        Image(
                            painter = painterResource(id = CharmSymbol.SIGNIFIER_RING.drawableRes),
                            contentDescription = null,
                            modifier = Modifier
                                .size(34.dp)
                                .graphicsLayer {
                                    val w = ThrowMotionMath.dampedShakeWave(shakeWave.value, 6f)
                                    translationX = -w * 5f
                                    rotationZ = -w * 24f
                                }
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Image(
                            painter = painterResource(id = CharmSymbol.MOON.drawableRes),
                            contentDescription = null,
                            modifier = Modifier
                                .size(30.dp)
                                .graphicsLayer {
                                    val w = ThrowMotionMath.dampedShakeWave(shakeWave.value, 6.5f)
                                    translationY = w * 5f
                                    rotationZ = w * 20f
                                }
                        )
                        Image(
                            painter = painterResource(id = CharmSymbol.HEART.drawableRes),
                            contentDescription = null,
                            modifier = Modifier
                                .size(30.dp)
                                .graphicsLayer {
                                    val w = ThrowMotionMath.dampedShakeWave(shakeWave.value, 7.5f)
                                    translationY = -w * 5f
                                    rotationZ = -w * 28f
                                }
                        )
                        Image(
                            painter = painterResource(id = CharmSymbol.STAR.drawableRes),
                            contentDescription = null,
                            modifier = Modifier
                                .size(30.dp)
                                .graphicsLayer {
                                    val w = ThrowMotionMath.dampedShakeWave(shakeWave.value, 5.5f)
                                    translationX = w * 4f
                                    rotationZ = w * 22f
                                }
                        )
                    }
                }
            }

            Text(
                text = stringResource(id = R.string.charm_drawing_cast_pouch_title, spread.symbolCount),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = OrakniumGold,
                textAlign = TextAlign.Center
            )

            Text(
                text = stringResource(id = R.string.charm_drawing_cast_pouch_subtitle_fmt),
                style = MaterialTheme.typography.bodySmall,
                color = OrakniumTextSecondary,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun CharmBagDrawArena(
    spread: CharmSpreadType,
    drawnCharms: List<DrawnSymbol<CharmSymbol>>,
    enabled: Boolean,
    isShaking: Boolean,
    tapContentDesc: String,
    onTriggerDraw: (EntropyTrigger) -> Unit
) {
    val currentSlotIndex = drawnCharms.size.coerceAtMost(spread.symbolCount - 1)
    val lastDrawn = drawnCharms.lastOrNull()
    val reducedMotion = rememberReducedMotionEnabled()
    val pouchShake = rememberActiveShakeWave(
        isActive = isShaking,
        reducedMotion = reducedMotion,
        cycleDurationMs = 360
    )

    MysticCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 18.dp,
        borderColor = OrakniumCyan.copy(alpha = 0.45f),
        contentPadding = PaddingValues(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(
                    id = R.string.charm_drawing_bag_progress_fmt,
                    (drawnCharms.size + 1).coerceAtMost(spread.symbolCount),
                    spread.symbolCount
                ),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = OrakniumCyan
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                for (i in 0 until spread.symbolCount) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(
                                if (i < drawnCharms.size) {
                                    OrakniumGold
                                } else {
                                    OrakniumTextSecondary.copy(alpha = 0.25f)
                                }
                            )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = stringResource(id = charmSlotTitleRes(spread, currentSlotIndex)),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = OrakniumGold
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = stringResource(id = charmSlotDescRes(spread, currentSlotIndex)),
            style = MaterialTheme.typography.bodySmall,
            color = OrakniumTextSecondary
        )
    }

    if (lastDrawn != null) {
        val emergence = rememberDrawEmergence(
            triggerKey = drawnCharms.size,
            reducedMotion = reducedMotion,
            durationMs = 340
        )

        val accent = if (lastDrawn.isReversed) OrakniumCyan else OrakniumGold
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    val p = emergence.value
                    val s = ThrowMotionMath.ballisticScale(p, startScale = 0.72f, apexBoost = 0.08f)
                    scaleX = s
                    scaleY = s
                    translationY = (1f - ThrowMotionMath.easeOutCubic(p)) * 42f
                    alpha = (p * 2.5f).coerceIn(0f, 1f)
                },
            shape = RoundedCornerShape(16.dp),
            color = OrakniumSurfaceElevated.copy(alpha = 0.88f),
            border = BorderStroke(1.dp, accent.copy(alpha = 0.5f))
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(OrakniumBackground.copy(alpha = 0.85f))
                        .border(1.4.dp, accent.copy(alpha = 0.7f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = lastDrawn.symbol.drawableRes),
                        contentDescription = stringResource(id = lastDrawn.symbol.nameRes),
                        modifier = Modifier
                            .size(34.dp)
                            .alpha(if (lastDrawn.isReversed) 0.62f else 1f)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(id = lastDrawn.symbol.nameRes),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = OrakniumTextPrimary
                    )
                    Text(
                        text = if (lastDrawn.isReversed) {
                            stringResource(id = R.string.charm_face_down_badge)
                        } else {
                            stringResource(id = lastDrawn.symbol.themeRes)
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = accent
                    )
                }
            }
        }
    }

    val pouchShape = RoundedCornerShape(22.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(pouchShape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        OrakniumSurfaceElevated.copy(alpha = 0.92f),
                        OrakniumSurface.copy(alpha = 0.98f)
                    )
                )
            )
            .border(
                BorderStroke(
                    width = 1.5.dp,
                    color = if (enabled) OrakniumCyan.copy(alpha = 0.62f) else OrakniumGold.copy(alpha = 0.45f)
                ),
                shape = pouchShape
            )
            .semantics {
                role = Role.Button
                contentDescription = tapContentDesc
            }
            .pointerInput(enabled, drawnCharms.size) {
                if (!enabled) return@pointerInput
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val downTime = down.uptimeMillis
                    val up = waitForUpOrCancellation()
                    if (up != null) {
                        val moveDistance = hypot(
                            (up.position.x - down.position.x).toDouble(),
                            (up.position.y - down.position.y).toDouble()
                        )
                        if (moveDistance < 54.0) {
                            onTriggerDraw(
                                EntropyTrigger(
                                    triggeredByShake = false,
                                    touchX = up.position.x,
                                    touchY = up.position.y,
                                    pressDurationMs = (up.uptimeMillis - downTime).coerceAtLeast(1L)
                                )
                            )
                        }
                    }
                }
            }
            .padding(vertical = 24.dp, horizontal = 20.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(92.dp)
                    .graphicsLayer {
                        val w = ThrowMotionMath.dampedShakeWave(pouchShake.value, 5f)
                        rotationZ = w * 12f
                        translationX = w * 8f
                    }
                    .clip(CircleShape)
                    .background(OrakniumCyan.copy(alpha = 0.14f))
                    .border(1.5.dp, OrakniumCyan.copy(alpha = 0.55f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_charm_casting_menu),
                    contentDescription = null,
                    tint = OrakniumCyan,
                    modifier = Modifier.size(54.dp)
                )
            }
            Text(
                text = tapContentDesc,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = OrakniumGold,
                textAlign = TextAlign.Center
            )
        }
    }
}
