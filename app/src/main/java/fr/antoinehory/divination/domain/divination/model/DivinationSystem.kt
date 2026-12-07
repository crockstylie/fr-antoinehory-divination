package fr.antoinehory.divination.domain.divination.model

/**
 * Identifies a divination system supported by the modular Oracle Engine.
 * Designed to scale from Elder Futhark Runes to future systems such as Tarot.
 * Pure Kotlin (zero `android.*` imports).
 */
enum class DivinationSystem {
    RUNES,
    TAROT,
    YIJING,
    LITHOMANCY,
    CHARM_CASTING,
    CONCHYOMANCY,
    ASTRAGALOMANCY,
    KAU_CIM,
    ASTROLOGY,
    NUMEROLOGY
}
