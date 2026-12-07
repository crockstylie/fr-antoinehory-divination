package fr.antoinehory.divination.domain.divination.lithomancy

import fr.antoinehory.divination.domain.divination.model.DivinationReading
import fr.antoinehory.divination.domain.divination.model.DivinationSystem
import fr.antoinehory.divination.domain.divination.model.DrawnSymbol
import fr.antoinehory.divination.domain.divination.model.FluidityLevel
import fr.antoinehory.divination.domain.divination.model.ReadingSynthesis
import fr.antoinehory.divination.domain.divination.model.SlotCategory
import fr.antoinehory.divination.domain.divination.model.SymbolSlotInterpretation
import fr.antoinehory.divination.domain.divination.spatial.CastMatOutcome
import fr.antoinehory.divination.domain.divination.spatial.CastObjectItem
import fr.antoinehory.divination.domain.divination.spatial.MatCluster
import fr.antoinehory.divination.domain.divination.spatial.MatZone
import javax.inject.Inject

/**
 * Verdict for the binary [LithomancySpreadType.YES_NO] cast comparing
 * Sun (`SUN_TIGER_EYE`) and Saturn (`SATURN_OBSIDIAN`) attraction to the center.
 */
enum class LithomancyYesNoVerdict {
    YES,
    NUANCED,
    NO
}

/**
 * Specific domain insights extracted during Lithomancy interpretation,
 * mapped cleanly to localized prose in the UI layer.
 */
sealed interface LithomancyInsight {
    data class TightCluster(
        val first: LithomancyStone,
        val second: LithomancyStone,
        val distance: Float
    ) : LithomancyInsight

    data class NewsWithNeighbor(
        val neighbor: LithomancyStone,
        val isPositiveNeighbor: Boolean
    ) : LithomancyInsight

    data class JupiterPlacement(val zone: MatZone) : LithomancyInsight
    data class SaturnPlacement(val zone: MatZone) : LithomancyInsight
}

/**
 * Rich Lithomancy evaluation wrapping the transversal [DivinationReading] alongside
 * spatial metrics (pivot stones, clusters, zone counts, weighted elements, Yes/No verdict).
 */
data class LithomancyEvaluation(
    val spread: LithomancySpreadType,
    val stoneSet: LithomancyStoneSet,
    val reading: DivinationReading<LithomancyStone>,
    val matOutcome: CastMatOutcome<LithomancyStone>?,
    val pivotStones: List<LithomancyStone>,
    val dominantElement: LithomancyElement,
    val elementWeights: Map<LithomancyElement, Float>,
    val zoneCounts: Map<MatZone, Int>,
    val tightestCluster: MatCluster<LithomancyStone>?,
    val insights: List<LithomancyInsight>,
    val yesNoVerdict: LithomancyYesNoVerdict? = null
)

/**
 * Pure Kotlin Lithomancy interpreter covering all 4 consultation modes:
 * - Spatial 13/18-stone mat cast (pivots, distance-weighted elements, clusters, News/Saturn/Jupiter rules)
 * - Sequential 3-stone pouch draw (Situation × Obstacle × Resource)
 * - Daily single stone
 * - Binary Sun vs Saturn Yes/No cast
 */
class InterpretLithomancyUseCase @Inject constructor() {

