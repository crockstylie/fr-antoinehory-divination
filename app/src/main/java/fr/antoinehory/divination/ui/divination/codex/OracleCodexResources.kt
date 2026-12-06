package fr.antoinehory.divination.ui.divination.codex

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.res.stringResource
import fr.antoinehory.divination.R
import fr.antoinehory.divination.domain.divination.codex.OracleCodexCatalog
import fr.antoinehory.divination.domain.divination.codex.OracleCodexCategory
import fr.antoinehory.divination.domain.divination.codex.OracleCodexEntry
import fr.antoinehory.divination.domain.divination.codex.OracleLoreInfo
import fr.antoinehory.divination.domain.divination.model.DivinationSystem
import fr.antoinehory.divination.domain.divination.runes.Rune
import fr.antoinehory.divination.domain.divination.runes.RuneAett
import fr.antoinehory.divination.domain.divination.runes.RuneCodexProvider
import fr.antoinehory.divination.domain.divination.runes.RuneElement
import fr.antoinehory.divination.domain.divination.runes.RunePolarity
import fr.antoinehory.divination.domain.divination.tarot.TarotCard
import fr.antoinehory.divination.domain.divination.tarot.TarotCodexProvider
import fr.antoinehory.divination.domain.divination.tarot.TarotRank
import fr.antoinehory.divination.domain.divination.tarot.TarotSuit
import fr.antoinehory.divination.ui.divination.runes.drawableRes
import fr.antoinehory.divination.ui.divination.runes.keywordsRes
import fr.antoinehory.divination.ui.divination.runes.literalRes
import fr.antoinehory.divination.ui.divination.runes.nameRes
import fr.antoinehory.divination.ui.divination.runes.reversedRes
import fr.antoinehory.divination.ui.divination.runes.uprightRes
import fr.antoinehory.divination.ui.divination.tarot.drawableRes
import fr.antoinehory.divination.ui.divination.tarot.keywordsRes
import fr.antoinehory.divination.ui.divination.tarot.literalRes
import fr.antoinehory.divination.ui.divination.tarot.nameRes
import fr.antoinehory.divination.ui.divination.tarot.reversedRes
import fr.antoinehory.divination.ui.divination.tarot.uprightRes

@Immutable
data class ResolvedOracleLore(
    @param:StringRes val historyRes: Int,
    @param:StringRes val usageGuideRes: Int,
    @param:StringRes val rulesSummaryRes: Int,
    @param:StringRes val tipsRes: Int
)

@Immutable
data class ResolvedCodexCategory(
    val id: String,
    @param:StringRes val labelRes: Int
)

@Immutable
data class ResolvedCodexEntry(
    val id: String,
    val order: Int,
    val categoryId: String,
    @param:StringRes val categoryLabelRes: Int,
    @param:DrawableRes val drawableRes: Int,
    @param:StringRes val nameRes: Int,
    @param:StringRes val literalRes: Int,
    val glyphBadge: String?,
    val phoneticBadge: String?,
    @param:StringRes val elementRes: Int?,
    @param:StringRes val polarityRes: Int?,
    @param:StringRes val keywordsRes: Int,
    @param:StringRes val uprightRes: Int,
    @param:StringRes val reversedRes: Int?,
    val canBeReversed: Boolean,
    val nameFormatArgs: List<Int> = emptyList(),
    val tarotMinorSuit: TarotSuit? = null,
    val tarotMinorRank: TarotRank? = null
)

@Immutable
data class ResolvedCodexCatalog(
    val system: DivinationSystem,
    @param:StringRes val titleRes: Int,
    val lore: ResolvedOracleLore,
    val categories: List<ResolvedCodexCategory>,
    val entries: List<ResolvedCodexEntry>
)

@Composable
fun ResolvedCodexEntry.resolveDisplayName(): String =
    if (nameFormatArgs.isEmpty()) {
        stringResource(id = nameRes)
    } else {
        val args = nameFormatArgs.map { stringResource(id = it) }.toTypedArray()
        stringResource(id = nameRes, formatArgs = args)
    }

fun OracleCodexCatalog.resolveUiResources(): ResolvedCodexCatalog {
    val resolvedCategories = categories.map { it.resolveCategory(system) }
    val categoryLabels = resolvedCategories.associate { it.id to it.labelRes }
    return ResolvedCodexCatalog(
        system = system,
        titleRes = resolveCatalogTitleRes(system),
        lore = lore.resolveUiResources(),
        categories = resolvedCategories,
        entries = entries.mapNotNull { entry ->
            entry.resolveUiResources(
                system = system,
                categoryLabelRes = categoryLabels[entry.categoryId] ?: resolveCategoryLabelRes(system, entry.categoryId)
            )
        }
    )
}

fun OracleLoreInfo.resolveUiResources(): ResolvedOracleLore = when (system) {
    DivinationSystem.RUNES -> ResolvedOracleLore(
        historyRes = R.string.codex_runes_lore_history,
        usageGuideRes = R.string.codex_runes_lore_usage,
        rulesSummaryRes = R.string.codex_runes_lore_rules,
        tipsRes = R.string.codex_runes_lore_tips
    )
    DivinationSystem.TAROT -> ResolvedOracleLore(
        historyRes = R.string.codex_tarot_lore_history,
        usageGuideRes = R.string.codex_tarot_lore_usage,
        rulesSummaryRes = R.string.codex_tarot_lore_rules,
        tipsRes = R.string.codex_tarot_lore_tips
    )
}

