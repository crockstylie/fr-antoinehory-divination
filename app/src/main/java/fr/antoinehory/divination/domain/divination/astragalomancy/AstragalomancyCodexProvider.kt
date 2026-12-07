package fr.antoinehory.divination.domain.divination.astragalomancy

import fr.antoinehory.divination.domain.divination.codex.OracleCodexCatalog
import fr.antoinehory.divination.domain.divination.codex.OracleCodexCategory
import fr.antoinehory.divination.domain.divination.codex.OracleCodexEntry
import fr.antoinehory.divination.domain.divination.codex.OracleLoreInfo
import fr.antoinehory.divination.domain.divination.model.DivinationSystem

/**
 * Pure Kotlin Codex catalog builder for Astragalomancy:
 * 4 astragal faces + 35 Boura throws + 56 Asia Minor pillar oracles + 24 Greek acrostic letters (119 entries).
 */
object AstragalomancyCodexProvider {

    const val CATEGORY_FACES = "FACES"
    const val CATEGORY_BOURA = "BOURA"
    const val CATEGORY_ASIA_MINOR = "ASIA_MINOR"
    const val CATEGORY_ALPHABET = "ALPHABET"

    const val ENTRY_PREFIX_FACE = "ASTRA_FACE_"
    const val ENTRY_PREFIX_BOURA = "ASTRA_BOURA_"
    const val ENTRY_PREFIX_ASIA = "ASTRA_ASIA_"
    const val ENTRY_PREFIX_ALPHA = "ASTRA_ALPHA_"

    fun buildCatalog(): OracleCodexCatalog {
        val faceEntries = AstragalFace.entries.mapIndexed { idx, face ->
            OracleCodexEntry(
                id = "$ENTRY_PREFIX_FACE${face.name}",
                order = idx + 1,
                categoryId = CATEGORY_FACES,
                nameResKey = face.nameResKey,
                literalResKey = face.greekNameResKey,
                glyphBadge = face.romanNumeral,
                phoneticBadge = "${(face.realisticWeight * 100).toInt()}%",
                elementKey = null,
                polarityKey = when (face) {
                    AstragalFace.KOOS_6, AstragalFace.PRANES_4 -> "CONSTRUCTIVE"
                    AstragalFace.HYPTIOS_3 -> "PAUSE_MYSTERY"
                    AstragalFace.CHIOS_1 -> "CATALYST_CHALLENGE"
                },
                keywordsResKey = face.shapeResKey,
                uprightResKey = face.meaningResKey,
                reversedResKey = face.shadowResKey,
                canBeReversed = false
            )
        }

        val bouraEntries = AstragalTables.BOURA_35_LIST.map { entry ->
            OracleCodexEntry(
                id = "$ENTRY_PREFIX_BOURA${entry.key}",
                order = 4 + entry.index,
                categoryId = CATEGORY_BOURA,
                nameResKey = entry.titleResKey,
                literalResKey = entry.deity.nameResKey,
                glyphBadge = entry.faces.joinToString("-"),
                phoneticBadge = "${entry.faces.joinToString("·")} (Σ${entry.sum})",
                elementKey = null,
                polarityKey = gradeToPolarityKey(entry.grade),
                keywordsResKey = entry.keywordsResKey,
                uprightResKey = entry.sentenceResKey,
                reversedResKey = entry.adviceResKey,
                canBeReversed = false
            )
        }

        val asiaEntries = AstragalTables.ASIA_MINOR_56_LIST.map { entry ->
            OracleCodexEntry(
                id = "$ENTRY_PREFIX_ASIA${entry.key}",
                order = 39 + entry.index,
                categoryId = CATEGORY_ASIA_MINOR,
                nameResKey = entry.titleResKey,
                literalResKey = entry.deity.nameResKey,
                glyphBadge = entry.faces.joinToString("-"),
                phoneticBadge = "${entry.faces.joinToString("·")} (Σ${entry.sum})",
                elementKey = null,
                polarityKey = gradeToPolarityKey(entry.grade),
                keywordsResKey = entry.keywordsResKey,
                uprightResKey = entry.sentenceResKey,
                reversedResKey = entry.adviceResKey,
                canBeReversed = false
            )
        }

        val alphaEntries = GreekOracleLetter.entries.map { letter ->
            OracleCodexEntry(
                id = "$ENTRY_PREFIX_ALPHA${letter.name}",
                order = 95 + letter.order,
                categoryId = CATEGORY_ALPHABET,
                nameResKey = letter.nameResKey,
                literalResKey = letter.acrosticWordResKey,
                glyphBadge = letter.glyph,
                phoneticBadge = letter.glyph,
                elementKey = null,
                polarityKey = gradeToPolarityKey(letter.grade),
                keywordsResKey = letter.keywordsResKey,
                uprightResKey = letter.sentenceResKey,
                reversedResKey = letter.adviceResKey,
                canBeReversed = false
            )
        }

        return OracleCodexCatalog(
            system = DivinationSystem.ASTRAGALOMANCY,
            titleResKey = "codex_astragal_title",
            lore = OracleLoreInfo(
                system = DivinationSystem.ASTRAGALOMANCY,
                historyResKey = "codex_astragal_lore_history",
                usageGuideResKey = "codex_astragal_lore_usage",
                rulesSummaryResKey = "codex_astragal_lore_rules",
                tipsResKey = "codex_astragal_lore_tips"
            ),
            categories = listOf(
                OracleCodexCategory(CATEGORY_FACES, "codex_astragal_cat_faces"),
                OracleCodexCategory(CATEGORY_BOURA, "codex_astragal_cat_boura"),
                OracleCodexCategory(CATEGORY_ASIA_MINOR, "codex_astragal_cat_asia"),
                OracleCodexCategory(CATEGORY_ALPHABET, "codex_astragal_cat_alphabet")
            ),
            entries = faceEntries + bouraEntries + asiaEntries + alphaEntries
        )
    }

    private fun gradeToPolarityKey(grade: AstragalAuguryGrade): String = when (grade) {
        AstragalAuguryGrade.AUSPICIOUS,
        AstragalAuguryGrade.FAVORABLE -> "CONSTRUCTIVE"
        AstragalAuguryGrade.BALANCED -> "PAUSE_MYSTERY"
        AstragalAuguryGrade.CAUTION,
        AstragalAuguryGrade.UNFAVORABLE -> "CATALYST_CHALLENGE"
    }
}