    fun evaluateMatCast(
        stoneSet: LithomancyStoneSet,
        matOutcome: CastMatOutcome<LithomancyStone>
    ): LithomancyEvaluation {
        val spread = LithomancySpreadType.CAST_MAT
        val sortedByCenter = matOutcome.items.sortedBy { it.radius }

        val drawnSymbols = sortedByCenter.mapIndexed { index, item ->
            val slot = spread.slots[index.coerceAtMost(spread.slots.lastIndex)]
            val isShadowZone = item.zone == MatZone.PERIPHERY || item.zone == MatZone.OUTSIDE
            DrawnSymbol(
                symbol = item.symbol,
                slot = slot,
                isReversed = isShadowZone,
                drawOrder = index,
                entropySnapshot = matOutcome.entropySnapshot,
                spatialX = item.x,
                spatialY = item.y,
                spatialZone = item.zone.name
            )
        }

        val zoneCounts = MatZone.entries.associateWith { zone ->
            sortedByCenter.count { it.zone == zone }
        }

        val innerPivots = sortedByCenter
            .filter { it.zone == MatZone.HEART || it.zone == MatZone.ACTIVE }
            .take(3)
            .map { it.symbol }
        val pivotStones = innerPivots.ifEmpty {
            sortedByCenter.take(3).map { it.symbol }
        }

        val weightedElements = computeWeightedElements(sortedByCenter)
        val dominantElement = weightedElements.maxByOrNull { it.value }?.key
            ?: pivotStones.firstOrNull()?.primaryElement
            ?: LithomancyElement.EARTH

        val activeClusters = matOutcome.clusters.filter { cluster ->
            cluster.items.any { it.zone == MatZone.HEART || it.zone == MatZone.ACTIVE }
        }
        val tightestCluster = (activeClusters.ifEmpty { matOutcome.clusters })
            .minByOrNull { it.minPairDistance }

        val insights = buildMatInsights(
            sortedByCenter = sortedByCenter,
            tightestCluster = tightestCluster
        )

        val fluidity = computeMatFluidity(sortedByCenter, tightestCluster)
        val focusId = pivotStones.first().id
        val adviceId = sortedByCenter
            .firstOrNull {
                it.symbol.id != focusId && (it.zone == MatZone.HEART || it.zone == MatZone.ACTIVE)
            }?.symbol?.id
            ?: pivotStones.lastOrNull()?.id
            ?: focusId

        val slotInterpretations = drawnSymbols.map { drawn ->
            SymbolSlotInterpretation(
                drawnSymbol = drawn,
                orientationContextKey = if (drawn.isReversed) "LITHOMANCY_SHADOW" else "LITHOMANCY_LIGHT",
                modulatedRoleKey = drawn.spatialZone ?: MatZone.ACTIVE.name
            )
        }

        val narrativeKey = when {
            (zoneCounts[MatZone.HEART] ?: 0) >= 3 -> "LITHOMANCY_NARRATIVE_HEART_CONCENTRATION"
            (zoneCounts[MatZone.OUTSIDE] ?: 0) > sortedByCenter.size / 2 -> "LITHOMANCY_NARRATIVE_OUTER_DISPERSAL"
            tightestCluster != null -> "LITHOMANCY_NARRATIVE_CLUSTER_SYNERGY"
            fluidity == FluidityLevel.FLOWING -> "LITHOMANCY_NARRATIVE_FLOWING"
            fluidity == FluidityLevel.CHALLENGING -> "LITHOMANCY_NARRATIVE_CHALLENGING"
            else -> "LITHOMANCY_NARRATIVE_BALANCED"
        }

        val synthesis = ReadingSynthesis(
            archetypeTitleKey = "LITHOMANCY_ARCHETYPE_${dominantElement.name}",
            dominantGroupKey = dominantElement.name,
            fluidityLevel = fluidity,
            narrativeKey = narrativeKey,
            synergyKey = tightestCluster?.let {
                "${it.closestPair.first.symbol.id}+${it.closestPair.second.symbol.id}"
            },
            focusSymbolId = focusId,
            adviceSymbolId = adviceId
        )

        val reading = DivinationReading(
            system = DivinationSystem.LITHOMANCY,
            spread = spread,
            allowReversals = false,
            drawnSymbols = drawnSymbols,
            slotInterpretations = slotInterpretations,
            synthesis = synthesis
        )

        return LithomancyEvaluation(
            spread = spread,
            stoneSet = stoneSet,
            reading = reading,
            matOutcome = matOutcome,
            pivotStones = pivotStones,
            dominantElement = dominantElement,
            elementWeights = weightedElements,
            zoneCounts = zoneCounts,
            tightestCluster = tightestCluster,
            insights = insights
        )
    }

