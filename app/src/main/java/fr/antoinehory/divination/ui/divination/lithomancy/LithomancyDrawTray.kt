package fr.antoinehory.divination.ui.divination.lithomancy

import androidx.compose.foundation.BorderStroke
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
import fr.antoinehory.divination.domain.divination.lithomancy.LithomancySpreadType
import fr.antoinehory.divination.domain.divination.lithomancy.LithomancyStone
import fr.antoinehory.divination.domain.divination.lithomancy.LithomancyStoneSet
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
 * Interactive Lithomancy ritual tray:
 * - For spatial casts ([LithomancySpreadType.CAST_MAT], [LithomancySpreadType.YES_NO]):
 *   tapping the casting bowl or shaking captures hardware + touch entropy to project stones onto the mat.
 * - For sequential pouch draws ([LithomancySpreadType.BAG_THREE], [LithomancySpreadType.DAILY_ONE]):
 *   tapping the velvet pouch or shaking draws stones one by one without replacement.
 */
@Composable
fun LithomancyDrawTray(
    spread: LithomancySpreadType,
    stoneSet: LithomancyStoneSet,
    drawnStones: List<DrawnSymbol<LithomancyStone>>,
    isAnimatingReveal: Boolean,
    isShakeModeActive: Boolean,
    onCastSpatial: (EntropyTrigger) -> Unit,
    onDrawBagStone: (EntropyTrigger) -> Unit,
    modifier: Modifier = Modifier
) {
    val isSpatial = spread.isSpatialCast
    val statusText = when {
        isSpatial && isShakeModeActive -> stringResource(id = R.string.lithomancy_drawing_cast_shake_instruction)
        isSpatial -> stringResource(id = R.string.lithomancy_drawing_cast_tap_instruction)
        isShakeModeActive -> stringResource(id = R.string.lithomancy_drawing_bag_shake_instruction)
        else -> stringResource(id = R.string.lithomancy_drawing_bag_tap_instruction)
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
            guidanceKey = "LITHOMANCY_${spread.id}"
        )

        if (isSpatial) {
            SpatialBowlCastingArena(
                spread = spread,
                stoneSet = stoneSet,
                enabled = !isAnimatingReveal,
                isShaking = isAnimatingReveal,
                tapContentDesc = statusText,
                onTriggerCast = onCastSpatial
            )
        } else {
            BagDrawingArena(
                spread = spread,
                drawnStones = drawnStones,
                enabled = !isAnimatingReveal && drawnStones.size < spread.symbolCount,
                isShaking = isAnimatingReveal,
                tapContentDesc = statusText,
                onTriggerDraw = onDrawBagStone
            )
        }
    }
}

