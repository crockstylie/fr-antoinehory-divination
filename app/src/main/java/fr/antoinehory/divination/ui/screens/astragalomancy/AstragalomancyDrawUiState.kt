package fr.antoinehory.divination.ui.screens.astragalomancy

import fr.antoinehory.divination.data.database.entity.DivinationReadingEntity
import fr.antoinehory.divination.domain.divination.astragalomancy.AstragalSpreadType
import fr.antoinehory.divination.domain.divination.astragalomancy.AstragalomancyEvaluation
import fr.antoinehory.divination.domain.model.EntropySnapshot

/**
 * Phases of an Astragalomancy sanctuary consultation.
 */
sealed interface AstragalomancyDrawPhase {
    data object ChoosingSpread : AstragalomancyDrawPhase
    data object Casting : AstragalomancyDrawPhase
    data class ReadingComplete(
        val evaluation: AstragalomancyEvaluation,
        val selectedBoneSlotIndex: Int = 0,
        val animateCast: Boolean = true
    ) : AstragalomancyDrawPhase
}

/**
 * UI State for Astragalomancy (`AstragalomancyDrawScreen`).
 */
data class AstragalomancyDrawUiState(
    val selectedSpread: AstragalSpreadType = AstragalSpreadType.BOURA_4,
    val realisticPhysics: Boolean = true,
    val phase: AstragalomancyDrawPhase = AstragalomancyDrawPhase.ChoosingSpread,
    val isAnimatingReveal: Boolean = false,
    val lastEntropySnapshot: EntropySnapshot? = null,
    val recentReadings: List<DivinationReadingEntity> = emptyList(),
    val pendingQuestionText: String = "",
    val activeReadingId: Long? = null
)
