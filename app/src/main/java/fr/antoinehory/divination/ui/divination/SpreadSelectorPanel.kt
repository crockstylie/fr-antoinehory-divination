package fr.antoinehory.divination.ui.divination

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import fr.antoinehory.divination.R
import fr.antoinehory.divination.domain.divination.model.SpreadDefinition
import fr.antoinehory.divination.domain.divination.model.SpreadLayoutType
import fr.antoinehory.divination.domain.divination.runes.RuneSpreadType
import fr.antoinehory.divination.ui.common.MysticCard
import fr.antoinehory.divination.ui.divination.runes.descriptionRes
import fr.antoinehory.divination.ui.divination.runes.levelRes
import fr.antoinehory.divination.ui.divination.runes.titleRes
import fr.antoinehory.divination.ui.theme.DivinationAppTheme
import fr.antoinehory.divination.ui.theme.OrakniumBackground
import fr.antoinehory.divination.ui.theme.OrakniumCyan
import fr.antoinehory.divination.ui.theme.OrakniumGold
import fr.antoinehory.divination.ui.theme.OrakniumSurfaceElevated
import fr.antoinehory.divination.ui.theme.OrakniumTextPrimary
import fr.antoinehory.divination.ui.theme.OrakniumTextSecondary

/**
 * Reusable spread picker supporting any [SpreadDefinition] list (Runes today, Tarot tomorrow).
 */