    fun evaluateBagOrDaily(
        spread: LithomancySpreadType,
        stoneSet: LithomancyStoneSet,
        drawnSymbols: List<DrawnSymbol<LithomancyStone>>
    ): LithomancyEvaluation {
        require(spread == LithomancySpreadType.BAG_THREE || spread == LithomancySpreadType.DAILY_ONE) {
            "Expected BAG_THREE or DAILY_ONE spread."
        }
        require(drawnSymbols.isNotEmpty()) { "At least one drawn stone is required." }

        val elementWeights = mutableMapOf(
            LithomancyElement.FIRE to 0f,
            LithomancyElement.EARTH to 0f,
            LithomancyElement.AIR to 0f,
            LithomancyElement.WATER to 0f
        )
        drawnSymbols.forEach { drawn ->
            val slotWeight = when (drawn.slot.role) {
                SlotCategory.CONTEXT_OR_PRESENT -> 1.5f
                SlotCategory.RESOURCE_OR_ADVICE -> 1.2f
                SlotCategory.OBSTACLE_OR_CAUTION -> 0.9f
                else -> 1.0f
            }
            drawn.symbol.elementWeights().forEach { (el, w) ->
                elementWeights[el] = (elementWeights[el] ?: 0f) + (w * slotWeight)
            }
        }
        val dominantElement = elementWeights.maxByOrNull { it.value }?.key
            ?: drawnSymbols.first().symbol.primaryElement

        val challengingCount = drawnSymbols.count {
            it.slot.role == SlotCategory.OBSTACLE_OR_CAUTION ||
                it.symbol == LithomancyStone.SATURN_OBSIDIAN ||
                it.symbol == LithomancyStone.MARS_RED_JASPER
        }
        val harmoniousCount = drawnSymbols.count {
            it.symbol == LithomancyStone.SUN_TIGER_EYE ||
                it.symbol == LithomancyStone.JUPITER_AMETHYST ||
                it.symbol == LithomancyStone.VENUS_AVENTURINE ||
                it.symbol == LithomancyStone.LUCK_CITRINE ||
                it.symbol == LithomancyStone.LOVE_ROSE_QUARTZ
        }
        val fluidity = when {
            spread == LithomancySpreadType.DAILY_ONE -> when (drawnSymbols.first().symbol) {
                LithomancyStone.SATURN_OBSIDIAN, LithomancyStone.TOURMALINE_BLACK -> FluidityLevel.CHALLENGING
                LithomancyStone.SUN_TIGER_EYE, LithomancyStone.JUPITER_AMETHYST,
                LithomancyStone.LUCK_CITRINE, LithomancyStone.VENUS_AVENTURINE -> FluidityLevel.FLOWING
                else -> FluidityLevel.BALANCED
            }
            harmoniousCount > challengingCount -> FluidityLevel.FLOWING
            challengingCount > harmoniousCount &&
                drawnSymbols.any { it.symbol == LithomancyStone.SATURN_OBSIDIAN } -> FluidityLevel.CHALLENGING
            else -> FluidityLevel.BALANCED
        }

        val slotInterpretations = drawnSymbols.map { drawn ->
            val isObstacle = drawn.slot.role == SlotCategory.OBSTACLE_OR_CAUTION
            SymbolSlotInterpretation(
                drawnSymbol = drawn,
                orientationContextKey = if (isObstacle) "LITHOMANCY_SHADOW" else "LITHOMANCY_LIGHT",
                modulatedRoleKey = drawn.slot.role.name
            )
        }

        val focusId = drawnSymbols.first().symbol.id
        val adviceId = drawnSymbols.last().symbol.id
        val narrativeKey = when {
            spread == LithomancySpreadType.DAILY_ONE -> "LITHOMANCY_NARRATIVE_DAILY"
            fluidity == FluidityLevel.FLOWING -> "LITHOMANCY_NARRATIVE_BAG_FLOWING"
            fluidity == FluidityLevel.CHALLENGING -> "LITHOMANCY_NARRATIVE_BAG_CHALLENGING"
            else -> "LITHOMANCY_NARRATIVE_BAG_BALANCED"
        }

        val synthesis = ReadingSynthesis(
            archetypeTitleKey = "LITHOMANCY_ARCHETYPE_${dominantElement.name}",
            dominantGroupKey = dominantElement.name,
            fluidityLevel = fluidity,
            narrativeKey = narrativeKey,
            synergyKey = if (drawnSymbols.size >= 2) {
                "${drawnSymbols.first().symbol.id}+${drawnSymbols.last().symbol.id}"
            } else {
                null
            },
            focusSymbolId = focusId,
            adviceSymbolId = adviceId
        )

        val reading = DivinationReading(
            system = DivinationSystem.LITHOMANCY,
            spread = spread,
            allowReversals = false,
            drawnSymbols = drawnSymbols,
            slotInterpretations = slotInterpretations,
            synthesis = synthesis
        )

        return LithomancyEvaluation(
            spread = spread,
            stoneSet = stoneSet,
            reading = reading,
            matOutcome = null,
            pivotStones = drawnSymbols.map { it.symbol },
            dominantElement = dominantElement,
            elementWeights = elementWeights,
            zoneCounts = emptyMap(),
            tightestCluster = null,
            insights = emptyList()
        )
    }

