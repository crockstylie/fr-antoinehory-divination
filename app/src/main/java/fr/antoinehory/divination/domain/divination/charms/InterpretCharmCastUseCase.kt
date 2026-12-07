package fr.antoinehory.divination.domain.divination.charms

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
import javax.inject.Inject
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/**
 * Spatial & relational insights produced by [InterpretCharmCastUseCase].
 */
sealed interface CharmInsight {
    data class OverlapDominance(
        val topCharm: CharmSymbol,
        val bottomCharm: CharmSymbol,
        val isTopFaceDown: Boolean
    ) : CharmInsight

    data class DirectionalPointer(
        val sourceCharm: CharmSymbol,
        val targetCharm: CharmSymbol,
        val targetZone: CharmMatZone,
        val distance: Float
    ) : CharmInsight

    data class TightCluster(
        val first: CharmSymbol,
        val second: CharmSymbol,
        val distance: Float,
        val clusterSize: Int
    ) : CharmInsight
}

/**
 * Placed charm enriched with its [CharmSpreadType]-specific [CharmMatZone] and distance to anchor.
 */
data class PlacedCharmItem(
    val item: CastObjectItem<CharmSymbol>,
    val charmZone: CharmMatZone,
    val distanceToAnchor: Float
)

/**
 * Complete Charm Casting evaluation wrapping the transversal [DivinationReading]
 * alongside spatial metrics (Signifier anchor, dominant charms, directional cones,
 * overlap dominance, clusters, zone density, and challenge/resource balance).
 */
data class CharmCastEvaluation(
    val spread: CharmSpreadType,
    val reading: DivinationReading<CharmSymbol>,
    val matOutcome: CastMatOutcome<CharmSymbol>?,
    val placedItems: List<PlacedCharmItem>,
    val dominantCharms: List<CharmSymbol>,
    val dominantElement: CharmElement,
    val elementCounts: Map<CharmElement, Int>,
    val zoneCounts: Map<CharmMatZone, Int>,
    val mostPopulatedZone: CharmMatZone?,
    val emptyZones: List<CharmMatZone>,
    val tightestCluster: MatCluster<CharmSymbol>?,
    val overlapInsights: List<CharmInsight.OverlapDominance>,
    val directionalInsights: List<CharmInsight.DirectionalPointer>,
    val insights: List<CharmInsight>,
    val challengeCount: Int,
    val resourceCount: Int,
    val faceDownCount: Int,
    val outsideCount: Int
)

/**
 * Pure Kotlin interpreter for all 7 Charm Casting modes (`CHARM_CASTING_TIRAGES_ET_SYNTHESE.md`).
 * Zero `android.*` imports.
 */
class InterpretCharmCastUseCase @Inject constructor() {

