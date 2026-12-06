package fr.antoinehory.divination.domain.divination.yijing

import fr.antoinehory.divination.domain.divination.codex.OracleCodexCatalog
import fr.antoinehory.divination.domain.divination.codex.OracleCodexCategory
import fr.antoinehory.divination.domain.divination.codex.OracleCodexEntry
import fr.antoinehory.divination.domain.divination.codex.OracleLoreInfo
import fr.antoinehory.divination.domain.divination.model.DivinationSystem

/**
 * Pure Kotlin Codex catalog builder for the 8 Trigrams (Ba Gua) and 64 King Wen Hexagrams.
 */
object YiJingCodexProvider {

    const val CATEGORY_TRIGRAMS = "TRIGRAMS"

    fun buildCatalog(): OracleCodexCatalog {
        val categories = listOf(
            OracleCodexCategory(
                id = CATEGORY_TRIGRAMS,
                labelResKey = "codex_yijing_cat_trigrams"
            )
        ) + YiJingTrigram.entries.map { trigram ->
            OracleCodexCategory(
                id = trigram.name,
                labelResKey = "codex_yijing_cat_${trigram.name.lowercase()}"
            )
        }

        val trigramEntries = YiJingTrigram.entries.mapIndexed { index, trigram ->
            val keyBase = "yijing_trigram_${trigram.name.lowercase()}"
            OracleCodexEntry(
                id = "TRIGRAM_${trigram.name}",
                order = index + 1,
                categoryId = CATEGORY_TRIGRAMS,
                nameResKey = "${keyBase}_name",
                literalResKey = "${keyBase}_image",
                glyphBadge = trigram.unicode,
                phoneticBadge = trigram.binaryCode,
                elementKey = trigram.elementKey,
                polarityKey = null,
                keywordsResKey = "${keyBase}_quality",
                uprightResKey = "${keyBase}_quality",
                reversedResKey = null,
                canBeReversed = false
            )
        }

        val hexagramEntries = YiJingHexagram.ALL_HEXAGRAMS.map { hex ->
            val keyBase = "yijing_hex_${hex.number.toString().padStart(2, '0')}"
            OracleCodexEntry(
                id = hex.id,
                order = hex.number,
                categoryId = hex.lowerTrigram.name,
                nameResKey = "${keyBase}_name",
                literalResKey = "${keyBase}_trigrams",
                glyphBadge = hex.unicodeSymbol,
                phoneticBadge = hex.pinyin,
                elementKey = hex.upperTrigram.elementKey,
                polarityKey = null,
                keywordsResKey = "${keyBase}_theme",
                uprightResKey = "${keyBase}_judgment",
                reversedResKey = "${keyBase}_lines",
                canBeReversed = false
            )
        }

        val lore = OracleLoreInfo(
            system = DivinationSystem.YIJING,
            historyResKey = "codex_yijing_lore_history",
            usageGuideResKey = "codex_yijing_lore_usage",
            rulesSummaryResKey = "codex_yijing_lore_rules",
            tipsResKey = "codex_yijing_lore_tips"
        )

        return OracleCodexCatalog(
            system = DivinationSystem.YIJING,
            titleResKey = "codex_yijing_title",
            lore = lore,
            categories = categories,
            entries = trigramEntries + hexagramEntries
        )
    }
}
