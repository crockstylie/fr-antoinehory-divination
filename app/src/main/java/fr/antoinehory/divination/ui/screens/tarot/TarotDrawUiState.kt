package fr.antoinehory.divination.ui.screens.tarot

import fr.antoinehory.divination.data.database.entity.DivinationReadingEntity
import fr.antoinehory.divination.domain.divination.model.DrawnSymbol
import fr.antoinehory.divination.domain.divination.tarot.TarotCard
import fr.antoinehory.divination.domain.divination.tarot.TarotDeckMode
import fr.antoinehory.divination.domain.divination.tarot.TarotReadingEvaluation
import fr.antoinehory.divination.domain.divination.tarot.TarotSpreadType
import fr.antoinehory.divination.domain.divination.tarot.TarotThreeLineVariant
import fr.antoinehory.divination.domain.model.EntropySnapshot

/**
 * Sequential phases of the Tarot de Marseille reading workflow.
 */
sealed interface TarotDrawPhase {
    data object ChoosingSpread : TarotDrawPhase
    data object DrawingOneByOne : TarotDrawPhase
    data class ReadingComplete(
        val evaluation: TarotReadingEvaluation,
        val selectedSlotIndex: Int = 0
    ) : TarotDrawPhase
}

/**
 * UI state for [TarotDrawScreen].
 */
data class TarotDrawUiState(
    val selectedSpread: TarotSpreadType = TarotSpreadType.THREE_LINE,
    val deckMode: TarotDeckMode = TarotDeckMode.FULL_78,
    val threeLineVariant: TarotThreeLineVariant = TarotThreeLineVariant.CHRONOLOGICAL,
    val allowReversals: Boolean = true,
    val phase: TarotDrawPhase = TarotDrawPhase.ChoosingSpread,
    val availablePool: List<TarotCard> = TarotCard.FULL_DECK,
    val drawnCards: List<DrawnSymbol<TarotCard>> = emptyList(),
    val drawnDeckIndices: Set<Int> = emptySet(),
    val isAnimatingReveal: Boolean = false,
    val lastEntropySnapshot: EntropySnapshot? = null,
    val recentReadings: List<DivinationReadingEntity> = emptyList(),
    val pendingQuestionText: String = "",
    val activeReadingId: Long? = null
) {
    val totalDeckSize: Int
        get() = TarotCard.deckFor(deckMode).size

    val manualDrawTargetCount: Int
        get() = selectedSpread.manualDrawCount(deckMode)
}
