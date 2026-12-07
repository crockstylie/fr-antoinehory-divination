package fr.antoinehory.divination.domain.divination.conchyomancy

import fr.antoinehory.divination.domain.divination.model.DivinationReading
import fr.antoinehory.divination.domain.divination.model.DivinationSystem
import fr.antoinehory.divination.domain.divination.model.DrawnSymbol
import fr.antoinehory.divination.domain.divination.model.FluidityLevel
import fr.antoinehory.divination.domain.divination.model.OracleSymbol
import fr.antoinehory.divination.domain.divination.model.ReadingSynthesis
import fr.antoinehory.divination.domain.divination.model.SpreadSlot
import fr.antoinehory.divination.domain.divination.model.SymbolSlotInterpretation
import fr.antoinehory.divination.domain.divination.spatial.CastMatOutcome
import fr.antoinehory.divination.domain.divination.spatial.CastObjectItem
import fr.antoinehory.divination.domain.divination.spatial.MatCluster
import fr.antoinehory.divination.domain.divination.spatial.MatZone
import javax.inject.Inject

/**
 * Breakdown of one axis in the 8-cowrie cross spread (`CONCHY_CROSS_EIGHT`).
 */
data class CrossAxisBreakdown(
    val role: CrossAxisRole,
    val openCount: Int,
    val closedCount: Int,
    val polarity: ConchyMatPolarity
)

/**
 * Rich Conchyomancy evaluation wrapping the transversal [DivinationReading] alongside
 * Obi confirmation status, 8-cowrie cross axes, 16-cowrie Odu + *Ate* mat metrics (Dedans/Dehors,
 * Iré/Osogbo clusters), or 3 intuitive sea shells.
 */
data class ConchyomancyEvaluation(
    val spread: ConchyomancySpreadType,
    val reading: DivinationReading<OracleSymbol>,
    val openCount: Int,
    val closedCount: Int,
    val polarity: ConchyMatPolarity,
    val obiPrimary: ObiFigure? = null,
    val obiConfirmation: ObiFigure? = null,
    val obiNeedsConfirmation: Boolean = false,
    val obiConfirmedPolarity: ObiAnswerPolarity? = null,
    val crossAxes: List<CrossAxisBreakdown> = emptyList(),
    val oduPrimary: OduSign? = null,
    val oduSecondary: OduSign? = null,
    val doublePathNumber: Int? = null,
    val primaryMatOutcome: CastMatOutcome<CowrieToken>? = null,
    val secondaryMatOutcome: CastMatOutcome<CowrieToken>? = null,
    val insideCircleOpen: Int = 0,
    val insideCircleClosed: Int = 0,
    val outsideCircleOpen: Int = 0,
    val outsideCircleClosed: Int = 0,
    val ireClusters: List<MatCluster<CowrieToken>> = emptyList(),
    val osogboClusters: List<MatCluster<CowrieToken>> = emptyList(),
    val adviceKey: String = "CONCHY_ADVICE_BALANCED"
) {
    val isDoubleOduMode: Boolean get() = oduSecondary != null
}

/**
 * Pure Kotlin Conchyomancy interpreter supporting all 4 spreads (`CONCHYOMANCIE_TIRAGES_ET_SYNTHESE.md`).
 */
class InterpretConchyomancyUseCase @Inject constructor() {

