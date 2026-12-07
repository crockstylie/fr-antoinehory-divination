package fr.antoinehory.divination.domain.divination.charms

import fr.antoinehory.divination.domain.divination.model.OracleSymbol

/**
 * Thematic grouping of the 26 Charm Casting symbols (`CHARM_CASTING_REFERENCE.md`).
 */
enum class CharmCategory {
    CORE_AND_SPIRIT,
    ACTION_AND_LUCK,
    HEART_AND_FOUNDATION,
    CHALLENGE
}

/**
 * Classical elemental correspondence for transversal Oraknium radar & synergy analysis.
 */
enum class CharmElement {
    FIRE,
    EARTH,
    AIR,
    WATER
}

/**
 * Symbolic polarity of a charm.
 */
enum class CharmPolarity {
    CONSTRUCTIVE,
    CATALYST_CHALLENGE,
    PAUSE_MYSTERY
}

/**
 * Balanced 26-charm catalog (Magpie Oracle / Charm Casting).
 * Pure Kotlin (zero `android.*` imports).
 */
enum class CharmSymbol(
    override val order: Int,
    val category: CharmCategory,
    val primaryElement: CharmElement,
    val polarity: CharmPolarity,
    val isSignifier: Boolean = false,
    val isDirectional: Boolean = false,
    val isChallenge: Boolean = false
) : OracleSymbol {
    SIGNIFIER_RING(
        order = 1,
        category = CharmCategory.CORE_AND_SPIRIT,
        primaryElement = CharmElement.FIRE,
        polarity = CharmPolarity.CONSTRUCTIVE,
        isSignifier = true
    ),
    KEY(
        order = 2,
        category = CharmCategory.ACTION_AND_LUCK,
        primaryElement = CharmElement.AIR,
        polarity = CharmPolarity.CONSTRUCTIVE,
        isDirectional = true
    ),
    ANCHOR(
        order = 3,
        category = CharmCategory.HEART_AND_FOUNDATION,
        primaryElement = CharmElement.EARTH,
        polarity = CharmPolarity.CONSTRUCTIVE
    ),
    HEART(
        order = 4,
        category = CharmCategory.HEART_AND_FOUNDATION,
        primaryElement = CharmElement.WATER,
        polarity = CharmPolarity.CONSTRUCTIVE
    ),
    STAR(
        order = 5,
        category = CharmCategory.CORE_AND_SPIRIT,
        primaryElement = CharmElement.AIR,
        polarity = CharmPolarity.CONSTRUCTIVE
    ),
    MOON(
        order = 6,
        category = CharmCategory.CORE_AND_SPIRIT,
        primaryElement = CharmElement.WATER,
        polarity = CharmPolarity.PAUSE_MYSTERY,
        isDirectional = true
    ),
    SUN(
        order = 7,
        category = CharmCategory.ACTION_AND_LUCK,
        primaryElement = CharmElement.FIRE,
        polarity = CharmPolarity.CONSTRUCTIVE
    ),
    ARROW(
        order = 8,
        category = CharmCategory.ACTION_AND_LUCK,
        primaryElement = CharmElement.FIRE,
        polarity = CharmPolarity.CONSTRUCTIVE,
        isDirectional = true
    ),
    OWL(
        order = 9,
        category = CharmCategory.CORE_AND_SPIRIT,
        primaryElement = CharmElement.AIR,
        polarity = CharmPolarity.PAUSE_MYSTERY
    ),
    BUTTERFLY(
        order = 10,
        category = CharmCategory.CORE_AND_SPIRIT,
        primaryElement = CharmElement.AIR,
        polarity = CharmPolarity.CONSTRUCTIVE
    ),
    FEATHER(
        order = 11,
        category = CharmCategory.CORE_AND_SPIRIT,
        primaryElement = CharmElement.AIR,
        polarity = CharmPolarity.CONSTRUCTIVE,
        isDirectional = true
    ),
    COIN(
        order = 12,
        category = CharmCategory.HEART_AND_FOUNDATION,
        primaryElement = CharmElement.EARTH,
        polarity = CharmPolarity.CONSTRUCTIVE
    ),
    TREE(
        order = 13,
        category = CharmCategory.HEART_AND_FOUNDATION,
        primaryElement = CharmElement.EARTH,
        polarity = CharmPolarity.CONSTRUCTIVE
    ),
    BIRD(
        order = 14,
        category = CharmCategory.ACTION_AND_LUCK,
        primaryElement = CharmElement.AIR,
        polarity = CharmPolarity.CONSTRUCTIVE,
        isDirectional = true
    ),
    BEAR(
        order = 15,
        category = CharmCategory.HEART_AND_FOUNDATION,
        primaryElement = CharmElement.EARTH,
        polarity = CharmPolarity.CONSTRUCTIVE
    ),
    BEE(
        order = 16,
        category = CharmCategory.HEART_AND_FOUNDATION,
        primaryElement = CharmElement.EARTH,
        polarity = CharmPolarity.CONSTRUCTIVE
    ),
    CAT(
        order = 17,
        category = CharmCategory.HEART_AND_FOUNDATION,
        primaryElement = CharmElement.AIR,
        polarity = CharmPolarity.PAUSE_MYSTERY
    ),
    TURTLE(
        order = 18,
        category = CharmCategory.HEART_AND_FOUNDATION,
        primaryElement = CharmElement.EARTH,
        polarity = CharmPolarity.PAUSE_MYSTERY,
        isDirectional = true
    ),
    ACORN(
        order = 19,
        category = CharmCategory.HEART_AND_FOUNDATION,
        primaryElement = CharmElement.EARTH,
        polarity = CharmPolarity.CONSTRUCTIVE
    ),
    WISHBONE(
        order = 20,
        category = CharmCategory.ACTION_AND_LUCK,
        primaryElement = CharmElement.FIRE,
        polarity = CharmPolarity.CONSTRUCTIVE
    ),
    PHOENIX(
        order = 21,
        category = CharmCategory.CORE_AND_SPIRIT,
        primaryElement = CharmElement.FIRE,
        polarity = CharmPolarity.CONSTRUCTIVE
    ),
    FISH(
        order = 22,
        category = CharmCategory.ACTION_AND_LUCK,
        primaryElement = CharmElement.WATER,
        polarity = CharmPolarity.CONSTRUCTIVE,
        isDirectional = true
    ),
    SCISSORS(
        order = 23,
        category = CharmCategory.CHALLENGE,
        primaryElement = CharmElement.AIR,
        polarity = CharmPolarity.CATALYST_CHALLENGE,
        isDirectional = true,
        isChallenge = true
    ),
    BROKEN_CHAIN(
        order = 24,
        category = CharmCategory.CHALLENGE,
        primaryElement = CharmElement.FIRE,
        polarity = CharmPolarity.CATALYST_CHALLENGE,
        isChallenge = true
    ),
    THORN(
        order = 25,
        category = CharmCategory.CHALLENGE,
        primaryElement = CharmElement.EARTH,
        polarity = CharmPolarity.CATALYST_CHALLENGE,
        isChallenge = true
    ),
    HOURGLASS(
        order = 26,
        category = CharmCategory.CHALLENGE,
        primaryElement = CharmElement.WATER,
        polarity = CharmPolarity.CATALYST_CHALLENGE,
        isChallenge = true
    );

    override val id: String get() = name
    override val canBeReversed: Boolean get() = true
    override val groupKey: String get() = category.name

    companion object {
        val ALL_CHARMS: List<CharmSymbol> = entries
        val NON_SIGNIFIER_CHARMS: List<CharmSymbol> = entries.filterNot { it.isSignifier }
        val DIRECTIONAL_CHARMS: List<CharmSymbol> = entries.filter { it.isDirectional }
        val CHALLENGE_CHARMS: List<CharmSymbol> = entries.filter { it.isChallenge }

        fun fromId(id: String): CharmSymbol? = entries.firstOrNull { it.id == id }
    }
}
