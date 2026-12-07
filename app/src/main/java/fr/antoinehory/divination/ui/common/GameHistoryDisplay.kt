package fr.antoinehory.divination.ui.common

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import fr.antoinehory.divination.R
import fr.antoinehory.divination.data.database.entity.LaunchLog
import fr.antoinehory.divination.data.model.GameType
import fr.antoinehory.divination.domain.divination.astragalomancy.AstragalSpreadType
import fr.antoinehory.divination.domain.divination.astrology.AstrologyMode
import fr.antoinehory.divination.domain.divination.numerology.NumerologyMode
import fr.antoinehory.divination.domain.divination.numerology.NumerologyNumber
import fr.antoinehory.divination.domain.divination.numerology.NumerologyReadingCodec
import fr.antoinehory.divination.domain.divination.tarot.TarotCard
import fr.antoinehory.divination.ui.divination.astragalomancy.astragalTitleRes
import fr.antoinehory.divination.ui.divination.astragalomancy.parseAstragalLaunchLogResult
import fr.antoinehory.divination.ui.divination.astragalomancy.resBundle as astragalResBundle
import fr.antoinehory.divination.ui.divination.astrology.modeTitleRes
import fr.antoinehory.divination.ui.divination.astrology.parseAstroLaunchLogResult
import fr.antoinehory.divination.ui.divination.astrology.titleRes as astroSymbolTitleRes
import fr.antoinehory.divination.ui.divination.charms.nameRes as charmNameRes
import fr.antoinehory.divination.ui.divination.charms.parseCharmLaunchLogResult
import fr.antoinehory.divination.ui.divination.charms.titleRes as charmTitleRes
import fr.antoinehory.divination.ui.divination.conchyomancy.conchyTitleRes
import fr.antoinehory.divination.ui.divination.conchyomancy.labelRes as conchyPolarityLabelRes
import fr.antoinehory.divination.ui.divination.conchyomancy.obiNameRes
import fr.antoinehory.divination.ui.divination.conchyomancy.oduNameRes
import fr.antoinehory.divination.ui.divination.conchyomancy.parseConchyLaunchLogResult
import fr.antoinehory.divination.ui.divination.conchyomancy.shellNameRes
import fr.antoinehory.divination.ui.divination.kaucim.kauCimTitleRes
import fr.antoinehory.divination.ui.divination.kaucim.labelRes as kauCimGradeLabelRes
import fr.antoinehory.divination.ui.divination.kaucim.parseKauCimLaunchLogResult
import fr.antoinehory.divination.ui.divination.kaucim.resBundle as kauCimResBundle
import fr.antoinehory.divination.ui.divination.lithomancy.labelRes
import fr.antoinehory.divination.ui.divination.lithomancy.nameRes
import fr.antoinehory.divination.ui.divination.lithomancy.parseLithomancyLaunchLogResult
import fr.antoinehory.divination.ui.divination.lithomancy.titleRes
import fr.antoinehory.divination.ui.divination.numerology.modeTitleRes as numModeTitleRes
import fr.antoinehory.divination.ui.divination.runes.nameRes
import fr.antoinehory.divination.ui.divination.runes.parseRuneLaunchLogResult
import fr.antoinehory.divination.ui.divination.runes.titleRes
import fr.antoinehory.divination.ui.divination.tarot.nameRes
import fr.antoinehory.divination.ui.divination.tarot.parseTarotLaunchLogResult
import fr.antoinehory.divination.ui.divination.tarot.titleRes
import fr.antoinehory.divination.ui.divination.yijing.nameRes
import fr.antoinehory.divination.ui.divination.yijing.parseYiJingLaunchLogResult
import fr.antoinehory.divination.ui.divination.yijing.titleRes
import fr.antoinehory.divination.ui.theme.OrakniumGold
import fr.antoinehory.divination.ui.theme.OrakniumTextPrimary
import fr.antoinehory.divination.ui.theme.OrakniumTextSecondary
import fr.antoinehory.divination.viewmodels.RPSOutcome

/**
 * A functional interface for formatting a game log result string based on the game type.
 */
fun interface LogResultFormatter {
    @Composable
    fun format(logResult: String, gameType: GameType): String
}

