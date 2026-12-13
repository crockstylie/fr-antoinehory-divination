package fr.antoinehory.divination.ui.screens.lithomancy

import fr.antoinehory.divination.data.database.entity.DivinationReadingEntity
import fr.antoinehory.divination.domain.divination.lithomancy.LithomancyEvaluation
import fr.antoinehory.divination.domain.divination.lithomancy.LithomancySpreadType
import fr.antoinehory.divination.domain.divination.lithomancy.LithomancyStone
import fr.antoinehory.divination.domain.divination.lithomancy.LithomancyStoneSet
import fr.antoinehory.divination.domain.divination.model.DrawnSymbol
import fr.antoinehory.divination.domain.model.EntropySnapshot

/**
 * Sequential workflow phases for [LithomancyDrawScreen].
 */
sealed interface LithomancyDrawPhase {
    data object ChoosingSpread : LithomancyDrawPhase
    data object CastingOrDrawing : LithomancyDrawPhase
    data class ReadingComplete(
        val evaluation: LithomancyEvaluation,
        val selectedStoneId: String? = null,
        val animateCast: Boolean = true
    ) : LithomancyDrawPhase
}

/**
 * UI state for [LithomancyDrawScreen].
 */
data class LithomancyDrawUiState(
    val selectedSpread: LithomancySpreadType = LithomancySpreadType.CAST_MAT,
    val selectedStoneSet: LithomancyStoneSet = LithomancyStoneSet.CLASSIC_13,
    val phase: LithomancyDrawPhase = LithomancyDrawPhase.ChoosingSpread,
    val availablePool: List<LithomancyStone> = LithomancyStone.CLASSIC_STONES,
    val drawnStones: List<DrawnSymbol<LithomancyStone>> = emptyList(),
    val isAnimatingReveal: Boolean = false,
    val lastEntropySnapshot: EntropySnapshot? = null,
    val recentReadings: List<DivinationReadingEntity> = emptyList(),
    val pendingQuestionText: String = "",
    val activeReadingId: Long? = null
)
