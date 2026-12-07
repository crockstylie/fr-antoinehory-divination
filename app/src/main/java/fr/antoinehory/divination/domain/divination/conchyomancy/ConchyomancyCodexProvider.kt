package fr.antoinehory.divination.domain.divination.conchyomancy

import fr.antoinehory.divination.domain.divination.codex.OracleCodexCatalog
import fr.antoinehory.divination.domain.divination.codex.OracleCodexCategory
import fr.antoinehory.divination.domain.divination.codex.OracleCodexEntry
import fr.antoinehory.divination.domain.divination.codex.OracleLoreInfo
import fr.antoinehory.divination.domain.divination.model.DivinationSystem

/**
 * Pure Kotlin Codex catalog builder for Conchyomancie (5 Obi figures, 16+1 Odu signs, 6 intuitive shells).
 */
object ConchyomancyCodexProvider {

    const val CATEGORY_OBI = "OBI"
    const val CATEGORY_ODU = "ODU"
    const val CATEGORY_SHELLS = "SHELLS"

    const val ENTRY_PREFIX_OBI = "CONCHY_OBI_"
    const val ENTRY_PREFIX_ODU = "CONCHY_ODU_"

    fun buildCatalog(): OracleCodexCatalog {
        val obiEntries = ObiFigure.entries.mapIndexed { idx, figure ->
            OracleCodexEntry(
                id = "$ENTRY_PREFIX_OBI${figure.name}",
                order = idx + 1,
                categoryId = CATEGORY_OBI,
                nameResKey = figure.nameResKey,
                literalResKey = figure.answerResKey,
                glyphBadge = "${figure.openCount}/4",
                phoneticBadge = "${figure.openCount}⚪ ${figure.closedCount}⚫",
                elementKey = figure.element.name,
                polarityKey = when (figure.polarity) {
                    ObiAnswerPolarity.YES_BRIGHT, ObiAnswerPolarity.YES_FIRM -> "CONSTRUCTIVE"
                    ObiAnswerPolarity.YES_NUANCED -> "PAUSE_MYSTERY"
                    ObiAnswerPolarity.NO_WARNING, ObiAnswerPolarity.NO_SILENCE -> "CATALYST_CHALLENGE"
                },
                keywordsResKey = figure.keywordsResKey,
                uprightResKey = figure.meaningResKey,
                reversedResKey = figure.shadowResKey,
                canBeReversed = false
            )
        }

        val oduEntries = OduSign.entries.map { odu ->
            OracleCodexEntry(
                id = "$ENTRY_PREFIX_ODU${odu.name}",
                order = 5 + odu.openCount + 1,
                categoryId = CATEGORY_ODU,
                nameResKey = odu.nameResKey,
                literalResKey = odu.archetypeResKey,
                glyphBadge = "${odu.openCount}/16",
                phoneticBadge = "Odu ${odu.openCount}",
                elementKey = odu.element.name,
                polarityKey = if (odu.isFavorable) "CONSTRUCTIVE" else "CATALYST_CHALLENGE",
                keywordsResKey = odu.keywordsResKey,
                uprightResKey = odu.messageResKey,
                reversedResKey = odu.shadowResKey,
                canBeReversed = false
            )
        }

        val shellEntries = ShellSymbol.entries.map { shell ->
            OracleCodexEntry(
                id = shell.id,
                order = 22 + shell.order,
                categoryId = CATEGORY_SHELLS,
                nameResKey = shell.nameResKey,
                literalResKey = shell.themeResKey,
                glyphBadge = shell.order.toString(),
                phoneticBadge = null,
                elementKey = shell.element.name,
                polarityKey = "CONSTRUCTIVE",
                keywordsResKey = shell.keywordsResKey,
                uprightResKey = shell.uprightResKey,
                reversedResKey = shell.shadowResKey,
                canBeReversed = false
            )
        }

        return OracleCodexCatalog(
            system = DivinationSystem.CONCHYOMANCY,
            titleResKey = "codex_conchy_title",
            lore = OracleLoreInfo(
                system = DivinationSystem.CONCHYOMANCY,
                historyResKey = "codex_conchy_lore_history",
                usageGuideResKey = "codex_conchy_lore_usage",
                rulesSummaryResKey = "codex_conchy_lore_rules",
                tipsResKey = "codex_conchy_lore_tips"
            ),
            categories = listOf(
                OracleCodexCategory(CATEGORY_OBI, "codex_conchy_cat_obi"),
                OracleCodexCategory(CATEGORY_ODU, "codex_conchy_cat_odu"),
                OracleCodexCategory(CATEGORY_SHELLS, "codex_conchy_cat_shells")
            ),
            entries = obiEntries + oduEntries + shellEntries
        )
    }
}