    fun evaluateObi(
        firstOutcome: CastMatOutcome<CowrieToken>,
        confirmationOutcome: CastMatOutcome<CowrieToken>? = null
    ): ConchyomancyEvaluation {
        val spread = ConchyomancySpreadType.CONCHY_OBI_FOUR
        val firstOpen = firstOutcome.items.count { !it.isFaceDown }
        val primary = ObiFigure.fromOpenCount(firstOpen)

        val confirmOpen = confirmationOutcome?.items?.count { !it.isFaceDown }
        val confirmation = confirmOpen?.let { ObiFigure.fromOpenCount(it) }

        val effectivePolarity = resolveObiPolarity(primary, confirmation)
        val totalOpen = firstOpen + (confirmOpen ?: 0)
        val totalCount = firstOutcome.items.size + (confirmationOutcome?.items?.size ?: 0)
        val totalClosed = totalCount - totalOpen

        val allItems = buildList {
            firstOutcome.items.forEachIndexed { idx, item ->
                add(
                    DrawnSymbol<OracleSymbol>(
                        symbol = item.symbol,
                        slot = spread.slots[idx.coerceAtMost(spread.slots.lastIndex)],
                        isReversed = item.isFaceDown,
                        drawOrder = idx,
                        entropySnapshot = firstOutcome.entropySnapshot,
                        spatialX = item.x,
                        spatialY = item.y,
                        spatialZone = item.zone.name,
                        spatialAngleDeg = item.angleDeg,
                        spatialLayerIndex = item.layerIndex
                    )
                )
            }
            confirmationOutcome?.items?.forEachIndexed { idx, item ->
                add(
                    DrawnSymbol<OracleSymbol>(
                        symbol = item.symbol,
                        slot = SpreadSlot(
                            index = 4 + idx,
                            role = spread.slots[idx.coerceAtMost(spread.slots.lastIndex)].role,
                            titleResKey = "conchy_slot_obi_confirm_title",
                            descriptionResKey = "conchy_slot_obi_confirm_desc"
                        ),
                        isReversed = item.isFaceDown,
                        drawOrder = 4 + idx,
                        entropySnapshot = confirmationOutcome.entropySnapshot,
                        spatialX = item.x,
                        spatialY = item.y,
                        spatialZone = item.zone.name,
                        spatialAngleDeg = item.angleDeg,
                        spatialLayerIndex = item.layerIndex
                    )
                )
            }
        }

        val fluidity = when (effectivePolarity) {
            ObiAnswerPolarity.YES_BRIGHT, ObiAnswerPolarity.YES_FIRM -> FluidityLevel.FLOWING
            ObiAnswerPolarity.YES_NUANCED -> FluidityLevel.BALANCED
            ObiAnswerPolarity.NO_WARNING, ObiAnswerPolarity.NO_SILENCE -> FluidityLevel.CHALLENGING
        }
        val matPolarity = when (fluidity) {
            FluidityLevel.FLOWING -> ConchyMatPolarity.IRE
            FluidityLevel.BALANCED -> ConchyMatPolarity.BALANCED
            FluidityLevel.CHALLENGING -> ConchyMatPolarity.OSOGBO
        }

        val dominantKey = if (confirmation != null) {
            "OBI_${primary.name}_${confirmation.name}"
        } else {
            "OBI_${primary.name}"
        }
        val narrativeKey = when {
            confirmation != null -> "CONCHY_NARRATIVE_OBI_CONFIRMED_${effectivePolarity.name}"
            primary.needsConfirmation -> "CONCHY_NARRATIVE_OBI_NEEDS_CONFIRM_${primary.name}"
            else -> "CONCHY_NARRATIVE_OBI_${primary.name}"
        }
        val adviceKey = "CONCHY_ADVICE_OBI_${effectivePolarity.name}"

        val reading = DivinationReading<OracleSymbol>(
            system = DivinationSystem.CONCHYOMANCY,
            spread = spread,
            allowReversals = true,
            drawnSymbols = allItems,
            slotInterpretations = allItems.map { drawn ->
                SymbolSlotInterpretation(
                    drawnSymbol = drawn,
                    orientationContextKey = if (drawn.isReversed) "COWRIE_CLOSED" else "COWRIE_OPEN",
                    modulatedRoleKey = primary.name
                )
            },
            synthesis = ReadingSynthesis(
                archetypeTitleKey = "CONCHY_ARCHETYPE_OBI_${primary.name}",
                dominantGroupKey = dominantKey,
                fluidityLevel = fluidity,
                narrativeKey = narrativeKey,
                synergyKey = confirmation?.let { "${primary.name}+${it.name}" },
                focusSymbolId = primary.id,
                adviceSymbolId = confirmation?.id ?: primary.id
            )
        )

        return ConchyomancyEvaluation(
            spread = spread,
            reading = reading,
            openCount = totalOpen,
            closedCount = totalClosed,
            polarity = matPolarity,
            obiPrimary = primary,
            obiConfirmation = confirmation,
            obiNeedsConfirmation = primary.needsConfirmation && confirmation == null,
            obiConfirmedPolarity = effectivePolarity,
            primaryMatOutcome = firstOutcome,
            secondaryMatOutcome = confirmationOutcome,
            adviceKey = adviceKey
        )
    }

