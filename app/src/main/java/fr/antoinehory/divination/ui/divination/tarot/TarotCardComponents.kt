package fr.antoinehory.divination.ui.divination.tarot

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.antoinehory.divination.R
import fr.antoinehory.divination.domain.divination.tarot.TarotCard
import fr.antoinehory.divination.domain.divination.tarot.TarotRank
import fr.antoinehory.divination.domain.divination.tarot.TarotSuit
import fr.antoinehory.divination.ui.theme.OrakniumBackground
import fr.antoinehory.divination.ui.theme.OrakniumCyan
import fr.antoinehory.divination.ui.theme.OrakniumEmerald
import fr.antoinehory.divination.ui.theme.OrakniumGold
import fr.antoinehory.divination.ui.theme.OrakniumSurface
import fr.antoinehory.divination.ui.theme.OrakniumSurfaceElevated
import fr.antoinehory.divination.ui.theme.OrakniumTextPrimary

/**
 * Classic Tarot de Marseille card aspect ratio (`1 : 1.75`, e.g. `64x112` / `120x210`).
 */
const val TAROT_CARD_ASPECT_RATIO = 1f / 1.75f

/**
 * Mystic Arcana card back using `ic_tarot_card_back.xml`.
 */
@Composable
fun TarotCardBack(
    modifier: Modifier = Modifier,
    isHighlighted: Boolean = false
) {
    val shape = RoundedCornerShape(12.dp)
    val borderColor = if (isHighlighted) OrakniumGold else OrakniumGold.copy(alpha = 0.45f)

    Box(
        modifier = modifier
            .aspectRatio(TAROT_CARD_ASPECT_RATIO)
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        OrakniumSurfaceElevated,
                        OrakniumBackground
                    )
                )
            )
            .border(BorderStroke(1.25.dp, borderColor), shape)
            .padding(3.dp),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(id = R.drawable.ic_tarot_card_back),
            contentDescription = null,
            tint = Color.Unspecified,
            modifier = Modifier.fillMaxSize()
        )
    }
}

/**
 * Full Tarot card face rendering either a Major Arcana woodcut vector (`ic_tarot_maj_*`)
 * or a dynamic cached Canvas pip/court Minor Arcana (`TarotMinorCardCanvas`).
 */
