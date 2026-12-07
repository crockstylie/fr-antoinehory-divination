package fr.antoinehory.divination.domain.divination.astrology

import javax.inject.Inject
import kotlin.math.abs

/**
 * Pure Kotlin use case computing astrological aspects (major & optional minor), orb exactness,
 * and applying vs separating state for Natal, Transit-to-Natal, and Synastry charts.
 */
class ComputeAspectsUseCase @Inject constructor() {

    /** Computes intra-chart aspects among [positions] (excludes South Node opposite North Node tautology). */
    fun computeNatalAspects(
        positions: List<PlanetPosition>,
        includeMinorAspects: Boolean
    ): List<AstroAspect> {
        val aspects = mutableListOf<AstroAspect>()
        val allowedTypes = AstroAspectType.entries.filter { includeMinorAspects || it.isMajor }
        for (i in 0 until positions.size) {
            val p1 = positions[i]
            for (j in i + 1 until positions.size) {
                val p2 = positions[j]
                if (isOppositeNodePair(p1.body, p2.body)) continue
                findMatchingAspect(p1, p2, allowedTypes, useTransitOrb = false, isTransitToNatal = false, isSynastry = false)
                    ?.let(aspects::add)
            }
        }
        return aspects.sortedWith(compareBy<AstroAspect>({ !it.aspectType.isMajor }, { it.orbDeg }))
    }

    /** Computes aspects between [outerPositions] (body1) and [innerPositions] (body2). */
    fun computeInterChartAspects(
        outerPositions: List<PlanetPosition>,
        innerPositions: List<PlanetPosition>,
        includeMinorAspects: Boolean,
        isTransitToNatal: Boolean,
        isSynastry: Boolean
    ): List<AstroAspect> {
        val aspects = mutableListOf<AstroAspect>()
        val allowedTypes = AstroAspectType.entries.filter { includeMinorAspects || it.isMajor }
        for (outer in outerPositions) {
            for (inner in innerPositions) {
                findMatchingAspect(
                    p1 = outer,
                    p2 = inner,
                    allowedTypes = allowedTypes,
                    useTransitOrb = isTransitToNatal,
                    isTransitToNatal = isTransitToNatal,
                    isSynastry = isSynastry
                )?.let(aspects::add)
            }
        }
        return aspects.sortedWith(compareBy<AstroAspect>({ !it.aspectType.isMajor }, { it.orbDeg }))
    }

    private fun findMatchingAspect(
        p1: PlanetPosition,
        p2: PlanetPosition,
        allowedTypes: List<AstroAspectType>,
        useTransitOrb: Boolean,
        isTransitToNatal: Boolean,
        isSynastry: Boolean
    ): AstroAspect? {
        val separation = AstroEphemerisEngine.angularDistance(p1.longitudeDeg, p2.longitudeDeg)
        var bestMatch: AstroAspect? = null

        for (type in allowedTypes) {
            val orb = abs(separation - type.angleDeg)
            val maxOrb = if (useTransitOrb) type.transitOrbDeg else type.defaultOrbDeg
            if (orb <= maxOrb) {
                if (bestMatch == null || orb < bestMatch.orbDeg) {
                    val applying = computeIsApplying(p1, p2, type.angleDeg)
                    val exactThreshold = if (isTransitToNatal) 2.0 else 1.5
                    bestMatch = AstroAspect(
                        body1 = p1.body,
                        body2 = p2.body,
                        aspectType = type,
                        orbDeg = orb,
                        isApplying = applying,
                        isExact = orb < exactThreshold,
                        isTransitToNatal = isTransitToNatal,
                        isSynastry = isSynastry
                    )
                }
            }
        }
        return bestMatch
    }

    private fun computeIsApplying(
        p1: PlanetPosition,
        p2: PlanetPosition,
        targetAngleDeg: Double
    ): Boolean {
        val dt = 0.05 // ~72 minutes step
        val currentDist = abs(AstroEphemerisEngine.angularDistance(p1.longitudeDeg, p2.longitudeDeg) - targetAngleDeg)
        val futureLon1 = AstroEphemerisEngine.normalizeDeg(p1.longitudeDeg + p1.speedDegPerDay * dt)
        val futureLon2 = AstroEphemerisEngine.normalizeDeg(p2.longitudeDeg + p2.speedDegPerDay * dt)
        val futureDist = abs(AstroEphemerisEngine.angularDistance(futureLon1, futureLon2) - targetAngleDeg)
        return futureDist < currentDist
    }

    private fun isOppositeNodePair(b1: CelestialBody, b2: CelestialBody): Boolean {
        return (b1 == CelestialBody.NORTH_NODE && b2 == CelestialBody.SOUTH_NODE) ||
            (b1 == CelestialBody.SOUTH_NODE && b2 == CelestialBody.NORTH_NODE)
    }
}