@Composable
private fun SpatialBowlCastingArena(
    spread: LithomancySpreadType,
    stoneSet: LithomancyStoneSet,
    enabled: Boolean,
    isShaking: Boolean,
    tapContentDesc: String,
    onTriggerCast: (EntropyTrigger) -> Unit
) {
    val stoneCount = spread.effectiveStoneCount(stoneSet)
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
                    color = if (enabled) OrakniumGold.copy(alpha = 0.65f) else OrakniumCyan.copy(alpha = 0.55f)
                ),
                shape = arenaShape
            )
            .semantics {
                role = Role.Button
                contentDescription = tapContentDesc
            }
            .pointerInput(enabled, spread, stoneSet) {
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
            if (spread == LithomancySpreadType.YES_NO) {
                Row(
                    modifier = Modifier.graphicsLayer {
                        val w = ThrowMotionMath.dampedShakeWave(shakeWave.value, 5f)
                        translationX = w * 14f
                        translationY = -kotlin.math.abs(w) * 10f
                        rotationZ = w * 10f
                    },
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OrakniumStoneCanvas(
                        stone = LithomancyStone.SUN_TIGER_EYE,
                        isSelected = true,
                        modifier = Modifier
                            .size(64.dp)
                            .graphicsLayer {
                                val w = ThrowMotionMath.dampedShakeWave(shakeWave.value, 6f)
                                rotationZ = w * 24f
                                translationY = w * 6f
                            }
                    )
                    Text(
                        text = "⇄",
                        style = MaterialTheme.typography.headlineMedium,
                        color = OrakniumCyan,
                        fontWeight = FontWeight.Bold
                    )
                    OrakniumStoneCanvas(
                        stone = LithomancyStone.SATURN_OBSIDIAN,
                        isSelected = true,
                        modifier = Modifier
                            .size(64.dp)
                            .graphicsLayer {
                                val w = ThrowMotionMath.dampedShakeWave(shakeWave.value, 6f)
                                rotationZ = -w * 24f
                                translationY = -w * 6f
                            }
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .size(136.dp)
                        .graphicsLayer {
                            val w = ThrowMotionMath.dampedShakeWave(shakeWave.value, 5f)
                            translationX = w * 16f
                            translationY = ThrowMotionMath.agitationPhaseCos(shakeWave.value * 2f) * if (isShaking && !reducedMotion) 6f else 0f
                            rotationZ = w * 11f
                            val scaleBump = if (isShaking && !reducedMotion) 1.04f else 1f
                            scaleX = scaleBump
                            scaleY = scaleBump
                        }
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    OrakniumGold.copy(alpha = 0.22f),
                                    OrakniumBackground.copy(alpha = 0.85f)
                                )
                            )
                        )
                        .border(2.dp, OrakniumGold.copy(alpha = 0.6f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OrakniumStoneCanvas(
                                stone = LithomancyStone.SUN_TIGER_EYE,
                                modifier = Modifier
                                    .size(34.dp)
                                    .graphicsLayer {
                                        val w = ThrowMotionMath.dampedShakeWave(shakeWave.value, 7f)
                                        translationX = w * 5f
                                        translationY = -w * 5f
                                        rotationZ = w * 22f
                                    }
                            )
                            OrakniumStoneCanvas(
                                stone = LithomancyStone.JUPITER_AMETHYST,
                                modifier = Modifier
                                    .size(34.dp)
                                    .graphicsLayer {
                                        val w = ThrowMotionMath.dampedShakeWave(shakeWave.value, 6.5f)
                                        translationX = -w * 5f
                                        translationY = w * 4f
                                        rotationZ = -w * 20f
                                    }
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OrakniumStoneCanvas(
                                stone = LithomancyStone.VENUS_AVENTURINE,
                                modifier = Modifier
                                    .size(32.dp)
                                    .graphicsLayer {
                                        val w = ThrowMotionMath.dampedShakeWave(shakeWave.value, 6f)
                                        translationY = w * 5f
                                        rotationZ = w * 18f
                                    }
                            )
                            OrakniumStoneCanvas(
                                stone = LithomancyStone.LOVE_ROSE_QUARTZ,
                                modifier = Modifier
                                    .size(32.dp)
                                    .graphicsLayer {
                                        val w = ThrowMotionMath.dampedShakeWave(shakeWave.value, 7.5f)
                                        translationX = w * 4f
                                        rotationZ = -w * 26f
                                    }
                            )
                            OrakniumStoneCanvas(
                                stone = LithomancyStone.TURQUOISE,
                                modifier = Modifier
                                    .size(32.dp)
                                    .graphicsLayer {
                                        val w = ThrowMotionMath.dampedShakeWave(shakeWave.value, 5.5f)
                                        translationY = -w * 5f
                                        rotationZ = w * 16f
                                    }
                            )
                        }
                    }
                }
            }

            Text(
                text = stringResource(id = R.string.lithomancy_drawing_cast_bowl_title, stoneCount),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = OrakniumGold,
                textAlign = TextAlign.Center
            )

            Text(
                text = if (spread == LithomancySpreadType.YES_NO) {
                    stringResource(id = R.string.lithomancy_drawing_yesno_hint)
                } else {
                    stringResource(id = R.string.lithomancy_drawing_cast_bowl_subtitle_fmt)
                },
                style = MaterialTheme.typography.bodySmall,
                color = OrakniumTextSecondary,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun BagDrawingArena(
    spread: LithomancySpreadType,
    drawnStones: List<DrawnSymbol<LithomancyStone>>,
    enabled: Boolean,
    isShaking: Boolean,
    tapContentDesc: String,
    onTriggerDraw: (EntropyTrigger) -> Unit
) {
    val currentSlotIndex = drawnStones.size.coerceAtMost(spread.symbolCount - 1)
    val lastDrawn = drawnStones.lastOrNull()
    val reducedMotion = rememberReducedMotionEnabled()
    val pouchShake = rememberActiveShakeWave(
        isActive = isShaking,
        reducedMotion = reducedMotion,
        cycleDurationMs = 360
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
                    id = R.string.lithomancy_drawing_bag_progress_fmt,
                    (drawnStones.size + 1).coerceAtMost(spread.symbolCount),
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
                                if (i < drawnStones.size) {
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
            text = stringResource(id = lithomancySlotTitleRes(spread, currentSlotIndex)),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = OrakniumGold
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = stringResource(id = lithomancySlotDescRes(spread, currentSlotIndex)),
            style = MaterialTheme.typography.bodySmall,
            color = OrakniumTextSecondary
        )
    }

    if (lastDrawn != null) {
        val emergence = rememberDrawEmergence(
            triggerKey = drawnStones.size,
            reducedMotion = reducedMotion,
            durationMs = 340
        )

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
            color = OrakniumSurfaceElevated.copy(alpha = 0.85f),
            border = BorderStroke(1.dp, OrakniumGold.copy(alpha = 0.45f))
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OrakniumStoneCanvas(
                    stone = lastDrawn.symbol,
                    isSelected = true,
                    modifier = Modifier.size(48.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(id = lastDrawn.symbol.nameRes),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = OrakniumTextPrimary
                    )
                    Text(
                        text = stringResource(id = lastDrawn.symbol.themeRes),
                        style = MaterialTheme.typography.labelMedium,
                        color = OrakniumCyan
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
                    color = if (enabled) OrakniumGold.copy(alpha = 0.6f) else OrakniumCyan.copy(alpha = 0.45f)
                ),
                shape = pouchShape
            )
            .semantics {
                role = Role.Button
                contentDescription = tapContentDesc
            }
            .pointerInput(enabled, drawnStones.size) {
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
            .padding(vertical = 26.dp, horizontal = 20.dp),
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
                    .background(OrakniumGold.copy(alpha = 0.14f))
                    .border(1.5.dp, OrakniumGold.copy(alpha = 0.55f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_lithomancy_pouch),
                    contentDescription = null,
                    tint = OrakniumGold,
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
