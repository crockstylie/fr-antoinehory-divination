package fr.antoinehory.divination.ui.screens.conchyomancy

import fr.antoinehory.divination.data.database.entity.DivinationReadingEntity
import fr.antoinehory.divination.domain.divination.conchyomancy.ConchyomancyEvaluation
import fr.antoinehory.divination.domain.divination.conchyomancy.ConchyomancySpreadType
import fr.antoinehory.divination.domain.divination.conchyomancy.CowrieToken
import fr.antoinehory.divination.domain.divination.conchyomancy.OduSign
import fr.antoinehory.divination.domain.divination.conchyomancy.ShellSymbol
import fr.antoinehory.divination.domain.divination.model.DrawnSymbol
import fr.antoinehory.divination.domain.divination.spatial.CastMatOutcome
import fr.antoinehory.divination.domain.model.EntropySnapshot

/**
 * Sequential workflow phases for [ConchyomancyDrawScreen].
 */
sealed interface ConchyomancyDrawPhase {
    data object ChoosingSpread : ConchyomancyDrawPhase
    data object CastingOrDrawing : ConchyomancyDrawPhase
    data class ReadingComplete(
        val evaluation: ConchyomancyEvaluation,
        val selectedCowrieSlotIndex: Int? = 0,
        val selectedShellId: String? = null,
        val viewingSecondaryMat: Boolean = false,
        val animateCast: Boolean = true
    ) : ConchyomancyDrawPhase
}

/**
 * UI state for [ConchyomancyDrawScreen].
 */
data class ConchyomancyDrawUiState(
    val selectedSpread: ConchyomancySpreadType = ConchyomancySpreadType.CONCHY_OBI_FOUR,
    val doubleOduMode: Boolean = false,
    val phase: ConchyomancyDrawPhase = ConchyomancyDrawPhase.ChoosingSpread,
    val firstOduOutcome: CastMatOutcome<CowrieToken>? = null,
    val firstOduPreview: OduSign? = null,
    val availableShells: List<ShellSymbol> = ShellSymbol.ALL_SHELLS,
    val drawnShells: List<DrawnSymbol<ShellSymbol>> = emptyList(),
    val isAnimatingReveal: Boolean = false,
    val lastEntropySnapshot: EntropySnapshot? = null,
    val recentReadings: List<DivinationReadingEntity> = emptyList(),
    val pendingQuestionText: String = "",
    val activeReadingId: Long? = null
) {
    val awaitingSecondOdu: Boolean
        get() = selectedSpread == ConchyomancySpreadType.CONCHY_ODU_SIXTEEN &&
            doubleOduMode &&
            firstOduOutcome != null
}
