package fr.antoinehory.divination.domain.divination.model

/**
 * Generic contract for any drawable divination symbol (Rune, Tarot card, etc.).
 * Pure Kotlin (zero `android.*` imports).
 */
interface OracleSymbol {
    /** Stable canonical identifier (e.g. `"FEHU"`, `"TAROT_00_FOOL"`). */
    val id: String

    /** Canonical ordering index within the deck (1-based or 0-based). */
    val order: Int

    /** Whether this symbol can be drawn in a reversed (*merkstave*) orientation. */
    val canBeReversed: Boolean

    /** Family or suit grouping key (e.g. Ætt for Runes, Arcana/Suit for Tarot). */
    val groupKey: String
}