/**
 * Provides a default implementation of [LogResultFormatter].
 */
@Composable
fun defaultLogResultFormatter(): LogResultFormatter {
    val resources = LocalResources.current
    return LogResultFormatter { logResult, gameType ->
        when (gameType) {
            GameType.DICE_ROLL -> logResult
            GameType.COIN_FLIP -> {
                when (logResult) {
                    "HEADS" -> stringResource(id = R.string.coin_flip_result_heads)
                    "TAILS" -> stringResource(id = R.string.coin_flip_result_tails)
                    else -> logResult
                }
            }
            GameType.MAGIC_EIGHT_BALL -> {
                val index = logResult.toIntOrNull()
                if (index != null) {
                    val possibleAnswers = resources.getStringArray(R.array.magic_ball_possible_answers)
                    possibleAnswers.getOrNull(index) ?: logResult
                } else if (logResult == "FALLBACK") {
                    val fallbackDisplay = resources.getString(R.string.magic_ball_default_answer_if_empty)
                    if (fallbackDisplay.isNotBlank()) fallbackDisplay else resources.getString(R.string.stats_fallback_answer_display)
                } else {
                    logResult
                }
            }
            GameType.ROCK_PAPER_SCISSORS -> {
                when (logResult) {
                    RPSOutcome.ROCK.name -> stringResource(R.string.rps_result_rock)
                    RPSOutcome.PAPER.name -> stringResource(R.string.rps_result_paper)
                    RPSOutcome.SCISSORS.name -> stringResource(R.string.rps_result_scissors)
                    else -> logResult
                }
            }
            GameType.RUNES -> {
                val (spread, runes) = parseRuneLaunchLogResult(logResult)
                if (spread != null && runes.isNotEmpty()) {
                    val spreadTitle = resources.getString(spread.titleRes)
                    val runeNames = runes.joinToString(", ") { (rune, reversed) ->
                        val name = resources.getString(rune.nameRes)
                        if (reversed) "$name ↓" else name
                    }
                    "$spreadTitle: $runeNames"
                } else {
                    logResult
                }
            }
            GameType.TAROT -> {
                val (spread, cards) = parseTarotLaunchLogResult(logResult)
                if (spread != null && cards.isNotEmpty()) {
                    val spreadTitle = resources.getString(spread.titleRes)
                    val cardNames = cards.joinToString(", ") { (card, reversed) ->
                        val name = when (card) {
                            is TarotCard.Major -> resources.getString(card.arcana.nameRes)
                            is TarotCard.Minor -> resources.getString(
                                R.string.tarot_minor_card_name_fmt,
                                resources.getString(card.rank.nameRes),
                                resources.getString(card.suit.nameRes)
                            )
                        }
                        if (reversed) "$name ↓" else name
                    }
                    "$spreadTitle: $cardNames"
                } else {
                    logResult
                }
            }
            GameType.YIJING -> {
                val parsed = parseYiJingLaunchLogResult(logResult)
                if (parsed.initialHexagram != null) {
                    val methodLabel = parsed.method?.let { resources.getString(it.titleRes) }
                    val initLabel = "#${parsed.initialHexagram.number} ${resources.getString(parsed.initialHexagram.nameRes)}"
                    val hexPart = if (parsed.mutatedHexagram != null) {
                        val mutLabel = "#${parsed.mutatedHexagram.number} ${resources.getString(parsed.mutatedHexagram.nameRes)}"
                        "$initLabel → $mutLabel"
                    } else {
                        initLabel
                    }
                    if (methodLabel != null) "$methodLabel: $hexPart" else hexPart
                } else {
                    logResult
                }
            }
            GameType.LITHOMANCY -> {
                val parsed = parseLithomancyLaunchLogResult(logResult)
                if (parsed.spread != null && parsed.stones.isNotEmpty()) {
                    val spreadTitle = resources.getString(parsed.spread.titleRes)
                    val shownStones = parsed.stones.take(3).joinToString(", ") { stone ->
                        resources.getString(stone.nameRes)
                    }
                    val suffix = if (parsed.stones.size > 3) " (+${parsed.stones.size - 3})" else ""
                    val verdictSuffix = parsed.verdict?.let { " — ${resources.getString(it.labelRes)}" }.orEmpty()
                    "$spreadTitle: $shownStones$suffix$verdictSuffix"
                } else {
                    logResult
                }
            }
            GameType.CHARM_CASTING -> {
                val parsed = parseCharmLaunchLogResult(logResult)
                if (parsed.spread != null && parsed.charms.isNotEmpty()) {
                    val spreadTitle = resources.getString(parsed.spread.charmTitleRes)
                    val shownCharms = parsed.charms.take(3).joinToString(", ") { (charm, isFaceDown) ->
                        val name = resources.getString(charm.charmNameRes)
                        if (isFaceDown) "$name ↓" else name
                    }
                    val suffix = if (parsed.charms.size > 3) " (+${parsed.charms.size - 3})" else ""
                    "$spreadTitle: $shownCharms$suffix"
                } else {
                    logResult
                }
            }
            GameType.CONCHYOMANCY -> {
                val parsed = parseConchyLaunchLogResult(logResult)
                if (parsed.spread != null) {
                    val spreadTitle = resources.getString(parsed.spread.conchyTitleRes)
                    when {
                        parsed.obiPrimary != null -> {
                            val primary = resources.getString(parsed.obiPrimary.obiNameRes)
                            val confirm = parsed.obiConfirmation?.let {
                                " → ${resources.getString(it.obiNameRes)}"
                            }.orEmpty()
                            "$spreadTitle: $primary$confirm"
                        }
                        parsed.oduPrimary != null -> {
                            val primary = "${parsed.oduPrimary.openCount} ${resources.getString(parsed.oduPrimary.oduNameRes)}"
                            val secondary = parsed.oduSecondary?.let {
                                " / ${it.openCount} ${resources.getString(it.oduNameRes)}"
                            }.orEmpty()
                            val pol = parsed.polarity?.let {
                                " — ${resources.getString(it.conchyPolarityLabelRes)}"
                            }.orEmpty()
                            "$spreadTitle: $primary$secondary$pol"
                        }
                        parsed.shells.isNotEmpty() -> {
                            val shellNames = parsed.shells.joinToString(", ") {
                                resources.getString(it.shellNameRes)
                            }
                            "$spreadTitle: $shellNames"
                        }
                        parsed.openCount != null && parsed.closedCount != null -> {
                            val counts = resources.getString(
                                R.string.conchy_cowrie_count_fmt,
                                parsed.openCount,
                                parsed.closedCount
                            )
                            val pol = parsed.polarity?.let {
                                " — ${resources.getString(it.conchyPolarityLabelRes)}"
                            }.orEmpty()
                            "$spreadTitle: $counts$pol"
                        }
                        else -> logResult
                    }
                } else {
                    logResult
                }
            }
            GameType.ASTRAGALOMANCY -> {
                val parsed = parseAstragalLaunchLogResult(logResult)
                if (parsed.spread != null && parsed.faces.isNotEmpty()) {
                    val spreadTitle = resources.getString(parsed.spread.astragalTitleRes)
                    val oracleTitle = when (parsed.spread) {
                        AstragalSpreadType.BOURA_4 -> parsed.bouraEntry?.let {
                            resources.getString(it.astragalResBundle.titleRes)
                        }
                        AstragalSpreadType.ASIA_MINOR_5 -> parsed.asiaMinorEntry?.let {
                            resources.getString(it.astragalResBundle.titleRes)
                        }
                        AstragalSpreadType.ALPHABET_24 -> parsed.greekLetter?.let {
                            resources.getString(it.astragalResBundle.nameRes)
                        }
                    }
                    val faceStr = parsed.faces.joinToString("-") { it.value.toString() }
                    if (oracleTitle != null) {
                        "$spreadTitle: $oracleTitle ($faceStr)"
                    } else {
                        "$spreadTitle: $faceStr"
                    }
                } else {
                    logResult
                }
            }
            GameType.KAU_CIM -> {
                val parsed = parseKauCimLaunchLogResult(logResult)
                if (parsed.lot != null) {
                    val spreadTitle = parsed.spread?.let { resources.getString(it.kauCimTitleRes) }
                    val lotTitle = resources.getString(parsed.lot.kauCimResBundle.titleRes)
                    val gradeLabel = parsed.grade?.let {
                        "${it.chineseBadge} ${resources.getString(it.kauCimGradeLabelRes)}"
                    }.orEmpty()
                    val body = "#${parsed.lot.number} $lotTitle" + if (gradeLabel.isNotEmpty()) " — $gradeLabel" else ""
                    if (spreadTitle != null) "$spreadTitle: $body" else body
                } else {
                    logResult
                }
            }
            GameType.ASTROLOGY -> {
                val parsed = parseAstroLaunchLogResult(logResult)
                if (parsed.mode != null) {
                    val modeTitle = resources.getString(parsed.mode.modeTitleRes)
                    when {
                        parsed.mode == AstrologyMode.ASTRO_DICE &&
                            parsed.dicePlanet != null &&
                            parsed.diceSign != null &&
                            parsed.diceHouse != null -> {
                            val pName = resources.getString(parsed.dicePlanet.astroSymbolTitleRes)
                            val sName = resources.getString(parsed.diceSign.astroSymbolTitleRes)
                            val hLabel = resources.getString(R.string.astro_house_short_fmt, parsed.diceHouse)
                            "$modeTitle: $pName • $sName • $hLabel"
                        }
                        parsed.sunSign != null && parsed.moonSign != null -> {
                            val sunName = resources.getString(parsed.sunSign.astroSymbolTitleRes)
                            val moonName = resources.getString(parsed.moonSign.astroSymbolTitleRes)
                            val ascPart = parsed.ascSign?.let {
                                " • ASC ${resources.getString(it.astroSymbolTitleRes)}"
                            }.orEmpty()
                            "$modeTitle: ☉ $sunName • ☽ $moonName$ascPart"
                        }
                        else -> modeTitle
                    }
                } else {
                    logResult
                }
            }
            GameType.NUMEROLOGY -> {
                val parsed = NumerologyReadingCodec.parseLaunchLogResult(logResult)
                if (parsed.mode != null) {
                    val modeTitle = resources.getString(parsed.mode.numModeTitleRes)
                    val p1 = parsed.primaryNumberValue
                    val p2 = parsed.secondaryNumberValue
                    when {
                        parsed.mode == NumerologyMode.COMPATIBILITY && p1 != null -> {
                            "$modeTitle: $p1%"
                        }
                        p1 != null && p2 != null -> {
                            val n1 = NumerologyNumber.fromValue(p1).formattedLabel
                            val n2 = NumerologyNumber.fromValue(p2).formattedLabel
                            "$modeTitle: $n1 • $n2"
                        }
                        p1 != null -> {
                            val n1 = NumerologyNumber.fromValue(p1).formattedLabel
                            "$modeTitle: $n1"
                        }
                        else -> modeTitle
                    }
                } else {
                    logResult
                }
            }
        }
    }
}

