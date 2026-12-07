package fr.antoinehory.divination.domain.divination

import androidx.lifecycle.SavedStateHandle
import fr.antoinehory.divination.domain.divination.astragalomancy.AstragalomancyCodexProvider
import fr.antoinehory.divination.domain.divination.astrology.AstrologyCodexProvider
import fr.antoinehory.divination.domain.divination.charms.CharmCategory
import fr.antoinehory.divination.domain.divination.charms.CharmCodexProvider
import fr.antoinehory.divination.domain.divination.charms.CharmSymbol
import fr.antoinehory.divination.domain.divination.codex.GetOracleCodexCatalogUseCase
import fr.antoinehory.divination.domain.divination.conchyomancy.ConchyomancyCodexProvider
import fr.antoinehory.divination.domain.divination.kaucim.KauCimCodexProvider
import fr.antoinehory.divination.domain.divination.kaucim.KauCimFortuneGrade
import fr.antoinehory.divination.domain.divination.lithomancy.LithomancyCodexProvider
import fr.antoinehory.divination.domain.divination.lithomancy.LithomancyGroup
import fr.antoinehory.divination.domain.divination.model.DivinationSystem
import fr.antoinehory.divination.domain.divination.numerology.NumerologyCodexProvider
import fr.antoinehory.divination.domain.divination.runes.Rune
import fr.antoinehory.divination.domain.divination.runes.RuneAett
import fr.antoinehory.divination.domain.divination.runes.RuneCodexProvider
import fr.antoinehory.divination.domain.divination.tarot.TarotCodexProvider
import fr.antoinehory.divination.domain.divination.tarot.TarotSuit
import fr.antoinehory.divination.domain.divination.yijing.YiJingCodexProvider
import fr.antoinehory.divination.domain.divination.yijing.YiJingTrigram
import fr.antoinehory.divination.navigation.AppDestinations
import fr.antoinehory.divination.viewmodels.OracleCodexViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OracleCodexTest {

    @Test
    fun runeCodexProvider_buildsComplete24RuneCatalog() {
        val catalog = RuneCodexProvider.buildCatalog()

        assertEquals(DivinationSystem.RUNES, catalog.system)
        assertEquals("codex_runes_title", catalog.titleResKey)
        assertEquals(3, catalog.categories.size)
        assertEquals(
            listOf(RuneAett.FREYR.name, RuneAett.HEIMDALL.name, RuneAett.TYR.name),
            catalog.categories.map { it.id }
        )

        assertEquals(24, catalog.entries.size)
        assertEquals((1..24).toList(), catalog.entries.map { it.order })
        assertEquals(15, catalog.entries.count { it.canBeReversed })
        assertEquals(9, catalog.entries.count { !it.canBeReversed })

        catalog.entries.forEach { entry ->
            assertTrue(entry.nameResKey.isNotBlank())
            assertTrue(entry.literalResKey.isNotBlank())
            assertTrue(entry.keywordsResKey.isNotBlank())
            assertTrue(entry.uprightResKey.isNotBlank())
            assertFalse(entry.reversedResKey.isNullOrBlank())
            assertFalse(entry.glyphBadge.isNullOrBlank())
            assertFalse(entry.phoneticBadge.isNullOrBlank())
            assertFalse(entry.elementKey.isNullOrBlank())
            assertFalse(entry.polarityKey.isNullOrBlank())
        }

        assertTrue(catalog.lore.historyResKey.isNotBlank())
        assertTrue(catalog.lore.usageGuideResKey.isNotBlank())
        assertTrue(catalog.lore.rulesSummaryResKey.isNotBlank())
        assertTrue(catalog.lore.tipsResKey.isNotBlank())
    }

    @Test
    fun getOracleCodexCatalogUseCase_returnsRunesCatalog() {
        val useCase = GetOracleCodexCatalogUseCase()
        val catalog = useCase(DivinationSystem.RUNES)
        assertEquals(24, catalog.entries.size)
        assertEquals(Rune.FEHU.id, catalog.entries.first().id)
        assertEquals(Rune.OTHALA.id, catalog.entries.last().id)
    }

    @Test
    fun oracleCodexViewModel_updatesSearchFiltersLoreAndSelection() {
        val viewModel = OracleCodexViewModel(
            savedStateHandle = SavedStateHandle(
                mapOf(AppDestinations.ORACLE_CODEX_SYSTEM_ARG to DivinationSystem.RUNES.name)
            ),
            getOracleCodexCatalogUseCase = GetOracleCodexCatalogUseCase()
        )

        val initial = viewModel.uiState.value
        assertEquals(DivinationSystem.RUNES, initial.catalog.system)
        assertEquals(24, initial.catalog.entries.size)
        assertNull(initial.selectedCategoryId)
        assertNull(initial.selectedEntryId)
        assertFalse(initial.isLoreExpanded)

        viewModel.onSearchQueryChange("Fehu")
        assertEquals("Fehu", viewModel.uiState.value.searchQuery)

        viewModel.onSelectCategory(RuneAett.TYR.name)
        assertEquals(RuneAett.TYR.name, viewModel.uiState.value.selectedCategoryId)

        // Tapping the same category again clears the filter
        viewModel.onSelectCategory(RuneAett.TYR.name)
        assertNull(viewModel.uiState.value.selectedCategoryId)

        viewModel.onToggleLoreExpanded()
        assertTrue(viewModel.uiState.value.isLoreExpanded)

        viewModel.onOpenEntry(Rune.ANSUZ.id)
        assertEquals(Rune.ANSUZ.id, viewModel.uiState.value.selectedEntryId)

        viewModel.onDismissEntry()
        assertNull(viewModel.uiState.value.selectedEntryId)
    }

    @Test
    fun tarotCodexProvider_andUseCase_returnComplete78CardCatalog() {
        val directCatalog = TarotCodexProvider.buildCatalog()
        val useCaseCatalog = GetOracleCodexCatalogUseCase().invoke(DivinationSystem.TAROT)

        assertEquals(directCatalog, useCaseCatalog)
        assertEquals(DivinationSystem.TAROT, useCaseCatalog.system)
        assertEquals("codex_tarot_title", useCaseCatalog.titleResKey)
        assertEquals(5, useCaseCatalog.categories.size)
        assertEquals(
            listOf(
                TarotSuit.MAJOR.name,
                TarotSuit.BATONS.name,
                TarotSuit.COUPES.name,
                TarotSuit.EPEES.name,
                TarotSuit.DENIERS.name
            ),
            useCaseCatalog.categories.map { it.id }
        )
        assertEquals(78, useCaseCatalog.entries.size)
        assertEquals(22, useCaseCatalog.entries.count { it.categoryId == TarotSuit.MAJOR.name })
        assertEquals(14, useCaseCatalog.entries.count { it.categoryId == TarotSuit.BATONS.name })
        assertEquals(14, useCaseCatalog.entries.count { it.categoryId == TarotSuit.COUPES.name })
        assertEquals(14, useCaseCatalog.entries.count { it.categoryId == TarotSuit.EPEES.name })
        assertEquals(14, useCaseCatalog.entries.count { it.categoryId == TarotSuit.DENIERS.name })
    }

    @Test
    fun yijingCodexProvider_andUseCase_returnComplete72EntryCatalog() {
        val directCatalog = YiJingCodexProvider.buildCatalog()
        val useCaseCatalog = GetOracleCodexCatalogUseCase().invoke(DivinationSystem.YIJING)

        assertEquals(directCatalog, useCaseCatalog)
        assertEquals(DivinationSystem.YIJING, useCaseCatalog.system)
        assertEquals("codex_yijing_title", useCaseCatalog.titleResKey)
        assertEquals(9, useCaseCatalog.categories.size)
        assertEquals(
            listOf(YiJingCodexProvider.CATEGORY_TRIGRAMS) + YiJingTrigram.entries.map { it.name },
            useCaseCatalog.categories.map { it.id }
        )
        assertEquals(72, useCaseCatalog.entries.size)
        assertEquals(8, useCaseCatalog.entries.count { it.categoryId == YiJingCodexProvider.CATEGORY_TRIGRAMS })
        YiJingTrigram.entries.forEach { trigram ->
            assertEquals(8, useCaseCatalog.entries.count { it.categoryId == trigram.name })
        }
        assertTrue(useCaseCatalog.lore.historyResKey.isNotBlank())
        assertTrue(useCaseCatalog.lore.usageGuideResKey.isNotBlank())
        assertTrue(useCaseCatalog.lore.rulesSummaryResKey.isNotBlank())
        assertTrue(useCaseCatalog.lore.tipsResKey.isNotBlank())
    }

    @Test
    fun lithomancyCodexProvider_andUseCase_returnComplete18StoneCatalog() {
        val directCatalog = LithomancyCodexProvider.buildCatalog()
        val useCaseCatalog = GetOracleCodexCatalogUseCase().invoke(DivinationSystem.LITHOMANCY)

        assertEquals(directCatalog, useCaseCatalog)
        assertEquals(DivinationSystem.LITHOMANCY, useCaseCatalog.system)
        assertEquals("codex_lithomancy_title", useCaseCatalog.titleResKey)
        assertEquals(3, useCaseCatalog.categories.size)
        assertEquals(
            listOf(
                LithomancyGroup.PLANETARY.name,
                LithomancyGroup.THEMATIC.name,
                LithomancyGroup.EXTENDED.name
            ),
            useCaseCatalog.categories.map { it.id }
        )
        assertEquals(18, useCaseCatalog.entries.size)
        assertEquals(7, useCaseCatalog.entries.count { it.categoryId == LithomancyGroup.PLANETARY.name })
        assertEquals(6, useCaseCatalog.entries.count { it.categoryId == LithomancyGroup.THEMATIC.name })
        assertEquals(5, useCaseCatalog.entries.count { it.categoryId == LithomancyGroup.EXTENDED.name })
        assertTrue(useCaseCatalog.lore.historyResKey.isNotBlank())
        assertTrue(useCaseCatalog.lore.usageGuideResKey.isNotBlank())
        assertTrue(useCaseCatalog.lore.rulesSummaryResKey.isNotBlank())
        assertTrue(useCaseCatalog.lore.tipsResKey.isNotBlank())
    }

    @Test
    fun charmCodexProvider_andUseCase_returnComplete26CharmCatalogWithDirectionalTags() {
        val directCatalog = CharmCodexProvider.buildCatalog()
        val useCaseCatalog = GetOracleCodexCatalogUseCase().invoke(DivinationSystem.CHARM_CASTING)

        assertEquals(directCatalog, useCaseCatalog)
        assertEquals(DivinationSystem.CHARM_CASTING, useCaseCatalog.system)
        assertEquals("codex_charms_title", useCaseCatalog.titleResKey)
        assertEquals(5, useCaseCatalog.categories.size)
        assertEquals(
            listOf(
                CharmCategory.CORE_AND_SPIRIT.name,
                CharmCategory.ACTION_AND_LUCK.name,
                CharmCategory.HEART_AND_FOUNDATION.name,
                CharmCategory.CHALLENGE.name,
                CharmCodexProvider.CATEGORY_DIRECTIONAL
            ),
            useCaseCatalog.categories.map { it.id }
        )
        assertEquals(26, useCaseCatalog.entries.size)
        assertEquals((1..26).toList(), useCaseCatalog.entries.map { it.order })
        assertEquals(
            CharmSymbol.DIRECTIONAL_CHARMS.size,
            useCaseCatalog.entries.count { CharmCodexProvider.CATEGORY_DIRECTIONAL in it.filterTags }
        )
        assertEquals(8, useCaseCatalog.entries.count { CharmCodexProvider.CATEGORY_DIRECTIONAL in it.filterTags })
        assertTrue(useCaseCatalog.entries.all { it.canBeReversed })
        assertTrue(useCaseCatalog.lore.historyResKey.isNotBlank())
        assertTrue(useCaseCatalog.lore.usageGuideResKey.isNotBlank())
        assertTrue(useCaseCatalog.lore.rulesSummaryResKey.isNotBlank())
        assertTrue(useCaseCatalog.lore.tipsResKey.isNotBlank())
    }

    @Test
    fun conchyomancyCodexProvider_andUseCase_returnComplete28EntryCatalog() {
        val directCatalog = ConchyomancyCodexProvider.buildCatalog()
        val useCaseCatalog = GetOracleCodexCatalogUseCase().invoke(DivinationSystem.CONCHYOMANCY)

        assertEquals(directCatalog, useCaseCatalog)
        assertEquals(DivinationSystem.CONCHYOMANCY, useCaseCatalog.system)
        assertEquals("codex_conchy_title", useCaseCatalog.titleResKey)
        assertEquals(3, useCaseCatalog.categories.size)
        assertEquals(
            listOf(
                ConchyomancyCodexProvider.CATEGORY_OBI,
                ConchyomancyCodexProvider.CATEGORY_ODU,
                ConchyomancyCodexProvider.CATEGORY_SHELLS
            ),
            useCaseCatalog.categories.map { it.id }
        )
        assertEquals(28, useCaseCatalog.entries.size)
        assertEquals(5, useCaseCatalog.entries.count { it.categoryId == ConchyomancyCodexProvider.CATEGORY_OBI })
        assertEquals(17, useCaseCatalog.entries.count { it.categoryId == ConchyomancyCodexProvider.CATEGORY_ODU })
        assertEquals(6, useCaseCatalog.entries.count { it.categoryId == ConchyomancyCodexProvider.CATEGORY_SHELLS })
        assertTrue(useCaseCatalog.lore.historyResKey.isNotBlank())
        assertTrue(useCaseCatalog.lore.usageGuideResKey.isNotBlank())
        assertTrue(useCaseCatalog.lore.rulesSummaryResKey.isNotBlank())
        assertTrue(useCaseCatalog.lore.tipsResKey.isNotBlank())
    }

    @Test
    fun astragalomancyCodexProvider_andUseCase_returnComplete119EntryCatalog() {
        val directCatalog = AstragalomancyCodexProvider.buildCatalog()
        val useCaseCatalog = GetOracleCodexCatalogUseCase().invoke(DivinationSystem.ASTRAGALOMANCY)

        assertEquals(directCatalog, useCaseCatalog)
        assertEquals(DivinationSystem.ASTRAGALOMANCY, useCaseCatalog.system)
        assertEquals("codex_astragal_title", useCaseCatalog.titleResKey)
        assertEquals(4, useCaseCatalog.categories.size)
        assertEquals(
            listOf(
                AstragalomancyCodexProvider.CATEGORY_FACES,
                AstragalomancyCodexProvider.CATEGORY_BOURA,
                AstragalomancyCodexProvider.CATEGORY_ASIA_MINOR,
                AstragalomancyCodexProvider.CATEGORY_ALPHABET
            ),
            useCaseCatalog.categories.map { it.id }
        )
        assertEquals(119, useCaseCatalog.entries.size)
        assertEquals(4, useCaseCatalog.entries.count { it.categoryId == AstragalomancyCodexProvider.CATEGORY_FACES })
        assertEquals(35, useCaseCatalog.entries.count { it.categoryId == AstragalomancyCodexProvider.CATEGORY_BOURA })
        assertEquals(56, useCaseCatalog.entries.count { it.categoryId == AstragalomancyCodexProvider.CATEGORY_ASIA_MINOR })
        assertEquals(24, useCaseCatalog.entries.count { it.categoryId == AstragalomancyCodexProvider.CATEGORY_ALPHABET })
        assertTrue(useCaseCatalog.lore.historyResKey.isNotBlank())
        assertTrue(useCaseCatalog.lore.usageGuideResKey.isNotBlank())
        assertTrue(useCaseCatalog.lore.rulesSummaryResKey.isNotBlank())
        assertTrue(useCaseCatalog.lore.tipsResKey.isNotBlank())
    }

    @Test
    fun kauCimCodexProvider_andUseCase_returnComplete100LotCatalog() {
        val directCatalog = KauCimCodexProvider.buildCatalog()
        val useCaseCatalog = GetOracleCodexCatalogUseCase().invoke(DivinationSystem.KAU_CIM)

        assertEquals(directCatalog, useCaseCatalog)
        assertEquals(DivinationSystem.KAU_CIM, useCaseCatalog.system)
        assertEquals("codex_kau_cim_title", useCaseCatalog.titleResKey)
        assertEquals(5, useCaseCatalog.categories.size)
        assertEquals(
            KauCimFortuneGrade.entries.map { it.name },
            useCaseCatalog.categories.map { it.id }
        )
        assertEquals(100, useCaseCatalog.entries.size)
        assertEquals(6, useCaseCatalog.entries.count { it.categoryId == KauCimFortuneGrade.SHANG_SHANG.name })
        assertEquals(24, useCaseCatalog.entries.count { it.categoryId == KauCimFortuneGrade.SHANG_JI.name })
        assertEquals(30, useCaseCatalog.entries.count { it.categoryId == KauCimFortuneGrade.ZHONG_JI.name })
        assertEquals(26, useCaseCatalog.entries.count { it.categoryId == KauCimFortuneGrade.ZHONG_PING.name })
        assertEquals(14, useCaseCatalog.entries.count { it.categoryId == KauCimFortuneGrade.XIA_XIA.name })
        assertTrue(useCaseCatalog.entries.none { it.canBeReversed })
        assertTrue(useCaseCatalog.lore.historyResKey.isNotBlank())
        assertTrue(useCaseCatalog.lore.usageGuideResKey.isNotBlank())
        assertTrue(useCaseCatalog.lore.rulesSummaryResKey.isNotBlank())
        assertTrue(useCaseCatalog.lore.tipsResKey.isNotBlank())
    }

    @Test
    fun astrologyCodexProvider_andUseCase_returnComplete49EntryCatalog() {
        val directCatalog = AstrologyCodexProvider.buildCatalog()
        val useCaseCatalog = GetOracleCodexCatalogUseCase().invoke(DivinationSystem.ASTROLOGY)

        assertEquals(directCatalog, useCaseCatalog)
        assertEquals(DivinationSystem.ASTROLOGY, useCaseCatalog.system)
        assertEquals("codex_astro_title", useCaseCatalog.titleResKey)
        assertEquals(4, useCaseCatalog.categories.size)
        assertEquals(
            listOf(
                AstrologyCodexProvider.CAT_SIGNS,
                AstrologyCodexProvider.CAT_PLANETS,
                AstrologyCodexProvider.CAT_HOUSES,
                AstrologyCodexProvider.CAT_ASPECTS
            ),
            useCaseCatalog.categories.map { it.id }
        )
        assertEquals(49, useCaseCatalog.entries.size)
        assertEquals(12, useCaseCatalog.entries.count { it.categoryId == AstrologyCodexProvider.CAT_SIGNS })
        assertEquals(14, useCaseCatalog.entries.count { it.categoryId == AstrologyCodexProvider.CAT_PLANETS })
        assertEquals(12, useCaseCatalog.entries.count { it.categoryId == AstrologyCodexProvider.CAT_HOUSES })
        assertEquals(11, useCaseCatalog.entries.count { it.categoryId == AstrologyCodexProvider.CAT_ASPECTS })
        assertTrue(useCaseCatalog.lore.historyResKey.isNotBlank())
        assertTrue(useCaseCatalog.lore.usageGuideResKey.isNotBlank())
        assertTrue(useCaseCatalog.lore.rulesSummaryResKey.isNotBlank())
        assertTrue(useCaseCatalog.lore.tipsResKey.isNotBlank())
    }

    @Test
    fun numerologyCodexProvider_andUseCase_returnComplete16EntryCatalog() {
        val directCatalog = NumerologyCodexProvider.buildCatalog()
        val useCaseCatalog = GetOracleCodexCatalogUseCase().invoke(DivinationSystem.NUMEROLOGY)

        assertEquals(directCatalog, useCaseCatalog)
        assertEquals(DivinationSystem.NUMEROLOGY, useCaseCatalog.system)
        assertEquals("codex_num_title", useCaseCatalog.titleResKey)
        assertEquals(3, useCaseCatalog.categories.size)
        assertEquals(
            listOf(
                NumerologyCodexProvider.CAT_FUNDAMENTAL,
                NumerologyCodexProvider.CAT_MASTERS,
                NumerologyCodexProvider.CAT_KARMIC
            ),
            useCaseCatalog.categories.map { it.id }
        )
        assertEquals(16, useCaseCatalog.entries.size)
        assertEquals((1..16).toList(), useCaseCatalog.entries.map { it.order })
        assertEquals(9, useCaseCatalog.entries.count { it.categoryId == NumerologyCodexProvider.CAT_FUNDAMENTAL })
        assertEquals(3, useCaseCatalog.entries.count { it.categoryId == NumerologyCodexProvider.CAT_MASTERS })
        assertEquals(4, useCaseCatalog.entries.count { it.categoryId == NumerologyCodexProvider.CAT_KARMIC })
        assertTrue(useCaseCatalog.lore.historyResKey.isNotBlank())
        assertTrue(useCaseCatalog.lore.usageGuideResKey.isNotBlank())
        assertTrue(useCaseCatalog.lore.rulesSummaryResKey.isNotBlank())
        assertTrue(useCaseCatalog.lore.tipsResKey.isNotBlank())
    }
}
