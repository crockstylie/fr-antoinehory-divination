package fr.antoinehory.divination.ui.divination.lithomancy

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import fr.antoinehory.divination.R
import fr.antoinehory.divination.domain.divination.lithomancy.LithomancyStone
import fr.antoinehory.divination.ui.theme.DivinationAppTheme
import fr.antoinehory.divination.ui.theme.OrakniumCyan
import fr.antoinehory.divination.ui.theme.OrakniumGold
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Custom mineral pebble & crystal vector renderer powered by `drawWithCache`.
 * Generates deterministic organic contours from [LithomancyStone.polygonSeed], radial mineral
 * gradients, specular crystal facets/veins, and optional selection or zone halos.
 */
@Composable
fun OrakniumStoneCanvas(
    stone: LithomancyStone,
    modifier: Modifier = Modifier,
    isShadowZone: Boolean = false,
    isSelected: Boolean = false,
    haloColor: Color? = null,
    seedAngleDeg: Float = 0f
) {
    val primaryColor = Color(stone.primaryHexArgb)
    val secondaryColor = Color(stone.secondaryHexArgb)
    val specularColor = Color(stone.specularHexArgb)
    val isFacetedCrystal = stone == LithomancyStone.MOON_WHITE_QUARTZ ||
        stone == LithomancyStone.JUPITER_AMETHYST ||
        stone == LithomancyStone.LOVE_ROSE_QUARTZ ||
        stone == LithomancyStone.SELENITE ||
        stone == LithomancyStone.FLUORITE
    val stoneName = stringResource(id = stone.nameRes)
    val stoneDesc = stringResource(id = R.string.a11y_stone_visual_fmt, stoneName)

    Spacer(
        modifier = modifier
            .semantics { contentDescription = stoneDesc }
            .drawWithCache {
                val radius = min(size.width, size.height) * 0.42f
                val center = Offset(size.width / 2f, size.height / 2f)
                val baseAngleRad = seedAngleDeg * (PI.toFloat() / 180f)
                val vertexCount = if (isFacetedCrystal) 7 else 9
                val vertices = ArrayList<Offset>(vertexCount)

                for (i in 0 until vertexCount) {
                    val fraction = i.toFloat() / vertexCount.toFloat()
                    val angle = baseAngleRad + fraction * (2f * PI.toFloat())
                    val harmonic1 = sin(angle * 2f + (stone.polygonSeed % 17) * 0.37f)
                    val harmonic2 = cos(angle * 3f + (stone.polygonSeed % 13) * 0.51f)
                    val radiusFactor = if (isFacetedCrystal) {
                        0.84f + 0.14f * harmonic1 + 0.08f * harmonic2
                    } else {
                        0.86f + 0.10f * harmonic1 + 0.06f * harmonic2
                    }
                    val r = radius * radiusFactor.coerceIn(0.70f, 1.06f)
                    vertices.add(
                        Offset(
                            x = center.x + r * cos(angle),
                            y = center.y + r * sin(angle)
                        )
                    )
                }

                val stonePath = buildStoneContourPath(vertices, smoothCurves = !isFacetedCrystal)
                val shadowPath = buildStoneContourPath(
                    vertices.map { Offset(it.x + radius * 0.07f, it.y + radius * 0.10f) },
                    smoothCurves = !isFacetedCrystal
                )

                val facetPath = Path().apply {
                    val v0 = vertices[0]
                    val v1 = vertices[vertexCount / 3]
                    val v2 = vertices[(vertexCount * 2) / 3]
                    val innerCenter = Offset(
                        x = center.x - radius * 0.14f,
                        y = center.y - radius * 0.14f
                    )
                    moveTo(innerCenter.x, innerCenter.y)
                    lineTo((innerCenter.x + v0.x) * 0.5f, (innerCenter.y + v0.y) * 0.5f)
                    lineTo((innerCenter.x + v1.x) * 0.55f, (innerCenter.y + v1.y) * 0.55f)
                    lineTo((innerCenter.x + v2.x) * 0.5f, (innerCenter.y + v2.y) * 0.5f)
                    close()
                }

                val veinStart = Offset(center.x - radius * 0.45f, center.y + radius * 0.18f)
                val veinMid = Offset(center.x - radius * 0.05f, center.y - radius * 0.06f)
                val veinEnd = Offset(center.x + radius * 0.46f, center.y - radius * 0.24f)
                val veinPath = Path().apply {
                    moveTo(veinStart.x, veinStart.y)
                    quadraticTo(veinMid.x, veinMid.y, veinEnd.x, veinEnd.y)
                }

                val bodyBrush = Brush.radialGradient(
                    colors = listOf(
                        specularColor.copy(alpha = 0.92f),
                        primaryColor,
                        secondaryColor
                    ),
                    center = Offset(center.x - radius * 0.26f, center.y - radius * 0.26f),
                    radius = radius * 1.45f
                )

                val outlineColor = when {
                    isSelected -> OrakniumGold
                    isShadowZone -> OrakniumCyan.copy(alpha = 0.85f)
                    else -> specularColor.copy(alpha = 0.65f)
                }

                onDrawBehind {
                    val effectiveHalo = haloColor ?: if (isSelected) OrakniumGold else null
                    if (effectiveHalo != null) {
                        drawCircle(
                            color = effectiveHalo.copy(alpha = if (isSelected) 0.28f else 0.16f),
                            radius = radius * 1.24f,
                            center = center
                        )
                        drawCircle(
                            color = effectiveHalo.copy(alpha = if (isSelected) 0.9f else 0.55f),
                            radius = radius * 1.16f,
                            center = center,
                            style = Stroke(width = (radius * 0.08f).coerceAtLeast(1.5f))
                        )
                    }

                    // Soft ground shadow
                    drawPath(
                        path = shadowPath,
                        color = Color.Black.copy(alpha = 0.42f)
                    )

                    // Mineral body
                    drawPath(
                        path = stonePath,
                        brush = bodyBrush
                    )

                    // Inner mineral vein / crystal facet sheen
                    drawPath(
                        path = facetPath,
                        color = specularColor.copy(alpha = if (isFacetedCrystal) 0.34f else 0.20f)
                    )
                    drawPath(
                        path = veinPath,
                        color = specularColor.copy(alpha = 0.42f),
                        style = Stroke(
                            width = (radius * 0.09f).coerceAtLeast(1.2f),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )

                    // Specular catchlight dot
                    drawCircle(
                        color = Color.White.copy(alpha = 0.65f),
                        radius = radius * 0.14f,
                        center = Offset(center.x - radius * 0.30f, center.y - radius * 0.30f)
                    )

                    // Crisp stone contour
                    drawPath(
                        path = stonePath,
                        color = outlineColor,
                        style = Stroke(
                            width = (if (isSelected) radius * 0.11f else radius * 0.065f).coerceAtLeast(1.2f),
                            join = StrokeJoin.Round
                        )
                    )
                }
            }
    )
}

private fun buildStoneContourPath(
    vertices: List<Offset>,
    smoothCurves: Boolean
): Path {
    val path = Path()
    if (vertices.isEmpty()) return path
    if (!smoothCurves || vertices.size < 3) {
        path.moveTo(vertices[0].x, vertices[0].y)
        for (i in 1 until vertices.size) {
            path.lineTo(vertices[i].x, vertices[i].y)
        }
        path.close()
        return path
    }

    val n = vertices.size
    val firstMid = Offset(
        x = (vertices[n - 1].x + vertices[0].x) * 0.5f,
        y = (vertices[n - 1].y + vertices[0].y) * 0.5f
    )
    path.moveTo(firstMid.x, firstMid.y)
    for (i in 0 until n) {
        val current = vertices[i]
        val next = vertices[(i + 1) % n]
        val mid = Offset((current.x + next.x) * 0.5f, (current.y + next.y) * 0.5f)
        path.quadraticTo(current.x, current.y, mid.x, mid.y)
    }
    path.close()
    return path
}

@Preview(showBackground = true, backgroundColor = 0xFF1A0736)
@Composable
private fun OrakniumStoneCanvasPreview() {
    DivinationAppTheme {
        OrakniumStoneCanvas(
            stone = LithomancyStone.JUPITER_AMETHYST,
            isSelected = true,
            modifier = Modifier.size(72.dp)
        )
    }
}
