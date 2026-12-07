package fr.antoinehory.divination.domain.divination.astrology

import fr.antoinehory.divination.domain.divination.codex.OracleCodexCatalog
import fr.antoinehory.divination.domain.divination.codex.OracleCodexCategory
import fr.antoinehory.divination.domain.divination.codex.OracleCodexEntry
import fr.antoinehory.divination.domain.divination.codex.OracleLoreInfo
import fr.antoinehory.divination.domain.divination.model.DivinationSystem

/**
 * Pure Kotlin Codex catalog builder for Western Tropical Astrology:
 * 12 Zodiac Signs + 14 Celestial Bodies + 12 Houses + 11 Aspects = 49 entries.
 */
object AstrologyCodexProvider {

    const val CAT_SIGNS = "SIGNS"
    const val CAT_PLANETS = "PLANETS"
    const val CAT_HOUSES = "HOUSES"
    const val CAT_ASPECTS = "ASPECTS"

    fun buildCatalog(): OracleCodexCatalog {
        val entries = mutableListOf<OracleCodexEntry>()

        // 1..12: Signs
        ZodiacSign.entries.forEach { sign ->
            val key = sign.id.lowercase()
            entries += OracleCodexEntry(
                id = "SIGN_${sign.id}",
                order = sign.order,
                categoryId = CAT_SIGNS,
                nameResKey = "astro_sign_$key",
                literalResKey = "astro_sign_${key}_subtitle",
                glyphBadge = sign.glyph,
                phoneticBadge = sign.modality.name,
                elementKey = sign.element.name,
                polarityKey = signPolarity(sign.element),
                keywordsResKey = "astro_sign_${key}_keywords",
                uprightResKey = "astro_sign_${key}_meaning",
                reversedResKey = "astro_sign_${key}_shadow",
                canBeReversed = false,
                filterTags = listOf(sign.element.name, sign.modality.name)
            )
        }

        // 13..26: Celestial Bodies & Points (14)
        CelestialBody.CHART_BODIES.forEachIndexed { idx, body ->
            val key = body.id.lowercase()
            entries += OracleCodexEntry(
                id = "BODY_${body.id}",
                order = 13 + idx,
                categoryId = CAT_PLANETS,
                nameResKey = "astro_body_$key",
                literalResKey = "astro_body_${key}_subtitle",
                glyphBadge = body.glyph,
                phoneticBadge = body.bodyCategory.name,
                elementKey = null,
                polarityKey = if (body.canRetrograde) "PAUSE_MYSTERY" else "CONSTRUCTIVE",
                keywordsResKey = "astro_body_${key}_keywords",
                uprightResKey = "astro_body_${key}_meaning",
                reversedResKey = if (body.canRetrograde) "astro_body_${key}_retro" else null,
                canBeReversed = body.canRetrograde,
                filterTags = listOf(body.bodyCategory.name)
            )
        }

        // 27..38: 12 Houses
        for (house in 1..12) {
            entries += OracleCodexEntry(
                id = "HOUSE_$house",
                order = 26 + house,
                categoryId = CAT_HOUSES,
                nameResKey = "astro_house_${house}_title",
                literalResKey = "astro_house_${house}_subtitle",
                glyphBadge = romanNumeral(house),
                phoneticBadge = "M$house",
                elementKey = null,
                polarityKey = housePolarity(house),
                keywordsResKey = "astro_house_${house}_keywords",
                uprightResKey = "astro_house_${house}_meaning",
                reversedResKey = null,
                canBeReversed = false
            )
        }

        // 39..49: 11 Aspects
        AstroAspectType.entries.forEachIndexed { idx, aspect ->
            val key = aspect.id.lowercase()
            entries += OracleCodexEntry(
                id = "ASPECT_${aspect.id}",
                order = 39 + idx,
                categoryId = CAT_ASPECTS,
                nameResKey = "astro_aspect_$key",
                literalResKey = "astro_aspect_${key}_subtitle",
                glyphBadge = aspect.glyph,
                phoneticBadge = "${aspect.angleDeg.toInt()}°",
                elementKey = null,
                polarityKey = when (aspect.tone) {
                    AspectTone.HARMONIC -> "CONSTRUCTIVE"
                    AspectTone.NEUTRAL -> "PAUSE_MYSTERY"
                    AspectTone.DYNAMIC -> "CATALYST_CHALLENGE"
                },
                keywordsResKey = "astro_aspect_${key}_keywords",
                uprightResKey = "astro_aspect_${key}_meaning",
                reversedResKey = null,
                canBeReversed = false,
                filterTags = listOf(if (aspect.isMajor) "MAJOR" else "MINOR")
            )
        }

        val categories = listOf(
            OracleCodexCategory(CAT_SIGNS, "codex_astro_cat_signs"),
            OracleCodexCategory(CAT_PLANETS, "codex_astro_cat_planets"),
            OracleCodexCategory(CAT_HOUSES, "codex_astro_cat_houses"),
            OracleCodexCategory(CAT_ASPECTS, "codex_astro_cat_aspects")
        )

        return OracleCodexCatalog(
            system = DivinationSystem.ASTROLOGY,
            titleResKey = "codex_astro_title",
            lore = OracleLoreInfo(
                system = DivinationSystem.ASTROLOGY,
                historyResKey = "codex_astro_lore_history",
                usageGuideResKey = "codex_astro_lore_usage",
                rulesSummaryResKey = "codex_astro_lore_rules",
                tipsResKey = "codex_astro_lore_tips"
            ),
            categories = categories,
            entries = entries
        )
    }

    private fun signPolarity(element: AstroElement): String = when (element) {
        AstroElement.FIRE, AstroElement.AIR -> "CONSTRUCTIVE"
        AstroElement.EARTH, AstroElement.WATER -> "PAUSE_MYSTERY"
    }

    private fun housePolarity(house: Int): String = when (house) {
        1, 4, 7, 10 -> "CONSTRUCTIVE"
        2, 5, 9, 11 -> "PAUSE_MYSTERY"
        else -> "CATALYST_CHALLENGE"
    }

    private fun romanNumeral(n: Int): String = when (n) {
        1 -> "I"
        2 -> "II"
        3 -> "III"
        4 -> "IV"
        5 -> "V"
        6 -> "VI"
        7 -> "VII"
        8 -> "VIII"
        9 -> "IX"
        10 -> "X"
        11 -> "XI"
        12 -> "XII"
        else -> n.toString()
    }
}
