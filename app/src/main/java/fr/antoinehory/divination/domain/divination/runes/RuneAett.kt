package fr.antoinehory.divination.domain.divination.runes

/**
 * The three traditional families (Ættir) of 8 runes in the Elder Futhark.
 */
enum class RuneAett {
    FREYR,
    HEIMDALL,
    TYR
}

/**
 * Base energetic polarity of a rune used in slot modulation and synthesis scoring.
 */
enum class RunePolarity {
    CONSTRUCTIVE,
    CATALYST_CHALLENGE,
    PAUSE_MYSTERY
}

/**
 * Elemental affinity associated with each rune.
 */
enum class RuneElement {
    FIRE,
    EARTH,
    AIR,
    WATER
}
