package fr.antoinehory.divination.domain.divination.runes

import fr.antoinehory.divination.domain.divination.model.OracleSymbol

/**
 * Complete Elder Futhark deck of 24 runes (3 Ættir of 8 runes).
 * Pure Kotlin (zero `android.*` imports).
 */
enum class Rune(
    override val order: Int,
    val unicodeGlyph: String,
    val phonetic: String,
    val aett: RuneAett,
    val polarity: RunePolarity,
    val element: RuneElement,
    override val canBeReversed: Boolean
) : OracleSymbol {
    // First Ætt — Ætt of Freyr (1-8)
    FEHU(1, "ᚠ", "F", RuneAett.FREYR, RunePolarity.CONSTRUCTIVE, RuneElement.FIRE, canBeReversed = true),
    URUZ(2, "ᚢ", "U", RuneAett.FREYR, RunePolarity.CONSTRUCTIVE, RuneElement.EARTH, canBeReversed = true),
    THURISAZ(3, "ᚦ", "TH", RuneAett.FREYR, RunePolarity.CATALYST_CHALLENGE, RuneElement.FIRE, canBeReversed = true),
    ANSUZ(4, "ᚨ", "A", RuneAett.FREYR, RunePolarity.CONSTRUCTIVE, RuneElement.AIR, canBeReversed = true),
    RAIDHO(5, "ᚱ", "R", RuneAett.FREYR, RunePolarity.CONSTRUCTIVE, RuneElement.AIR, canBeReversed = true),
    KENAZ(6, "ᚲ", "K", RuneAett.FREYR, RunePolarity.CONSTRUCTIVE, RuneElement.FIRE, canBeReversed = true),
    GEBO(7, "ᚷ", "G", RuneAett.FREYR, RunePolarity.CONSTRUCTIVE, RuneElement.AIR, canBeReversed = false),
    WUNJO(8, "ᚹ", "W", RuneAett.FREYR, RunePolarity.CONSTRUCTIVE, RuneElement.EARTH, canBeReversed = true),

    // Second Ætt — Ætt of Heimdall / Hagal (9-16)
    HAGALAZ(9, "ᚺ", "H", RuneAett.HEIMDALL, RunePolarity.CATALYST_CHALLENGE, RuneElement.WATER, canBeReversed = false),
    NAUTHIZ(10, "ᚾ", "N", RuneAett.HEIMDALL, RunePolarity.CATALYST_CHALLENGE, RuneElement.FIRE, canBeReversed = false),
    ISA(11, "ᛁ", "I", RuneAett.HEIMDALL, RunePolarity.PAUSE_MYSTERY, RuneElement.WATER, canBeReversed = false),
    JERA(12, "ᛃ", "J / Y", RuneAett.HEIMDALL, RunePolarity.CONSTRUCTIVE, RuneElement.EARTH, canBeReversed = false),
    EIHWAZ(13, "ᛇ", "EI", RuneAett.HEIMDALL, RunePolarity.PAUSE_MYSTERY, RuneElement.EARTH, canBeReversed = false),
    PERTHRO(14, "ᛈ", "P", RuneAett.HEIMDALL, RunePolarity.PAUSE_MYSTERY, RuneElement.WATER, canBeReversed = true),
    ALGIZ(15, "ᛉ", "Z", RuneAett.HEIMDALL, RunePolarity.CONSTRUCTIVE, RuneElement.AIR, canBeReversed = true),
    SOWILO(16, "ᛊ", "S", RuneAett.HEIMDALL, RunePolarity.CONSTRUCTIVE, RuneElement.FIRE, canBeReversed = false),

    // Third Ætt — Ætt of Týr (17-24)
    TIWAZ(17, "ᛏ", "T", RuneAett.TYR, RunePolarity.CONSTRUCTIVE, RuneElement.AIR, canBeReversed = true),
    BERKANO(18, "ᛒ", "B", RuneAett.TYR, RunePolarity.CONSTRUCTIVE, RuneElement.EARTH, canBeReversed = true),
    EHWAZ(19, "ᛖ", "E", RuneAett.TYR, RunePolarity.CONSTRUCTIVE, RuneElement.EARTH, canBeReversed = true),
    MANNAZ(20, "ᛗ", "M", RuneAett.TYR, RunePolarity.PAUSE_MYSTERY, RuneElement.AIR, canBeReversed = true),
    LAGUZ(21, "ᛚ", "L", RuneAett.TYR, RunePolarity.CONSTRUCTIVE, RuneElement.WATER, canBeReversed = true),
    INGWAZ(22, "ᛜ", "NG", RuneAett.TYR, RunePolarity.CONSTRUCTIVE, RuneElement.EARTH, canBeReversed = false),
    DAGAZ(23, "ᛞ", "D", RuneAett.TYR, RunePolarity.CONSTRUCTIVE, RuneElement.FIRE, canBeReversed = false),
    OTHALA(24, "ᛟ", "O", RuneAett.TYR, RunePolarity.CONSTRUCTIVE, RuneElement.EARTH, canBeReversed = true);

    override val id: String
        get() = name

    override val groupKey: String
        get() = aett.name

    companion object {
        val ALL_RUNES: List<Rune> = entries

        fun fromId(id: String): Rune? = entries.firstOrNull { it.id == id }
    }
}