    fun evaluateMatCast(
        spread: CharmSpreadType,
        matOutcome: CastMatOutcome<CharmSymbol>,
        allowFaceDown: Boolean
    ): CharmCastEvaluation {
        val matType = requireNotNull(spread.matType) {
            "Expected spatial CharmSpreadType, got ${spread.name}"
        }

        val signifierItem = matOutcome.items.firstOrNull { it.symbol.isSignifier }
        val anchorX = signifierItem?.x ?: 0f
        val anchorY = signifierItem?.y ?: 0f

        val rawPlaced = matOutcome.items.map { item ->
            val zone = CharmMatZone.classify(matType, item.x, item.y)
            val distAnchor = hypot(item.x - anchorX, item.y - anchorY)
            PlacedCharmItem(
                item = item,
                charmZone = zone,
                distanceToAnchor = distAnchor
            )
        }

        // Order Signifier first when present, then closest non-Signifier charms to the anchor.
        val sortedPlaced = rawPlaced.sortedWith(
            compareBy<PlacedCharmItem> { if (it.item.symbol.isSignifier) 0 else 1 }
                .thenBy { it.distanceToAnchor }
                .thenBy { it.item.symbol.order }
        )

        val dominantCharms = sortedPlaced
            .filterNot { it.item.symbol.isSignifier }
            .take(2)
            .map { it.item.symbol }

        val drawnSymbols = sortedPlaced.mapIndexed { index, placed ->
            val slot = spread.slots[index.coerceAtMost(spread.slots.lastIndex)]
            val item = placed.item
            DrawnSymbol(
                symbol = item.symbol,
                slot = slot,
                isReversed = item.isFaceDown,
                drawOrder = index,
                entropySnapshot = matOutcome.entropySnapshot,
                spatialX = item.x,
                spatialY = item.y,
                spatialZone = placed.charmZone.name,
                spatialAngleDeg = item.angleDeg,
                spatialLayerIndex = item.layerIndex
            )
        }

        val overlapInsights = matOutcome.overlaps.map { pair ->
            val (top, bottom) = if (pair.first.layerIndex >= pair.second.layerIndex) {
                pair.first to pair.second
            } else {
                pair.second to pair.first
            }
            CharmInsight.OverlapDominance(
                topCharm = top.symbol,
                bottomCharm = bottom.symbol,
                isTopFaceDown = top.isFaceDown
            )
        }

        val zoneBySymbolId = sortedPlaced.associate { it.item.symbol.id to it.charmZone }
        val directionalInsights = computeDirectionalInsights(
            items = matOutcome.items,
            zoneBySymbolId = zoneBySymbolId
        )

        val tightestCluster = matOutcome.clusters.minByOrNull { it.minPairDistance }
        val clusterInsight = tightestCluster?.let { cluster ->
            CharmInsight.TightCluster(
                first = cluster.closestPair.first.symbol,
                second = cluster.closestPair.second.symbol,
                distance = cluster.minPairDistance,
                clusterSize = cluster.items.size
            )
        }

        val insights = buildList {
            addAll(overlapInsights)
            addAll(directionalInsights)
            if (clusterInsight != null) add(clusterInsight)
        }

        val allZones = CharmMatZone.zonesForMat(matType)
        val zoneCounts = allZones.associateWith { zone ->
            sortedPlaced.count { it.charmZone == zone }
        }
        val activeZones = allZones.filterNot { it == CharmMatZone.OUTSIDE }
        val mostPopulatedZone = activeZones
            .filter { (zoneCounts[it] ?: 0) > 0 }
            .maxWithOrNull(compareBy<CharmMatZone> { zoneCounts[it] ?: 0 }.thenBy { it.weight })
        val emptyZones = activeZones.filter { (zoneCounts[it] ?: 0) == 0 }

        val challengeCount = sortedPlaced.count { it.item.symbol.isChallenge }
        val resourceCount = sortedPlaced.count { !it.item.symbol.isChallenge && !it.item.symbol.isSignifier }
        val faceDownCount = sortedPlaced.count { it.item.isFaceDown }
        val outsideCount = zoneCounts[CharmMatZone.OUTSIDE] ?: 0

        val elementCounts = CharmElement.entries.associateWith { element ->
            sortedPlaced.count { it.item.symbol.primaryElement == element }
        }
        val dominantElement = computeWeightedDominantElement(sortedPlaced)

        val fluidity = computeSpatialFluidity(
            sortedPlaced = sortedPlaced,
            challengeCount = challengeCount,
            faceDownCount = faceDownCount,
            outsideCount = outsideCount
        )

        val focusId = dominantCharms.firstOrNull()?.id ?: sortedPlaced.first().item.symbol.id
        val adviceId = directionalInsights.firstOrNull()?.targetCharm?.id
            ?: dominantCharms.getOrNull(1)?.id
            ?: sortedPlaced.last().item.symbol.id

        val slotInterpretations = drawnSymbols.map { drawn ->
            SymbolSlotInterpretation(
                drawnSymbol = drawn,
                orientationContextKey = if (drawn.isReversed) "CHARM_FACE_DOWN" else "CHARM_FACE_UP",
                modulatedRoleKey = drawn.spatialZone ?: CharmMatZone.SELF_ACTIVE.name
            )
        }

        val narrativeKey = when {
            outsideCount > sortedPlaced.size / 2 -> "CHARM_NARRATIVE_OUTSIDE_DISPERSION"
            overlapInsights.isNotEmpty() && challengeCount <= 2 -> "CHARM_NARRATIVE_OVERLAP_SYNERGY"
            directionalInsights.isNotEmpty() && fluidity == FluidityLevel.FLOWING -> "CHARM_NARRATIVE_DIRECTIONAL_FLOW"
            challengeCount >= 3 || faceDownCount >= 3 -> "CHARM_NARRATIVE_CHALLENGING_SHIFT"
            fluidity == FluidityLevel.FLOWING -> "CHARM_NARRATIVE_FLOWING"
            fluidity == FluidityLevel.CHALLENGING -> "CHARM_NARRATIVE_CHALLENGING"
            else -> "CHARM_NARRATIVE_BALANCED"
        }

        val synthesis = ReadingSynthesis(
            archetypeTitleKey = "CHARM_ARCHETYPE_${dominantElement.name}",
            dominantGroupKey = dominantElement.name,
            fluidityLevel = fluidity,
            narrativeKey = narrativeKey,
            synergyKey = clusterInsight?.let { "${it.first.id}+${it.second.id}" }
                ?: directionalInsights.firstOrNull()?.let { "${it.sourceCharm.id}->${it.targetCharm.id}" },
            focusSymbolId = focusId,
            adviceSymbolId = adviceId
        )

        val reading = DivinationReading(
            system = DivinationSystem.CHARM_CASTING,
            spread = spread,
            allowReversals = allowFaceDown,
            drawnSymbols = drawnSymbols,
            slotInterpretations = slotInterpretations,
            synthesis = synthesis
        )

        return CharmCastEvaluation(
            spread = spread,
            reading = reading,
            matOutcome = matOutcome,
            placedItems = sortedPlaced,
            dominantCharms = dominantCharms,
            dominantElement = dominantElement,
            elementCounts = elementCounts,
            zoneCounts = zoneCounts,
            mostPopulatedZone = mostPopulatedZone,
            emptyZones = emptyZones,
            tightestCluster = tightestCluster,
            overlapInsights = overlapInsights,
            directionalInsights = directionalInsights,
            insights = insights,
            challengeCount = challengeCount,
            resourceCount = resourceCount,
            faceDownCount = faceDownCount,
            outsideCount = outsideCount
        )
    }

