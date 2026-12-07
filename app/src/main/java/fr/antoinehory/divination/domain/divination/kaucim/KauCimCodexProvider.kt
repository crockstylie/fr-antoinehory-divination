package fr.antoinehory.divination.domain.divination.kaucim

import fr.antoinehory.divination.domain.divination.codex.OracleCodexCatalog
import fr.antoinehory.divination.domain.divination.codex.OracleCodexCategory
import fr.antoinehory.divination.domain.divination.codex.OracleCodexEntry
import fr.antoinehory.divination.domain.divination.codex.OracleLoreInfo
import fr.antoinehory.divination.domain.divination.model.DivinationSystem

/**
 * Pure Kotlin Codex catalog builder for Kau Cim (all 100 Qianshi lots grouped by the 5 fortune grades).
 */
object KauCimCodexProvider {

    fun buildCatalog(): OracleCodexCatalog {
        val entries = KauCimLots.ALL_100.map { lot ->
            OracleCodexEntry(
                id = lot.id,
                order = lot.number,
                categoryId = lot.grade.name,
                nameResKey = lot.titleResKey,
                literalResKey = lot.grade.labelResKey,
                glyphBadge = lot.chineseNumeral,
                phoneticBadge = lot.grade.chineseBadge,
                elementKey = null,
                polarityKey = gradeToPolarityKey(lot.grade),
                keywordsResKey = lot.keywordsResKey,
                uprightResKey = lot.poemResKey,
                reversedResKey = lot.grade.adviceResKey,
                canBeReversed = false
            )
        }

        val categories = KauCimFortuneGrade.entries.map { grade ->
            OracleCodexCategory(
                id = grade.name,
                labelResKey = grade.labelResKey
            )
        }

        return OracleCodexCatalog(
            system = DivinationSystem.KAU_CIM,
            titleResKey = "codex_kau_cim_title",
            lore = OracleLoreInfo(
                system = DivinationSystem.KAU_CIM,
                historyResKey = "codex_kau_cim_lore_history",
                usageGuideResKey = "codex_kau_cim_lore_usage",
                rulesSummaryResKey = "codex_kau_cim_lore_rules",
                tipsResKey = "codex_kau_cim_lore_tips"
            ),
            categories = categories,
            entries = entries
        )
    }

    private fun gradeToPolarityKey(grade: KauCimFortuneGrade): String = when (grade) {
        KauCimFortuneGrade.SHANG_SHANG,
        KauCimFortuneGrade.SHANG_JI -> "CONSTRUCTIVE"
        KauCimFortuneGrade.ZHONG_JI,
        KauCimFortuneGrade.ZHONG_PING -> "PAUSE_MYSTERY"
        KauCimFortuneGrade.XIA_XIA -> "CATALYST_CHALLENGE"
    }
}
