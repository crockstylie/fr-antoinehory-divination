package fr.antoinehory.divination.domain.divination.numerology

import fr.antoinehory.divination.domain.divination.codex.OracleCodexCatalog
import fr.antoinehory.divination.domain.divination.codex.OracleCodexCategory
import fr.antoinehory.divination.domain.divination.codex.OracleCodexEntry
import fr.antoinehory.divination.domain.divination.codex.OracleLoreInfo
import fr.antoinehory.divination.domain.divination.model.DivinationSystem

/**
 * Pure Kotlin Codex catalog builder for Pythagorean Numerology:
 * 9 Fundamental Numbers (1..9) + 3 Master Numbers (11/2, 22/4, 33/6) + 4 Karmic Debts (13/4, 14/5, 16/7, 19/1) = 16 entries.
 */
object NumerologyCodexProvider {

    const val CAT_FUNDAMENTAL = "FUNDAMENTAL"
    const val CAT_MASTERS = "MASTERS"
    const val CAT_KARMIC = "KARMIC"

    fun buildCatalog(): OracleCodexCatalog {
        val entries = mutableListOf<OracleCodexEntry>()

        // 1..9: Fundamental Numbers
        NumerologyNumber.entries.filter { !it.isMaster }.forEachIndexed { idx, num ->
            val key = num.value.toString()
            entries += OracleCodexEntry(
                id = num.id,
                order = idx + 1,
                categoryId = CAT_FUNDAMENTAL,
                nameResKey = "num_num_${key}_title",
                literalResKey = "num_num_${key}_archetype",
                glyphBadge = num.formattedLabel,
                phoneticBadge = numberPolarityTag(num),
                elementKey = numberElementKey(num),
                polarityKey = numberPolarityKey(num),
                keywordsResKey = "num_num_${key}_keywords",
                uprightResKey = "num_num_${key}_strengths",
                reversedResKey = "num_num_${key}_challenges",
                canBeReversed = false
            )
        }

        // 10..12: Master Numbers (11/2, 22/4, 33/6)
        NumerologyNumber.entries.filter { it.isMaster }.forEachIndexed { idx, num ->
            val key = num.value.toString()
            entries += OracleCodexEntry(
                id = num.id,
                order = 10 + idx,
                categoryId = CAT_MASTERS,
                nameResKey = "num_num_${key}_title",
                literalResKey = "num_num_${key}_archetype",
                glyphBadge = num.formattedLabel,
                phoneticBadge = num.formattedLabel,
                elementKey = numberElementKey(num),
                polarityKey = "PAUSE_MYSTERY",
                keywordsResKey = "num_num_${key}_keywords",
                uprightResKey = "num_num_${key}_strengths",
                reversedResKey = "num_num_${key}_challenges",
                canBeReversed = false
            )
        }

        // 13..16: Karmic Debts (13/4, 14/5, 16/7, 19/1)
        KarmicDebt.entries.forEachIndexed { idx, debt ->
            val key = debt.rawNumber.toString()
            entries += OracleCodexEntry(
                id = debt.id,
                order = 13 + idx,
                categoryId = CAT_KARMIC,
                nameResKey = "num_karmic_${key}_title",
                literalResKey = "num_karmic_${key}_subtitle",
                glyphBadge = debt.formattedLabel,
                phoneticBadge = debt.formattedLabel,
                elementKey = null,
                polarityKey = "CATALYST_CHALLENGE",
                keywordsResKey = "num_karmic_${key}_keywords",
                uprightResKey = "num_karmic_${key}_meaning",
                reversedResKey = "num_karmic_${key}_advice",
                canBeReversed = false
            )
        }

        val categories = listOf(
            OracleCodexCategory(CAT_FUNDAMENTAL, "codex_num_cat_fundamental"),
            OracleCodexCategory(CAT_MASTERS, "codex_num_cat_masters"),
            OracleCodexCategory(CAT_KARMIC, "codex_num_cat_karmic")
        )

        return OracleCodexCatalog(
            system = DivinationSystem.NUMEROLOGY,
            titleResKey = "codex_num_title",
            lore = OracleLoreInfo(
                system = DivinationSystem.NUMEROLOGY,
                historyResKey = "codex_num_lore_history",
                usageGuideResKey = "codex_num_lore_usage",
                rulesSummaryResKey = "codex_num_lore_rules",
                tipsResKey = "codex_num_lore_tips"
            ),
            categories = categories,
            entries = entries
        )
    }

    private fun numberElementKey(num: NumerologyNumber): String = when (num.baseValue) {
        1, 9 -> "FIRE"
        2, 6 -> "WATER"
        3, 5, 7 -> "AIR"
        else -> "EARTH"
    }

    private fun numberPolarityKey(num: NumerologyNumber): String = when (num.baseValue) {
        1, 3, 5, 8 -> "CONSTRUCTIVE"
        2, 6, 9 -> "PAUSE_MYSTERY"
        else -> "CATALYST_CHALLENGE"
    }

    private fun numberPolarityTag(num: NumerologyNumber): String =
        if (num.value % 2 == 1) "YANG" else "YIN"
}
