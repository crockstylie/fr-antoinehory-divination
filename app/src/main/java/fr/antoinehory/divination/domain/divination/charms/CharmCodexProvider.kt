package fr.antoinehory.divination.domain.divination.charms

import fr.antoinehory.divination.domain.divination.codex.OracleCodexCatalog
import fr.antoinehory.divination.domain.divination.codex.OracleCodexCategory
import fr.antoinehory.divination.domain.divination.codex.OracleCodexEntry
import fr.antoinehory.divination.domain.divination.codex.OracleLoreInfo
import fr.antoinehory.divination.domain.divination.model.DivinationSystem

/**
 * Pure Kotlin Codex catalog builder for all 26 Charm Casting symbols,
 * supporting both thematic categories and the directional-charms filter tag.
 */
object CharmCodexProvider {

    const val CATEGORY_DIRECTIONAL = InterpretCharmCastUseCase.CATEGORY_DIRECTIONAL_TAG

    fun buildCatalog(): OracleCodexCatalog {
        val categories = listOf(
            OracleCodexCategory(
                id = CharmCategory.CORE_AND_SPIRIT.name,
                labelResKey = "codex_charms_cat_spirit"
            ),
            OracleCodexCategory(
                id = CharmCategory.ACTION_AND_LUCK.name,
                labelResKey = "codex_charms_cat_action"
            ),
            OracleCodexCategory(
                id = CharmCategory.HEART_AND_FOUNDATION.name,
                labelResKey = "codex_charms_cat_foundation"
            ),
            OracleCodexCategory(
                id = CharmCategory.CHALLENGE.name,
                labelResKey = "codex_charms_cat_challenge"
            ),
            OracleCodexCategory(
                id = CATEGORY_DIRECTIONAL,
                labelResKey = "codex_charms_cat_directional"
            )
        )

        val entries = CharmSymbol.ALL_CHARMS.map { charm ->
            val keyBase = "charm_${charm.name.lowercase()}"
            OracleCodexEntry(
                id = charm.id,
                order = charm.order,
                categoryId = charm.category.name,
                nameResKey = "${keyBase}_name",
                literalResKey = "${keyBase}_theme",
                glyphBadge = if (charm.isDirectional) "↗" else if (charm.isSignifier) "◎" else null,
                phoneticBadge = null,
                elementKey = charm.primaryElement.name,
                polarityKey = charm.polarity.name,
                keywordsResKey = "${keyBase}_keywords",
                uprightResKey = "${keyBase}_upright",
                reversedResKey = "${keyBase}_shadow",
                canBeReversed = true,
                filterTags = if (charm.isDirectional) listOf(CATEGORY_DIRECTIONAL) else emptyList()
            )
        }

        val lore = OracleLoreInfo(
            system = DivinationSystem.CHARM_CASTING,
            historyResKey = "codex_charms_lore_history",
            usageGuideResKey = "codex_charms_lore_usage",
            rulesSummaryResKey = "codex_charms_lore_rules",
            tipsResKey = "codex_charms_lore_tips"
        )

        return OracleCodexCatalog(
            system = DivinationSystem.CHARM_CASTING,
            titleResKey = "codex_charms_title",
            lore = lore,
            categories = categories,
            entries = entries
        )
    }
}