    fun evaluateCrossEight(
        cowries: List<CastObjectItem<CowrieToken>>,
        entropySnapshot: fr.antoinehory.divination.domain.model.EntropySnapshot
    ): ConchyomancyEvaluation {
        val spread = ConchyomancySpreadType.CONCHY_CROSS_EIGHT
        val openCount = cowries.count { !it.isFaceDown }
        val closedCount = cowries.size - openCount

        val axes = CrossAxisRole.entries.map { role ->
            val slice = role.slotRange.mapNotNull { cowries.getOrNull(it) }
            val axisOpen = slice.count { !it.isFaceDown }
            val axisClosed = slice.size - axisOpen
            val axisPol = when {
                axisOpen > axisClosed -> ConchyMatPolarity.IRE
                axisClosed > axisOpen -> ConchyMatPolarity.OSOGBO
                else -> ConchyMatPolarity.BALANCED
            }
            CrossAxisBreakdown(
                role = role,
                openCount = axisOpen,
                closedCount = axisClosed,
                polarity = axisPol
            )
        }

        val polarity = when {
            openCount >= 5 -> ConchyMatPolarity.IRE
            openCount <= 3 -> ConchyMatPolarity.OSOGBO
            else -> ConchyMatPolarity.BALANCED
        }
        val fluidity = when (polarity) {
            ConchyMatPolarity.IRE -> FluidityLevel.FLOWING
            ConchyMatPolarity.BALANCED -> FluidityLevel.BALANCED
            ConchyMatPolarity.OSOGBO -> FluidityLevel.CHALLENGING
        }

        val drawnSymbols = cowries.mapIndexed { idx, item ->
            DrawnSymbol<OracleSymbol>(
                symbol = item.symbol,
                slot = spread.slots[idx.coerceAtMost(spread.slots.lastIndex)],
                isReversed = item.isFaceDown,
                drawOrder = idx,
                entropySnapshot = entropySnapshot,
                spatialX = item.x,
                spatialY = item.y,
                spatialZone = item.zone.name,
                spatialAngleDeg = item.angleDeg,
                spatialLayerIndex = item.layerIndex
            )
        }

        val narrativeKey = when (polarity) {
            ConchyMatPolarity.IRE -> "CONCHY_NARRATIVE_CROSS_IRE"
            ConchyMatPolarity.BALANCED -> "CONCHY_NARRATIVE_CROSS_BALANCED"
            ConchyMatPolarity.OSOGBO -> "CONCHY_NARRATIVE_CROSS_OSOGBO"
        }
        val adviceKey = when (polarity) {
            ConchyMatPolarity.IRE -> "CONCHY_ADVICE_IRE"
            ConchyMatPolarity.BALANCED -> "CONCHY_ADVICE_BALANCED"
            ConchyMatPolarity.OSOGBO -> "CONCHY_ADVICE_OSOGBO"
        }

        val reading = DivinationReading<OracleSymbol>(
            system = DivinationSystem.CONCHYOMANCY,
            spread = spread,
            allowReversals = true,
            drawnSymbols = drawnSymbols,
            slotInterpretations = drawnSymbols.map { drawn ->
                SymbolSlotInterpretation(
                    drawnSymbol = drawn,
                    orientationContextKey = if (drawn.isReversed) "COWRIE_CLOSED" else "COWRIE_OPEN",
                    modulatedRoleKey = drawn.slot.role.name
                )
            },
            synthesis = ReadingSynthesis(
                archetypeTitleKey = "CONCHY_ARCHETYPE_CROSS_${polarity.name}",
                dominantGroupKey = "CROSS_$openCount",
                fluidityLevel = fluidity,
                narrativeKey = narrativeKey,
                synergyKey = axes.firstOrNull { it.polarity == ConchyMatPolarity.IRE }?.role?.name,
                focusSymbolId = "CROSS_$openCount",
                adviceSymbolId = "CROSS_$openCount"
            )
        )

        return ConchyomancyEvaluation(
            spread = spread,
            reading = reading,
            openCount = openCount,
            closedCount = closedCount,
            polarity = polarity,
            crossAxes = axes,
            adviceKey = adviceKey
        )
    }

