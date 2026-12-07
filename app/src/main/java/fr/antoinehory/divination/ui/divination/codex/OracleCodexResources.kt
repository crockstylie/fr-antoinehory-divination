package fr.antoinehory.divination.ui.divination.codex

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.res.stringResource
import fr.antoinehory.divination.R
import fr.antoinehory.divination.domain.divination.astragalomancy.AstragalFace
import fr.antoinehory.divination.domain.divination.astragalomancy.AstragalTables
import fr.antoinehory.divination.domain.divination.astragalomancy.AstragalomancyCodexProvider
import fr.antoinehory.divination.domain.divination.astragalomancy.GreekOracleLetter
import fr.antoinehory.divination.domain.divination.astrology.AstroAspectType
import fr.antoinehory.divination.domain.divination.astrology.AstrologyCodexProvider
import fr.antoinehory.divination.domain.divination.astrology.CelestialBody
import fr.antoinehory.divination.domain.divination.astrology.ZodiacSign
import fr.antoinehory.divination.domain.divination.charms.CharmCategory
import fr.antoinehory.divination.domain.divination.charms.CharmCodexProvider
import fr.antoinehory.divination.domain.divination.charms.CharmSymbol
import fr.antoinehory.divination.domain.divination.codex.OracleCodexCatalog
import fr.antoinehory.divination.domain.divination.codex.OracleCodexCategory
import fr.antoinehory.divination.domain.divination.codex.OracleCodexEntry
import fr.antoinehory.divination.domain.divination.codex.OracleLoreInfo
import fr.antoinehory.divination.domain.divination.conchyomancy.ConchyomancyCodexProvider
import fr.antoinehory.divination.domain.divination.conchyomancy.ObiFigure
import fr.antoinehory.divination.domain.divination.conchyomancy.OduSign
import fr.antoinehory.divination.domain.divination.conchyomancy.ShellSymbol
import fr.antoinehory.divination.domain.divination.kaucim.KauCimCodexProvider
import fr.antoinehory.divination.domain.divination.kaucim.KauCimFortuneGrade
import fr.antoinehory.divination.domain.divination.kaucim.KauCimLots
import fr.antoinehory.divination.domain.divination.lithomancy.LithomancyCodexProvider
import fr.antoinehory.divination.domain.divination.lithomancy.LithomancyGroup
import fr.antoinehory.divination.domain.divination.lithomancy.LithomancyStone
import fr.antoinehory.divination.domain.divination.model.DivinationSystem
import fr.antoinehory.divination.domain.divination.numerology.KarmicDebt
import fr.antoinehory.divination.domain.divination.numerology.NumerologyCodexProvider
import fr.antoinehory.divination.domain.divination.numerology.NumerologyNumber
import fr.antoinehory.divination.domain.divination.runes.Rune
import fr.antoinehory.divination.domain.divination.runes.RuneAett
import fr.antoinehory.divination.domain.divination.runes.RuneCodexProvider
import fr.antoinehory.divination.domain.divination.runes.RuneElement
import fr.antoinehory.divination.domain.divination.runes.RunePolarity
import fr.antoinehory.divination.domain.divination.tarot.TarotCard
import fr.antoinehory.divination.domain.divination.tarot.TarotCodexProvider
import fr.antoinehory.divination.domain.divination.tarot.TarotMajorArcana
import fr.antoinehory.divination.domain.divination.tarot.TarotRank
import fr.antoinehory.divination.domain.divination.tarot.TarotSuit
import fr.antoinehory.divination.domain.divination.yijing.YiJingCodexProvider
import fr.antoinehory.divination.domain.divination.yijing.YiJingHexagram
import fr.antoinehory.divination.domain.divination.yijing.YiJingTrigram
import fr.antoinehory.divination.ui.divination.astragalomancy.drawableRes as astragalFaceDrawableRes
import fr.antoinehory.divination.ui.divination.astragalomancy.greekNameRes as astragalFaceGreekNameRes
import fr.antoinehory.divination.ui.divination.astragalomancy.meaningRes as astragalFaceMeaningRes
import fr.antoinehory.divination.ui.divination.astragalomancy.nameRes as astragalDeityNameRes
import fr.antoinehory.divination.ui.divination.astragalomancy.nameRes as astragalFaceNameRes
import fr.antoinehory.divination.ui.divination.astragalomancy.resBundle as astragalResBundle
import fr.antoinehory.divination.ui.divination.astragalomancy.shadowRes as astragalFaceShadowRes
import fr.antoinehory.divination.ui.divination.astragalomancy.shapeRes as astragalFaceShapeRes
import fr.antoinehory.divination.ui.divination.astrology.astroHouseKeywordsRes
import fr.antoinehory.divination.ui.divination.astrology.astroHouseMeaningRes
import fr.antoinehory.divination.ui.divination.astrology.astroHouseSubtitleRes
import fr.antoinehory.divination.ui.divination.astrology.astroHouseTitleRes
import fr.antoinehory.divination.ui.divination.astrology.drawableRes as astroDrawableRes
import fr.antoinehory.divination.ui.divination.astrology.keywordsRes as astroKeywordsRes
import fr.antoinehory.divination.ui.divination.astrology.meaningRes as astroMeaningRes
import fr.antoinehory.divination.ui.divination.astrology.retroRes as astroRetroRes
import fr.antoinehory.divination.ui.divination.astrology.shadowRes as astroShadowRes
import fr.antoinehory.divination.ui.divination.astrology.subtitleRes as astroSubtitleRes
import fr.antoinehory.divination.ui.divination.astrology.titleRes as astroTitleRes
import fr.antoinehory.divination.ui.divination.charms.drawableRes
import fr.antoinehory.divination.ui.divination.charms.keywordsRes
import fr.antoinehory.divination.ui.divination.charms.nameRes
import fr.antoinehory.divination.ui.divination.charms.shadowRes
import fr.antoinehory.divination.ui.divination.charms.themeRes
import fr.antoinehory.divination.ui.divination.charms.uprightRes
import fr.antoinehory.divination.ui.divination.conchyomancy.obiAnswerRes
import fr.antoinehory.divination.ui.divination.conchyomancy.obiKeywordsRes
import fr.antoinehory.divination.ui.divination.conchyomancy.obiMeaningRes
import fr.antoinehory.divination.ui.divination.conchyomancy.obiNameRes
import fr.antoinehory.divination.ui.divination.conchyomancy.obiShadowRes
import fr.antoinehory.divination.ui.divination.conchyomancy.oduArchetypeRes
import fr.antoinehory.divination.ui.divination.conchyomancy.oduKeywordsRes
import fr.antoinehory.divination.ui.divination.conchyomancy.oduMessageRes
import fr.antoinehory.divination.ui.divination.conchyomancy.oduNameRes
import fr.antoinehory.divination.ui.divination.conchyomancy.oduShadowRes
import fr.antoinehory.divination.ui.divination.conchyomancy.shellDrawableRes
import fr.antoinehory.divination.ui.divination.conchyomancy.shellKeywordsRes
import fr.antoinehory.divination.ui.divination.conchyomancy.shellNameRes
import fr.antoinehory.divination.ui.divination.conchyomancy.shellShadowRes
import fr.antoinehory.divination.ui.divination.conchyomancy.shellThemeRes
import fr.antoinehory.divination.ui.divination.conchyomancy.shellUprightRes
import fr.antoinehory.divination.ui.divination.kaucim.labelRes as kauCimGradeLabelRes
import fr.antoinehory.divination.ui.divination.kaucim.resBundle as kauCimResBundle
import fr.antoinehory.divination.ui.divination.lithomancy.keywordsRes
import fr.antoinehory.divination.ui.divination.lithomancy.nameRes
import fr.antoinehory.divination.ui.divination.lithomancy.shadowRes
import fr.antoinehory.divination.ui.divination.lithomancy.themeRes
import fr.antoinehory.divination.ui.divination.lithomancy.uprightRes
import fr.antoinehory.divination.ui.divination.numerology.adviceRes as numDebtAdviceRes
import fr.antoinehory.divination.ui.divination.numerology.archetypeRes as numArchetypeRes
import fr.antoinehory.divination.ui.divination.numerology.challengesRes as numChallengesRes
import fr.antoinehory.divination.ui.divination.numerology.keywordsRes as numKeywordsRes
import fr.antoinehory.divination.ui.divination.numerology.meaningRes as numDebtMeaningRes
import fr.antoinehory.divination.ui.divination.numerology.strengthsRes as numStrengthsRes
import fr.antoinehory.divination.ui.divination.numerology.subtitleRes as numDebtSubtitleRes
import fr.antoinehory.divination.ui.divination.numerology.titleRes as numTitleRes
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
import fr.antoinehory.divination.ui.divination.yijing.imageRes
import fr.antoinehory.divination.ui.divination.yijing.judgmentRes
import fr.antoinehory.divination.ui.divination.yijing.linesRes
import fr.antoinehory.divination.ui.divination.yijing.nameRes
import fr.antoinehory.divination.ui.divination.yijing.qualityRes
import fr.antoinehory.divination.ui.divination.yijing.themeRes
import fr.antoinehory.divination.ui.divination.yijing.trigramsRes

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
    val tarotMinorRank: TarotRank? = null,
    val tarotMajorArcana: TarotMajorArcana? = null,
    val useOriginalColors: Boolean = false,
    val yijingLines: List<Boolean>? = null,
    val lithomancyStone: LithomancyStone? = null,
    val obiFigure: ObiFigure? = null,
    val oduSign: OduSign? = null,
    val numerologyBadge: String? = null,
    val numerologyIsMasterOrKarmic: Boolean = false,
    val filterTags: List<String> = emptyList(),
    @param:StringRes val uprightTitleOverrideRes: Int? = null,
    @param:StringRes val secondaryTitleOverrideRes: Int? = null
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
    DivinationSystem.YIJING -> ResolvedOracleLore(
        historyRes = R.string.codex_yijing_lore_history,
        usageGuideRes = R.string.codex_yijing_lore_usage,
        rulesSummaryRes = R.string.codex_yijing_lore_rules,
        tipsRes = R.string.codex_yijing_lore_tips
    )
    DivinationSystem.LITHOMANCY -> ResolvedOracleLore(
        historyRes = R.string.codex_lithomancy_lore_history,
        usageGuideRes = R.string.codex_lithomancy_lore_usage,
        rulesSummaryRes = R.string.codex_lithomancy_lore_rules,
        tipsRes = R.string.codex_lithomancy_lore_tips
    )
    DivinationSystem.CHARM_CASTING -> ResolvedOracleLore(
        historyRes = R.string.codex_charms_lore_history,
        usageGuideRes = R.string.codex_charms_lore_usage,
        rulesSummaryRes = R.string.codex_charms_lore_rules,
        tipsRes = R.string.codex_charms_lore_tips
    )
    DivinationSystem.CONCHYOMANCY -> ResolvedOracleLore(
        historyRes = R.string.codex_conchy_lore_history,
        usageGuideRes = R.string.codex_conchy_lore_usage,
        rulesSummaryRes = R.string.codex_conchy_lore_rules,
        tipsRes = R.string.codex_conchy_lore_tips
    )
    DivinationSystem.ASTRAGALOMANCY -> ResolvedOracleLore(
        historyRes = R.string.codex_astragal_lore_history,
        usageGuideRes = R.string.codex_astragal_lore_usage,
        rulesSummaryRes = R.string.codex_astragal_lore_rules,
        tipsRes = R.string.codex_astragal_lore_tips
    )
    DivinationSystem.KAU_CIM -> ResolvedOracleLore(
        historyRes = R.string.codex_kau_cim_lore_history,
        usageGuideRes = R.string.codex_kau_cim_lore_usage,
        rulesSummaryRes = R.string.codex_kau_cim_lore_rules,
        tipsRes = R.string.codex_kau_cim_lore_tips
    )
    DivinationSystem.ASTROLOGY -> ResolvedOracleLore(
        historyRes = R.string.codex_astro_lore_history,
        usageGuideRes = R.string.codex_astro_lore_usage,
        rulesSummaryRes = R.string.codex_astro_lore_rules,
        tipsRes = R.string.codex_astro_lore_tips
    )
    DivinationSystem.NUMEROLOGY -> ResolvedOracleLore(
        historyRes = R.string.codex_num_lore_history,
        usageGuideRes = R.string.codex_num_lore_usage,
        rulesSummaryRes = R.string.codex_num_lore_rules,
        tipsRes = R.string.codex_num_lore_tips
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
    DivinationSystem.YIJING -> {
        val catalog = YiJingCodexProvider.buildCatalog()
        val domainEntry = catalog.entries.firstOrNull { it.id == symbolId } ?: return null
        domainEntry.resolveUiResources(
            system = DivinationSystem.YIJING,
            categoryLabelRes = resolveCategoryLabelRes(DivinationSystem.YIJING, domainEntry.categoryId)
        )
    }
    DivinationSystem.LITHOMANCY -> {
        val stone = LithomancyStone.fromId(symbolId) ?: return null
        val catalog = LithomancyCodexProvider.buildCatalog()
        val domainEntry = catalog.entries.firstOrNull { it.id == stone.id } ?: return null
        domainEntry.resolveUiResources(
            system = DivinationSystem.LITHOMANCY,
            categoryLabelRes = resolveCategoryLabelRes(DivinationSystem.LITHOMANCY, domainEntry.categoryId)
        )
    }
    DivinationSystem.CHARM_CASTING -> {
        val charm = CharmSymbol.fromId(symbolId) ?: return null
        val catalog = CharmCodexProvider.buildCatalog()
        val domainEntry = catalog.entries.firstOrNull { it.id == charm.id } ?: return null
        domainEntry.resolveUiResources(
            system = DivinationSystem.CHARM_CASTING,
            categoryLabelRes = resolveCategoryLabelRes(DivinationSystem.CHARM_CASTING, domainEntry.categoryId)
        )
    }
    DivinationSystem.CONCHYOMANCY -> {
        val catalog = ConchyomancyCodexProvider.buildCatalog()
        val domainEntry = catalog.entries.firstOrNull { it.id == symbolId } ?: return null
        domainEntry.resolveUiResources(
            system = DivinationSystem.CONCHYOMANCY,
            categoryLabelRes = resolveCategoryLabelRes(DivinationSystem.CONCHYOMANCY, domainEntry.categoryId)
        )
    }
    DivinationSystem.ASTRAGALOMANCY -> {
        val catalog = AstragalomancyCodexProvider.buildCatalog()
        val domainEntry = catalog.entries.firstOrNull { it.id == symbolId } ?: return null
        domainEntry.resolveUiResources(
            system = DivinationSystem.ASTRAGALOMANCY,
            categoryLabelRes = resolveCategoryLabelRes(DivinationSystem.ASTRAGALOMANCY, domainEntry.categoryId)
        )
    }
    DivinationSystem.KAU_CIM -> {
        val lot = KauCimLots.fromId(symbolId) ?: return null
        val catalog = KauCimCodexProvider.buildCatalog()
        val domainEntry = catalog.entries.firstOrNull { it.id == lot.id } ?: return null
        domainEntry.resolveUiResources(
            system = DivinationSystem.KAU_CIM,
            categoryLabelRes = resolveCategoryLabelRes(DivinationSystem.KAU_CIM, domainEntry.categoryId)
        )
    }
    DivinationSystem.ASTROLOGY -> {
        val catalog = AstrologyCodexProvider.buildCatalog()
        val domainEntry = catalog.entries.firstOrNull { it.id == symbolId } ?: return null
        domainEntry.resolveUiResources(
            system = DivinationSystem.ASTROLOGY,
            categoryLabelRes = resolveCategoryLabelRes(DivinationSystem.ASTROLOGY, domainEntry.categoryId)
        )
    }
    DivinationSystem.NUMEROLOGY -> {
        val catalog = NumerologyCodexProvider.buildCatalog()
        val domainEntry = catalog.entries.firstOrNull { it.id == symbolId } ?: return null
        domainEntry.resolveUiResources(
            system = DivinationSystem.NUMEROLOGY,
            categoryLabelRes = resolveCategoryLabelRes(DivinationSystem.NUMEROLOGY, domainEntry.categoryId)
        )
    }
}