    fun evaluateBagDraw(
        spread: CharmSpreadType,
        allowFaceDown: Boolean,
        drawnSymbols: List<DrawnSymbol<CharmSymbol>>
    ): CharmCastEvaluation {
        require(!spread.isSpatialCast) { "Expected sequential bag spread, got ${spread.name}" }
        require(drawnSymbols.isNotEmpty()) { "At least one drawn charm is required." }

        val elementCounts = CharmElement.entries.associateWith { element ->
            drawnSymbols.count { it.symbol.primaryElement == element }
        }
        val dominantElement = elementCounts.maxByOrNull { it.value }?.key
            ?: drawnSymbols.first().symbol.primaryElement

        val challengeCount = drawnSymbols.count { it.symbol.isChallenge }
        val resourceCount = drawnSymbols.count { !it.symbol.isChallenge && !it.symbol.isSignifier }
        val faceDownCount = drawnSymbols.count { it.isReversed }

        val fluidity = when {
            challengeCount == 0 && faceDownCount <= 1 -> FluidityLevel.FLOWING
            challengeCount >= 2 || faceDownCount >= (drawnSymbols.size / 2 + 1) -> FluidityLevel.CHALLENGING
            else -> FluidityLevel.BALANCED
        }

        val slotInterpretations = drawnSymbols.map { drawn ->
            SymbolSlotInterpretation(
                drawnSymbol = drawn,
                orientationContextKey = if (drawn.isReversed) "CHARM_FACE_DOWN" else "CHARM_FACE_UP",
                modulatedRoleKey = drawn.slot.role.name
            )
        }

        val dominantCharms = drawnSymbols
            .filterNot { it.symbol.isSignifier }
            .take(2)
            .map { it.symbol }
            .ifEmpty { drawnSymbols.take(2).map { it.symbol } }

        val focusId = drawnSymbols.first().symbol.id
        val adviceId = drawnSymbols.lastOrNull { it.slot.role == SlotCategory.RESOURCE_OR_ADVICE }?.symbol?.id
            ?: drawnSymbols.last().symbol.id

        val narrativeKey = when (fluidity) {
            FluidityLevel.FLOWING -> "CHARM_NARRATIVE_BAG_FLOWING"
            FluidityLevel.CHALLENGING -> "CHARM_NARRATIVE_BAG_CHALLENGING"
            FluidityLevel.BALANCED -> "CHARM_NARRATIVE_BAG_BALANCED"
        }

        val synthesis = ReadingSynthesis(
            archetypeTitleKey = "CHARM_ARCHETYPE_${dominantElement.name}",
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
            system = DivinationSystem.CHARM_CASTING,
            spread = spread,
            allowReversals = allowFaceDown,
            drawnSymbols = drawnSymbols,
            slotInterpretations = slotInterpretations,
            synthesis = synthesis
        )

        return CharmCastEvaluation(
            spread = spread,
            reading = reading,
            matOutcome = null,
            placedItems = emptyList(),
            dominantCharms = dominantCharms,
            dominantElement = dominantElement,
            elementCounts = elementCounts,
            zoneCounts = emptyMap(),
            mostPopulatedZone = null,
            emptyZones = emptyList(),
            tightestCluster = null,
            overlapInsights = emptyList(),
            directionalInsights = emptyList(),
            insights = emptyList(),
            challengeCount = challengeCount,
            resourceCount = resourceCount,
            faceDownCount = faceDownCount,
            outsideCount = 0
        )
    }

