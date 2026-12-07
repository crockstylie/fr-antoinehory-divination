package fr.antoinehory.divination.domain.divination.conchyomancy

import fr.antoinehory.divination.domain.divination.model.OracleSymbol

/**
 * Binary landing face of a cowrie shell (*Monetaria moneta*).
 * Pure Kotlin (zero `android.*` imports).
 */
enum class CowrieFace {
    OPEN,
    CLOSED
}

/**
 * Classical element resonance mapped to Oraknium's transversal elemental stats.
 */
enum class ConchyElement {
    WATER,
    EARTH,
    FIRE,
    AIR
}

/**
 * Outcome polarity for the 4-cowrie Obi Oracle.
 */
enum class ObiAnswerPolarity {
    YES_BRIGHT,
    YES_NUANCED,
    YES_FIRM,
    NO_WARNING,
    NO_SILENCE
}

/**
 * The 5 classical figures of the 4-cowrie *Obi* Oracle (`CONCHYOMANCIE_REFERENCE.md`).
 * Ordered from 4 open cowries down to 0 open cowries.
 */
enum class ObiFigure(
    val openCount: Int,
    val closedCount: Int,
    val needsConfirmation: Boolean,
    val polarity: ObiAnswerPolarity,
    val element: ConchyElement
) {
    ALAFIA(
        openCount = 4,
        closedCount = 0,
        needsConfirmation = true,
        polarity = ObiAnswerPolarity.YES_BRIGHT,
        element = ConchyElement.AIR
    ),
    ETAWA(
        openCount = 3,
        closedCount = 1,
        needsConfirmation = true,
        polarity = ObiAnswerPolarity.YES_NUANCED,
        element = ConchyElement.FIRE
    ),
    EYEIFE(
        openCount = 2,
        closedCount = 2,
        needsConfirmation = false,
        polarity = ObiAnswerPolarity.YES_FIRM,
        element = ConchyElement.EARTH
    ),
    OKANA(
        openCount = 1,
        closedCount = 3,
        needsConfirmation = false,
        polarity = ObiAnswerPolarity.NO_WARNING,
        element = ConchyElement.FIRE
    ),
    OYEKUN(
        openCount = 0,
        closedCount = 4,
        needsConfirmation = false,
        polarity = ObiAnswerPolarity.NO_SILENCE,
        element = ConchyElement.WATER
    );

    val id: String get() = name
    val nameResKey: String get() = "conchy_obi_${name.lowercase()}_name"
    val answerResKey: String get() = "conchy_obi_${name.lowercase()}_answer"
    val keywordsResKey: String get() = "conchy_obi_${name.lowercase()}_keywords"
    val meaningResKey: String get() = "conchy_obi_${name.lowercase()}_meaning"
    val shadowResKey: String get() = "conchy_obi_${name.lowercase()}_shadow"

    companion object {
        fun fromOpenCount(openCount: Int): ObiFigure =
            entries.firstOrNull { it.openCount == openCount.coerceIn(0, 4) } ?: OYEKUN

        fun fromId(id: String): ObiFigure? = entries.firstOrNull { it.name == id }
    }
}

/**
 * The 16 *Odu* of *Merindinlogun* / *Jogo de Búzios* plus *Opira* (`0` open cowries)
 * (`CONCHYOMANCIE_REFERENCE.md`).
 */
enum class OduSign(
    val openCount: Int,
    val element: ConchyElement,
    val isFavorable: Boolean
) {
    OPIRA(openCount = 0, element = ConchyElement.WATER, isFavorable = false),
    OKANRAN(openCount = 1, element = ConchyElement.FIRE, isFavorable = false),
    EJIOKO(openCount = 2, element = ConchyElement.EARTH, isFavorable = false),
    OGUNDA(openCount = 3, element = ConchyElement.FIRE, isFavorable = true),
    IROSUN(openCount = 4, element = ConchyElement.FIRE, isFavorable = false),
    OSHE(openCount = 5, element = ConchyElement.WATER, isFavorable = true),
    OBARA(openCount = 6, element = ConchyElement.AIR, isFavorable = true),
    ODI(openCount = 7, element = ConchyElement.EARTH, isFavorable = false),
    EJIONLE(openCount = 8, element = ConchyElement.AIR, isFavorable = true),
    OSA(openCount = 9, element = ConchyElement.AIR, isFavorable = false),
    OFUN(openCount = 10, element = ConchyElement.WATER, isFavorable = true),
    OWONRIN(openCount = 11, element = ConchyElement.FIRE, isFavorable = false),
    EJILA_SEBORA(openCount = 12, element = ConchyElement.FIRE, isFavorable = true),
    METANLA(openCount = 13, element = ConchyElement.WATER, isFavorable = true),
    MERINLA(openCount = 14, element = ConchyElement.WATER, isFavorable = true),
    MARUNLA(openCount = 15, element = ConchyElement.AIR, isFavorable = true),
    MERINDINLOGUN(openCount = 16, element = ConchyElement.EARTH, isFavorable = true);

    val id: String get() = name
    val nameResKey: String get() = "conchy_odu_${openCount.toString().padStart(2, '0')}_name"
    val archetypeResKey: String get() = "conchy_odu_${openCount.toString().padStart(2, '0')}_archetype"
    val keywordsResKey: String get() = "conchy_odu_${openCount.toString().padStart(2, '0')}_keywords"
    val messageResKey: String get() = "conchy_odu_${openCount.toString().padStart(2, '0')}_message"
    val shadowResKey: String get() = "conchy_odu_${openCount.toString().padStart(2, '0')}_shadow"

    companion object {
        fun fromOpenCount(openCount: Int): OduSign =
            entries.firstOrNull { it.openCount == openCount.coerceIn(0, 16) } ?: OPIRA

        fun fromId(id: String): OduSign? = entries.firstOrNull { it.name == id }
    }
}