    fun evaluateYesNoCast(
        stoneSet: LithomancyStoneSet,
        matOutcome: CastMatOutcome<LithomancyStone>
    ): LithomancyEvaluation {
        val spread = LithomancySpreadType.YES_NO
        val sunItem = matOutcome.items.firstOrNull { it.symbol == LithomancyStone.SUN_TIGER_EYE }
            ?: matOutcome.items.first()
        val saturnItem = matOutcome.items.firstOrNull { it.symbol == LithomancyStone.SATURN_OBSIDIAN }
            ?: matOutcome.items.last()

        val delta = saturnItem.radius - sunItem.radius
        val verdict = when {
            delta > YES_NO_THRESHOLD -> LithomancyYesNoVerdict.YES
            delta < -YES_NO_THRESHOLD -> LithomancyYesNoVerdict.NO
            else -> LithomancyYesNoVerdict.NUANCED
        }

        val drawnSun = DrawnSymbol(
            symbol = sunItem.symbol,
            slot = spread.slots[0],
            isReversed = sunItem.zone == MatZone.OUTSIDE,
            drawOrder = 0,
            entropySnapshot = matOutcome.entropySnapshot,
            spatialX = sunItem.x,
            spatialY = sunItem.y,
            spatialZone = sunItem.zone.name
        )
        val drawnSaturn = DrawnSymbol(
            symbol = saturnItem.symbol,
            slot = spread.slots[1],
            isReversed = saturnItem.zone == MatZone.HEART,
            drawOrder = 1,
            entropySnapshot = matOutcome.entropySnapshot,
            spatialX = saturnItem.x,
            spatialY = saturnItem.y,
            spatialZone = saturnItem.zone.name
        )
        val drawnSymbols = listOf(drawnSun, drawnSaturn)

        val fluidity = when (verdict) {
            LithomancyYesNoVerdict.YES -> FluidityLevel.FLOWING
            LithomancyYesNoVerdict.NUANCED -> FluidityLevel.BALANCED
            LithomancyYesNoVerdict.NO -> FluidityLevel.CHALLENGING
        }

        val weightedElements = computeWeightedElements(listOf(sunItem, saturnItem))
        val dominantElement = when (verdict) {
            LithomancyYesNoVerdict.YES -> LithomancyElement.FIRE
            LithomancyYesNoVerdict.NO -> LithomancyElement.EARTH
            LithomancyYesNoVerdict.NUANCED -> weightedElements.maxByOrNull { it.value }?.key ?: LithomancyElement.FIRE
        }

        val narrativeKey = when (verdict) {
            LithomancyYesNoVerdict.YES -> "LITHOMANCY_NARRATIVE_YES"
            LithomancyYesNoVerdict.NUANCED -> "LITHOMANCY_NARRATIVE_NUANCED"
            LithomancyYesNoVerdict.NO -> "LITHOMANCY_NARRATIVE_NO"
        }

        val pivot = if (sunItem.radius <= saturnItem.radius) {
            listOf(sunItem.symbol, saturnItem.symbol)
        } else {
            listOf(saturnItem.symbol, sunItem.symbol)
        }

        val slotInterpretations = drawnSymbols.map { drawn ->
            SymbolSlotInterpretation(
                drawnSymbol = drawn,
                orientationContextKey = if (drawn.isReversed) "LITHOMANCY_SHADOW" else "LITHOMANCY_LIGHT",
                modulatedRoleKey = drawn.spatialZone ?: MatZone.ACTIVE.name
            )
        }

        val reading = DivinationReading(
            system = DivinationSystem.LITHOMANCY,
            spread = spread,
            allowReversals = false,
            drawnSymbols = drawnSymbols,
            slotInterpretations = slotInterpretations,
            synthesis = ReadingSynthesis(
                archetypeTitleKey = "LITHOMANCY_ARCHETYPE_YESNO_${verdict.name}",
                dominantGroupKey = dominantElement.name,
                fluidityLevel = fluidity,
                narrativeKey = narrativeKey,
                synergyKey = matOutcome.clusters.firstOrNull()?.let { "SUN_SATURN_CLUSTER" },
                focusSymbolId = pivot.first().id,
                adviceSymbolId = LithomancyStone.SUN_TIGER_EYE.id
            )
        )

        val zoneCounts = MatZone.entries.associateWith { zone ->
            matOutcome.items.count { it.zone == zone }
        }

        return LithomancyEvaluation(
            spread = spread,
            stoneSet = stoneSet,
            reading = reading,
            matOutcome = matOutcome,
            pivotStones = pivot,
            dominantElement = dominantElement,
            elementWeights = weightedElements,
            zoneCounts = zoneCounts,
            tightestCluster = matOutcome.clusters.firstOrNull(),
            insights = buildList {
                add(LithomancyInsight.SaturnPlacement(saturnItem.zone))
                matOutcome.clusters.firstOrNull()?.let {
                    add(
                        LithomancyInsight.TightCluster(
                            first = it.closestPair.first.symbol,
                            second = it.closestPair.second.symbol,
                            distance = it.minPairDistance
                        )
                    )
                }
            },
            yesNoVerdict = verdict
        )
    }