fun resolveCatalogTitleRes(system: DivinationSystem): Int = when (system) {
    DivinationSystem.RUNES -> R.string.codex_runes_title
    DivinationSystem.TAROT -> R.string.codex_tarot_title
    DivinationSystem.YIJING -> R.string.codex_yijing_title
    DivinationSystem.LITHOMANCY -> R.string.codex_lithomancy_title
    DivinationSystem.CHARM_CASTING -> R.string.codex_charms_title
    DivinationSystem.CONCHYOMANCY -> R.string.codex_conchy_title
    DivinationSystem.ASTRAGALOMANCY -> R.string.codex_astragal_title
    DivinationSystem.KAU_CIM -> R.string.codex_kau_cim_title
    DivinationSystem.ASTROLOGY -> R.string.codex_astro_title
    DivinationSystem.NUMEROLOGY -> R.string.codex_num_title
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
    DivinationSystem.YIJING -> when (categoryId) {
        YiJingCodexProvider.CATEGORY_TRIGRAMS -> R.string.codex_yijing_cat_trigrams
        YiJingTrigram.QIAN.name -> R.string.codex_yijing_cat_qian
        YiJingTrigram.KUN.name -> R.string.codex_yijing_cat_kun
        YiJingTrigram.ZHEN.name -> R.string.codex_yijing_cat_zhen
        YiJingTrigram.KAN.name -> R.string.codex_yijing_cat_kan
        YiJingTrigram.GEN.name -> R.string.codex_yijing_cat_gen
        YiJingTrigram.XUN.name -> R.string.codex_yijing_cat_xun
        YiJingTrigram.LI.name -> R.string.codex_yijing_cat_li
        YiJingTrigram.DUI.name -> R.string.codex_yijing_cat_dui
        else -> R.string.codex_filter_all
    }
    DivinationSystem.LITHOMANCY -> when (categoryId) {
        LithomancyGroup.PLANETARY.name -> R.string.codex_lithomancy_cat_planetary
        LithomancyGroup.THEMATIC.name -> R.string.codex_lithomancy_cat_thematic
        LithomancyGroup.EXTENDED.name -> R.string.codex_lithomancy_cat_extended
        else -> R.string.codex_filter_all
    }
    DivinationSystem.CHARM_CASTING -> when (categoryId) {
        CharmCategory.CORE_AND_SPIRIT.name -> R.string.codex_charms_cat_spirit
        CharmCategory.ACTION_AND_LUCK.name -> R.string.codex_charms_cat_action
        CharmCategory.HEART_AND_FOUNDATION.name -> R.string.codex_charms_cat_foundation
        CharmCategory.CHALLENGE.name -> R.string.codex_charms_cat_challenge
        CharmCodexProvider.CATEGORY_DIRECTIONAL -> R.string.codex_charms_cat_directional
        else -> R.string.codex_filter_all
    }
    DivinationSystem.CONCHYOMANCY -> when (categoryId) {
        ConchyomancyCodexProvider.CATEGORY_OBI -> R.string.codex_conchy_cat_obi
        ConchyomancyCodexProvider.CATEGORY_ODU -> R.string.codex_conchy_cat_odu
        ConchyomancyCodexProvider.CATEGORY_SHELLS -> R.string.codex_conchy_cat_shells
        else -> R.string.codex_filter_all
    }
    DivinationSystem.ASTRAGALOMANCY -> when (categoryId) {
        AstragalomancyCodexProvider.CATEGORY_FACES -> R.string.codex_astragal_cat_faces
        AstragalomancyCodexProvider.CATEGORY_BOURA -> R.string.codex_astragal_cat_boura
        AstragalomancyCodexProvider.CATEGORY_ASIA_MINOR -> R.string.codex_astragal_cat_asia
        AstragalomancyCodexProvider.CATEGORY_ALPHABET -> R.string.codex_astragal_cat_alphabet
        else -> R.string.codex_filter_all
    }
    DivinationSystem.KAU_CIM -> KauCimFortuneGrade.fromId(categoryId)?.kauCimGradeLabelRes
        ?: R.string.codex_filter_all
    DivinationSystem.ASTROLOGY -> when (categoryId) {
        AstrologyCodexProvider.CAT_SIGNS -> R.string.codex_astro_cat_signs
        AstrologyCodexProvider.CAT_PLANETS -> R.string.codex_astro_cat_planets
        AstrologyCodexProvider.CAT_HOUSES -> R.string.codex_astro_cat_houses
        AstrologyCodexProvider.CAT_ASPECTS -> R.string.codex_astro_cat_aspects
        else -> R.string.codex_filter_all
    }
    DivinationSystem.NUMEROLOGY -> when (categoryId) {
        NumerologyCodexProvider.CAT_FUNDAMENTAL -> R.string.codex_num_cat_fundamental
        NumerologyCodexProvider.CAT_MASTERS -> R.string.codex_num_cat_masters
        NumerologyCodexProvider.CAT_KARMIC -> R.string.codex_num_cat_karmic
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
                canBeReversed = canBeReversed,
                tarotMajorArcana = card.arcana,
                useOriginalColors = true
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
    DivinationSystem.YIJING -> {
        if (id.startsWith("TRIGRAM_")) {
            val trigram = YiJingTrigram.fromId(id.removePrefix("TRIGRAM_")) ?: return null
            ResolvedCodexEntry(
                id = id,
                order = order,
                categoryId = categoryId,
                categoryLabelRes = categoryLabelRes,
                drawableRes = R.drawable.ic_yijing_bagua,
                nameRes = trigram.nameRes,
                literalRes = trigram.imageRes,
                glyphBadge = glyphBadge,
                phoneticBadge = phoneticBadge,
                elementRes = resolveElementRes(elementKey),
                polarityRes = null,
                keywordsRes = trigram.qualityRes,
                uprightRes = trigram.qualityRes,
                reversedRes = null,
                canBeReversed = false,
                yijingLines = trigram.linesBinary,
                uprightTitleOverrideRes = R.string.codex_yijing_judgment_section
            )
        } else {
            val hex = YiJingHexagram.fromId(id) ?: return null
            ResolvedCodexEntry(
                id = id,
                order = order,
                categoryId = categoryId,
                categoryLabelRes = categoryLabelRes,
                drawableRes = R.drawable.ic_yijing_bagua,
                nameRes = hex.nameRes,
                literalRes = hex.trigramsRes,
                glyphBadge = glyphBadge,
                phoneticBadge = phoneticBadge,
                elementRes = resolveElementRes(elementKey),
                polarityRes = null,
                keywordsRes = hex.themeRes,
                uprightRes = hex.judgmentRes,
                reversedRes = hex.linesRes,
                canBeReversed = false,
                yijingLines = hex.linesBinary,
                uprightTitleOverrideRes = R.string.codex_yijing_judgment_section,
                secondaryTitleOverrideRes = R.string.codex_yijing_lines_section
            )
        }
    }
    DivinationSystem.LITHOMANCY -> {
        val stone = LithomancyStone.fromId(id) ?: return null
        ResolvedCodexEntry(
            id = id,
            order = order,
            categoryId = categoryId,
            categoryLabelRes = categoryLabelRes,
            drawableRes = R.drawable.ic_lithomancy_menu,
            nameRes = stone.nameRes,
            literalRes = stone.themeRes,
            glyphBadge = glyphBadge,
            phoneticBadge = phoneticBadge,
            elementRes = resolveElementRes(elementKey),
            polarityRes = null,
            keywordsRes = stone.keywordsRes,
            uprightRes = stone.uprightRes,
            reversedRes = stone.shadowRes,
            canBeReversed = false,
            lithomancyStone = stone,
            uprightTitleOverrideRes = R.string.codex_lithomancy_light_section,
            secondaryTitleOverrideRes = R.string.codex_lithomancy_shadow_section
        )
    }
    DivinationSystem.CHARM_CASTING -> {
        val charm = CharmSymbol.fromId(id) ?: return null
        ResolvedCodexEntry(
            id = id,
            order = order,
            categoryId = categoryId,
            categoryLabelRes = categoryLabelRes,
            drawableRes = charm.drawableRes,
            nameRes = charm.nameRes,
            literalRes = charm.themeRes,
            glyphBadge = glyphBadge,
            phoneticBadge = phoneticBadge,
            elementRes = resolveElementRes(elementKey),
            polarityRes = resolvePolarityRes(polarityKey),
            keywordsRes = charm.keywordsRes,
            uprightRes = charm.uprightRes,
            reversedRes = charm.shadowRes,
            canBeReversed = true,
            useOriginalColors = true,
            filterTags = filterTags,
            uprightTitleOverrideRes = R.string.codex_charms_face_up_section,
            secondaryTitleOverrideRes = R.string.codex_charms_face_down_section
        )
    }
    DivinationSystem.CONCHYOMANCY -> when {
        id.startsWith(ConchyomancyCodexProvider.ENTRY_PREFIX_OBI) -> {
            val figure = ObiFigure.fromId(id.removePrefix(ConchyomancyCodexProvider.ENTRY_PREFIX_OBI))
                ?: return null
            ResolvedCodexEntry(
                id = id,
                order = order,
                categoryId = categoryId,
                categoryLabelRes = categoryLabelRes,
                drawableRes = R.drawable.ic_cowrie_open,
                nameRes = figure.obiNameRes,
                literalRes = figure.obiAnswerRes,
                glyphBadge = glyphBadge,
                phoneticBadge = phoneticBadge,
                elementRes = resolveElementRes(elementKey),
                polarityRes = resolvePolarityRes(polarityKey),
                keywordsRes = figure.obiKeywordsRes,
                uprightRes = figure.obiMeaningRes,
                reversedRes = figure.obiShadowRes,
                canBeReversed = false,
                obiFigure = figure,
                uprightTitleOverrideRes = R.string.codex_conchy_light_section,
                secondaryTitleOverrideRes = R.string.codex_conchy_shadow_section
            )
        }
        id.startsWith(ConchyomancyCodexProvider.ENTRY_PREFIX_ODU) -> {
            val odu = OduSign.fromId(id.removePrefix(ConchyomancyCodexProvider.ENTRY_PREFIX_ODU))
                ?: return null
            ResolvedCodexEntry(
                id = id,
                order = order,
                categoryId = categoryId,
                categoryLabelRes = categoryLabelRes,
                drawableRes = R.drawable.ic_cowrie_open,
                nameRes = odu.oduNameRes,
                literalRes = odu.oduArchetypeRes,
                glyphBadge = glyphBadge,
                phoneticBadge = phoneticBadge,
                elementRes = resolveElementRes(elementKey),
                polarityRes = resolvePolarityRes(polarityKey),
                keywordsRes = odu.oduKeywordsRes,
                uprightRes = odu.oduMessageRes,
                reversedRes = odu.oduShadowRes,
                canBeReversed = false,
                oduSign = odu,
                uprightTitleOverrideRes = R.string.codex_conchy_light_section,
                secondaryTitleOverrideRes = R.string.codex_conchy_shadow_section
            )
        }
        else -> {
            val shell = ShellSymbol.fromId(id) ?: return null
            ResolvedCodexEntry(
                id = id,
                order = order,
                categoryId = categoryId,
                categoryLabelRes = categoryLabelRes,
                drawableRes = shell.shellDrawableRes,
                nameRes = shell.shellNameRes,
                literalRes = shell.shellThemeRes,
                glyphBadge = glyphBadge,
                phoneticBadge = phoneticBadge,
                elementRes = resolveElementRes(elementKey),
                polarityRes = resolvePolarityRes(polarityKey),
                keywordsRes = shell.shellKeywordsRes,
                uprightRes = shell.shellUprightRes,
                reversedRes = shell.shellShadowRes,
                canBeReversed = false,
                useOriginalColors = true,
                uprightTitleOverrideRes = R.string.codex_conchy_light_section,
                secondaryTitleOverrideRes = R.string.codex_conchy_shadow_section
            )
        }
    }
    DivinationSystem.ASTRAGALOMANCY -> when {
        id.startsWith(AstragalomancyCodexProvider.ENTRY_PREFIX_FACE) -> {
            val face = AstragalFace.fromId(id.removePrefix(AstragalomancyCodexProvider.ENTRY_PREFIX_FACE))
                ?: return null
            ResolvedCodexEntry(
                id = id,
                order = order,
                categoryId = categoryId,
                categoryLabelRes = categoryLabelRes,
                drawableRes = face.astragalFaceDrawableRes,
                nameRes = face.astragalFaceNameRes,
                literalRes = face.astragalFaceGreekNameRes,
                glyphBadge = glyphBadge,
                phoneticBadge = phoneticBadge,
                elementRes = null,
                polarityRes = resolvePolarityRes(polarityKey),
                keywordsRes = face.astragalFaceShapeRes,
                uprightRes = face.astragalFaceMeaningRes,
                reversedRes = face.astragalFaceShadowRes,
                canBeReversed = false,
                useOriginalColors = true,
                uprightTitleOverrideRes = R.string.codex_astragal_meaning_section,
                secondaryTitleOverrideRes = R.string.codex_lithomancy_shadow_section
            )
        }
        id.startsWith(AstragalomancyCodexProvider.ENTRY_PREFIX_BOURA) -> {
            val boura = AstragalTables.BOURA_BY_KEY[id.removePrefix(AstragalomancyCodexProvider.ENTRY_PREFIX_BOURA)]
                ?: return null
            val bundle = boura.astragalResBundle
            ResolvedCodexEntry(
                id = id,
                order = order,
                categoryId = categoryId,
                categoryLabelRes = categoryLabelRes,
                drawableRes = R.drawable.ic_astragalomancy_menu,
                nameRes = bundle.titleRes,
                literalRes = boura.deity.astragalDeityNameRes,
                glyphBadge = glyphBadge,
                phoneticBadge = phoneticBadge,
                elementRes = null,
                polarityRes = resolvePolarityRes(polarityKey),
                keywordsRes = bundle.keywordsRes,
                uprightRes = bundle.sentenceRes,
                reversedRes = bundle.adviceRes,
                canBeReversed = false,
                useOriginalColors = false,
                uprightTitleOverrideRes = R.string.codex_astragal_meaning_section,
                secondaryTitleOverrideRes = R.string.codex_astragal_advice_section
            )
        }
        id.startsWith(AstragalomancyCodexProvider.ENTRY_PREFIX_ASIA) -> {
            val asia = AstragalTables.ASIA_MINOR_BY_KEY[id.removePrefix(AstragalomancyCodexProvider.ENTRY_PREFIX_ASIA)]
                ?: return null
            val bundle = asia.astragalResBundle
            ResolvedCodexEntry(
                id = id,
                order = order,
                categoryId = categoryId,
                categoryLabelRes = categoryLabelRes,
                drawableRes = R.drawable.ic_astragalomancy_menu,
                nameRes = bundle.titleRes,
                literalRes = asia.deity.astragalDeityNameRes,
                glyphBadge = glyphBadge,
                phoneticBadge = phoneticBadge,
                elementRes = null,
                polarityRes = resolvePolarityRes(polarityKey),
                keywordsRes = bundle.keywordsRes,
                uprightRes = bundle.sentenceRes,
                reversedRes = bundle.adviceRes,
                canBeReversed = false,
                useOriginalColors = false,
                uprightTitleOverrideRes = R.string.codex_astragal_meaning_section,
                secondaryTitleOverrideRes = R.string.codex_astragal_advice_section
            )
        }
        else -> {
            val letter = GreekOracleLetter.fromId(id.removePrefix(AstragalomancyCodexProvider.ENTRY_PREFIX_ALPHA))
                ?: return null
            val bundle = letter.astragalResBundle
            ResolvedCodexEntry(
                id = id,
                order = order,
                categoryId = categoryId,
                categoryLabelRes = categoryLabelRes,
                drawableRes = R.drawable.ic_astragalomancy_menu,
                nameRes = bundle.nameRes,
                literalRes = bundle.wordRes,
                glyphBadge = glyphBadge,
                phoneticBadge = phoneticBadge,
                elementRes = null,
                polarityRes = resolvePolarityRes(polarityKey),
                keywordsRes = bundle.keywordsRes,
                uprightRes = bundle.sentenceRes,
                reversedRes = bundle.adviceRes,
                canBeReversed = false,
                useOriginalColors = false,
                uprightTitleOverrideRes = R.string.codex_astragal_meaning_section,
                secondaryTitleOverrideRes = R.string.codex_astragal_advice_section
            )
        }
    }
    DivinationSystem.KAU_CIM -> {
        val lot = KauCimLots.fromId(id) ?: return null
        val bundle = lot.kauCimResBundle
        ResolvedCodexEntry(
            id = id,
            order = order,
            categoryId = categoryId,
            categoryLabelRes = categoryLabelRes,
            drawableRes = R.drawable.ic_kau_cim_stick,
            nameRes = bundle.titleRes,
            literalRes = lot.grade.kauCimGradeLabelRes,
            glyphBadge = glyphBadge,
            phoneticBadge = phoneticBadge,
            elementRes = null,
            polarityRes = resolvePolarityRes(polarityKey),
            keywordsRes = bundle.keywordsRes,
            uprightRes = bundle.poemRes,
            reversedRes = when (lot.grade) {
                KauCimFortuneGrade.SHANG_SHANG -> R.string.kau_cim_advice_shang_shang
                KauCimFortuneGrade.SHANG_JI -> R.string.kau_cim_advice_shang_ji
                KauCimFortuneGrade.ZHONG_JI -> R.string.kau_cim_advice_zhong_ji
                KauCimFortuneGrade.ZHONG_PING -> R.string.kau_cim_advice_zhong_ping
                KauCimFortuneGrade.XIA_XIA -> R.string.kau_cim_advice_xia_xia
            },
            canBeReversed = false,
            useOriginalColors = true,
            uprightTitleOverrideRes = R.string.codex_kau_cim_poem_section,
            secondaryTitleOverrideRes = R.string.codex_kau_cim_advice_section
        )
    }
    DivinationSystem.ASTROLOGY -> when {
        id.startsWith("SIGN_") -> {
            val sign = ZodiacSign.fromId(id.removePrefix("SIGN_")) ?: return null
            ResolvedCodexEntry(
                id = id,
                order = order,
                categoryId = categoryId,
                categoryLabelRes = categoryLabelRes,
                drawableRes = sign.astroDrawableRes,
                nameRes = sign.astroTitleRes,
                literalRes = sign.astroSubtitleRes,
                glyphBadge = glyphBadge,
                phoneticBadge = phoneticBadge,
                elementRes = resolveElementRes(elementKey),
                polarityRes = resolvePolarityRes(polarityKey),
                keywordsRes = sign.astroKeywordsRes,
                uprightRes = sign.astroMeaningRes,
                reversedRes = sign.astroShadowRes,
                canBeReversed = false,
                useOriginalColors = false,
                filterTags = filterTags,
                uprightTitleOverrideRes = R.string.codex_lithomancy_light_section,
                secondaryTitleOverrideRes = R.string.codex_lithomancy_shadow_section
            )
        }
        id.startsWith("BODY_") -> {
            val body = CelestialBody.fromId(id.removePrefix("BODY_")) ?: return null
            ResolvedCodexEntry(
                id = id,
                order = order,
                categoryId = categoryId,
                categoryLabelRes = categoryLabelRes,
                drawableRes = body.astroDrawableRes,
                nameRes = body.astroTitleRes,
                literalRes = body.astroSubtitleRes,
                glyphBadge = glyphBadge,
                phoneticBadge = phoneticBadge,
                elementRes = null,
                polarityRes = resolvePolarityRes(polarityKey),
                keywordsRes = body.astroKeywordsRes,
                uprightRes = body.astroMeaningRes,
                reversedRes = body.astroRetroRes,
                canBeReversed = false,
                useOriginalColors = false,
                filterTags = filterTags,
                secondaryTitleOverrideRes = if (body.astroRetroRes != null) R.string.codex_astro_retro_section else null
            )
        }
        id.startsWith("HOUSE_") -> {
            val house = id.removePrefix("HOUSE_").toIntOrNull() ?: return null
            ResolvedCodexEntry(
                id = id,
                order = order,
                categoryId = categoryId,
                categoryLabelRes = categoryLabelRes,
                drawableRes = R.drawable.ic_astro_house,
                nameRes = astroHouseTitleRes(house),
                literalRes = astroHouseSubtitleRes(house),
                glyphBadge = glyphBadge,
                phoneticBadge = phoneticBadge,
                elementRes = null,
                polarityRes = resolvePolarityRes(polarityKey),
                keywordsRes = astroHouseKeywordsRes(house),
                uprightRes = astroHouseMeaningRes(house),
                reversedRes = null,
                canBeReversed = false,
                useOriginalColors = false
            )
        }
        id.startsWith("ASPECT_") -> {
            val aspect = AstroAspectType.fromId(id.removePrefix("ASPECT_")) ?: return null
            ResolvedCodexEntry(
                id = id,
                order = order,
                categoryId = categoryId,
                categoryLabelRes = categoryLabelRes,
                drawableRes = R.drawable.ic_astro_aspect,
                nameRes = aspect.astroTitleRes,
                literalRes = aspect.astroSubtitleRes,
                glyphBadge = glyphBadge,
                phoneticBadge = phoneticBadge,
                elementRes = null,
                polarityRes = resolvePolarityRes(polarityKey),
                keywordsRes = aspect.astroKeywordsRes,
                uprightRes = aspect.astroMeaningRes,
                reversedRes = null,
                canBeReversed = false,
                useOriginalColors = false,
                filterTags = filterTags
            )
        }
        else -> null
    }
    DivinationSystem.NUMEROLOGY -> {
        val number = NumerologyNumber.fromId(id)
        if (number != null) {
            ResolvedCodexEntry(
                id = id,
                order = order,
                categoryId = categoryId,
                categoryLabelRes = categoryLabelRes,
                drawableRes = R.drawable.ic_numerology_menu,
                nameRes = number.numTitleRes,
                literalRes = number.numArchetypeRes,
                glyphBadge = glyphBadge,
                phoneticBadge = phoneticBadge,
                elementRes = resolveElementRes(elementKey),
                polarityRes = resolvePolarityRes(polarityKey),
                keywordsRes = number.numKeywordsRes,
                uprightRes = number.numStrengthsRes,
                reversedRes = number.numChallengesRes,
                canBeReversed = false,
                numerologyBadge = number.formattedLabel,
                numerologyIsMasterOrKarmic = number.isMaster,
                uprightTitleOverrideRes = R.string.codex_num_strengths_section,
                secondaryTitleOverrideRes = R.string.codex_num_challenges_section
            )
        } else {
            val debt = KarmicDebt.fromId(id) ?: return null
            ResolvedCodexEntry(
                id = id,
                order = order,
                categoryId = categoryId,
                categoryLabelRes = categoryLabelRes,
                drawableRes = R.drawable.ic_numerology_menu,
                nameRes = debt.numTitleRes,
                literalRes = debt.numDebtSubtitleRes,
                glyphBadge = glyphBadge,
                phoneticBadge = phoneticBadge,
                elementRes = null,
                polarityRes = resolvePolarityRes(polarityKey),
                keywordsRes = debt.numKeywordsRes,
                uprightRes = debt.numDebtMeaningRes,
                reversedRes = debt.numDebtAdviceRes,
                canBeReversed = false,
                numerologyBadge = debt.formattedLabel,
                numerologyIsMasterOrKarmic = true,
                uprightTitleOverrideRes = R.string.codex_astragal_meaning_section,
                secondaryTitleOverrideRes = R.string.codex_astragal_advice_section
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
