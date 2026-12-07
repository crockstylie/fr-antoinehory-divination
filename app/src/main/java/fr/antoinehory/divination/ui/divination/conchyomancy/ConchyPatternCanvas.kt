package fr.antoinehory.divination.ui.divination.conchyomancy

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import fr.antoinehory.divination.R
import fr.antoinehory.divination.domain.divination.conchyomancy.ObiFigure
import fr.antoinehory.divination.domain.divination.conchyomancy.OduSign
import fr.antoinehory.divination.ui.theme.OrakniumCyan
import fr.antoinehory.divination.ui.theme.OrakniumGold
import fr.antoinehory.divination.ui.theme.OrakniumSurfaceElevated
import fr.antoinehory.divination.ui.theme.OrakniumTextSecondary

/**
 * Compact geometric preview of a 4-cowrie [ObiFigure] showing `openCount` open mouths
 * and `closedCount` domed backs, suitable for Codex tiles, detail dialogs, and lightbox zoom.
 */
@Composable
fun ObiPatternCanvas(
    figure: ObiFigure,
    modifier: Modifier = Modifier
) {
    val obiDesc = stringResource(id = R.string.a11y_conchy_obi_fmt, figure.openCount)
    Column(
        modifier = modifier.semantics(mergeDescendants = true) {
            contentDescription = obiDesc
        },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CowrieMicroGlyph(isOpen = 0 < figure.openCount, modifier = Modifier.weight(1f))
            CowrieMicroGlyph(isOpen = 1 < figure.openCount, modifier = Modifier.weight(1f))
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CowrieMicroGlyph(isOpen = 2 < figure.openCount, modifier = Modifier.weight(1f))
            CowrieMicroGlyph(isOpen = 3 < figure.openCount, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun CowrieMicroGlyph(
    isOpen: Boolean,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.size(18.dp),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(
                id = if (isOpen) R.drawable.ic_cowrie_open else R.drawable.ic_cowrie_closed
            ),
            contentDescription = null,
            modifier = Modifier.fillMaxSize()
        )
    }
}

/**
 * Crisp 4x4 cowrie matrix representing any [OduSign] (`0..16` open cowries vs closed cowries),
 * used in Codex tiles, detail dialogs, and zoomable lightbox inspection.
 */
@Composable
fun OduPatternCanvas(
    odu: OduSign,
    modifier: Modifier = Modifier
) {
    val oduDesc = stringResource(id = R.string.a11y_conchy_odu_fmt, odu.openCount)
    key(odu) {
        Box(
            modifier = modifier
                .semantics { contentDescription = oduDesc }
                .drawWithCache {
                    val cols = 4
                    val rows = 4
                    val padX = size.width * 0.08f
                    val padY = size.height * 0.08f
                    val cellW = (size.width - padX * 2f) / cols
                    val cellH = (size.height - padY * 2f) / rows
                    val ovalW = cellW * 0.64f
                    val ovalH = cellH * 0.78f
                    val ovalSize = Size(ovalW, ovalH)
                    val borderStroke = Stroke(width = (ovalW * 0.14f).coerceAtLeast(1.2f))
                    val openStrokeColor = OrakniumGold.copy(alpha = 0.95f)
                    val closedStrokeColor = OrakniumCyan.copy(alpha = 0.62f)
                    val slitStrokeWidth = (ovalW * 0.22f).coerceAtLeast(1.4f)
                    val spineStrokeWidth = (ovalW * 0.10f).coerceAtLeast(1f)
                    val spineColor = OrakniumTextSecondary.copy(alpha = 0.45f)

                    onDrawBehind {
                        var index = 0
                        for (r in 0 until rows) {
                            for (c in 0 until cols) {
                                val cx = padX + c * cellW + cellW / 2f
                                val cy = padY + r * cellH + cellH / 2f
                                val topLeft = Offset(cx - ovalW / 2f, cy - ovalH / 2f)
                                val isOpen = index < odu.openCount

                                drawOval(
                                    color = if (isOpen) OrakniumGold else OrakniumSurfaceElevated,
                                    topLeft = topLeft,
                                    size = ovalSize
                                )
                                drawOval(
                                    color = if (isOpen) openStrokeColor else closedStrokeColor,
                                    topLeft = topLeft,
                                    size = ovalSize,
                                    style = borderStroke
                                )

                                if (isOpen) {
                                    // Serrated mouth slit on open cowries
                                    drawLine(
                                        color = OrakniumSurfaceElevated,
                                        start = Offset(cx, cy - ovalH * 0.28f),
                                        end = Offset(cx, cy + ovalH * 0.28f),
                                        strokeWidth = slitStrokeWidth
                                    )
                                } else {
                                    // Subtle longitudinal spine on closed cowries
                                    drawLine(
                                        color = spineColor,
                                        start = Offset(cx, cy - ovalH * 0.20f),
                                        end = Offset(cx, cy + ovalH * 0.20f),
                                        strokeWidth = spineStrokeWidth
                                    )
                                }
                                index++
                            }
                        }
                    }
                }
        )
    }
}