@Composable
fun TarotCardFace(
    card: TarotCard,
    isReversed: Boolean,
    modifier: Modifier = Modifier,
    isSelected: Boolean = false,
    showTitleFooter: Boolean = true,
    compact: Boolean = false
) {
    val accent = when {
        isSelected && isReversed -> OrakniumCyan
        isSelected -> OrakniumGold
        isReversed -> OrakniumCyan.copy(alpha = 0.85f)
        else -> OrakniumGold.copy(alpha = 0.85f)
    }
    val shape = RoundedCornerShape(if (compact) 10.dp else 14.dp)
    val borderColor = if (isSelected) accent else accent.copy(alpha = 0.48f)
    val borderWidth = if (isSelected) 2.dp else 1.dp
    val cardName = card.localizedName()

    Column(
        modifier = modifier
            .aspectRatio(TAROT_CARD_ASPECT_RATIO)
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        OrakniumSurfaceElevated.copy(alpha = 0.96f),
                        OrakniumSurface.copy(alpha = 0.98f)
                    )
                )
            )
            .border(BorderStroke(borderWidth, borderColor), shape)
            .padding(if (compact) 4.dp else 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        when (card) {
            is TarotCard.Major -> {
                Text(
                    text = card.arcana.romanNumeral,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = if (compact) 9.sp else 11.sp
                    ),
                    fontWeight = FontWeight.Bold,
                    color = accent,
                    maxLines = 1
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(vertical = if (compact) 1.dp else 3.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = card.arcana.drawableRes),
                        contentDescription = cardName,
                        tint = accent,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                rotationZ = if (isReversed) 180f else 0f
                            }
                    )
                }
            }

            is TarotCard.Minor -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = card.rank.shortLabel,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = if (compact) 8.sp else 10.sp
                        ),
                        fontWeight = FontWeight.Bold,
                        color = accent,
                        maxLines = 1
                    )
                    Text(
                        text = card.rank.shortLabel,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = if (compact) 8.sp else 10.sp
                        ),
                        fontWeight = FontWeight.Bold,
                        color = accent.copy(alpha = 0.72f),
                        maxLines = 1
                    )
                }

                TarotMinorCardCanvas(
                    suit = card.suit,
                    rank = card.rank,
                    accentColor = accent,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(vertical = if (compact) 1.dp else 2.dp)
                        .graphicsLayer {
                            rotationZ = if (isReversed) 180f else 0f
                        }
                )
            }
        }

        if (showTitleFooter) {
            Spacer(modifier = Modifier.height(if (compact) 1.dp else 2.dp))
            Text(
                text = cardName,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = if (compact) 8.sp else 10.sp,
                    lineHeight = if (compact) 10.sp else 12.sp
                ),
                fontWeight = FontWeight.SemiBold,
                color = OrakniumTextPrimary,
                maxLines = if (compact) 1 else 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * Dynamic Canvas renderer for all 56 Minor Arcana (`1..10` Marseille symmetric pip layouts
 * and 4 Court emblems) cached with [Modifier.drawWithCache] for 60fps scrolling/animation.
 */
@Composable
fun TarotMinorCardCanvas(
    suit: TarotSuit,
    rank: TarotRank,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val suitPainter = painterResource(id = suit.drawableRes)
    val secondaryColor = when (suit) {
        TarotSuit.BATONS -> OrakniumGold
        TarotSuit.COUPES -> OrakniumCyan
        TarotSuit.EPEES -> OrakniumTextPrimary
        TarotSuit.DENIERS -> OrakniumEmerald
        TarotSuit.MAJOR -> accentColor
    }

    Box(
        modifier = modifier.drawWithCache {
            val w = size.width
            val h = size.height
            val borderStroke = Stroke(width = (w * 0.018f).coerceAtLeast(1f))
            val pipPositions = pipCoordinatesFor(rank)

            onDrawBehind {
                // Inner Marseille double hairline frame
                drawRoundRect(
                    color = accentColor.copy(alpha = 0.30f),
                    topLeft = Offset(w * 0.04f, h * 0.03f),
                    size = Size(w * 0.92f, h * 0.94f),
                    cornerRadius = CornerRadius(w * 0.08f, w * 0.08f),
                    style = borderStroke
                )

                if (rank.isCourt) {
                    val cx = w / 2f
                    val cy = h * 0.54f
                    val crestSize = minOf(w, h) * 0.44f

                    // Court ornamental diamond frame
                    val diamond = Path().apply {
                        moveTo(cx, cy - crestSize * 0.72f)
                        lineTo(cx + crestSize * 0.62f, cy)
                        lineTo(cx, cy + crestSize * 0.72f)
                        lineTo(cx - crestSize * 0.62f, cy)
                        close()
                    }
                    drawPath(
                        path = diamond,
                        color = accentColor.copy(alpha = 0.14f)
                    )
                    drawPath(
                        path = diamond,
                        color = accentColor.copy(alpha = 0.65f),
                        style = Stroke(width = (w * 0.022f).coerceAtLeast(1.2f))
                    )

                    // Crown motif above the suit emblem differentiating Valet / Cavalier / Reine / Roi
                    val crownY = h * 0.18f
                    val crownSpan = w * 0.34f
                    when (rank) {
                        TarotRank.VALET -> {
                            drawCircle(
                                color = secondaryColor,
                                radius = w * 0.045f,
                                center = Offset(cx, crownY)
                            )
                        }
                        TarotRank.CAVALIER -> {
                            val chevron = Path().apply {
                                moveTo(cx - crownSpan * 0.45f, crownY + h * 0.03f)
                                lineTo(cx, crownY - h * 0.04f)
                                lineTo(cx + crownSpan * 0.45f, crownY + h * 0.03f)
                            }
                            drawPath(
                                path = chevron,
                                color = secondaryColor,
                                style = Stroke(width = (w * 0.035f).coerceAtLeast(1.5f))
                            )
                        }
                        TarotRank.REINE -> {
                            val crown = Path().apply {
                                moveTo(cx - crownSpan * 0.5f, crownY + h * 0.04f)
                                lineTo(cx - crownSpan * 0.42f, crownY - h * 0.04f)
                                lineTo(cx - crownSpan * 0.18f, crownY + h * 0.01f)
                                lineTo(cx, crownY - h * 0.06f)
                                lineTo(cx + crownSpan * 0.18f, crownY + h * 0.01f)
                                lineTo(cx + crownSpan * 0.42f, crownY - h * 0.04f)
                                lineTo(cx + crownSpan * 0.5f, crownY + h * 0.04f)
                                close()
                            }
                            drawPath(path = crown, color = accentColor)
                        }
                        TarotRank.ROI -> {
                            val crown = Path().apply {
                                moveTo(cx - crownSpan * 0.56f, crownY + h * 0.045f)
                                lineTo(cx - crownSpan * 0.52f, crownY - h * 0.055f)
                                lineTo(cx - crownSpan * 0.25f, crownY)
                                lineTo(cx, crownY - h * 0.08f)
                                lineTo(cx + crownSpan * 0.25f, crownY)
                                lineTo(cx + crownSpan * 0.52f, crownY - h * 0.055f)
                                lineTo(cx + crownSpan * 0.56f, crownY + h * 0.045f)
                                close()
                            }
                            drawPath(path = crown, color = accentColor)
                            drawCircle(
                                color = secondaryColor,
                                radius = w * 0.032f,
                                center = Offset(cx, crownY - h * 0.09f)
                            )
                        }
                        else -> Unit
                    }

                    translate(left = cx - crestSize / 2f, top = cy - crestSize / 2f) {
                        with(suitPainter) {
                            draw(
                                size = Size(crestSize, crestSize),
                                colorFilter = ColorFilter.tint(accentColor)
                            )
                        }
                    }
                } else {
                    if (rank == TarotRank.AS) {
                        drawCircle(
                            color = accentColor.copy(alpha = 0.22f),
                            radius = minOf(w, h) * 0.30f,
                            center = Offset(w / 2f, h / 2f),
                            style = Stroke(width = (w * 0.025f).coerceAtLeast(1.2f))
                        )
                    }

                    val pipSize = when (rank.value) {
                        1 -> minOf(w, h) * 0.46f
                        2, 3 -> minOf(w, h) * 0.26f
                        4, 5 -> minOf(w, h) * 0.23f
                        6, 7, 8 -> minOf(w, h) * 0.19f
                        else -> minOf(w, h) * 0.165f
                    }

                    pipPositions.forEach { (nx, ny) ->
                        val px = w * nx
                        val py = h * ny
                        val flipped = ny > 0.55f
                        rotate(
                            degrees = if (flipped) 180f else 0f,
                            pivot = Offset(px, py)
                        ) {
                            translate(left = px - pipSize / 2f, top = py - pipSize / 2f) {
                                with(suitPainter) {
                                    draw(
                                        size = Size(pipSize, pipSize),
                                        colorFilter = ColorFilter.tint(
                                            if (rank == TarotRank.AS) accentColor else secondaryColor
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    )
}

private fun pipCoordinatesFor(rank: TarotRank): List<Pair<Float, Float>> = when (rank) {
    TarotRank.AS -> listOf(0.50f to 0.50f)
    TarotRank.DEUX -> listOf(0.50f to 0.29f, 0.50f to 0.71f)
    TarotRank.TROIS -> listOf(0.50f to 0.23f, 0.50f to 0.50f, 0.50f to 0.77f)
    TarotRank.QUATRE -> listOf(
        0.31f to 0.29f, 0.69f to 0.29f,
        0.31f to 0.71f, 0.69f to 0.71f
    )
    TarotRank.CINQ -> listOf(
        0.30f to 0.27f, 0.70f to 0.27f,
        0.50f to 0.50f,
        0.30f to 0.73f, 0.70f to 0.73f
    )
    TarotRank.SIX -> listOf(
        0.31f to 0.22f, 0.69f to 0.22f,
        0.31f to 0.50f, 0.69f to 0.50f,
        0.31f to 0.78f, 0.69f to 0.78f
    )
    TarotRank.SEPT -> listOf(
        0.31f to 0.22f, 0.69f to 0.22f,
        0.50f to 0.36f,
        0.31f to 0.50f, 0.69f to 0.50f,
        0.31f to 0.78f, 0.69f to 0.78f
    )
    TarotRank.HUIT -> listOf(
        0.31f to 0.22f, 0.69f to 0.22f,
        0.50f to 0.36f,
        0.31f to 0.50f, 0.69f to 0.50f,
        0.50f to 0.64f,
        0.31f to 0.78f, 0.69f to 0.78f
    )
    TarotRank.NEUF -> listOf(
        0.31f to 0.19f, 0.69f to 0.19f,
        0.31f to 0.39f, 0.69f to 0.39f,
        0.50f to 0.50f,
        0.31f to 0.61f, 0.69f to 0.61f,
        0.31f to 0.81f, 0.69f to 0.81f
    )
    TarotRank.DIX -> listOf(
        0.31f to 0.19f, 0.69f to 0.19f,
        0.50f to 0.29f,
        0.31f to 0.39f, 0.69f to 0.39f,
        0.31f to 0.61f, 0.69f to 0.61f,
        0.50f to 0.71f,
        0.31f to 0.81f, 0.69f to 0.81f
    )
    else -> emptyList()
}