    fun evaluateOduSixteen(
        primaryOutcome: CastMatOutcome<CowrieToken>,
        secondaryOutcome: CastMatOutcome<CowrieToken>? = null
    ): ConchyomancyEvaluation {
        val spread = ConchyomancySpreadType.CONCHY_ODU_SIXTEEN
        val primaryOpen = primaryOutcome.items.count { !it.isFaceDown }
        val odu1 = OduSign.fromOpenCount(primaryOpen)

        val secondaryOpen = secondaryOutcome?.items?.count { !it.isFaceDown }
        val odu2 = secondaryOpen?.let { OduSign.fromOpenCount(it) }

        val doublePathNumber = if (odu2 != null) {
            val firstIdx = (odu1.openCount - 1).coerceIn(0, 15)
            val secondIdx = (odu2.openCount - 1).coerceIn(0, 15)
            firstIdx * 16 + secondIdx + 1
        } else {
            null
        }

        val insideItems = primaryOutcome.items.filter { it.zone == MatZone.HEART }
        val outsideItems = primaryOutcome.items.filter { it.zone != MatZone.HEART }
        val insideOpen = insideItems.count { !it.isFaceDown }
        val insideClosed = insideItems.size - insideOpen
        val outsideOpen = outsideItems.count { !it.isFaceDown }
        val outsideClosed = outsideItems.size - outsideOpen

        val ireClusters = primaryOutcome.clusters.filter { cluster ->
            cluster.items.count { !it.isFaceDown } >= 3
        }
        val osogboClusters = primaryOutcome.clusters.filter { cluster ->
            cluster.items.count { it.isFaceDown } >= 3
        }

        val totalOpen = primaryOpen + (secondaryOpen ?: 0)
        val totalItems = primaryOutcome.items.size + (secondaryOutcome?.items?.size ?: 0)
        val totalClosed = totalItems - totalOpen

        val polarity = when {
            ireClusters.size > osogboClusters.size -> ConchyMatPolarity.IRE
            osogboClusters.size > ireClusters.size -> ConchyMatPolarity.OSOGBO
            odu1.isFavorable && primaryOpen >= 8 -> ConchyMatPolarity.IRE
            !odu1.isFavorable && primaryOpen <= 7 -> ConchyMatPolarity.OSOGBO
            else -> ConchyMatPolarity.BALANCED
        }

        val fluidity = when {
            polarity == ConchyMatPolarity.IRE && (odu2 == null || odu2.isFavorable) -> FluidityLevel.FLOWING
            polarity == ConchyMatPolarity.OSOGBO || (!odu1.isFavorable && odu2?.isFavorable == false) ->
                FluidityLevel.CHALLENGING
            else -> FluidityLevel.BALANCED
        }

        val allDrawn = buildList {
            primaryOutcome.items.forEachIndexed { idx, item ->
                add(
                    DrawnSymbol<OracleSymbol>(
                        symbol = item.symbol,
                        slot = spread.slots[idx.coerceAtMost(spread.slots.lastIndex)],
                        isReversed = item.isFaceDown,
                        drawOrder = idx,
                        entropySnapshot = primaryOutcome.entropySnapshot,
                        spatialX = item.x,
                        spatialY = item.y,
                        spatialZone = item.zone.name,
                        spatialAngleDeg = item.angleDeg,
                        spatialLayerIndex = item.layerIndex
                    )
                )
            }
            secondaryOutcome?.items?.forEachIndexed { idx, item ->
                add(
                    DrawnSymbol<OracleSymbol>(
                        symbol = item.symbol,
                        slot = SpreadSlot(
                            index = 16 + idx,
                            role = spread.slots[idx.coerceAtMost(spread.slots.lastIndex)].role,
                            titleResKey = "conchy_slot_odu_secondary_title",
                            descriptionResKey = "conchy_slot_odu_secondary_desc"
                        ),
                        isReversed = item.isFaceDown,
                        drawOrder = 16 + idx,
                        entropySnapshot = secondaryOutcome.entropySnapshot,
                        spatialX = item.x,
                        spatialY = item.y,
                        spatialZone = item.zone.name,
                        spatialAngleDeg = item.angleDeg,
                        spatialLayerIndex = item.layerIndex
                    )
                )
            }
        }

        val dominantKey = if (odu2 != null) {
            "ODU_${odu1.name}_${odu2.name}"
        } else {
            "ODU_${odu1.name}"
        }
        val narrativeKey = when {
            odu2 != null -> "CONCHY_NARRATIVE_ODU_DOUBLE_${polarity.name}"
            ireClusters.isNotEmpty() -> "CONCHY_NARRATIVE_ODU_IRE_CLUSTER"
            osogboClusters.isNotEmpty() -> "CONCHY_NARRATIVE_ODU_OSOGBO_CLUSTER"
            else -> "CONCHY_NARRATIVE_ODU_${polarity.name}"
        }
        val adviceKey = when (polarity) {
            ConchyMatPolarity.IRE -> "CONCHY_ADVICE_IRE"
            ConchyMatPolarity.BALANCED -> "CONCHY_ADVICE_BALANCED"
            ConchyMatPolarity.OSOGBO -> "CONCHY_ADVICE_OSOGBO"
        }

        val reading = DivinationReading<OracleSymbol>(
            system = DivinationSystem.CONCHYOMANCY,
            spread = spread,
            allowReversals = true,
            drawnSymbols = allDrawn,
            slotInterpretations = allDrawn.map { drawn ->
                SymbolSlotInterpretation(
                    drawnSymbol = drawn,
                    orientationContextKey = if (drawn.isReversed) "COWRIE_CLOSED" else "COWRIE_OPEN",
                    modulatedRoleKey = drawn.spatialZone ?: MatZone.ACTIVE.name
                )
            },
            synthesis = ReadingSynthesis(
                archetypeTitleKey = "CONCHY_ARCHETYPE_ODU_${odu1.name}",
                dominantGroupKey = dominantKey,
                fluidityLevel = fluidity,
                narrativeKey = narrativeKey,
                synergyKey = odu2?.let { "${odu1.name}+${it.name}" },
                focusSymbolId = odu1.id,
                adviceSymbolId = odu2?.id ?: odu1.id
            )
        )

        return ConchyomancyEvaluation(
            spread = spread,
            reading = reading,
            openCount = totalOpen,
            closedCount = totalClosed,
            polarity = polarity,
            oduPrimary = odu1,
            oduSecondary = odu2,
            doublePathNumber = doublePathNumber,
            primaryMatOutcome = primaryOutcome,
            secondaryMatOutcome = secondaryOutcome,
            insideCircleOpen = insideOpen,
            insideCircleClosed = insideClosed,
            outsideCircleOpen = outsideOpen,
            outsideCircleClosed = outsideClosed,
            ireClusters = ireClusters,
            osogboClusters = osogboClusters,
            adviceKey = adviceKey
        )
    }