    private fun computeWeightedElements(
        items: List<CastObjectItem<LithomancyStone>>
    ): Map<LithomancyElement, Float> {
        val scores = mutableMapOf(
            LithomancyElement.FIRE to 0f,
            LithomancyElement.EARTH to 0f,
            LithomancyElement.AIR to 0f,
            LithomancyElement.WATER to 0f
        )
        items.forEach { item ->
            val zoneWeight = item.zone.weight.toFloat()
            if (zoneWeight > 0f) {
                item.symbol.elementWeights().forEach { (element, elWeight) ->
                    scores[element] = (scores[element] ?: 0f) + (zoneWeight * elWeight)
                }
            }
        }
        if (scores.values.all { it == 0f }) {
            items.forEach { item ->
                item.symbol.elementWeights().forEach { (element, elWeight) ->
                    scores[element] = (scores[element] ?: 0f) + elWeight
                }
            }
        }
        return scores
    }

    private fun buildMatInsights(
        sortedByCenter: List<CastObjectItem<LithomancyStone>>,
        tightestCluster: MatCluster<LithomancyStone>?
    ): List<LithomancyInsight> {
        val insights = mutableListOf<LithomancyInsight>()

        tightestCluster?.let { cluster ->
            insights.add(
                LithomancyInsight.TightCluster(
                    first = cluster.closestPair.first.symbol,
                    second = cluster.closestPair.second.symbol,
                    distance = cluster.minPairDistance
                )
            )
        }

        val newsItem = sortedByCenter.firstOrNull { it.symbol == LithomancyStone.NEWS_UNAKITE }
        if (newsItem != null && sortedByCenter.size > 1) {
            val neighbor = sortedByCenter
                .filter { it.symbol != LithomancyStone.NEWS_UNAKITE }
                .minByOrNull { other ->
                    kotlin.math.hypot(newsItem.x - other.x, newsItem.y - other.y)
                }
            if (neighbor != null) {
                val positiveNeighbor = neighbor.symbol !in CHALLENGING_STONES
                insights.add(
                    LithomancyInsight.NewsWithNeighbor(
                        neighbor = neighbor.symbol,
                        isPositiveNeighbor = positiveNeighbor
                    )
                )
            }
        }

        sortedByCenter.firstOrNull { it.symbol == LithomancyStone.JUPITER_AMETHYST }?.let { jupiter ->
            if (jupiter.zone == MatZone.HEART || jupiter.zone == MatZone.OUTSIDE) {
                insights.add(LithomancyInsight.JupiterPlacement(jupiter.zone))
            }
        }

        sortedByCenter.firstOrNull { it.symbol == LithomancyStone.SATURN_OBSIDIAN }?.let { saturn ->
            if (saturn.zone == MatZone.HEART || saturn.zone == MatZone.OUTSIDE) {
                insights.add(LithomancyInsight.SaturnPlacement(saturn.zone))
            }
        }

        return insights
    }

