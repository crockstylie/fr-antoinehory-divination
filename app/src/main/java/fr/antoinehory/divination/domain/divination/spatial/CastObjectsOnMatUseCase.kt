package fr.antoinehory.divination.domain.divination.spatial

import fr.antoinehory.divination.domain.divination.model.OracleSymbol
import fr.antoinehory.divination.domain.model.EntropySnapshot
import javax.inject.Inject
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.pow
import kotlin.math.sin
import kotlin.random.Random

/**
 * Pure Kotlin spatial casting engine projecting [OracleSymbol] items onto a normalized 2D mat
 * with lightweight repulsion relaxation, zone classification, cluster detection, and overlap tracking.
 * Reusable across D3 (Lithomancy), D7 (Charm Casting), and D9 (Conchyomancy 16-cowrie mat).
 */
class CastObjectsOnMatUseCase @Inject constructor() {

    operator fun <T : OracleSymbol> invoke(
        objects: List<T>,
        random: Random,
        entropySnapshot: EntropySnapshot,
        config: MatZoneConfig = MatZoneConfig(),
        allowFaceDown: Boolean = false,
        allowPartialOverlap: Boolean = true,
        faceDownProbability: Float = 0.25f
    ): CastMatOutcome<T> {
        require(objects.isNotEmpty()) { "Cannot cast an empty list of objects onto the mat." }

        val count = objects.size
        val xs = FloatArray(count)
        val ys = FloatArray(count)
        val angles = FloatArray(count)
        val faceDowns = BooleanArray(count)
        val layerOrder = (0 until count).shuffled(random)

        for (i in 0 until count) {
            val theta = random.nextFloat() * (2f * PI.toFloat())
            val u = random.nextFloat().coerceIn(0.0001f, 1f)
            val r = (u.pow(config.centerGravity) * config.maxCoord * 1.02f)
                .coerceIn(0.03f, config.maxCoord)
            xs[i] = (r * cos(theta)).coerceIn(-config.maxCoord, config.maxCoord)
            ys[i] = (r * sin(theta)).coerceIn(-config.maxCoord, config.maxCoord)
            angles[i] = random.nextFloat() * 360f
            faceDowns[i] = allowFaceDown && random.nextFloat() < faceDownProbability
        }

        // Gentle deterministic relaxation so items remain distinct while still forming natural clusters.
        if (config.minSpacing > 0f && count > 1) {
            val minTarget = if (allowPartialOverlap) config.minSpacing * 0.85f else config.minSpacing
            repeat(3) {
                for (i in 0 until count) {
                    for (j in (i + 1) until count) {
                        val dx = xs[j] - xs[i]
                        val dy = ys[j] - ys[i]
                        val dist = hypot(dx, dy)
                        if (dist < minTarget) {
                            val nx: Float
                            val ny: Float
                            if (dist < 0.0005f) {
                                val fallbackAngle = ((i * 73 + j * 37) % 360) * (PI.toFloat() / 180f)
                                nx = cos(fallbackAngle)
                                ny = sin(fallbackAngle)
                            } else {
                                nx = dx / dist
                                ny = dy / dist
                            }
                            val push = (minTarget - dist) * 0.45f
                            xs[i] = (xs[i] - nx * push).coerceIn(-config.maxCoord, config.maxCoord)
                            ys[i] = (ys[i] - ny * push).coerceIn(-config.maxCoord, config.maxCoord)
                            xs[j] = (xs[j] + nx * push).coerceIn(-config.maxCoord, config.maxCoord)
                            ys[j] = (ys[j] + ny * push).coerceIn(-config.maxCoord, config.maxCoord)
                        }
                    }
                }
            }
        }

        val placed = objects.mapIndexed { index, symbol ->
            val x = xs[index]
            val y = ys[index]
            val r = hypot(x, y)
            CastObjectItem(
                symbol = symbol,
                x = x,
                y = y,
                radius = r,
                zone = classifyZone(r, config),
                angleDeg = angles[index],
                isFaceDown = faceDowns[index],
                layerIndex = layerOrder[index]
            )
        }

        return analyzePlacedItems(
            placedItems = placed,
            entropySnapshot = entropySnapshot,
            config = config
        )
    }

