package fr.antoinehory.divination.ui.divination.tarot

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import fr.antoinehory.divination.R
import fr.antoinehory.divination.domain.divination.model.DrawnSymbol
import fr.antoinehory.divination.domain.divination.tarot.TarotCard
import fr.antoinehory.divination.domain.divination.tarot.TarotDeckMode
import fr.antoinehory.divination.domain.divination.tarot.TarotSpreadType
import fr.antoinehory.divination.domain.divination.tarot.TarotThreeLineVariant
import fr.antoinehory.divination.domain.model.EntropyTrigger
import fr.antoinehory.divination.ui.common.MysticCard
import fr.antoinehory.divination.ui.common.MysticStatusPill
import fr.antoinehory.divination.ui.divination.OracleIntentionGuidanceCard
import fr.antoinehory.divination.ui.theme.OrakniumCyan
import fr.antoinehory.divination.ui.theme.OrakniumGold
import fr.antoinehory.divination.ui.theme.OrakniumSurfaceElevated
import fr.antoinehory.divination.ui.theme.OrakniumTextPrimary
import fr.antoinehory.divination.ui.theme.OrakniumTextSecondary
import kotlin.math.abs
import kotlin.math.hypot

/**
 * Interactive face-down Tarot card fan allowing sequential Tap (touch coordinate/duration
 * entropy) or Shake draws with live reveal pedestal.
 */
