package fr.antoinehory.divination.domain.divination.runes

import fr.antoinehory.divination.domain.divination.model.DivinationReading
import fr.antoinehory.divination.domain.divination.model.DivinationSystem
import fr.antoinehory.divination.domain.divination.model.DrawnSymbol
import fr.antoinehory.divination.domain.divination.model.FluidityLevel
import fr.antoinehory.divination.domain.divination.model.ReadingSynthesis
import fr.antoinehory.divination.domain.divination.model.SlotCategory
import fr.antoinehory.divination.domain.divination.model.SymbolSlotInterpretation
import javax.inject.Inject

/**
 * Pure Kotlin use case implementing the deterministic Elder Futhark interpretation
 * matrix (Orientation x Slot Role) and global reading synthesis.
 * Zero `android.*` imports.
 */
class InterpretRuneReadingUseCase @Inject constructor() {

    private data class SynergyRule(
        val first: Rune,
        val second: Rune,
        val synergyKey: String
    )

    private val synergyRules = listOf(
        SynergyRule(Rune.FEHU, Rune.JERA, "SYNERGY_FEHU_JERA"),
        SynergyRule(Rune.ISA, Rune.RAIDHO, "SYNERGY_ISA_RAIDHO"),
        SynergyRule(Rune.HAGALAZ, Rune.DAGAZ, "SYNERGY_HAGALAZ_DAGAZ"),
        SynergyRule(Rune.ANSUZ, Rune.KENAZ, "SYNERGY_ANSUZ_KENAZ"),
        SynergyRule(Rune.GEBO, Rune.EHWAZ, "SYNERGY_GEBO_EHWAZ"),
        SynergyRule(Rune.THURISAZ, Rune.ALGIZ, "SYNERGY_THURISAZ_ALGIZ"),
        SynergyRule(Rune.SOWILO, Rune.TIWAZ, "SYNERGY_SOWILO_TIWAZ"),
        SynergyRule(Rune.LAGUZ, Rune.PERTHRO, "SYNERGY_LAGUZ_PERTHRO"),
        SynergyRule(Rune.BERKANO, Rune.INGWAZ, "SYNERGY_BERKANO_INGUZ"),
        SynergyRule(Rune.NAUTHIZ, Rune.EIHWAZ, "SYNERGY_NAUTHIZ_EIHWAZ")
    )

    operator fun invoke(
        spread: RuneSpreadType,
        allowReversals: Boolean,
        drawnRunes: List<DrawnSymbol<Rune>>
    ): DivinationReading<Rune> {
        require(drawnRunes.size == spread.symbolCount) {
            "Expected ${spread.symbolCount} drawn runes for ${spread.id}, got ${drawnRunes.size}."
        }

        val slotInterpretations = drawnRunes.map { drawn ->
            interpretSingleSlot(drawn)
        }

        val synthesis = buildSynthesis(drawnRunes)

        return DivinationReading(
            system = DivinationSystem.RUNES,
            spread = spread,
            allowReversals = allowReversals,
            drawnSymbols = drawnRunes,
            slotInterpretations = slotInterpretations,
            synthesis = synthesis
        )
    }

