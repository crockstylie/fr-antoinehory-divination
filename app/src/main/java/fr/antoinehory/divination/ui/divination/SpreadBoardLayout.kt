package fr.antoinehory.divination.ui.divination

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import fr.antoinehory.divination.domain.divination.model.DrawnSymbol
import fr.antoinehory.divination.domain.divination.model.SpreadLayoutType
import fr.antoinehory.divination.domain.divination.runes.Rune
import fr.antoinehory.divination.domain.divination.runes.RuneSpreadType
import fr.antoinehory.divination.domain.model.EntropySnapshot
import fr.antoinehory.divination.ui.divination.runes.drawableRes
import fr.antoinehory.divination.ui.divination.runes.nameRes
import fr.antoinehory.divination.ui.divination.runes.spreadSlotTitleRes
import fr.antoinehory.divination.ui.theme.DivinationAppTheme
import fr.antoinehory.divination.ui.theme.OrakniumBackground
import fr.antoinehory.divination.ui.theme.OrakniumCyan
import fr.antoinehory.divination.ui.theme.OrakniumGold
import fr.antoinehory.divination.ui.theme.OrakniumSurface
import fr.antoinehory.divination.ui.theme.OrakniumSurfaceElevated
import fr.antoinehory.divination.ui.theme.OrakniumTextPrimary
import fr.antoinehory.divination.ui.theme.OrakniumTextSecondary

/**
 * Geometric board displaying a completed rune spread (1, 3, 5-Cross, or 6+1 Odin)
 * with clickable tiles to focus the corresponding slot interpretation.
 */
@Composable
fun SpreadBoardLayout(
    spread: RuneSpreadType,
    drawnRunes: List<DrawnSymbol<Rune>>,
    selectedSlotIndex: Int,
    onSelectSlot: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val bySlotIndex = drawnRunes.associateBy { it.slot.index }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        when (spread.layoutType) {
            SpreadLayoutType.SINGLE -> {
                bySlotIndex[0]?.let { drawn ->
                    RuneBoardStoneTile(
                        drawn = drawn,
                        isSelected = selectedSlotIndex == 0,
                        onClick = { onSelectSlot(0) },
                        tileWidth = 148.dp,
                        iconSize = 68.dp,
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
                            RuneBoardStoneTile(
                                drawn = drawn,
                                isSelected = selectedSlotIndex == slotIndex,
                                onClick = { onSelectSlot(slotIndex) },
                                modifier = Modifier.weight(1f),
                                iconSize = 46.dp,
                                showSlotTitle = true
                            )
                        }
                    }
                }
            }

            SpreadLayoutType.CROSS_5 -> {
                // Top: Obstacle (slot 1)
                bySlotIndex[1]?.let { drawn ->
                    RuneBoardStoneTile(
                        drawn = drawn,
                        isSelected = selectedSlotIndex == 1,
                        onClick = { onSelectSlot(1) },
                        tileWidth = 104.dp,
                        iconSize = 40.dp
                    )
                }
                // Middle Row: Path (3) - Context (0) - Evolution (4)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf(3, 0, 4).forEach { slotIndex ->
                        bySlotIndex[slotIndex]?.let { drawn ->
                            RuneBoardStoneTile(
                                drawn = drawn,
                                isSelected = selectedSlotIndex == slotIndex,
                                onClick = { onSelectSlot(slotIndex) },
                                modifier = Modifier.weight(1f),
                                iconSize = if (slotIndex == 0) 44.dp else 40.dp
                            )
                        }
                    }
                }
                // Bottom: Resource (slot 2)
                bySlotIndex[2]?.let { drawn ->
                    RuneBoardStoneTile(
                        drawn = drawn,
                        isSelected = selectedSlotIndex == 2,
                        onClick = { onSelectSlot(2) },
                        tileWidth = 104.dp,
                        iconSize = 40.dp
                    )
                }
            }

            SpreadLayoutType.ODIN_6_PLUS_1 -> {
                listOf(0 to 1, 2 to 3, 4 to 5).forEach { (leftIndex, rightIndex) ->
                    Row(
                        modifier = Modifier
                            .widthIn(max = 360.dp)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally)
                    ) {
                        bySlotIndex[leftIndex]?.let { drawn ->
                            RuneBoardStoneTile(
                                drawn = drawn,
                                isSelected = selectedSlotIndex == leftIndex,
                                onClick = { onSelectSlot(leftIndex) },
                                modifier = Modifier.weight(1f),
                                iconSize = 38.dp,
                                showSlotTitle = true
                            )
                        }
                        bySlotIndex[rightIndex]?.let { drawn ->
                            RuneBoardStoneTile(
                                drawn = drawn,
                                isSelected = selectedSlotIndex == rightIndex,
                                onClick = { onSelectSlot(rightIndex) },
                                modifier = Modifier.weight(1f),
                                iconSize = 38.dp,
                                showSlotTitle = true
                            )
                        }
                    }
                }
                // 7th Rune: Synthesis / Evolution centered
                bySlotIndex[6]?.let { drawn ->
                    RuneBoardStoneTile(
                        drawn = drawn,
                        isSelected = selectedSlotIndex == 6,
                        onClick = { onSelectSlot(6) },
                        tileWidth = 164.dp,
                        iconSize = 44.dp,
                        showSlotTitle = true
                    )
                }
            }
            SpreadLayoutType.CELTIC_CROSS_10,
            SpreadLayoutType.ASTRO_WHEEL_12,
            SpreadLayoutType.SPATIAL_MAT,
            SpreadLayoutType.TIMELINE_BANDS,
            SpreadLayoutType.LIFE_QUADRANTS,
            SpreadLayoutType.QUAD_4,
            SpreadLayoutType.BINARY_TWO -> Unit
        }
    }
}

