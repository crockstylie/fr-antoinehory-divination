package fr.antoinehory.divination.ui.screens.charms

import fr.antoinehory.divination.data.database.entity.DivinationReadingEntity
import fr.antoinehory.divination.domain.divination.charms.CharmCastEvaluation
import fr.antoinehory.divination.domain.divination.charms.CharmSpreadType
import fr.antoinehory.divination.domain.divination.charms.CharmSymbol
import fr.antoinehory.divination.domain.divination.model.DrawnSymbol
import fr.antoinehory.divination.domain.model.EntropySnapshot

/**
 * Sequential workflow phases for [CharmCastingDrawScreen].
 */
sealed interface CharmCastingDrawPhase {
    data object ChoosingSpread : CharmCastingDrawPhase
    data object CastingOrDrawing : CharmCastingDrawPhase
    data class ReadingComplete(
        val evaluation: CharmCastEvaluation,
        val selectedCharmId: String? = null,
        val animateCast: Boolean = true
    ) : CharmCastingDrawPhase
}

/**
 * UI state for [CharmCastingDrawScreen].
 */
data class CharmCastingDrawUiState(
    val selectedSpread: CharmSpreadType = CharmSpreadType.SELF_CONCENTRIC,
    val allowFaceDown: Boolean = true,
    val phase: CharmCastingDrawPhase = CharmCastingDrawPhase.ChoosingSpread,
    val availablePool: List<CharmSymbol> = CharmSymbol.ALL_CHARMS,
    val drawnCharms: List<DrawnSymbol<CharmSymbol>> = emptyList(),
    val isAnimatingReveal: Boolean = false,
    val lastEntropySnapshot: EntropySnapshot? = null,
    val recentReadings: List<DivinationReadingEntity> = emptyList(),
    val pendingQuestionText: String = "",
    val activeReadingId: Long? = null
)