/**
 * The 6 intuitive sea shells drawn sequentially in [ConchyomancySpreadType.CONCHY_SHELL_PICK]
 * (`CONCHYOMANCIE_TIRAGES_ET_SYNTHESE.md`).
 */
enum class ShellSymbol(
    override val id: String,
    override val order: Int,
    val element: ConchyElement,
    val isFavorable: Boolean
) : OracleSymbol {
    COWRIE(
        id = "SHELL_COWRIE",
        order = 1,
        element = ConchyElement.EARTH,
        isFavorable = true
    ),
    SCALLOP(
        id = "SHELL_SCALLOP",
        order = 2,
        element = ConchyElement.WATER,
        isFavorable = true
    ),
    CONCH(
        id = "SHELL_CONCH",
        order = 3,
        element = ConchyElement.AIR,
        isFavorable = true
    ),
    ABALONE(
        id = "SHELL_ABALONE",
        order = 4,
        element = ConchyElement.WATER,
        isFavorable = true
    ),
    SPIRAL(
        id = "SHELL_SPIRAL",
        order = 5,
        element = ConchyElement.FIRE,
        isFavorable = true
    ),
    BIVALVE(
        id = "SHELL_BIVALVE",
        order = 6,
        element = ConchyElement.EARTH,
        isFavorable = true
    );

    override val canBeReversed: Boolean get() = false
    override val groupKey: String get() = "SHELLS"

    val nameResKey: String get() = "conchy_shell_${name.lowercase()}_name"
    val keywordsResKey: String get() = "conchy_shell_${name.lowercase()}_keywords"
    val uprightResKey: String get() = "conchy_shell_${name.lowercase()}_upright"
    val themeResKey: String get() = "conchy_shell_${name.lowercase()}_theme"
    val shadowResKey: String get() = "conchy_shell_${name.lowercase()}_shadow"

    companion object {
        val ALL_SHELLS: List<ShellSymbol> = entries.toList()
        fun fromId(id: String): ShellSymbol? = entries.firstOrNull { it.id == id }
    }
}

/**
 * Individual cowrie token (`COWRIE_01`..`COWRIE_16`) implementing [OracleSymbol] so that
 * 4-, 8-, and 16-cowrie casts persist cleanly into `divination_readings` without Room migrations.
 * `isReversed == false` represents `CowrieFace.OPEN`; `isReversed == true` represents `CowrieFace.CLOSED`.
 */
enum class CowrieToken(
    override val id: String,
    override val order: Int
) : OracleSymbol {
    COWRIE_01("COWRIE_01", 1),
    COWRIE_02("COWRIE_02", 2),
    COWRIE_03("COWRIE_03", 3),
    COWRIE_04("COWRIE_04", 4),
    COWRIE_05("COWRIE_05", 5),
    COWRIE_06("COWRIE_06", 6),
    COWRIE_07("COWRIE_07", 7),
    COWRIE_08("COWRIE_08", 8),
    COWRIE_09("COWRIE_09", 9),
    COWRIE_10("COWRIE_10", 10),
    COWRIE_11("COWRIE_11", 11),
    COWRIE_12("COWRIE_12", 12),
    COWRIE_13("COWRIE_13", 13),
    COWRIE_14("COWRIE_14", 14),
    COWRIE_15("COWRIE_15", 15),
    COWRIE_16("COWRIE_16", 16);

    override val canBeReversed: Boolean get() = true
    override val groupKey: String get() = "COWRIE"

    companion object {
        val ALL_SIXTEEN: List<CowrieToken> = entries.toList()
        val EIGHT: List<CowrieToken> = entries.take(8)
        val FOUR: List<CowrieToken> = entries.take(4)

        fun fromId(id: String): CowrieToken? = entries.firstOrNull { it.id == id }
    }
}

/**
 * Four directional axes of the 8-cowrie cross spread (`CONCHY_CROSS_EIGHT`).
 */
enum class CrossAxisRole(val slotRange: IntRange) {
    TOP_PROTECTION(0..1),
    BOTTOM_ANCHOR(2..3),
    LEFT_PAST(4..5),
    RIGHT_FUTURE(6..7)
}

/**
 * Overall polarity balance across a cowrie or shell consultation.
 */
enum class ConchyMatPolarity {
    IRE,
    BALANCED,
    OSOGBO
}