@Composable
fun TarotDrawTray(
    spread: TarotSpreadType,
    deckMode: TarotDeckMode,
    threeLineVariant: TarotThreeLineVariant,
    drawnCards: List<DrawnSymbol<TarotCard>>,
    drawnDeckIndices: Set<Int>,
    isAnimatingReveal: Boolean,
    isShakeModeActive: Boolean,
    onDrawCard: (cardIndex: Int, trigger: EntropyTrigger) -> Unit,
    modifier: Modifier = Modifier
) {
    val totalCards = TarotCard.deckFor(deckMode).size
    val manualTarget = spread.manualDrawCount(deckMode)
    val slots = spread.slotsFor(threeLineVariant)
    val currentSlotIndex = drawnCards.size.coerceAtMost(manualTarget - 1)
    val currentSlot = slots[currentSlotIndex]
    val lastDrawn = drawnCards.lastOrNull()

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        MysticStatusPill(
            text = if (isShakeModeActive) {
                stringResource(id = R.string.tarot_drawing_shake_instruction)
            } else {
                stringResource(id = R.string.tarot_drawing_tap_instruction)
            },
            icon = if (isShakeModeActive) Icons.Outlined.Vibration else Icons.Outlined.AutoAwesome,
            accentColor = if (isShakeModeActive) OrakniumCyan else OrakniumGold
        )

        OracleIntentionGuidanceCard(
            guidanceText = stringResource(id = spread.intentionRes(threeLineVariant)),
            guidanceKey = "TAROT_${spread.id}_${threeLineVariant.name}"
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
                        id = R.string.tarot_drawing_progress_fmt,
                        (drawnCards.size + 1).coerceAtMost(manualTarget),
                        manualTarget
                    ),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = OrakniumCyan
                )
                TarotProgressDots(
                    totalSlots = manualTarget,
                    filledCount = drawnCards.size
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(
                    id = R.string.tarot_drawing_slot_prompt_fmt,
                    currentSlot.index + 1,
                    stringResource(id = tarotSlotTitleRes(currentSlot.titleResKey))
                ),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = OrakniumGold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = stringResource(id = tarotSlotDescriptionRes(currentSlot.descriptionResKey)),
                style = MaterialTheme.typography.bodySmall,
                color = OrakniumTextSecondary
            )

            if (spread == TarotSpreadType.CROSS_FIVE && deckMode == TarotDeckMode.MAJOR_22) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(id = R.string.tarot_drawing_auto_synthesis_note),
                    style = MaterialTheme.typography.labelSmall,
                    color = OrakniumCyan
                )
            }
        }

        if (lastDrawn != null) {
            LastDrawnTarotPedestal(
                drawn = lastDrawn,
                revealTrigger = drawnCards.size
            )
        }

        // Scrollable horizontal Tarot fan (`22` or `78` cards)
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy((-14).dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items(
                count = totalCards,
                key = { it },
                contentType = { "tarot_fan_card" }
            ) { cardIndex ->
                val isAlreadyDrawn = cardIndex in drawnDeckIndices
                val waveOffset = ((cardIndex % 7) - 3)
                val arcRotation = waveOffset * 1.4f
                val arcTranslationY = abs(waveOffset) * 2.5f

                FaceDownTarotFanCard(
                    cardNumber = cardIndex + 1,
                    isDrawn = isAlreadyDrawn,
                    enabled = !isAlreadyDrawn && !isAnimatingReveal,
                    arcRotation = arcRotation,
                    arcTranslationY = arcTranslationY,
                    onTapCard = { x, y, durationMs ->
                        onDrawCard(
                            cardIndex,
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
private fun TarotProgressDots(
    totalSlots: Int,
    filledCount: Int
) {
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        for (index in 0 until totalSlots) {
            val isFilled = index < filledCount
            val isCurrent = index == filledCount
            Box(
                modifier = Modifier
                    .size(
                        width = if (isCurrent) 14.dp else if (totalSlots > 6) 6.dp else 8.dp,
                        height = if (totalSlots > 6) 6.dp else 8.dp
                    )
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
private fun LastDrawnTarotPedestal(
    drawn: DrawnSymbol<TarotCard>,
    revealTrigger: Int
) {
    val flipAnim = remember { Animatable(90f) }
    val scaleAnim = remember { Animatable(0.88f) }

    LaunchedEffect(revealTrigger) {
        flipAnim.snapTo(90f)
        scaleAnim.snapTo(0.88f)
        flipAnim.animateTo(0f, tween(durationMillis = 360, easing = FastOutSlowInEasing))
        scaleAnim.animateTo(1f, tween(durationMillis = 220, easing = FastOutSlowInEasing))
    }

    val orientationLabel = if (drawn.isReversed) {
        stringResource(id = R.string.tarot_orientation_reversed)
    } else {
        stringResource(id = R.string.tarot_orientation_upright)
    }
    val accent = if (drawn.isReversed) OrakniumCyan else OrakniumGold

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = OrakniumSurfaceElevated.copy(alpha = 0.94f),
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
            verticalAlignment = Alignment.CenterVertically
        ) {
            TarotCardFace(
                card = drawn.symbol,
                isReversed = drawn.isReversed,
                showTitleFooter = false,
                compact = true,
                modifier = Modifier.width(52.dp)
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = drawn.symbol.localizedName(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = OrakniumTextPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = orientationLabel,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = accent
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = stringResource(id = drawn.symbol.keywordsRes),
                    style = MaterialTheme.typography.labelSmall,
                    color = OrakniumTextSecondary
                )
            }
        }
    }
}

@Composable
private fun FaceDownTarotFanCard(
    cardNumber: Int,
    isDrawn: Boolean,
    enabled: Boolean,
    arcRotation: Float,
    arcTranslationY: Float,
    onTapCard: (touchX: Float, touchY: Float, pressDurationMs: Long) -> Unit
) {
    val cardDesc = "${stringResource(id = R.string.tarot_start_draw_button)} #$cardNumber"

    TarotCardBack(
        isHighlighted = !isDrawn && enabled,
        modifier = Modifier
            .width(62.dp)
            .graphicsLayer {
                alpha = if (isDrawn) 0.14f else 1f
                rotationZ = arcRotation
                translationY = if (isDrawn) 24f else arcTranslationY
            }
            .semantics {
                role = Role.Button
                contentDescription = cardDesc
            }
            .then(
                if (!enabled) {
                    Modifier
                } else {
                    Modifier.pointerInput(cardNumber) {
                        val touchSlop = viewConfiguration.touchSlop
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            val up = waitForUpOrCancellation()
                            if (up != null) {
                                val dist = hypot(up.position.x - down.position.x, up.position.y - down.position.y)
                                if (dist <= touchSlop) {
                                    up.consume()
                                    val durationMs = (up.uptimeMillis - down.uptimeMillis).coerceAtLeast(1L)
                                    onTapCard(up.position.x, up.position.y, durationMs)
                                }
                            }
                        }
                    }
                }
            )
    )
}