    /**
     * Computes zones, clusters, closest pair, and overlaps from already-placed items
     * (used both after casting and when replaying a persisted spatial reading).
     */
    fun <T : OracleSymbol> analyzePlacedItems(
        placedItems: List<CastObjectItem<T>>,
        entropySnapshot: EntropySnapshot,
        config: MatZoneConfig = MatZoneConfig()
    ): CastMatOutcome<T> {
        if (placedItems.isEmpty()) {
            return CastMatOutcome(
                items = emptyList(),
                clusters = emptyList(),
                closestPair = null,
                overlaps = emptyList(),
                entropySnapshot = entropySnapshot
            )
        }

        val normalizedItems = placedItems.map { item ->
            val r = hypot(item.x, item.y)
            item.copy(
                radius = r,
                zone = classifyZone(r, config),
                clusterId = null
            )
        }

        val n = normalizedItems.size
        val adjacency = Array(n) { mutableListOf<Int>() }
        var globalClosestPair: MatPairDistance<T>? = null
        val overlaps = mutableListOf<MatPairDistance<T>>()

        for (i in 0 until n) {
            for (j in (i + 1) until n) {
                val a = normalizedItems[i]
                val b = normalizedItems[j]
                val dist = hypot(a.x - b.x, a.y - b.y)
                val pair = MatPairDistance(a, b, dist)

                if (globalClosestPair == null || dist < globalClosestPair.distance) {
                    globalClosestPair = pair
                }
                if (dist < config.overlapDistance) {
                    overlaps.add(pair)
                }
                if (dist < config.clusterDistance) {
                    adjacency[i].add(j)
                    adjacency[j].add(i)
                }
            }
        }

        val visited = BooleanArray(n)
        val clusterIdByIndex = IntArray(n) { -1 }
        val rawClusters = mutableListOf<List<Int>>()

        for (start in 0 until n) {
            if (visited[start] || adjacency[start].isEmpty()) continue
            val queue = ArrayDeque<Int>()
            val component = mutableListOf<Int>()
            queue.add(start)
            visited[start] = true
            while (queue.isNotEmpty()) {
                val cur = queue.removeFirst()
                component.add(cur)
                for (next in adjacency[cur]) {
                    if (!visited[next]) {
                        visited[next] = true
                        queue.add(next)
                    }
                }
            }
            if (component.size >= 2) {
                rawClusters.add(component)
            }
        }

        // Order clusters by minimum distance to center so the most central cluster gets clusterId = 1.
        val sortedComponents = rawClusters.sortedBy { comp ->
            comp.minOf { idx -> normalizedItems[idx].radius }
        }
        sortedComponents.forEachIndexed { cIdx, comp ->
            val id = cIdx + 1
            comp.forEach { itemIdx ->
                clusterIdByIndex[itemIdx] = id
            }
        }

        val finalItems = normalizedItems.mapIndexed { idx, item ->
            val cid = clusterIdByIndex[idx]
            if (cid > 0) item.copy(clusterId = cid) else item
        }

        val clusters = sortedComponents.mapIndexed { cIdx, comp ->
            val cid = cIdx + 1
            val members = comp.map { finalItems[it] }.sortedBy { it.radius }
            var bestPair = members[0] to members[1]
            var bestDist = Float.MAX_VALUE
            for (i in members.indices) {
                for (j in (i + 1) until members.size) {
                    val d = hypot(members[i].x - members[j].x, members[i].y - members[j].y)
                    if (d < bestDist) {
                        bestDist = d
                        bestPair = members[i] to members[j]
                    }
                }
            }
            MatCluster(
                clusterId = cid,
                items = members,
                minPairDistance = bestDist,
                closestPair = bestPair
            )
        }

        val updatedClosest = globalClosestPair?.let { pair ->
            val firstUpdated = finalItems.firstOrNull { it.symbol.id == pair.first.symbol.id } ?: pair.first
            val secondUpdated = finalItems.firstOrNull { it.symbol.id == pair.second.symbol.id } ?: pair.second
            pair.copy(first = firstUpdated, second = secondUpdated)
        }
        val updatedOverlaps = overlaps.map { pair ->
            val firstUpdated = finalItems.firstOrNull { it.symbol.id == pair.first.symbol.id } ?: pair.first
            val secondUpdated = finalItems.firstOrNull { it.symbol.id == pair.second.symbol.id } ?: pair.second
            pair.copy(first = firstUpdated, second = secondUpdated)
        }

        return CastMatOutcome(
            items = finalItems.sortedBy { it.radius },
            clusters = clusters,
            closestPair = updatedClosest,
            overlaps = updatedOverlaps,
            entropySnapshot = entropySnapshot
        )
    }

    fun classifyZone(radius: Float, config: MatZoneConfig = MatZoneConfig()): MatZone = when {
        radius <= config.heartRadius -> MatZone.HEART
        radius <= config.activeRadius -> MatZone.ACTIVE
        radius <= config.outerRadius -> MatZone.PERIPHERY
        else -> MatZone.OUTSIDE
    }
}
