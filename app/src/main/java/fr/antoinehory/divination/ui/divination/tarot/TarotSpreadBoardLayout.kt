package fr.antoinehory.divination.ui.divination.tarot

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import fr.antoinehory.divination.R
import fr.antoinehory.divination.domain.divination.model.DrawnSymbol
import fr.antoinehory.divination.domain.divination.model.SpreadLayoutType
import fr.antoinehory.divination.domain.divination.tarot.TarotCard
import fr.antoinehory.divination.domain.divination.tarot.TarotSpreadType
import fr.antoinehory.divination.ui.theme.OrakniumBackground
import fr.antoinehory.divination.ui.theme.OrakniumCyan
import fr.antoinehory.divination.ui.theme.OrakniumEmerald
import fr.antoinehory.divination.ui.theme.OrakniumGold
import fr.antoinehory.divination.ui.theme.OrakniumTextSecondary

/**
 * Geometric Tarot board displaying all 5 Marseille spreads (`1`, `3`, `5 Cross`,
 * `10 Celtic Cross`, and `12 Astrological Wheel`) with interactive slot selection.
 */
@Composable
fun TarotSpreadBoardLayout(
    spread: TarotSpreadType,
    drawnCards: List<DrawnSymbol<TarotCard>>,
    selectedSlotIndex: Int,
    onSelectSlot: (Int) -> Unit,
    isCalculatedCrossSynthesis: Boolean,
    modifier: Modifier = Modifier,
    onZoomSlot: ((Int) -> Unit)? = null
) {
    val bySlotIndex = drawnCards.associateBy { it.slot.index }
    val slotClick: (Int) -> Unit = { idx ->
        if (idx == selectedSlotIndex && onZoomSlot != null) {
            onZoomSlot(idx)
        } else {
            onSelectSlot(idx)
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        when (spread.layoutType) {
            SpreadLayoutType.SINGLE -> {
                bySlotIndex[0]?.let { drawn ->
                    TarotBoardSlotTile(
                        drawn = drawn,
                        isSelected = selectedSlotIndex == 0,
                        onClick = { slotClick(0) },
                        cardWidth = 148.dp,
                        showSlotTitle = true
                    )
                }
            }

            SpreadLayoutType.LINE_3 -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally)
                ) {
                    (0..2).forEach { slotIndex ->
                        bySlotIndex[slotIndex]?.let { drawn ->
                            TarotBoardSlotTile(
                                drawn = drawn,
                                isSelected = selectedSlotIndex == slotIndex,
                                onClick = { slotClick(slotIndex) },
                                modifier = Modifier.weight(1f),
                                showSlotTitle = true
                            )
                        }
                    }
                }
            }

            SpreadLayoutType.CROSS_5 -> {
                // Marseille Cross: Top = Judge (slot 2)
                bySlotIndex[2]?.let { drawn ->
                    TarotBoardSlotTile(
                        drawn = drawn,
                        isSelected = selectedSlotIndex == 2,
                        onClick = { slotClick(2) },
                        cardWidth = 96.dp
                    )
                }
                // Middle Row: Pro (0) - Synthesis (4) - Con (1)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf(0, 4, 1).forEach { slotIndex ->
                        bySlotIndex[slotIndex]?.let { drawn ->
                            TarotBoardSlotTile(
                                drawn = drawn,
                                isSelected = selectedSlotIndex == slotIndex,
                                onClick = { slotClick(slotIndex) },
                                modifier = Modifier.weight(1f),
                                isCalculated = isCalculatedCrossSynthesis && slotIndex == 4
                            )
                        }
                    }
                }
                // Bottom = Outcome (slot 3)
                bySlotIndex[3]?.let { drawn ->
                    TarotBoardSlotTile(
                        drawn = drawn,
                        isSelected = selectedSlotIndex == 3,
                        onClick = { slotClick(3) },
                        cardWidth = 96.dp
                    )
                }
            }

            SpreadLayoutType.CELTIC_CROSS_10 -> {
                Text(
                    text = stringResource(id = R.string.tarot_celtic_cross_section_1),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = OrakniumCyan
                )
                // Top: 5 Conscious Goal (index 4)
                bySlotIndex[4]?.let { drawn ->
                    TarotBoardSlotTile(
                        drawn = drawn,
                        isSelected = selectedSlotIndex == 4,
                        onClick = { slotClick(4) },
                        cardWidth = 84.dp,
                        compact = true
                    )
                }
                // Middle Row: 4 Recent Past (3) - [1 Present (0) + 2 Crossing (1)] - 6 Near Future (5)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    bySlotIndex[3]?.let { drawn ->
                        TarotBoardSlotTile(
                            drawn = drawn,
                            isSelected = selectedSlotIndex == 3,
                            onClick = { slotClick(3) },
                            modifier = Modifier.weight(1f),
                            compact = true
                        )
                    }
                    Row(
                        modifier = Modifier.weight(1.8f),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        bySlotIndex[0]?.let { drawn ->
                            TarotBoardSlotTile(
                                drawn = drawn,
                                isSelected = selectedSlotIndex == 0,
                                onClick = { slotClick(0) },
                                modifier = Modifier.weight(1f),
                                compact = true
                            )
                        }
                        bySlotIndex[1]?.let { drawn ->
                            TarotBoardSlotTile(
                                drawn = drawn,
                                isSelected = selectedSlotIndex == 1,
                                onClick = { slotClick(1) },
                                modifier = Modifier.weight(1f),
                                compact = true
                            )
                        }
                    }
                    bySlotIndex[5]?.let { drawn ->
                        TarotBoardSlotTile(
                            drawn = drawn,
                            isSelected = selectedSlotIndex == 5,
                            onClick = { slotClick(5) },
                            modifier = Modifier.weight(1f),
                            compact = true
                        )
                    }
                }
                // Bottom: 3 Foundations (index 2)
                bySlotIndex[2]?.let { drawn ->
                    TarotBoardSlotTile(
                        drawn = drawn,
                        isSelected = selectedSlotIndex == 2,
                        onClick = { slotClick(2) },
                        cardWidth = 84.dp,
                        compact = true
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(id = R.string.tarot_celtic_cross_section_2),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = OrakniumGold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    (6..9).forEach { slotIndex ->
                        bySlotIndex[slotIndex]?.let { drawn ->
                            TarotBoardSlotTile(
                                drawn = drawn,
                                isSelected = selectedSlotIndex == slotIndex,
                                onClick = { slotClick(slotIndex) },
                                modifier = Modifier.weight(1f),
                                compact = true
                            )
                        }
                    }
                }
            }

            SpreadLayoutType.ASTRO_WHEEL_12 -> {
                Text(
                    text = stringResource(id = R.string.tarot_astro_wheel_section),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = OrakniumGold
                )
                val rows = (0 until 12).chunked(4)
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rows.forEach { rowIndices ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            rowIndices.forEach { slotIndex ->
                                bySlotIndex[slotIndex]?.let { drawn ->
                                    TarotBoardSlotTile(
                                        drawn = drawn,
                                        isSelected = selectedSlotIndex == slotIndex,
                                        onClick = { slotClick(slotIndex) },
                                        modifier = Modifier.weight(1f),
                                        compact = true,
                                        customBadgeLabel = houseRomanLabel(slotIndex + 1)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            SpreadLayoutType.ODIN_6_PLUS_1,
            SpreadLayoutType.SPATIAL_MAT,
            SpreadLayoutType.TIMELINE_BANDS,
            SpreadLayoutType.LIFE_QUADRANTS,
            SpreadLayoutType.QUAD_4,
            SpreadLayoutType.BINARY_TWO -> Unit
        }
    }
}

@Composable
private fun TarotBoardSlotTile(
    drawn: DrawnSymbol<TarotCard>,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    cardWidth: Dp? = null,
    showSlotTitle: Boolean = false,
    compact: Boolean = false,
    isCalculated: Boolean = false,
    customBadgeLabel: String? = null
) {
    val accent = when {
        isCalculated -> OrakniumEmerald
        drawn.isReversed -> OrakniumCyan
        else -> OrakniumGold
    }
    val shape = RoundedCornerShape(if (compact) 12.dp else 16.dp)

    Column(
        modifier = modifier
            .then(if (cardWidth != null) Modifier.width(cardWidth) else Modifier)
            .clip(shape)
            .clickable(onClick = onClick)
            .padding(2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(if (isSelected) accent else accent.copy(alpha = 0.16f))
                    .border(1.dp, accent.copy(alpha = 0.65f), CircleShape)
                    .padding(horizontal = 6.dp, vertical = 2.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = customBadgeLabel ?: "${drawn.slot.index + 1}",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (isSelected) OrakniumBackground else accent
                )
            }
            if (isCalculated) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = OrakniumEmerald.copy(alpha = 0.18f),
                    border = BorderStroke(1.dp, OrakniumEmerald.copy(alpha = 0.55f))
                ) {
                    Text(
                        text = "Σ",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = OrakniumEmerald,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                    )
                }
            } else if (drawn.isReversed) {
                Text(
                    text = "↓",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = OrakniumCyan
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        TarotCardFace(
            card = drawn.symbol,
            isReversed = drawn.isReversed,
            isSelected = isSelected,
            showTitleFooter = true,
            compact = compact,
            modifier = Modifier.fillMaxWidth()
        )

        if (showSlotTitle) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(id = tarotSlotTitleRes(drawn.slot.titleResKey)),
                style = MaterialTheme.typography.labelSmall,
                color = OrakniumTextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

private fun houseRomanLabel(house: Int): String = when (house) {
    1 -> "I"
    2 -> "II"
    3 -> "III"
    4 -> "IV"
    5 -> "V"
    6 -> "VI"
    7 -> "VII"
    8 -> "VIII"
    9 -> "IX"
    10 -> "X"
    11 -> "XI"
    12 -> "XII"
    else -> house.toString()
}
