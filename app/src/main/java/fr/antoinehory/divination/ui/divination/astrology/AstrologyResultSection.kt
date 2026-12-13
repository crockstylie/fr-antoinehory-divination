package fr.antoinehory.divination.ui.divination.astrology

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import fr.antoinehory.divination.R
import fr.antoinehory.divination.domain.divination.astrology.AstroAspect
import fr.antoinehory.divination.domain.divination.astrology.AstroDiceOutcome
import fr.antoinehory.divination.domain.divination.astrology.AstroElement
import fr.antoinehory.divination.domain.divination.astrology.AstroModality
import fr.antoinehory.divination.domain.divination.astrology.AstrologyChartResult
import fr.antoinehory.divination.domain.divination.astrology.AstrologyMode
import fr.antoinehory.divination.domain.divination.astrology.CelestialBody
import fr.antoinehory.divination.domain.divination.astrology.PlanetPosition
import fr.antoinehory.divination.domain.model.EntropySnapshot
import androidx.compose.ui.graphics.graphicsLayer
import fr.antoinehory.divination.ui.common.EntropyBadgeChip
import fr.antoinehory.divination.ui.common.MysticCard
import fr.antoinehory.divination.ui.common.ThrowMotionMath
import fr.antoinehory.divination.ui.common.feedback.LocalOrakniumFeedback
import fr.antoinehory.divination.ui.common.feedback.OrakniumHapticCue
import fr.antoinehory.divination.ui.common.rememberCastTimeline
import fr.antoinehory.divination.ui.common.rememberReducedMotionEnabled
import fr.antoinehory.divination.ui.theme.OrakniumCyan
import fr.antoinehory.divination.ui.theme.OrakniumEmerald
import fr.antoinehory.divination.ui.theme.OrakniumGold
import fr.antoinehory.divination.ui.theme.OrakniumSurfaceElevated
import fr.antoinehory.divination.ui.theme.OrakniumTextPrimary
import fr.antoinehory.divination.ui.theme.OrakniumTextSecondary
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Full Astrology result presenter:
 * - Big Three summary + Polar fallback / Unknown time notices + optional Astro-Dice card
 * - 4 interactive tabs on compact widths (`Wheel`, `Positions`, `Aspects`, `Synthesis`),
 *   or 3 detail tabs (`Positions`, `Aspects`, `Synthesis`) when [includeWheelTab] is false
 *   (e.g. wide 2-pane mode where [AstrologyWheelCard] is shown alongside in the left pane).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AstrologyResultSection(
    result: AstrologyChartResult,
    entropySnapshot: EntropySnapshot?,
    onEntropyBadgeClick: () -> Unit,
    onInspectCodexEntry: (String) -> Unit,
    modifier: Modifier = Modifier,
    includeWheelTab: Boolean = true,
    includeHeaderCards: Boolean = true,
    externalSelectedBodyFilter: CelestialBody? = null,
    onExternalSelectBody: ((CelestialBody?) -> Unit)? = null,
    animateReveal: Boolean = false
) {
    var selectedTab by rememberSaveable(result.mode.id, includeWheelTab) { mutableIntStateOf(0) }
    var internalSelectedBodyName by rememberSaveable(result.mode.id) { mutableStateOf<String?>(null) }
    val selectedBodyFilter = if (onExternalSelectBody != null) {
        externalSelectedBodyFilter
    } else {
        internalSelectedBodyName?.let { name -> CelestialBody.entries.firstOrNull { it.name == name } }
    }
    val onSelectBody: (CelestialBody?) -> Unit = onExternalSelectBody ?: { body ->
        internalSelectedBodyName = body?.name
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (includeHeaderCards) {
            AstrologyHeaderCards(
                result = result,
                entropySnapshot = entropySnapshot,
                onEntropyBadgeClick = onEntropyBadgeClick,
                onInspectCodexEntry = onInspectCodexEntry,
                animateReveal = animateReveal
            )
        }

        val tabs = if (includeWheelTab) {
            listOf(
                R.string.astro_tab_wheel,
                R.string.astro_tab_positions,
                R.string.astro_tab_aspects,
                R.string.astro_tab_synthesis
            )
        } else {
            listOf(
                R.string.astro_tab_positions,
                R.string.astro_tab_aspects,
                R.string.astro_tab_synthesis
            )
        }
        val safeTabIndex = selectedTab.coerceIn(0, tabs.lastIndex)
        PrimaryTabRow(
            selectedTabIndex = safeTabIndex,
            containerColor = OrakniumSurfaceElevated.copy(alpha = 0.7f),
            contentColor = OrakniumGold,
            indicator = {
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(safeTabIndex),
                    color = OrakniumGold
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
        ) {
            tabs.forEachIndexed { idx, labelRes ->
                Tab(
                    selected = safeTabIndex == idx,
                    onClick = { selectedTab = idx },
                    text = {
                        Text(
                            text = stringResource(id = labelRes),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (safeTabIndex == idx) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    selectedContentColor = OrakniumGold,
                    unselectedContentColor = OrakniumTextSecondary
                )
            }
        }

        val logicalTab = if (includeWheelTab) safeTabIndex else safeTabIndex + 1
        when (logicalTab) {
            0 -> AstrologyWheelCard(
                result = result,
                selectedBodyFilter = selectedBodyFilter,
                onSelectBody = onSelectBody
            )
            1 -> PositionsTabContent(
                result = result,
                onInspectCodexEntry = onInspectCodexEntry
            )
            2 -> AspectsTabContent(
                aspects = result.aspects,
                selectedBodyFilter = selectedBodyFilter,
                onClearFilter = { onSelectBody(null) },
                onInspectAspect = { aspect -> onInspectCodexEntry("ASPECT_${aspect.aspectType.id}") }
            )
            else -> SynthesisTabContent(
                result = result,
                entropySnapshot = entropySnapshot,
                onEntropyBadgeClick = onEntropyBadgeClick,
                onInspectCodexEntry = onInspectCodexEntry
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AstrologyHeaderCards(
    result: AstrologyChartResult,
    entropySnapshot: EntropySnapshot?,
    onEntropyBadgeClick: () -> Unit,
    onInspectCodexEntry: (String) -> Unit,
    modifier: Modifier = Modifier,
    animateReveal: Boolean = false
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        result.astroDiceOutcome?.let { dice ->
            AstroDiceOutcomeCard(
                dice = dice,
                entropySnapshot = entropySnapshot,
                onEntropyBadgeClick = onEntropyBadgeClick,
                onInspectCodexEntry = onInspectCodexEntry,
                animateReveal = animateReveal
            )
        }

        MysticCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 18.dp,
            borderColor = OrakniumGold.copy(alpha = 0.45f),
            contentPadding = PaddingValues(16.dp)
        ) {
            val titleSuffix = result.secondaryProfileName?.let { " × $it" }.orEmpty()
            Text(
                text = "${result.primaryProfileName}$titleSuffix",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = OrakniumGold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${stringResource(id = result.mode.modeTitleRes)} • ${stringResource(id = result.effectiveHouseSystem.labelRes)}",
                style = MaterialTheme.typography.labelMedium,
                color = OrakniumCyan
            )
            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = stringResource(id = R.string.astro_big_three_title),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = OrakniumTextSecondary
            )
            Spacer(modifier = Modifier.height(6.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BigThreePill(
                    glyph = "☉",
                    text = stringResource(
                        id = R.string.astro_big_three_sun_fmt,
                        stringResource(id = result.synthesis.sunSign.titleRes)
                    ),
                    onClick = { onInspectCodexEntry("SIGN_${result.synthesis.sunSign.id}") }
                )
                BigThreePill(
                    glyph = "☽",
                    text = stringResource(
                        id = R.string.astro_big_three_moon_fmt,
                        stringResource(id = result.synthesis.moonSign.titleRes)
                    ),
                    onClick = { onInspectCodexEntry("SIGN_${result.synthesis.moonSign.id}") }
                )
                val asc = result.synthesis.ascendantSign
                if (asc != null) {
                    BigThreePill(
                        glyph = "AC",
                        text = stringResource(
                            id = R.string.astro_big_three_asc_fmt,
                            stringResource(id = asc.titleRes)
                        ),
                        onClick = { onInspectCodexEntry("SIGN_${asc.id}") }
                    )
                } else {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = OrakniumSurfaceElevated,
                        border = BorderStroke(1.dp, OrakniumTextSecondary.copy(alpha = 0.35f))
                    ) {
                        Text(
                            text = stringResource(id = R.string.astro_big_three_no_asc),
                            style = MaterialTheme.typography.labelSmall,
                            color = OrakniumTextSecondary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            if (result.polarFallbackApplied) {
                Spacer(modifier = Modifier.height(10.dp))
                NoticeBanner(text = stringResource(id = R.string.astro_polar_fallback_notice))
            }
            if (!result.housesAvailable && result.mode != AstrologyMode.ASTRO_DICE) {
                Spacer(modifier = Modifier.height(8.dp))
                NoticeBanner(text = stringResource(id = R.string.astro_unknown_time_notice))
            }
        }
    }
}

@Composable
private fun AstroDiceOutcomeCard(
    dice: AstroDiceOutcome,
    entropySnapshot: EntropySnapshot?,
    onEntropyBadgeClick: () -> Unit,
    onInspectCodexEntry: (String) -> Unit,
    animateReveal: Boolean = false
) {
    val reducedMotion = rememberReducedMotionEnabled()
    val feedback = LocalOrakniumFeedback.current
    val rollProgress = rememberCastTimeline(
        triggerKey = dice,
        animate = animateReveal,
        reducedMotion = reducedMotion,
        durationMs = 740,
        onImpact = { feedback.perform(haptic = OrakniumHapticCue.SELECT) }
    )

    MysticCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 20.dp,
        borderColor = OrakniumCyan.copy(alpha = 0.65f),
        contentPadding = PaddingValues(16.dp)
    ) {
        Text(
            text = stringResource(id = R.string.astro_mode_dice_title),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = OrakniumCyan
        )
        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            DiceFaceTile(
                label = stringResource(id = R.string.astro_dice_planet_label),
                glyph = dice.planet.glyph,
                title = stringResource(id = dice.planet.titleRes),
                drawableRes = dice.planet.drawableRes,
                onClick = { onInspectCodexEntry("BODY_${dice.planet.id}") },
                modifier = Modifier
                    .weight(1f)
                    .graphicsLayer {
                        val p = ThrowMotionMath.staggerProgress(rollProgress.value, 0, 3, 0.34f)
                        translationY = ThrowMotionMath.parabolicArcOffset(p, 48f) +
                            ThrowMotionMath.impactBounceOffset(p, 12f)
                        rotationZ = ThrowMotionMath.decayingSpin(p, 240f, -1f)
                        val s = ThrowMotionMath.ballisticScale(p, startScale = 0.50f, apexBoost = 0.22f)
                        scaleX = s
                        scaleY = s
                        alpha = (p * 3f).coerceIn(0f, 1f)
                    }
            )
            DiceFaceTile(
                label = stringResource(id = R.string.astro_dice_sign_label),
                glyph = dice.sign.glyph,
                title = stringResource(id = dice.sign.titleRes),
                drawableRes = dice.sign.drawableRes,
                onClick = { onInspectCodexEntry("SIGN_${dice.sign.id}") },
                modifier = Modifier
                    .weight(1f)
                    .graphicsLayer {
                        val p = ThrowMotionMath.staggerProgress(rollProgress.value, 1, 3, 0.34f)
                        translationY = ThrowMotionMath.parabolicArcOffset(p, 56f) +
                            ThrowMotionMath.impactBounceOffset(p, 14f)
                        rotationZ = ThrowMotionMath.decayingSpin(p, 280f, 1f)
                        val s = ThrowMotionMath.ballisticScale(p, startScale = 0.50f, apexBoost = 0.24f)
                        scaleX = s
                        scaleY = s
                        alpha = (p * 3f).coerceIn(0f, 1f)
                    }
            )
            DiceFaceTile(
                label = stringResource(id = R.string.astro_dice_house_label),
                glyph = dice.houseNumber.toString(),
                title = stringResource(id = R.string.astro_house_short_fmt, dice.houseNumber),
                drawableRes = R.drawable.ic_astro_house,
                onClick = { onInspectCodexEntry("HOUSE_${dice.houseNumber}") },
                modifier = Modifier
                    .weight(1f)
                    .graphicsLayer {
                        val p = ThrowMotionMath.staggerProgress(rollProgress.value, 2, 3, 0.34f)
                        translationY = ThrowMotionMath.parabolicArcOffset(p, 50f) +
                            ThrowMotionMath.impactBounceOffset(p, 12f)
                        rotationZ = ThrowMotionMath.decayingSpin(p, 260f, -1f)
                        val s = ThrowMotionMath.ballisticScale(p, startScale = 0.50f, apexBoost = 0.22f)
                        scaleX = s
                        scaleY = s
                        alpha = (p * 3f).coerceIn(0f, 1f)
                    }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = stringResource(
                id = R.string.astro_dice_synthesis_fmt,
                stringResource(id = dice.planet.titleRes),
                stringResource(id = dice.sign.titleRes),
                dice.houseNumber,
                stringResource(id = astroHouseTitleRes(dice.houseNumber))
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = OrakniumTextPrimary
        )

        if (entropySnapshot != null) {
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                EntropyBadgeChip(snapshot = entropySnapshot, onClick = onEntropyBadgeClick)
            }
        }
    }
}

@Composable
private fun DiceFaceTile(
    label: String,
    glyph: String,
    title: String,
    drawableRes: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = OrakniumSurfaceElevated,
        border = BorderStroke(1.dp, OrakniumGold.copy(alpha = 0.45f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = OrakniumTextSecondary,
                textAlign = TextAlign.Center
            )
            Image(
                painter = painterResource(id = drawableRes),
                contentDescription = null,
                colorFilter = ColorFilter.tint(OrakniumGold),
                modifier = Modifier.size(32.dp)
            )
            Text(
                text = "$glyph $title",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = OrakniumGold,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun AstrologyWheelCard(
    result: AstrologyChartResult,
    selectedBodyFilter: CelestialBody?,
    onSelectBody: (CelestialBody?) -> Unit,
    modifier: Modifier = Modifier
) {
    val chipColors = FilterChipDefaults.filterChipColors(
        selectedContainerColor = OrakniumCyan.copy(alpha = 0.2f),
        selectedLabelColor = OrakniumCyan,
        containerColor = OrakniumSurfaceElevated,
        labelColor = OrakniumTextPrimary
    )
    val filterBodies = remember(result.natalPositions) {
        result.natalPositions.map { it.body }
    }

    MysticCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = 20.dp,
        borderColor = OrakniumGold.copy(alpha = 0.35f),
        contentPadding = PaddingValues(12.dp)
    ) {
        NatalChartWheelCanvas(
            chart = result,
            selectedBodyFilter = selectedBodyFilter,
            onSelectBody = onSelectBody
        )
        Spacer(modifier = Modifier.height(10.dp))
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            item(key = "filter_all_bodies", contentType = "astro_body_filter") {
                val allSelected = selectedBodyFilter == null
                FilterChip(
                    selected = allSelected,
                    onClick = { onSelectBody(null) },
                    label = {
                        Text(
                            text = stringResource(id = R.string.a11y_astro_filter_all_aspects),
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1
                        )
                    },
                    colors = chipColors,
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = allSelected,
                        borderColor = OrakniumGold.copy(alpha = 0.3f),
                        selectedBorderColor = OrakniumCyan
                    )
                )
            }
            items(
                items = filterBodies,
                key = { it.name },
                contentType = { "astro_body_filter" }
            ) { body ->
                val isSelected = selectedBodyFilter == body
                FilterChip(
                    selected = isSelected,
                    onClick = { onSelectBody(if (isSelected) null else body) },
                    label = {
                        Text(
                            text = "${body.glyph} ${stringResource(id = body.titleRes)}",
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1
                        )
                    },
                    colors = chipColors,
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = isSelected,
                        borderColor = OrakniumGold.copy(alpha = 0.3f),
                        selectedBorderColor = OrakniumCyan
                    )
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = if (selectedBodyFilter != null) {
                    "${selectedBodyFilter.glyph} ${stringResource(id = selectedBodyFilter.titleRes)}"
                } else {
                    stringResource(id = R.string.astro_wheel_filter_hint)
                },
                style = MaterialTheme.typography.bodySmall,
                color = if (selectedBodyFilter != null) OrakniumCyan else OrakniumTextSecondary,
                modifier = Modifier.weight(1f)
            )
            if (selectedBodyFilter != null) {
                TextButton(onClick = { onSelectBody(null) }) {
                    Text(
                        text = stringResource(id = R.string.astro_wheel_clear_filter),
                        color = OrakniumGold
                    )
                }
            }
        }
    }
}

@Composable
private fun PositionsTabContent(
    result: AstrologyChartResult,
    onInspectCodexEntry: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        MysticCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 18.dp,
            borderColor = OrakniumGold.copy(alpha = 0.30f),
            contentPadding = PaddingValues(14.dp)
        ) {
            Text(
                text = stringResource(id = R.string.astro_positions_natal_header),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = OrakniumGold
            )
            Spacer(modifier = Modifier.height(8.dp))
            result.natalPositions.forEach { pos ->
                PlanetPositionRow(
                    position = pos,
                    onClick = { onInspectCodexEntry("BODY_${pos.body.id}") }
                )
            }
        }

        if (result.secondaryPositions.isNotEmpty()) {
            MysticCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 18.dp,
                borderColor = OrakniumCyan.copy(alpha = 0.35f),
                contentPadding = PaddingValues(14.dp)
            ) {
                Text(
                    text = if (result.secondaryProfileName != null) {
                        stringResource(id = R.string.astro_positions_partner_header, result.secondaryProfileName)
                    } else {
                        stringResource(id = R.string.astro_positions_transits_header)
                    },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = OrakniumCyan
                )
                Spacer(modifier = Modifier.height(8.dp))
                result.secondaryPositions.forEach { pos ->
                    PlanetPositionRow(
                        position = pos,
                        onClick = { onInspectCodexEntry("BODY_${pos.body.id}") }
                    )
                }
            }
        }

        if (result.housesAvailable && result.houses.size == 12) {
            MysticCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 18.dp,
                borderColor = OrakniumGold.copy(alpha = 0.25f),
                contentPadding = PaddingValues(14.dp)
            ) {
                Text(
                    text = stringResource(id = R.string.astro_houses_cusps_title),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = OrakniumGold
                )
                Spacer(modifier = Modifier.height(8.dp))
                result.houses.forEach { cusp ->
                    val deg = cusp.degreeInSign.toInt()
                    val min = ((cusp.degreeInSign - deg) * 60.0).toInt().coerceIn(0, 59)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onInspectCodexEntry("HOUSE_${cusp.houseNumber}") }
                            .padding(vertical = 5.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(id = R.string.astro_house_short_fmt, cusp.houseNumber),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = OrakniumGold,
                            modifier = Modifier.width(42.dp)
                        )
                        Text(
                            text = "${cusp.sign.glyph} ${stringResource(id = cusp.sign.titleRes)}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = OrakniumTextPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = String.format(Locale.US, "%02d°%02d'", deg, min),
                            style = MaterialTheme.typography.bodySmall,
                            color = OrakniumTextSecondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PlanetPositionRow(
    position: PlanetPosition,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = position.body.glyph,
            style = MaterialTheme.typography.titleMedium,
            color = OrakniumGold,
            modifier = Modifier.width(28.dp)
        )
        Text(
            text = stringResource(id = position.body.titleRes),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = OrakniumTextPrimary,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = String.format(
                Locale.US,
                "%s %02d°%02d' %s",
                position.sign.glyph,
                position.degreeInt,
                position.minuteInt,
                stringResource(id = position.sign.titleRes)
            ),
            style = MaterialTheme.typography.bodySmall,
            color = OrakniumCyan
        )
        position.houseNumber?.let { h ->
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(id = R.string.astro_house_short_fmt, h),
                style = MaterialTheme.typography.labelSmall,
                color = OrakniumTextSecondary
            )
        }
        if (position.isRetrograde) {
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = stringResource(id = R.string.astro_retrograde_badge),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = OrakniumGold
            )
        }
    }
}

@Composable
private fun AspectsTabContent(
    aspects: List<AstroAspect>,
    selectedBodyFilter: CelestialBody?,
    onClearFilter: () -> Unit,
    onInspectAspect: (AstroAspect) -> Unit
) {
    val visibleAspects = remember(aspects, selectedBodyFilter) {
        if (selectedBodyFilter == null) aspects
        else aspects.filter { it.body1 == selectedBodyFilter || it.body2 == selectedBodyFilter }
    }

    MysticCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 18.dp,
        borderColor = OrakniumGold.copy(alpha = 0.30f),
        contentPadding = PaddingValues(14.dp)
    ) {
        if (selectedBodyFilter != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${selectedBodyFilter.glyph} ${stringResource(id = selectedBodyFilter.titleRes)}",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = OrakniumCyan
                )
                TextButton(onClick = onClearFilter) {
                    Text(
                        text = stringResource(id = R.string.astro_wheel_clear_filter),
                        color = OrakniumGold
                    )
                }
            }
            HorizontalDivider(color = OrakniumGold.copy(alpha = 0.16f))
            Spacer(modifier = Modifier.height(6.dp))
        }

        if (visibleAspects.isEmpty()) {
            Text(
                text = stringResource(id = R.string.astro_aspect_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = OrakniumTextSecondary
            )
        } else {
            visibleAspects.forEach { aspect ->
                val toneColor = aspect.aspectType.accentColor
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onInspectAspect(aspect) }
                        .padding(vertical = 7.dp, horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${aspect.body1.glyph} ${aspect.aspectType.glyph} ${aspect.body2.glyph}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = toneColor,
                        modifier = Modifier.width(74.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${stringResource(id = aspect.body1.titleRes)} ${stringResource(id = aspect.aspectType.titleRes)} ${stringResource(id = aspect.body2.titleRes)}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = OrakniumTextPrimary
                        )
                        val motionLabel = stringResource(
                            id = if (aspect.isApplying) R.string.astro_aspect_applying else R.string.astro_aspect_separating
                        )
                        Text(
                            text = String.format(Locale.US, "Orb %.2f° • %s", aspect.orbDeg, motionLabel),
                            style = MaterialTheme.typography.labelSmall,
                            color = OrakniumTextSecondary
                        )
                    }
                    if (aspect.isExact) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = OrakniumGold.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, OrakniumGold.copy(alpha = 0.55f))
                        ) {
                            Text(
                                text = stringResource(id = R.string.astro_aspect_exact),
                                style = MaterialTheme.typography.labelSmall,
                                color = OrakniumGold,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SynthesisTabContent(
    result: AstrologyChartResult,
    entropySnapshot: EntropySnapshot?,
    onEntropyBadgeClick: () -> Unit,
    onInspectCodexEntry: (String) -> Unit
) {
    val syn = result.synthesis

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Synastry harmony score
        syn.synastryHarmonyPercent?.let { score ->
            MysticCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 18.dp,
                borderColor = OrakniumEmerald.copy(alpha = 0.55f),
                contentPadding = PaddingValues(14.dp)
            ) {
                Text(
                    text = stringResource(id = R.string.astro_synastry_score_title),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = OrakniumEmerald
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(id = R.string.astro_synastry_score_fmt, score),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = OrakniumTextPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { (score / 100f).coerceIn(0f, 1f) },
                    color = OrakniumEmerald,
                    trackColor = OrakniumSurfaceElevated,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                )
            }
        }

        // Lunar Phase Card
        MysticCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 18.dp,
            borderColor = OrakniumCyan.copy(alpha = 0.35f),
            contentPadding = PaddingValues(14.dp)
        ) {
            Text(
                text = stringResource(id = R.string.astro_lunar_phase_title),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = OrakniumCyan
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(
                    id = R.string.astro_lunar_phase_fmt,
                    stringResource(id = syn.lunarPhase.phaseKey.labelRes),
                    syn.lunarPhase.illuminationPercent,
                    stringResource(id = syn.lunarPhase.moonSign.titleRes)
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = OrakniumTextPrimary
            )
        }

        // Dominant Planet, Ascendant Ruler & Hemispheres
        MysticCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 18.dp,
            borderColor = OrakniumGold.copy(alpha = 0.35f),
            contentPadding = PaddingValues(14.dp)
        ) {
            Text(
                text = stringResource(
                    id = R.string.astro_dominant_planet_fmt,
                    stringResource(id = syn.dominantPlanet.titleRes)
                ),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = OrakniumGold,
                modifier = Modifier.clickable { onInspectCodexEntry("BODY_${syn.dominantPlanet.id}") }
            )
            val ascRuler = syn.ascendantRuler
            val rulerPos = syn.ascendantRulerPosition
            if (ascRuler != null && rulerPos != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (rulerPos.houseNumber != null) {
                        stringResource(
                            id = R.string.astro_asc_ruler_fmt,
                            stringResource(id = ascRuler.titleRes),
                            stringResource(id = rulerPos.sign.titleRes),
                            rulerPos.houseNumber
                        )
                    } else {
                        stringResource(
                            id = R.string.astro_asc_ruler_no_house_fmt,
                            stringResource(id = ascRuler.titleRes),
                            stringResource(id = rulerPos.sign.titleRes)
                        )
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = OrakniumTextPrimary,
                    modifier = Modifier.clickable { onInspectCodexEntry("BODY_${ascRuler.id}") }
                )
            }
            if (syn.hemisphereNorthPercent != null && syn.hemisphereEastPercent != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(
                        id = R.string.astro_hemispheres_fmt,
                        syn.hemisphereNorthPercent.roundToInt(),
                        syn.hemisphereEastPercent.roundToInt()
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = OrakniumTextSecondary
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(
                    id = R.string.astro_aspects_summary_fmt,
                    syn.harmonicAspectCount,
                    syn.dynamicAspectCount,
                    syn.neutralAspectCount
                ),
                style = MaterialTheme.typography.labelMedium,
                color = OrakniumCyan
            )
        }

        // Elements & Modalities
        MysticCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 18.dp,
            borderColor = OrakniumGold.copy(alpha = 0.25f),
            contentPadding = PaddingValues(14.dp)
        ) {
            Text(
                text = stringResource(id = R.string.astro_elements_balance_title),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = OrakniumGold
            )
            Spacer(modifier = Modifier.height(8.dp))
            AstroElement.entries.forEach { elem ->
                val pct = syn.elementPercentages[elem] ?: 0f
                DistributionBarRow(
                    label = stringResource(id = elem.labelRes),
                    percent = pct,
                    barColor = elem.color
                )
            }
            if (syn.excessElements.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                val excessNames = syn.excessElements.map { stringResource(id = it.labelRes) }
                Text(
                    text = stringResource(
                        id = R.string.astro_element_excess_fmt,
                        excessNames.joinToString(", ")
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = OrakniumGold
                )
            }
            if (syn.lackingElements.isNotEmpty()) {
                Spacer(modifier = Modifier.height(2.dp))
                val lackingNames = syn.lackingElements.map { stringResource(id = it.labelRes) }
                Text(
                    text = stringResource(
                        id = R.string.astro_element_lack_fmt,
                        lackingNames.joinToString(", ")
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = OrakniumTextSecondary
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(id = R.string.astro_modalities_balance_title),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = OrakniumCyan
            )
            Spacer(modifier = Modifier.height(8.dp))
            AstroModality.entries.forEach { mod ->
                val pct = syn.modalityPercentages[mod] ?: 0f
                DistributionBarRow(
                    label = stringResource(id = mod.labelRes),
                    percent = pct,
                    barColor = OrakniumCyan
                )
            }
        }

        // Major Configurations
        if (syn.configurations.isNotEmpty()) {
            MysticCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 18.dp,
                borderColor = OrakniumCyan.copy(alpha = 0.35f),
                contentPadding = PaddingValues(14.dp)
            ) {
                Text(
                    text = stringResource(id = R.string.astro_configurations_title),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = OrakniumCyan
                )
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    syn.configurations.forEach { cfg ->
                        val glyphs = cfg.bodies.joinToString(" ") { it.glyph }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = OrakniumSurfaceElevated,
                            border = BorderStroke(1.dp, OrakniumGold.copy(alpha = 0.45f))
                        ) {
                            Text(
                                text = "${stringResource(id = cfg.type.labelRes)} ($glyphs)",
                                style = MaterialTheme.typography.labelMedium,
                                color = OrakniumGold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        if (entropySnapshot != null && result.astroDiceOutcome == null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                EntropyBadgeChip(snapshot = entropySnapshot, onClick = onEntropyBadgeClick)
            }
        }
    }
}

@Composable
private fun BigThreePill(
    glyph: String,
    text: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = OrakniumSurfaceElevated,
        border = BorderStroke(1.dp, OrakniumGold.copy(alpha = 0.55f))
    ) {
        Text(
            text = "$glyph $text",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = OrakniumGold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}

@Composable
private fun NoticeBanner(text: String) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = OrakniumSurfaceElevated,
        border = BorderStroke(1.dp, OrakniumCyan.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = OrakniumCyan,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        )
    }
}

@Composable
private fun DistributionBarRow(
    label: String,
    percent: Float,
    barColor: androidx.compose.ui.graphics.Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = OrakniumTextPrimary,
            modifier = Modifier.width(84.dp)
        )
        LinearProgressIndicator(
            progress = { (percent / 100f).coerceIn(0f, 1f) },
            color = barColor,
            trackColor = OrakniumSurfaceElevated,
            modifier = Modifier
                .weight(1f)
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "${percent.roundToInt()}%",
            style = MaterialTheme.typography.labelSmall,
            color = OrakniumTextSecondary,
            modifier = Modifier.width(36.dp),
            textAlign = TextAlign.End
        )
    }
}
