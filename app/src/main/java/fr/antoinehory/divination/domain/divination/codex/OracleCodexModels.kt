package fr.antoinehory.divination.domain.divination.codex

import fr.antoinehory.divination.domain.divination.model.DivinationSystem

/**
 * Pure Kotlin metadata describing the history, usage guide, engine rules, and tips
 * for a [DivinationSystem]. Zero `android.*` imports.
 */
data class OracleLoreInfo(
    val system: DivinationSystem,
    val historyResKey: String,
    val usageGuideResKey: String,
    val rulesSummaryResKey: String,
    val tipsResKey: String
)

/**
 * Category filter tab within an [OracleCodexCatalog] (e.g. Ættir for Runes, Suits for Tarot).
 */
data class OracleCodexCategory(
    val id: String,
    val labelResKey: String
)

/**
 * Encyclopedic entry for a single symbol/card/stone in an [OracleCodexCatalog].
 */
data class OracleCodexEntry(
    val id: String,
    val order: Int,
    val categoryId: String,
    val nameResKey: String,
    val literalResKey: String,
    val glyphBadge: String? = null,
    val phoneticBadge: String? = null,
    val elementKey: String? = null,
    val polarityKey: String? = null,
    val keywordsResKey: String,
    val uprightResKey: String,
    val reversedResKey: String? = null,
    val canBeReversed: Boolean = false,
    val filterTags: List<String> = emptyList()
)

/**
 * Full Codex catalog for a divination system, combining lore and symbol entries.
 */
data class OracleCodexCatalog(
    val system: DivinationSystem,
    val titleResKey: String,
    val lore: OracleLoreInfo,
    val categories: List<OracleCodexCategory>,
    val entries: List<OracleCodexEntry>
)
