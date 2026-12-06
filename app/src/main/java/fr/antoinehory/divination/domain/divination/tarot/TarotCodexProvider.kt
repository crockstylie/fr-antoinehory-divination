package fr.antoinehory.divination.domain.divination.tarot

import fr.antoinehory.divination.domain.divination.codex.OracleCodexCatalog
import fr.antoinehory.divination.domain.divination.codex.OracleCodexCategory
import fr.antoinehory.divination.domain.divination.codex.OracleCodexEntry
import fr.antoinehory.divination.domain.divination.codex.OracleLoreInfo
import fr.antoinehory.divination.domain.divination.model.DivinationSystem

/**
 * Pure Kotlin Codex catalog builder for all 78 cards of the Tarot de Marseille.
 */
object TarotCodexProvider {

    fun buildCatalog(): OracleCodexCatalog {
        val categories = listOf(
            OracleCodexCategory(id = TarotSuit.MAJOR.name, labelResKey = "codex_tarot_cat_major"),
            OracleCodexCategory(id = TarotSuit.BATONS.name, labelResKey = "codex_tarot_cat_batons"),
            OracleCodexCategory(id = TarotSuit.COUPES.name, labelResKey = "codex_tarot_cat_coupes"),
            OracleCodexCategory(id = TarotSuit.EPEES.name, labelResKey = "codex_tarot_cat_epees"),
            OracleCodexCategory(id = TarotSuit.DENIERS.name, labelResKey = "codex_tarot_cat_deniers")
        )

        val majorEntries = TarotCard.MAJOR_DECK.map { card ->
            val keyBase = "tarot_maj_${card.arcana.name.lowercase()}"
            OracleCodexEntry(
                id = card.id,
                order = card.order,
                categoryId = TarotSuit.MAJOR.name,
                nameResKey = "${keyBase}_name",
                literalResKey = "${keyBase}_literal",
                glyphBadge = card.arcana.romanNumeral,
                phoneticBadge = card.arcana.romanNumeral,
                elementKey = card.element.name,
                polarityKey = card.polarity.name,
                keywordsResKey = "${keyBase}_keywords",
                uprightResKey = "${keyBase}_upright",
                reversedResKey = "${keyBase}_reversed",
                canBeReversed = true
            )
        }

        val minorEntries = TarotCard.MINOR_DECK.map { card ->
            val rankKey = card.rank.name.lowercase()
            val suitKey = card.suit.name.lowercase()
            OracleCodexEntry(
                id = card.id,
                order = card.order,
                categoryId = card.suit.name,
                nameResKey = "tarot_minor_${suitKey}_${rankKey}_name",
                literalResKey = "tarot_suit_${suitKey}_literal",
                glyphBadge = card.rank.shortLabel,
                phoneticBadge = card.rank.shortLabel,
                elementKey = card.element.name,
                polarityKey = card.polarity.name,
                keywordsResKey = "tarot_rank_${rankKey}_keywords",
                uprightResKey = "tarot_rank_${rankKey}_upright",
                reversedResKey = "tarot_rank_${rankKey}_reversed",
                canBeReversed = true
            )
        }

        val lore = OracleLoreInfo(
            system = DivinationSystem.TAROT,
            historyResKey = "codex_tarot_lore_history",
            usageGuideResKey = "codex_tarot_lore_usage",
            rulesSummaryResKey = "codex_tarot_lore_rules",
            tipsResKey = "codex_tarot_lore_tips"
        )

        return OracleCodexCatalog(
            system = DivinationSystem.TAROT,
            titleResKey = "codex_tarot_title",
            lore = lore,
            categories = categories,
            entries = majorEntries + minorEntries
        )
    }
}