    private fun interpretSingleSlot(drawn: DrawnSymbol<Rune>): SymbolSlotInterpretation<Rune> {
        val rune = drawn.symbol
        val orientationContextKey = when {
            !rune.canBeReversed -> "ORIENTATION_SYMMETRIC"
            drawn.isReversed -> "ORIENTATION_REVERSED"
            else -> "ORIENTATION_UPRIGHT"
        }

        val modulatedRoleKey = when (drawn.slot.role) {
            SlotCategory.CONTEXT_OR_PRESENT -> if (drawn.isReversed) {
                "MOD_CONTEXT_REVERSED"
            } else {
                "MOD_CONTEXT_UPRIGHT"
            }

            SlotCategory.PAST_OR_ROOT -> if (drawn.isReversed) {
                "MOD_PAST_REVERSED"
            } else {
                "MOD_PAST_UPRIGHT"
            }

            SlotCategory.OBSTACLE_OR_CAUTION -> if (!drawn.isReversed && rune.polarity == RunePolarity.CONSTRUCTIVE) {
                "MOD_OBSTACLE_CONSTRUCTIVE_UPRIGHT"
            } else {
                "MOD_OBSTACLE_CHALLENGE_OR_REVERSED"
            }

            SlotCategory.RESOURCE_OR_ADVICE -> if (!drawn.isReversed && rune.polarity == RunePolarity.CONSTRUCTIVE) {
                "MOD_RESOURCE_CONSTRUCTIVE_UPRIGHT"
            } else {
                "MOD_RESOURCE_CHALLENGE_OR_REVERSED"
            }

            SlotCategory.OUTCOME_OR_SYNTHESIS -> if (drawn.isReversed) {
                "MOD_OUTCOME_REVERSED"
            } else {
                "MOD_OUTCOME_UPRIGHT"
            }
        }

        return SymbolSlotInterpretation(
            drawnSymbol = drawn,
            orientationContextKey = orientationContextKey,
            modulatedRoleKey = modulatedRoleKey
        )
    }

    private fun buildSynthesis(drawnRunes: List<DrawnSymbol<Rune>>): ReadingSynthesis {
        val freyrCount = drawnRunes.count { it.symbol.aett == RuneAett.FREYR }
        val heimdallCount = drawnRunes.count { it.symbol.aett == RuneAett.HEIMDALL }
        val tyrCount = drawnRunes.count { it.symbol.aett == RuneAett.TYR }

        val counts = listOf(
            RuneAett.FREYR.name to freyrCount,
            RuneAett.HEIMDALL.name to heimdallCount,
            RuneAett.TYR.name to tyrCount
        )
        val maxCount = counts.maxOf { it.second }
        val leaders = counts.filter { it.second == maxCount }
        val dominantGroupKey = if (leaders.size == 1 && maxCount > 0) {
            leaders.first().first
        } else {
            "BALANCED"
        }

        val totalScore = drawnRunes.sumOf { drawn ->
            if (drawn.isReversed) {
                -2L
            } else {
                when (drawn.symbol.polarity) {
                    RunePolarity.CONSTRUCTIVE -> 2L
                    RunePolarity.PAUSE_MYSTERY -> 0L
                    RunePolarity.CATALYST_CHALLENGE -> -1L
                }
            }
        }
        val avgScore = totalScore.toDouble() / drawnRunes.size.toDouble()
        val fluidityLevel = when {
            avgScore >= 0.75 -> FluidityLevel.FLOWING
            avgScore <= -0.5 -> FluidityLevel.CHALLENGING
            else -> FluidityLevel.BALANCED
        }

        val runeSet = drawnRunes.map { it.symbol }.toSet()
        val synergyKey = if (drawnRunes.size > 1) {
            synergyRules.firstOrNull { rule ->
                rule.first in runeSet && rule.second in runeSet
            }?.synergyKey
        } else {
            null
        }

        val archetypeTitleKey = "ARCHETYPE_${dominantGroupKey}_${fluidityLevel.name}"
        val narrativeKey = "NARRATIVE_${dominantGroupKey}_${fluidityLevel.name}"

        val focusRune = drawnRunes.firstOrNull { it.slot.role == SlotCategory.OBSTACLE_OR_CAUTION }
            ?: drawnRunes.firstOrNull { it.slot.role == SlotCategory.CONTEXT_OR_PRESENT }
            ?: drawnRunes.first()

        val adviceRune = drawnRunes.lastOrNull { it.slot.role == SlotCategory.OUTCOME_OR_SYNTHESIS }
            ?: drawnRunes.firstOrNull { it.slot.role == SlotCategory.RESOURCE_OR_ADVICE }
            ?: drawnRunes.last()

        return ReadingSynthesis(
            archetypeTitleKey = archetypeTitleKey,
            dominantGroupKey = dominantGroupKey,
            fluidityLevel = fluidityLevel,
            narrativeKey = narrativeKey,
            synergyKey = synergyKey,
            focusSymbolId = focusRune.symbol.id,
            adviceSymbolId = adviceRune.symbol.id
        )
    }
}
