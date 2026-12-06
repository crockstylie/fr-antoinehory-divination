package fr.antoinehory.divination.ui.divination

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import fr.antoinehory.divination.R
import fr.antoinehory.divination.domain.divination.model.DrawnSymbol
import fr.antoinehory.divination.domain.divination.runes.Rune
import fr.antoinehory.divination.domain.divination.runes.RuneSpreadType
import fr.antoinehory.divination.domain.model.EntropySnapshot
import fr.antoinehory.divination.domain.model.EntropyTrigger
import fr.antoinehory.divination.ui.common.MysticCard
import fr.antoinehory.divination.ui.common.MysticStatusPill
import fr.antoinehory.divination.ui.divination.runes.drawableRes
import fr.antoinehory.divination.ui.divination.runes.intentionRes
import fr.antoinehory.divination.ui.divination.runes.nameRes
import fr.antoinehory.divination.ui.divination.runes.spreadSlotDescriptionRes
import fr.antoinehory.divination.ui.divination.runes.spreadSlotTitleRes
import fr.antoinehory.divination.ui.theme.DivinationAppTheme
import fr.antoinehory.divination.ui.theme.OrakniumCyan
import fr.antoinehory.divination.ui.theme.OrakniumGold
import fr.antoinehory.divination.ui.theme.OrakniumGoldBright
import fr.antoinehory.divination.ui.theme.OrakniumSurface
import fr.antoinehory.divination.ui.theme.OrakniumSurfaceElevated
import fr.antoinehory.divination.ui.theme.OrakniumTextPrimary
import fr.antoinehory.divination.ui.theme.OrakniumTextSecondary
import kotlin.math.hypot