    private fun computeMatFluidity(
        sortedByCenter: List<CastObjectItem<LithomancyStone>>,
        tightestCluster: MatCluster<LithomancyStone>?
    ): FluidityLevel {
        var score = 0f
        sortedByCenter.forEach { item ->
            val w = item.zone.weight.toFloat()
            when (item.symbol) {
                LithomancyStone.SUN_TIGER_EYE,
                LithomancyStone.JUPITER_AMETHYST,
                LithomancyStone.VENUS_AVENTURINE,
                LithomancyStone.LOVE_ROSE_QUARTZ,
                LithomancyStone.LUCK_CITRINE -> score += w
                LithomancyStone.SATURN_OBSIDIAN,
                LithomancyStone.MARS_RED_JASPER,
                LithomancyStone.TOURMALINE_BLACK -> score -= w * 0.9f
                else -> Unit
            }
        }
        val jupiterZone = sortedByCenter.firstOrNull { it.symbol == LithomancyStone.JUPITER_AMETHYST }?.zone
        val saturnZone = sortedByCenter.firstOrNull { it.symbol == LithomancyStone.SATURN_OBSIDIAN }?.zone
        if (jupiterZone == MatZone.HEART) score += 1.5f
        if (saturnZone == MatZone.HEART) score -= 1.5f
        if (tightestCluster != null &&
            tightestCluster.items.none { it.symbol in CHALLENGING_STONES }
        ) {
            score += 0.5f
        }
        return when {
            score >= 2.2f -> FluidityLevel.FLOWING
            score <= -1.2f -> FluidityLevel.CHALLENGING
            else -> FluidityLevel.BALANCED
        }
    }

    companion object {
        private const val YES_NO_THRESHOLD = 0.08f
        private val CHALLENGING_STONES = setOf(
            LithomancyStone.SATURN_OBSIDIAN,
            LithomancyStone.MARS_RED_JASPER,
            LithomancyStone.TOURMALINE_BLACK
        )
    }
}