/**
 * Displays a compact mystic card of recent game activity with subtle opacity fading for older draws.
 */
@Composable
fun GameHistoryDisplay(
    recentLogs: List<LaunchLog>,
    gameType: GameType,
    modifier: Modifier = Modifier,
    logResultFormatter: LogResultFormatter = defaultLogResultFormatter()
) {
    if (recentLogs.isEmpty()) return

    Spacer(modifier = Modifier.height(16.dp))
    MysticCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = 18.dp,
        borderColor = OrakniumGold.copy(alpha = 0.24f),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Text(
            text = stringResource(id = R.string.recent_activity_title),
            style = MaterialTheme.typography.titleSmall,
            color = OrakniumGold,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 10.dp)
        )

        val maxLogsForStyleEffect = recentLogs.size.coerceAtLeast(1)
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            recentLogs.forEachIndexed { index, log ->
                val resultDisplay = logResultFormatter.format(log.result, gameType)
                val itemAlpha = 1.0f - (index.toFloat() / maxLogsForStyleEffect.toFloat() * 0.58f).coerceIn(0f, 0.65f)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .alpha(itemAlpha),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(if (index == 0) OrakniumGold else OrakniumTextSecondary.copy(alpha = 0.6f))
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = resultDisplay,
                        style = if (index == 0) MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
                        else MaterialTheme.typography.bodySmall,
                        color = if (index == 0) OrakniumTextPrimary else OrakniumTextSecondary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}