/**
 * Interactive pouch/tray of face-down stones used to draw runes one by one
 * via direct stone tap (capturing touch entropy) or device shake.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InteractiveDrawTray(
    spread: RuneSpreadType,
    drawnRunes: List<DrawnSymbol<Rune>>,
    drawnStoneIndices: Set<Int>,
    isAnimatingReveal: Boolean,
    isShakeModeActive: Boolean,
    onDrawStone: (stoneIndex: Int, trigger: EntropyTrigger) -> Unit,
    modifier: Modifier = Modifier,
    totalStones: Int = Rune.entries.size
) {
    val currentSlotIndex = drawnRunes.size.coerceAtMost(spread.symbolCount - 1)
    val currentSlot = spread.slots[currentSlotIndex]
    val lastDrawn = drawnRunes.lastOrNull()

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        MysticStatusPill(
            text = if (isShakeModeActive) {
                stringResource(id = R.string.runes_drawing_shake_instruction)
            } else {
                stringResource(id = R.string.runes_drawing_tap_instruction)
            },
            icon = if (isShakeModeActive) Icons.Outlined.Vibration else Icons.Outlined.AutoAwesome,
            accentColor = if (isShakeModeActive) OrakniumCyan else OrakniumGold
        )

        OracleIntentionGuidanceCard(
            guidanceText = stringResource(id = spread.intentionRes),
            guidanceKey = "RUNES_${spread.id}"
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
                        id = R.string.runes_drawing_progress_fmt,
                        (drawnRunes.size + 1).coerceAtMost(spread.symbolCount),
                        spread.symbolCount
                    ),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = OrakniumCyan
                )
                SlotProgressDots(
                    totalSlots = spread.symbolCount,
                    filledCount = drawnRunes.size
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(
                    id = R.string.runes_drawing_slot_prompt_fmt,
                    currentSlot.index + 1,
                    stringResource(id = spreadSlotTitleRes(currentSlot.titleResKey))
                ),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = OrakniumGold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = stringResource(id = spreadSlotDescriptionRes(currentSlot.descriptionResKey)),
                style = MaterialTheme.typography.bodySmall,
                color = OrakniumTextSecondary
            )
        }

        // Animated reveal pedestal for the latest drawn rune
        if (lastDrawn != null) {
            LastDrawnRunePedestal(
                drawn = lastDrawn,
                revealTrigger = drawnRunes.size
            )
        }

        // 24 face-down Elder Futhark stones
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            maxItemsInEachRow = 6
        ) {
            for (stoneIndex in 0 until totalStones) {
                val isAlreadyDrawn = stoneIndex in drawnStoneIndices
                FaceDownRuneStone(
                    stoneNumber = stoneIndex + 1,
                    isDrawn = isAlreadyDrawn,
                    enabled = !isAlreadyDrawn && !isAnimatingReveal,
                    onTapStone = { x, y, durationMs ->
                        onDrawStone(
                            stoneIndex,
                            EntropyTrigger(
                                triggeredByShake = false,
                                touchX = x,
                                touchY = y,
                                pressDurationMs = durationMs
                            )
                        )
                    }
                )
            }
        }
    }
}

@Composable
private fun SlotProgressDots(
    totalSlots: Int,
    filledCount: Int
) {
    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        for (index in 0 until totalSlots) {
            val isFilled = index < filledCount
            val isCurrent = index == filledCount
            Box(
                modifier = Modifier
                    .size(width = if (isCurrent) 16.dp else 8.dp, height = 8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(
                        when {
                            isFilled -> OrakniumGold
                            isCurrent -> OrakniumCyan
                            else -> OrakniumTextSecondary.copy(alpha = 0.28f)
                        }
                    )
            )
        }
    }
}

@Composable
private fun LastDrawnRunePedestal(
    drawn: DrawnSymbol<Rune>,
    revealTrigger: Int
) {
    val flipAnim = remember { Animatable(90f) }
    val scaleAnim = remember { Animatable(0.86f) }

    LaunchedEffect(revealTrigger) {
        flipAnim.snapTo(90f)
        scaleAnim.snapTo(0.86f)
        flipAnim.animateTo(0f, tween(durationMillis = 360, easing = FastOutSlowInEasing))
        scaleAnim.animateTo(1f, tween(durationMillis = 220, easing = FastOutSlowInEasing))
    }

    val orientationLabel = when {
        !drawn.symbol.canBeReversed -> stringResource(id = R.string.runes_orientation_symmetric)
        drawn.isReversed -> stringResource(id = R.string.runes_orientation_reversed)
        else -> stringResource(id = R.string.runes_orientation_upright)
    }
    val accent = if (drawn.isReversed) OrakniumCyan else OrakniumGold

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = OrakniumSurfaceElevated.copy(alpha = 0.92f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                rotationY = flipAnim.value
                scaleX = scaleAnim.value
                scaleY = scaleAnim.value
                cameraDistance = 12f * density
            }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                painter = painterResource(id = drawn.symbol.drawableRes),
                contentDescription = stringResource(id = drawn.symbol.nameRes),
                tint = accent,
                modifier = Modifier
                    .size(40.dp)
                    .graphicsLayer {
                        rotationZ = if (drawn.isReversed) 180f else 0f
                    }
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = stringResource(
                    id = R.string.runes_drawing_revealed_fmt,
                    stringResource(id = drawn.symbol.nameRes),
                    orientationLabel
                ),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = OrakniumTextPrimary,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun FaceDownRuneStone(
    stoneNumber: Int,
    isDrawn: Boolean,
    enabled: Boolean,
    onTapStone: (touchX: Float, touchY: Float, pressDurationMs: Long) -> Unit
) {
    val shape = RoundedCornerShape(12.dp)
    val stoneDesc = stringResource(id = R.string.runes_start_draw_button) + " #$stoneNumber"

    Box(
        modifier = Modifier
            .size(width = 48.dp, height = 58.dp)
            .graphicsLayer {
                alpha = if (isDrawn) 0.20f else 1f
            }
            .clip(shape)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        OrakniumSurfaceElevated,
                        OrakniumSurface
                    )
                )
            )
            .border(
                width = 1.dp,
                color = if (isDrawn) {
                    OrakniumTextSecondary.copy(alpha = 0.2f)
                } else {
                    OrakniumGold.copy(alpha = 0.48f)
                },
                shape = shape
            )
            .semantics {
                role = Role.Button
                contentDescription = stoneDesc
            }
            .then(
                if (!enabled) {
                    Modifier
                } else {
                    Modifier.pointerInput(stoneNumber) {
                        val touchSlop = viewConfiguration.touchSlop
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            val up = waitForUpOrCancellation()
                            if (up != null) {
                                val dist = hypot(up.position.x - down.position.x, up.position.y - down.position.y)
                                if (dist <= touchSlop) {
                                    up.consume()
                                    val durationMs = (up.uptimeMillis - down.uptimeMillis).coerceAtLeast(1L)
                                    onTapStone(up.position.x, up.position.y, durationMs)
                                }
                            }
                        }
                    }
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(id = R.drawable.ic_rune_stone_back),
            contentDescription = null,
            tint = if (isDrawn) OrakniumTextSecondary.copy(alpha = 0.35f) else OrakniumGoldBright,
            modifier = Modifier.size(30.dp)
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF1A0736)
@Composable
private fun InteractiveDrawTrayPreview() {
    DivinationAppTheme {
        InteractiveDrawTray(
            spread = RuneSpreadType.NORNS_THREE,
            drawnRunes = listOf(
                DrawnSymbol(
                    slot = RuneSpreadType.NORNS_THREE.slots[0],
                    symbol = Rune.FEHU,
                    isReversed = false,
                    drawOrder = 0,
                    entropySnapshot = EntropySnapshot(
                        fullHashHex = "0123456789ABCDEF",
                        shortHashHex = "01234567",
                        seed = 42L,
                        hasGyroscope = true,
                        hasAccelerometer = true,
                        triggeredByShake = false,
                        gyroSummary = "0.1, 0.2, 0.3",
                        accelSummary = "0.0, 9.8, 0.1",
                        timingSummary = "12ms",
                        touchX = 120f,
                        touchY = 340f,
                        pressDurationMs = 42L,
                        saltHex = "CAFE",
                        rollCounter = 1
                    )
                )
            ),
            drawnStoneIndices = setOf(3),
            isAnimatingReveal = false,
            isShakeModeActive = false,
            onDrawStone = { _, _ -> },
            modifier = Modifier.padding(16.dp)
        )
    }
}