@Composable
fun <T : SpreadDefinition> SpreadSelectorPanel(
    spreads: List<T>,
    selectedSpread: T,
    allowReversals: Boolean,
    onSelectSpread: (T) -> Unit,
    onToggleReversals: (Boolean) -> Unit,
    onStartDraw: () -> Unit,
    titleResolver: @Composable (T) -> String,
    levelResolver: @Composable (T) -> String,
    descriptionResolver: @Composable (T) -> String,
    modifier: Modifier = Modifier,
    @StringRes chooseTitleRes: Int = R.string.runes_choose_spread_title,
    @StringRes chooseSubtitleRes: Int = R.string.runes_choose_spread_subtitle,
    @StringRes allowReversalsTitleRes: Int = R.string.runes_allow_reversals_title,
    @StringRes allowReversalsSubtitleRes: Int = R.string.runes_allow_reversals_subtitle,
    @StringRes startDrawButtonRes: Int = R.string.runes_start_draw_button,
    extraOptionsContent: (@Composable ColumnScope.() -> Unit)? = null,
    preStartContent: (@Composable ColumnScope.() -> Unit)? = null
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = stringResource(id = chooseTitleRes),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = OrakniumGold
        )
        Text(
            text = stringResource(id = chooseSubtitleRes),
            style = MaterialTheme.typography.bodyMedium,
            color = OrakniumTextSecondary
        )

        spreads.forEach { spread ->
            val isSelected = spread.id == selectedSpread.id
            val borderColor = if (isSelected) {
                OrakniumGold
            } else {
                OrakniumGold.copy(alpha = 0.24f)
            }
            val shape = RoundedCornerShape(18.dp)

            MysticCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .clickable { onSelectSpread(spread) },
                cornerRadius = 18.dp,
                borderColor = borderColor,
                contentPadding = PaddingValues(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SpreadMiniDiagram(
                        layoutType = spread.layoutType,
                        accentColor = if (isSelected) OrakniumGold else OrakniumCyan.copy(alpha = 0.78f),
                        modifier = Modifier.size(54.dp)
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = titleResolver(spread),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) OrakniumGold else OrakniumTextPrimary,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (isSelected) {
                                    OrakniumGold.copy(alpha = 0.18f)
                                } else {
                                    OrakniumSurfaceElevated
                                },
                                border = BorderStroke(
                                    1.dp,
                                    (if (isSelected) OrakniumGold else OrakniumCyan).copy(alpha = 0.45f)
                                )
                            ) {
                                Text(
                                    text = levelResolver(spread),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSelected) OrakniumGold else OrakniumCyan,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = descriptionResolver(spread),
                            style = MaterialTheme.typography.bodySmall,
                            color = OrakniumTextSecondary
                        )
                    }
                }
            }
        }

        extraOptionsContent?.invoke(this)

        MysticCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 16.dp,
            borderColor = OrakniumCyan.copy(alpha = 0.35f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleReversals(!allowReversals) },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(id = allowReversalsTitleRes),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = OrakniumTextPrimary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = stringResource(id = allowReversalsSubtitleRes),
                        style = MaterialTheme.typography.bodySmall,
                        color = OrakniumTextSecondary
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Switch(
                    checked = allowReversals,
                    onCheckedChange = onToggleReversals,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = OrakniumBackground,
                        checkedTrackColor = OrakniumGold,
                        uncheckedThumbColor = OrakniumTextSecondary,
                        uncheckedTrackColor = OrakniumSurfaceElevated
                    )
                )
            }
        }

        preStartContent?.invoke(this)

        Spacer(modifier = Modifier.height(4.dp))

        Button(
            onClick = onStartDraw,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = OrakniumGold,
                contentColor = OrakniumBackground
            )
        ) {
            Text(
                text = stringResource(id = startDrawButtonRes),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

/**
 * Miniature geometric diagram visualizing the spread layout (1, 3, 5-cross, 6+1).
 */
@Composable
fun SpreadMiniDiagram(
    layoutType: SpreadLayoutType,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stoneW = w * 0.21f
        val stoneH = h * 0.24f
        val radius = CornerRadius(stoneW * 0.25f, stoneW * 0.25f)

        fun drawSlot(cx: Float, cy: Float, highlight: Boolean = false) {
            drawRoundRect(
                color = if (highlight) OrakniumGold else accentColor,
                topLeft = Offset(cx - stoneW / 2f, cy - stoneH / 2f),
                size = Size(stoneW, stoneH),
                cornerRadius = radius
            )
        }

        when (layoutType) {
            SpreadLayoutType.SINGLE -> {
                drawRoundRect(
                    color = accentColor,
                    topLeft = Offset(w * 0.34f, h * 0.28f),
                    size = Size(w * 0.32f, h * 0.44f),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                )
            }
            SpreadLayoutType.LINE_3 -> {
                drawSlot(w * 0.20f, h * 0.50f)
                drawSlot(w * 0.50f, h * 0.50f)
                drawSlot(w * 0.80f, h * 0.50f)
            }
            SpreadLayoutType.CROSS_5 -> {
                drawSlot(w * 0.50f, h * 0.50f, highlight = true)
                drawSlot(w * 0.50f, h * 0.18f)
                drawSlot(w * 0.50f, h * 0.82f)
                drawSlot(w * 0.18f, h * 0.50f)
                drawSlot(w * 0.82f, h * 0.50f)
            }
            SpreadLayoutType.ODIN_6_PLUS_1 -> {
                drawSlot(w * 0.33f, h * 0.16f)
                drawSlot(w * 0.67f, h * 0.16f)
                drawSlot(w * 0.33f, h * 0.43f)
                drawSlot(w * 0.67f, h * 0.43f)
                drawSlot(w * 0.33f, h * 0.70f)
                drawSlot(w * 0.67f, h * 0.70f)
                drawSlot(w * 0.50f, h * 0.90f, highlight = true)
            }
            SpreadLayoutType.CELTIC_CROSS_10 -> {
                val miniW = w * 0.13f
                val miniH = h * 0.17f
                val miniRadius = CornerRadius(miniW * 0.25f, miniW * 0.25f)
                fun drawMini(cx: Float, cy: Float, highlight: Boolean = false) {
                    drawRoundRect(
                        color = if (highlight) OrakniumGold else accentColor,
                        topLeft = Offset(cx - miniW / 2f, cy - miniH / 2f),
                        size = Size(miniW, miniH),
                        cornerRadius = miniRadius
                    )
                }
                // Central cross (slots 1-6)
                drawMini(w * 0.38f, h * 0.50f, highlight = true)
                drawMini(w * 0.38f, h * 0.20f)
                drawMini(w * 0.38f, h * 0.80f)
                drawMini(w * 0.15f, h * 0.50f)
                drawMini(w * 0.61f, h * 0.50f)
                // Vertical staff (slots 7-10)
                drawMini(w * 0.84f, h * 0.16f, highlight = true)
                drawMini(w * 0.84f, h * 0.39f)
                drawMini(w * 0.84f, h * 0.62f)
                drawMini(w * 0.84f, h * 0.85f)
            }
            SpreadLayoutType.ASTRO_WHEEL_12 -> {
                val cx = w / 2f
                val cy = h / 2f
                val ringRadius = w * 0.37f
                val dotRadius = w * 0.055f
                for (i in 0 until 12) {
                    val angleRad = Math.toRadians((i * 30.0) - 90.0)
                    val px = cx + (ringRadius * kotlin.math.cos(angleRad)).toFloat()
                    val py = cy + (ringRadius * kotlin.math.sin(angleRad)).toFloat()
                    drawCircle(
                        color = if (i == 0 || i == 9) OrakniumGold else accentColor,
                        radius = dotRadius,
                        center = Offset(px, py)
                    )
                }
            }
            SpreadLayoutType.SPATIAL_MAT -> {
                val cx = w / 2f
                val cy = h / 2f
                drawCircle(
                    color = accentColor.copy(alpha = 0.45f),
                    radius = w * 0.42f,
                    center = Offset(cx, cy),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.4.dp.toPx())
                )
                drawCircle(
                    color = accentColor.copy(alpha = 0.65f),
                    radius = w * 0.25f,
                    center = Offset(cx, cy),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.2.dp.toPx())
                )
                val dotR = w * 0.055f
                drawCircle(color = OrakniumGold, radius = dotR, center = Offset(cx * 0.92f, cy * 0.94f))
                drawCircle(color = accentColor, radius = dotR, center = Offset(w * 0.29f, h * 0.34f))
                drawCircle(color = accentColor, radius = dotR, center = Offset(w * 0.72f, h * 0.36f))
                drawCircle(color = accentColor, radius = dotR, center = Offset(w * 0.67f, h * 0.73f))
                drawCircle(color = accentColor, radius = dotR, center = Offset(w * 0.24f, h * 0.72f))
            }
            SpreadLayoutType.TIMELINE_BANDS -> {
                val bandW = w * 0.22f
                val top = h * 0.16f
                val bandH = h * 0.68f
                val corner = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                drawRoundRect(
                    color = accentColor.copy(alpha = 0.22f),
                    topLeft = Offset(w * 0.11f, top),
                    size = Size(bandW, bandH),
                    cornerRadius = corner
                )
                drawRoundRect(
                    color = OrakniumGold.copy(alpha = 0.28f),
                    topLeft = Offset(w * 0.39f, top),
                    size = Size(bandW, bandH),
                    cornerRadius = corner
                )
                drawRoundRect(
                    color = accentColor.copy(alpha = 0.22f),
                    topLeft = Offset(w * 0.67f, top),
                    size = Size(bandW, bandH),
                    cornerRadius = corner
                )
                val dotR = w * 0.055f
                drawCircle(color = accentColor, radius = dotR, center = Offset(w * 0.22f, h * 0.38f))
                drawCircle(color = OrakniumGold, radius = dotR, center = Offset(w * 0.50f, h * 0.52f))
                drawCircle(color = accentColor, radius = dotR, center = Offset(w * 0.78f, h * 0.64f))
            }
            SpreadLayoutType.LIFE_QUADRANTS -> {
                val cx = w / 2f
                val cy = h / 2f
                drawCircle(
                    color = accentColor.copy(alpha = 0.45f),
                    radius = w * 0.42f,
                    center = Offset(cx, cy),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.4.dp.toPx())
                )
                drawLine(
                    color = accentColor.copy(alpha = 0.45f),
                    start = Offset(cx, h * 0.08f),
                    end = Offset(cx, h * 0.92f),
                    strokeWidth = 1.1.dp.toPx()
                )
                drawLine(
                    color = accentColor.copy(alpha = 0.45f),
                    start = Offset(w * 0.08f, cy),
                    end = Offset(w * 0.92f, cy),
                    strokeWidth = 1.1.dp.toPx()
                )
                val dotR = w * 0.055f
                drawCircle(color = OrakniumGold, radius = dotR, center = Offset(cx, cy))
                drawCircle(color = accentColor, radius = dotR, center = Offset(w * 0.30f, h * 0.30f))
                drawCircle(color = accentColor, radius = dotR, center = Offset(w * 0.70f, h * 0.30f))
                drawCircle(color = accentColor, radius = dotR, center = Offset(w * 0.30f, h * 0.70f))
                drawCircle(color = accentColor, radius = dotR, center = Offset(w * 0.70f, h * 0.70f))
            }
            SpreadLayoutType.QUAD_4 -> {
                drawSlot(w * 0.30f, h * 0.30f)
                drawSlot(w * 0.70f, h * 0.30f)
                drawSlot(w * 0.30f, h * 0.70f)
                drawSlot(w * 0.70f, h * 0.70f)
            }
            SpreadLayoutType.BINARY_TWO -> {
                drawCircle(
                    color = OrakniumGold,
                    radius = w * 0.14f,
                    center = Offset(w * 0.30f, h * 0.50f)
                )
                drawCircle(
                    color = accentColor,
                    radius = w * 0.14f,
                    center = Offset(w * 0.70f, h * 0.50f)
                )
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF1A0736)
@Composable
private fun SpreadSelectorPanelPreview() {
    DivinationAppTheme {
        SpreadSelectorPanel(
            spreads = RuneSpreadType.entries,
            selectedSpread = RuneSpreadType.CROSS_FIVE,
            allowReversals = true,
            onSelectSpread = {},
            onToggleReversals = {},
            onStartDraw = {},
            titleResolver = { stringResource(it.titleRes) },
            levelResolver = { stringResource(it.levelRes) },
            descriptionResolver = { stringResource(it.descriptionRes) },
            modifier = Modifier.padding(16.dp)
        )
    }
}