    fun evaluateShellPick(
        drawnShells: List<DrawnSymbol<ShellSymbol>>
    ): ConchyomancyEvaluation {
        val spread = ConchyomancySpreadType.CONCHY_SHELL_PICK
        require(drawnShells.isNotEmpty()) { "At least one shell must be drawn." }

        val elementCounts = ConchyElement.entries.associateWith { el ->
            drawnShells.count { it.symbol.element == el }
        }
        val dominantElement = elementCounts.maxByOrNull { it.value }?.key
            ?: drawnShells.first().symbol.element
        val lastShell = drawnShells.last().symbol

        val genericDrawn = drawnShells.map { ds ->
            DrawnSymbol<OracleSymbol>(
                symbol = ds.symbol,
                slot = ds.slot,
                isReversed = false,
                drawOrder = ds.drawOrder,
                entropySnapshot = ds.entropySnapshot
            )
        }

        val reading = DivinationReading<OracleSymbol>(
            system = DivinationSystem.CONCHYOMANCY,
            spread = spread,
            allowReversals = false,
            drawnSymbols = genericDrawn,
            slotInterpretations = genericDrawn.map { drawn ->
                SymbolSlotInterpretation(
                    drawnSymbol = drawn,
                    orientationContextKey = "SHELL_UPRIGHT",
                    modulatedRoleKey = drawn.slot.role.name
                )
            },
            synthesis = ReadingSynthesis(
                archetypeTitleKey = "CONCHY_ARCHETYPE_SHELL_${dominantElement.name}",
                dominantGroupKey = "SHELL_${lastShell.id}",
                fluidityLevel = FluidityLevel.FLOWING,
                narrativeKey = "CONCHY_NARRATIVE_SHELLS",
                synergyKey = if (drawnShells.size >= 2) {
                    "${drawnShells.first().symbol.id}+${lastShell.id}"
                } else {
                    null
                },
                focusSymbolId = drawnShells.first().symbol.id,
                adviceSymbolId = lastShell.id
            )
        )

        return ConchyomancyEvaluation(
            spread = spread,
            reading = reading,
            openCount = drawnShells.size,
            closedCount = 0,
            polarity = ConchyMatPolarity.IRE,
            adviceKey = "CONCHY_ADVICE_SHELL_${lastShell.name}"
        )
    }

    private fun resolveObiPolarity(
        primary: ObiFigure,
        confirmation: ObiFigure?
    ): ObiAnswerPolarity {
        if (confirmation == null) return primary.polarity
        return when (primary) {
            ObiFigure.ALAFIA -> when (confirmation) {
                ObiFigure.ALAFIA, ObiFigure.EYEIFE -> ObiAnswerPolarity.YES_BRIGHT
                ObiFigure.ETAWA -> ObiAnswerPolarity.YES_NUANCED
                ObiFigure.OKANA, ObiFigure.OYEKUN -> ObiAnswerPolarity.NO_WARNING
            }
            ObiFigure.ETAWA -> when (confirmation) {
                ObiFigure.ALAFIA, ObiFigure.EYEIFE, ObiFigure.ETAWA -> ObiAnswerPolarity.YES_FIRM
                ObiFigure.OKANA, ObiFigure.OYEKUN -> ObiAnswerPolarity.NO_WARNING
            }
            else -> primary.polarity
        }
    }
}
