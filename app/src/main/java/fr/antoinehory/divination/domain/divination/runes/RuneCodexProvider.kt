package fr.antoinehory.divination.domain.divination.runes

import fr.antoinehory.divination.domain.divination.codex.OracleCodexCatalog
import fr.antoinehory.divination.domain.divination.codex.OracleCodexCategory
import fr.antoinehory.divination.domain.divination.codex.OracleCodexEntry
import fr.antoinehory.divination.domain.divination.codex.OracleLoreInfo
import fr.antoinehory.divination.domain.divination.model.DivinationSystem

/**
 * Pure Kotlin Codex catalog builder for the 24 Elder Futhark runes (Lot UX-3).
 */
object RuneCodexProvider {

    fun buildCatalog(): OracleCodexCatalog {
        val categories = listOf(
            OracleCodexCategory(id = RuneAett.FREYR.name, labelResKey = "codex_runes_cat_freyr"),
            OracleCodexCategory(id = RuneAett.HEIMDALL.name, labelResKey = "codex_runes_cat_heimdall"),
            OracleCodexCategory(id = RuneAett.TYR.name, labelResKey = "codex_runes_cat_tyr")
        )

        val entries = Rune.ALL_RUNES.map { rune ->
            val keyBase = "rune_${rune.name.lowercase()}"
            OracleCodexEntry(
                id = rune.id,
                order = rune.order,
                categoryId = rune.aett.name,
                nameResKey = "${keyBase}_name",
                literalResKey = "${keyBase}_literal",
                glyphBadge = rune.unicodeGlyph,
                phoneticBadge = rune.phonetic,
                elementKey = rune.element.name,
                polarityKey = rune.polarity.name,
                keywordsResKey = "${keyBase}_keywords",
                uprightResKey = "${keyBase}_upright",
                reversedResKey = "${keyBase}_reversed",
                canBeReversed = rune.canBeReversed
            )
        }

        val lore = OracleLoreInfo(
            system = DivinationSystem.RUNES,
            historyResKey = "codex_runes_lore_history",
            usageGuideResKey = "codex_runes_lore_usage",
            rulesSummaryResKey = "codex_runes_lore_rules",
            tipsResKey = "codex_runes_lore_tips"
        )

        return OracleCodexCatalog(
            system = DivinationSystem.RUNES,
            titleResKey = "codex_runes_title",
            lore = lore,
            categories = categories,
            entries = entries
        )
    }
}
