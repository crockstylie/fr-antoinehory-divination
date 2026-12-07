package fr.antoinehory.divination.ui.screens.runes

import fr.antoinehory.divination.data.database.entity.DivinationReadingEntity
import fr.antoinehory.divination.data.database.entity.LaunchLog
import fr.antoinehory.divination.domain.divination.model.DivinationReading
import fr.antoinehory.divination.domain.divination.model.DrawnSymbol
import fr.antoinehory.divination.domain.divination.runes.Rune
import fr.antoinehory.divination.domain.divination.runes.RuneSpreadType
import fr.antoinehory.divination.domain.model.EntropySnapshot

/**
 * Sequential phases of the Elder Futhark rune reading workflow.
 */
sealed interface RuneDrawPhase {
    data object ChoosingSpread : RuneDrawPhase
    data object DrawingOneByOne : RuneDrawPhase
    data class ReadingComplete(
        val reading: DivinationReading<Rune>,
        val selectedSlotIndex: Int = 0
    ) : RuneDrawPhase
}

/**
 * UI state for [RuneDrawScreen].
 */
data class RuneDrawUiState(
    val selectedSpread: RuneSpreadType = RuneSpreadType.NORNS_THREE,
    val allowReversals: Boolean = true,
    val phase: RuneDrawPhase = RuneDrawPhase.ChoosingSpread,
    val availablePool: List<Rune> = Rune.entries,
    val drawnRunes: List<DrawnSymbol<Rune>> = emptyList(),
    val drawnStoneIndices: Set<Int> = emptySet(),
    val isAnimatingReveal: Boolean = false,
    val lastEntropySnapshot: EntropySnapshot? = null,
    val recentLogs: List<LaunchLog> = emptyList(),
    val recentReadings: List<DivinationReadingEntity> = emptyList(),
    val pendingQuestionText: String = "",
    val activeReadingId: Long? = null
)