    /**
     * Detects the closest target charm within a `±30°` cone along each directional charm's
     * orientation vector `(sin(angleRad), -cos(angleRad))` matching Compose `rotationZ = angleDeg`
     * where base icons point UP (`0°`).
     */
    internal fun computeDirectionalInsights(
        items: List<CastObjectItem<CharmSymbol>>,
        zoneBySymbolId: Map<String, CharmMatZone>
    ): List<CharmInsight.DirectionalPointer> {
        val insights = mutableListOf<CharmInsight.DirectionalPointer>()
        for (source in items) {
            if (!source.symbol.isDirectional) continue
            val rad = source.angleDeg * (PI.toFloat() / 180f)
            val dirX = sin(rad)
            val dirY = -cos(rad)

            var bestTarget: CastObjectItem<CharmSymbol>? = null
            var bestDist = Float.MAX_VALUE

            for (candidate in items) {
                if (candidate.symbol == source.symbol) continue
                val dx = candidate.x - source.x
                val dy = candidate.y - source.y
                val dist = hypot(dx, dy)
                if (dist <= 0.001f) continue
                val dot = (dx * dirX + dy * dirY) / dist
                if (dot >= COS_30_DEG && dist < bestDist) {
                    bestDist = dist
                    bestTarget = candidate
                }
            }

            if (bestTarget != null) {
                insights.add(
                    CharmInsight.DirectionalPointer(
                        sourceCharm = source.symbol,
                        targetCharm = bestTarget.symbol,
                        targetZone = zoneBySymbolId[bestTarget.symbol.id] ?: CharmMatZone.SELF_ACTIVE,
                        distance = bestDist
                    )
                )
            }
        }
        return insights
    }

    private fun computeWeightedDominantElement(placed: List<PlacedCharmItem>): CharmElement {
        val weights = mutableMapOf(
            CharmElement.FIRE to 0f,
            CharmElement.EARTH to 0f,
            CharmElement.AIR to 0f,
            CharmElement.WATER to 0f
        )
        placed.forEach { entry ->
            val w = (entry.charmZone.weight + if (!entry.item.isFaceDown) 1 else 0).toFloat()
            val el = entry.item.symbol.primaryElement
            weights[el] = (weights[el] ?: 0f) + w
        }
        return weights.maxByOrNull { it.value }?.key
            ?: placed.firstOrNull()?.item?.symbol?.primaryElement
            ?: CharmElement.FIRE
    }

    private fun computeSpatialFluidity(
        sortedPlaced: List<PlacedCharmItem>,
        challengeCount: Int,
        faceDownCount: Int,
        outsideCount: Int
    ): FluidityLevel {
        var score = 0f
        sortedPlaced.forEach { entry ->
            val w = entry.charmZone.weight.coerceAtLeast(1).toFloat()
            when {
                entry.item.symbol.isSignifier -> Unit
                entry.item.symbol.isChallenge -> score -= w * 0.95f
                entry.item.isFaceDown -> score -= w * 0.45f
                else -> score += w * 0.65f
            }
        }
        score -= outsideCount * 0.4f
        if (challengeCount == 0 && faceDownCount <= 1) score += 1.2f

        return when {
            score >= 3.2f -> FluidityLevel.FLOWING
            score <= -0.5f -> FluidityLevel.CHALLENGING
            else -> FluidityLevel.BALANCED
        }
    }

    companion object {
        const val CATEGORY_DIRECTIONAL_TAG = "CHARM_DIRECTIONAL"
        private const val COS_30_DEG = 0.8660254f
    }
}
