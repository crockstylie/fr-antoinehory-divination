package fr.antoinehory.divination.domain.divination.lithomancy

import fr.antoinehory.divination.domain.divination.codex.OracleCodexCatalog
import fr.antoinehory.divination.domain.divination.codex.OracleCodexCategory
import fr.antoinehory.divination.domain.divination.codex.OracleCodexEntry
import fr.antoinehory.divination.domain.divination.codex.OracleLoreInfo
import fr.antoinehory.divination.domain.divination.model.DivinationSystem

/**
 * Pure Kotlin Codex catalog builder for all 18 Lithomancy stones
 * (7 planetary + 6 thematic + 5 contemporary extended crystals).
 */
object LithomancyCodexProvider {

    fun buildCatalog(): OracleCodexCatalog {
        val categories = listOf(
            OracleCodexCategory(
                id = LithomancyGroup.PLANETARY.name,
                labelResKey = "codex_lithomancy_cat_planetary"
            ),
            OracleCodexCategory(
                id = LithomancyGroup.THEMATIC.name,
                labelResKey = "codex_lithomancy_cat_thematic"
            ),
            OracleCodexCategory(
                id = LithomancyGroup.EXTENDED.name,
                labelResKey = "codex_lithomancy_cat_extended"
            )
        )

        val entries = LithomancyStone.ALL_STONES.map { stone ->
            val keyBase = "lithomancy_stone_${stone.name.lowercase()}"
            OracleCodexEntry(
                id = stone.id,
                order = stone.order,
                categoryId = stone.group.name,
                nameResKey = "${keyBase}_name",
                literalResKey = "${keyBase}_theme",
                glyphBadge = null,
                phoneticBadge = null,
                elementKey = stone.primaryElement.name,
                polarityKey = null,
                keywordsResKey = "${keyBase}_keywords",
                uprightResKey = "${keyBase}_upright",
                reversedResKey = "${keyBase}_shadow",
                canBeReversed = false
            )
        }

        val lore = OracleLoreInfo(
            system = DivinationSystem.LITHOMANCY,
            historyResKey = "codex_lithomancy_lore_history",
            usageGuideResKey = "codex_lithomancy_lore_usage",
            rulesSummaryResKey = "codex_lithomancy_lore_rules",
            tipsResKey = "codex_lithomancy_lore_tips"
        )

        return OracleCodexCatalog(
            system = DivinationSystem.LITHOMANCY,
            titleResKey = "codex_lithomancy_title",
            lore = lore,
            categories = categories,
            entries = entries
        )
    }
}