fun resolveCodexEntry(system: DivinationSystem, symbolId: String): ResolvedCodexEntry? = when (system) {
    DivinationSystem.RUNES -> {
        val rune = Rune.fromId(symbolId) ?: return null
        val catalog = RuneCodexProvider.buildCatalog()
        val domainEntry = catalog.entries.firstOrNull { it.id == rune.id } ?: return null
        domainEntry.resolveUiResources(
            system = DivinationSystem.RUNES,
            categoryLabelRes = resolveCategoryLabelRes(DivinationSystem.RUNES, domainEntry.categoryId)
        )
    }
    DivinationSystem.TAROT -> {
        val card = TarotCard.fromId(symbolId) ?: return null
        val catalog = TarotCodexProvider.buildCatalog()
        val domainEntry = catalog.entries.firstOrNull { it.id == card.id } ?: return null
        domainEntry.resolveUiResources(
            system = DivinationSystem.TAROT,
            categoryLabelRes = resolveCategoryLabelRes(DivinationSystem.TAROT, domainEntry.categoryId)
        )
    }
}

fun resolveCatalogTitleRes(system: DivinationSystem): Int = when (system) {
    DivinationSystem.RUNES -> R.string.codex_runes_title
    DivinationSystem.TAROT -> R.string.codex_tarot_title
}

private fun OracleCodexCategory.resolveCategory(system: DivinationSystem): ResolvedCodexCategory =
    ResolvedCodexCategory(
        id = id,
        labelRes = resolveCategoryLabelRes(system, id)
    )

@StringRes
private fun resolveCategoryLabelRes(system: DivinationSystem, categoryId: String): Int = when (system) {
    DivinationSystem.RUNES -> when (categoryId) {
        RuneAett.FREYR.name -> R.string.codex_runes_cat_freyr
        RuneAett.HEIMDALL.name -> R.string.codex_runes_cat_heimdall
        RuneAett.TYR.name -> R.string.codex_runes_cat_tyr
        else -> R.string.codex_filter_all
    }
    DivinationSystem.TAROT -> when (categoryId) {
        TarotSuit.MAJOR.name -> R.string.codex_tarot_cat_major
        TarotSuit.BATONS.name -> R.string.codex_tarot_cat_batons
        TarotSuit.COUPES.name -> R.string.codex_tarot_cat_coupes
        TarotSuit.EPEES.name -> R.string.codex_tarot_cat_epees
        TarotSuit.DENIERS.name -> R.string.codex_tarot_cat_deniers
        else -> R.string.codex_filter_all
    }
}

private fun OracleCodexEntry.resolveUiResources(
    system: DivinationSystem,
    @StringRes categoryLabelRes: Int
): ResolvedCodexEntry? = when (system) {
    DivinationSystem.RUNES -> {
        val rune = Rune.fromId(id) ?: return null
        ResolvedCodexEntry(
            id = id,
            order = order,
            categoryId = categoryId,
            categoryLabelRes = categoryLabelRes,
            drawableRes = rune.drawableRes,
            nameRes = rune.nameRes,
            literalRes = rune.literalRes,
            glyphBadge = glyphBadge,
            phoneticBadge = phoneticBadge,
            elementRes = resolveElementRes(elementKey),
            polarityRes = resolvePolarityRes(polarityKey),
            keywordsRes = rune.keywordsRes,
            uprightRes = rune.uprightRes,
            reversedRes = rune.reversedRes,
            canBeReversed = canBeReversed
        )
    }
    DivinationSystem.TAROT -> {
        val card = TarotCard.fromId(id) ?: return null
        when (card) {
            is TarotCard.Major -> ResolvedCodexEntry(
                id = id,
                order = order,
                categoryId = categoryId,
                categoryLabelRes = categoryLabelRes,
                drawableRes = card.arcana.drawableRes,
                nameRes = card.arcana.nameRes,
                literalRes = card.arcana.literalRes,
                glyphBadge = glyphBadge,
                phoneticBadge = phoneticBadge,
                elementRes = resolveElementRes(elementKey),
                polarityRes = resolvePolarityRes(polarityKey),
                keywordsRes = card.arcana.keywordsRes,
                uprightRes = card.arcana.uprightRes,
                reversedRes = card.arcana.reversedRes,
                canBeReversed = canBeReversed
            )
            is TarotCard.Minor -> ResolvedCodexEntry(
                id = id,
                order = order,
                categoryId = categoryId,
                categoryLabelRes = categoryLabelRes,
                drawableRes = card.drawableRes,
                nameRes = R.string.tarot_minor_card_name_fmt,
                literalRes = card.literalRes,
                glyphBadge = glyphBadge,
                phoneticBadge = phoneticBadge,
                elementRes = resolveElementRes(elementKey),
                polarityRes = resolvePolarityRes(polarityKey),
                keywordsRes = card.keywordsRes,
                uprightRes = card.uprightRes,
                reversedRes = card.reversedRes,
                canBeReversed = canBeReversed,
                nameFormatArgs = listOf(card.rank.nameRes, card.suit.nameRes),
                tarotMinorSuit = card.suit,
                tarotMinorRank = card.rank
            )
        }
    }
}

@StringRes
private fun resolveElementRes(key: String?): Int? = when (key) {
    RuneElement.FIRE.name -> R.string.oracle_element_fire
    RuneElement.EARTH.name -> R.string.oracle_element_earth
    RuneElement.AIR.name -> R.string.oracle_element_air
    RuneElement.WATER.name -> R.string.oracle_element_water
    else -> null
}

@StringRes
private fun resolvePolarityRes(key: String?): Int? = when (key) {
    RunePolarity.CONSTRUCTIVE.name -> R.string.oracle_polarity_constructive
    RunePolarity.CATALYST_CHALLENGE.name -> R.string.oracle_polarity_challenge
    RunePolarity.PAUSE_MYSTERY.name -> R.string.oracle_polarity_mystery
    else -> null
}