@Composable
private fun RuneBoardStoneTile(
    drawn: DrawnSymbol<Rune>,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tileWidth: Dp? = null,
    iconSize: Dp = 44.dp,
    showSlotTitle: Boolean = false
) {
    val accent = if (drawn.isReversed) OrakniumCyan else OrakniumGold
    val borderColor = if (isSelected) accent else accent.copy(alpha = 0.35f)
    val borderWidth = if (isSelected) 2.dp else 1.dp
    val shape = RoundedCornerShape(16.dp)
    val runeName = stringResource(id = drawn.symbol.nameRes)

    Column(
        modifier = modifier
            .then(if (tileWidth != null) Modifier.width(tileWidth) else Modifier)
            .clip(shape)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        OrakniumSurfaceElevated.copy(alpha = if (isSelected) 0.98f else 0.85f),
                        OrakniumSurface.copy(alpha = 0.96f)
                    )
                )
            )
            .border(BorderStroke(borderWidth, borderColor), shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.18f))
                    .border(1.dp, accent.copy(alpha = 0.55f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${drawn.slot.index + 1}",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = accent
                )
            }
            if (drawn.isReversed) {
                Text(
                    text = "↓",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = OrakniumCyan
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Icon(
            painter = painterResource(id = drawn.symbol.drawableRes),
            contentDescription = runeName,
            tint = accent,
            modifier = Modifier
                .size(iconSize)
                .graphicsLayer {
                    rotationZ = if (drawn.isReversed) 180f else 0f
                }
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = runeName,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = OrakniumTextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )

        if (showSlotTitle) {
            Text(
                text = stringResource(id = spreadSlotTitleRes(drawn.slot.titleResKey)),
                style = MaterialTheme.typography.labelSmall,
                color = OrakniumTextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF1A0736)
@Composable
private fun CrossSpreadBoardPreview() {
    val sampleSnapshot = EntropySnapshot(
        fullHashHex = "ABCDEF",
        shortHashHex = "ABCD",
        seed = 1L,
        hasGyroscope = false,
        hasAccelerometer = true,
        triggeredByShake = false,
        gyroSummary = null,
        accelSummary = "0, 9.8, 0",
        timingSummary = "5ms",
        touchX = 0f,
        touchY = 0f,
        pressDurationMs = 10L,
        saltHex = "01",
        rollCounter = 1
    )
    val runes = listOf(
        Rune.ANSUZ to false,
        Rune.THURISAZ to true,
        Rune.URUZ to false,
        Rune.RAIDHO to false,
        Rune.SOWILO to false
    )
    val drawn = RuneSpreadType.CROSS_FIVE.slots.mapIndexed { idx, slot ->
        DrawnSymbol(
            symbol = runes[idx].first,
            slot = slot,
            isReversed = runes[idx].second,
            drawOrder = idx,
            entropySnapshot = sampleSnapshot
        )
    }

    DivinationAppTheme {
        SpreadBoardLayout(
            spread = RuneSpreadType.CROSS_FIVE,
            drawnRunes = drawn,
            selectedSlotIndex = 0,
            onSelectSlot = {},
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF1A0736, widthDp = 420, heightDp = 680)
@Composable
fun AllRunesGlyphsPreview() {
    DivinationAppTheme {
        Surface(color = OrakniumBackground) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Rune.entries.chunked(4).forEach { rowRunes ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowRunes.forEach { rune ->
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(OrakniumSurfaceElevated)
                                    .border(1.dp, OrakniumGold.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                                    .padding(vertical = 8.dp, horizontal = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    painter = painterResource(id = rune.drawableRes),
                                    contentDescription = stringResource(id = rune.nameRes),
                                    tint = OrakniumGold,
                                    modifier = Modifier.size(34.dp)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = stringResource(id = rune.nameRes),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OrakniumTextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
