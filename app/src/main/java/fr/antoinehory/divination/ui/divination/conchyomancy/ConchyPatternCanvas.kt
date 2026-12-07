package fr.antoinehory.divination.ui.divination.conchyomancy

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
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
    Column(
        modifier = modifier,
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
    Canvas(modifier = modifier) {
        val cols = 4
        val rows = 4
        val padX = size.width * 0.08f
        val padY = size.height * 0.08f
        val cellW = (size.width - padX * 2f) / cols
        val cellH = (size.height - padY * 2f) / rows
        val ovalW = cellW * 0.64f
        val ovalH = cellH * 0.78f

        var index = 0
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val cx = padX + c * cellW + cellW / 2f
                val cy = padY + r * cellH + cellH / 2f
                val isOpen = index < odu.openCount

                val fillColor = if (isOpen) {
                    OrakniumGold
                } else {
                    OrakniumSurfaceElevated
                }
                val strokeColor = if (isOpen) {
                    OrakniumGold.copy(alpha = 0.95f)
                } else {
                    OrakniumCyan.copy(alpha = 0.62f)
                }

                drawOval(
                    color = fillColor,
                    topLeft = Offset(cx - ovalW / 2f, cy - ovalH / 2f),
                    size = Size(ovalW, ovalH)
                )
                drawOval(
                    color = strokeColor,
                    topLeft = Offset(cx - ovalW / 2f, cy - ovalH / 2f),
                    size = Size(ovalW, ovalH),
                    style = Stroke(width = (ovalW * 0.14f).coerceAtLeast(1.2f))
                )

                if (isOpen) {
                    // Serrated mouth slit on open cowries
                    drawLine(
                        color = OrakniumSurfaceElevated,
                        start = Offset(cx, cy - ovalH * 0.28f),
                        end = Offset(cx, cy + ovalH * 0.28f),
                        strokeWidth = (ovalW * 0.22f).coerceAtLeast(1.4f)
                    )
                } else {
                    // Subtle longitudinal spine on closed cowries
                    drawLine(
                        color = OrakniumTextSecondary.copy(alpha = 0.45f),
                        start = Offset(cx, cy - ovalH * 0.20f),
                        end = Offset(cx, cy + ovalH * 0.20f),
                        strokeWidth = (ovalW * 0.10f).coerceAtLeast(1f)
                    )
                }
                index++
            }
        }
    }
}
