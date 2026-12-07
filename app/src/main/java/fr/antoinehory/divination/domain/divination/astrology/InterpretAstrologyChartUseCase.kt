package fr.antoinehory.divination.domain.divination.astrology

import fr.antoinehory.divination.domain.entropy.EntropySeedGenerator
import fr.antoinehory.divination.domain.entropy.EntropySeedOutcome
import fr.antoinehory.divination.domain.model.EntropyRawSample
import javax.inject.Inject
import kotlin.math.abs
import kotlin.math.floor

/**
 * Pure Kotlin orchestrator & deterministic synthesis engine for Western Tropical Astrology:
 * - Natal Chart (`NATAL_CHART`)
 * - Daily Transits (`DAILY_TRANSITS`)
 * - Synastry (`SYNASTRY`)
 * - Astro-Dice (`ASTRO_DICE`) backed by SHA-256 [EntropySeedGenerator]
 */
class InterpretAstrologyChartUseCase @Inject constructor(
    private val calculateHousesUseCase: CalculateHousesUseCase,
    private val computeAspectsUseCase: ComputeAspectsUseCase
) {

    fun calculateChart(
        mode: AstrologyMode,
        primaryProfile: AstroProfileInput,
        secondaryProfile: AstroProfileInput? = null,
        houseSystem: HouseSystem = HouseSystem.PLACIDUS,
        includeMinorAspects: Boolean = false,
        includeSecondaryPoints: Boolean = true,
        referenceEpochMillis: Long = System.currentTimeMillis(),
        entropySample: EntropyRawSample? = null,
        seedOutcome: EntropySeedOutcome? = null
    ): AstrologyChartResult {
        val bodies = if (includeSecondaryPoints) {
            CelestialBody.CHART_BODIES
        } else {
            CelestialBody.CHART_BODIES.filter { it.isMainPlanet }
        }

        val primaryJdUtc = AstroEphemerisEngine.toJulianDayUtc(
            year = primaryProfile.year,
            month = primaryProfile.month,
            day = primaryProfile.day,
            hour = primaryProfile.hour,
            minute = primaryProfile.minute,
            timeZoneId = primaryProfile.timeZoneId
        )
        val primaryJdTT = AstroEphemerisEngine.julianDayTT(primaryJdUtc)
        val houseResult = calculateHousesUseCase(
            jdUtc = primaryJdUtc,
            jdTT = primaryJdTT,
            latitudeDeg = primaryProfile.latitude,
            longitudeDeg = primaryProfile.longitude,
            hasBirthTime = primaryProfile.hasBirthTime,
            requestedSystem = houseSystem
        )

        val natalPositions = computePositions(
            bodies = bodies,
            jdTT = primaryJdTT,
            cusps = houseResult.cusps
        )

        val secondaryPositions: List<PlanetPosition>
        val secondaryName: String?
        val aspects: List<AstroAspect>
        val lunarPhase: LunarPhaseInfo
        val synastryHarmony: Int?

        when (mode) {
            AstrologyMode.NATAL_CHART -> {
                secondaryPositions = emptyList()
                secondaryName = null
                val aspectBodies = appendAnglePositions(natalPositions, houseResult)
                aspects = computeAspectsUseCase.computeNatalAspects(aspectBodies, includeMinorAspects)
                lunarPhase = lunarPhaseFromPositions(natalPositions)
                synastryHarmony = null
            }

            AstrologyMode.DAILY_TRANSITS -> {
                val transitJdUtc = AstroEphemerisEngine.instantToJulianDayUtc(referenceEpochMillis)
                val transitJdTT = AstroEphemerisEngine.julianDayTT(transitJdUtc)
                secondaryPositions = computePositions(
                    bodies = bodies,
                    jdTT = transitJdTT,
                    cusps = houseResult.cusps
                )
                secondaryName = null
                val natalTargets = appendAnglePositions(natalPositions, houseResult)
                aspects = computeAspectsUseCase.computeInterChartAspects(
                    outerPositions = secondaryPositions,
                    innerPositions = natalTargets,
                    includeMinorAspects = includeMinorAspects,
                    isTransitToNatal = true,
                    isSynastry = false
                )
                lunarPhase = lunarPhaseFromPositions(secondaryPositions)
                synastryHarmony = null
            }

            AstrologyMode.SYNASTRY -> {
                val partner = secondaryProfile ?: primaryProfile
                val partnerJdUtc = AstroEphemerisEngine.toJulianDayUtc(
                    year = partner.year,
                    month = partner.month,
                    day = partner.day,
                    hour = partner.hour,
                    minute = partner.minute,
                    timeZoneId = partner.timeZoneId
                )
                val partnerJdTT = AstroEphemerisEngine.julianDayTT(partnerJdUtc)
                val partnerHouses = calculateHousesUseCase(
                    jdUtc = partnerJdUtc,
                    jdTT = partnerJdTT,
                    latitudeDeg = partner.latitude,
                    longitudeDeg = partner.longitude,
                    hasBirthTime = partner.hasBirthTime,
                    requestedSystem = houseSystem
                )
                secondaryPositions = computePositions(
                    bodies = bodies,
                    jdTT = partnerJdTT,
                    cusps = partnerHouses.cusps
                )
                secondaryName = partner.displayName
                val primaryTargets = appendAnglePositions(natalPositions, houseResult)
                val partnerTargets = appendAnglePositions(secondaryPositions, partnerHouses)
                aspects = computeAspectsUseCase.computeInterChartAspects(
                    outerPositions = partnerTargets,
                    innerPositions = primaryTargets,
                    includeMinorAspects = includeMinorAspects,
                    isTransitToNatal = false,
                    isSynastry = true
                )
                lunarPhase = lunarPhaseFromPositions(natalPositions)
                synastryHarmony = computeSynastryHarmony(aspects)
            }

            AstrologyMode.ASTRO_DICE -> {
                secondaryPositions = emptyList()
                secondaryName = null
                val aspectBodies = appendAnglePositions(natalPositions, houseResult)
                aspects = computeAspectsUseCase.computeNatalAspects(aspectBodies, includeMinorAspects)
                lunarPhase = lunarPhaseFromPositions(natalPositions)
                synastryHarmony = null
            }
        }

        val diceOutcome = if (mode == AstrologyMode.ASTRO_DICE) {
            when {
                seedOutcome != null -> rollAstroDice(seedOutcome)
                entropySample != null -> rollAstroDice(entropySample)
                else -> null
            }
        } else {
            null
        }

        val synthesis = buildSynthesis(
            natalPositions = natalPositions,
            houseResult = houseResult,
            aspects = aspects,
            lunarPhase = lunarPhase,
            synastryHarmony = synastryHarmony
        )

        return AstrologyChartResult(
            mode = mode,
            primaryProfileName = primaryProfile.displayName,
            secondaryProfileName = secondaryName,
            natalPositions = natalPositions,
            secondaryPositions = secondaryPositions,
            houses = houseResult.cusps,
            requestedHouseSystem = houseResult.requestedSystem,
            effectiveHouseSystem = houseResult.effectiveSystem,
            polarFallbackApplied = houseResult.polarFallbackApplied,
            housesAvailable = houseResult.housesAvailable,
            ascendantDeg = houseResult.ascendantDeg,
            mcDeg = houseResult.mcDeg,
            aspects = aspects,
            synthesis = synthesis,
            astroDiceOutcome = diceOutcome,
            seedHex = diceOutcome?.seedHex
        )
    }

    fun rollAstroDice(sample: EntropyRawSample): AstroDiceOutcome =
        rollAstroDice(EntropySeedGenerator.generateSeededRandom(sample))

    fun rollAstroDice(outcome: EntropySeedOutcome): AstroDiceOutcome {
        val random = outcome.random
        val planet = CelestialBody.DICE_BODIES[random.nextInt(CelestialBody.DICE_BODIES.size)]
        val sign = ZodiacSign.entries[random.nextInt(ZodiacSign.entries.size)]
        val house = random.nextInt(1, 13)
        return AstroDiceOutcome(
            planet = planet,
            sign = sign,
            houseNumber = house,
            seedHex = outcome.snapshot.shortHashHex
        )
    }

    private fun computePositions(
        bodies: List<CelestialBody>,
        jdTT: Double,
        cusps: List<HouseCusp>
    ): List<PlanetPosition> {
        return bodies.map { body ->
            val lon = AstroEphemerisEngine.bodyLongitudeDeg(body, jdTT)
            val speed = AstroEphemerisEngine.bodyDailySpeedDeg(body, jdTT)
            val sign = ZodiacSign.fromLongitude(lon)
            val degInSign = lon % 30.0
            val degInt = floor(degInSign).toInt().coerceIn(0, 29)
            val minInt = floor((degInSign - degInt) * 60.0).toInt().coerceIn(0, 59)
            val houseNum = calculateHousesUseCase.findHouseForLongitude(lon, cusps)
            PlanetPosition(
                body = body,
                longitudeDeg = lon,
                sign = sign,
                degreeInSign = degInSign,
                degreeInt = degInt,
                minuteInt = minInt,
                houseNumber = houseNum,
                isRetrograde = body.canRetrograde && speed < 0.0,
                speedDegPerDay = speed
            )
        }
    }

    private fun appendAnglePositions(
        positions: List<PlanetPosition>,
        houseResult: HouseCalculationResult
    ): List<PlanetPosition> {
        if (!houseResult.housesAvailable) return positions
        val result = positions.toMutableList()
        houseResult.ascendantDeg?.let { asc ->
            result.add(anglePosition(CelestialBody.ASC, asc, houseNumber = 1))
        }
        houseResult.mcDeg?.let { mc ->
            result.add(anglePosition(CelestialBody.MC, mc, houseNumber = 10))
        }
        return result
    }

    private fun anglePosition(body: CelestialBody, lon: Double, houseNumber: Int): PlanetPosition {
        val norm = AstroEphemerisEngine.normalizeDeg(lon)
        val degInSign = norm % 30.0
        val degInt = floor(degInSign).toInt().coerceIn(0, 29)
        val minInt = floor((degInSign - degInt) * 60.0).toInt().coerceIn(0, 59)
        return PlanetPosition(
            body = body,
            longitudeDeg = norm,
            sign = ZodiacSign.fromLongitude(norm),
            degreeInSign = degInSign,
            degreeInt = degInt,
            minuteInt = minInt,
            houseNumber = houseNumber,
            isRetrograde = false,
            speedDegPerDay = 0.0
        )
    }

    private fun lunarPhaseFromPositions(positions: List<PlanetPosition>): LunarPhaseInfo {
        val sunLon = positions.firstOrNull { it.body == CelestialBody.SUN }?.longitudeDeg ?: 0.0
        val moonLon = positions.firstOrNull { it.body == CelestialBody.MOON }?.longitudeDeg ?: 0.0
        return AstroEphemerisEngine.computeLunarPhase(sunLon, moonLon)
    }

    private fun buildSynthesis(
        natalPositions: List<PlanetPosition>,
        houseResult: HouseCalculationResult,
        aspects: List<AstroAspect>,
        lunarPhase: LunarPhaseInfo,
        synastryHarmony: Int?
    ): AstrologySynthesis {
        val weightedItems = mutableListOf<Pair<ZodiacSign, Float>>()
        natalPositions.filter { it.isMainPlanetOrNode }.forEach { pos ->
            if (pos.body.isMainPlanet) {
                weightedItems += pos.sign to pos.body.weight
            }
        }
        val ascSign = houseResult.ascendantDeg?.let { ZodiacSign.fromLongitude(it) }
        if (ascSign != null) {
            weightedItems += ascSign to CelestialBody.ASC.weight
        }

        val totalWeight = weightedItems.sumOf { it.second.toDouble() }.toFloat().coerceAtLeast(1f)
        val elementTotals = AstroElement.entries.associateWith { 0f }.toMutableMap()
        val modalityTotals = AstroModality.entries.associateWith { 0f }.toMutableMap()
        weightedItems.forEach { (sign, weight) ->
            elementTotals[sign.element] = (elementTotals[sign.element] ?: 0f) + weight
            modalityTotals[sign.modality] = (modalityTotals[sign.modality] ?: 0f) + weight
        }

        val elementPercentages = elementTotals.mapValues { (_, v) -> (v / totalWeight) * 100f }
        val modalityPercentages = modalityTotals.mapValues { (_, v) -> (v / totalWeight) * 100f }

        val dominantElement = elementPercentages.maxByOrNull { it.value }?.key ?: AstroElement.FIRE
        val dominantModality = modalityPercentages.maxByOrNull { it.value }?.key ?: AstroModality.CARDINAL
        val excessElements = elementPercentages.filter { it.value > 45f }.keys.toList()
        val lackingElements = elementPercentages.filter { it.value < 10f }.keys.toList()

        val sunSign = natalPositions.firstOrNull { it.body == CelestialBody.SUN }?.sign ?: ZodiacSign.ARIES
        val moonSign = natalPositions.firstOrNull { it.body == CelestialBody.MOON }?.sign ?: ZodiacSign.TAURUS

        val ascRuler = ascSign?.modernRuler
        val ascRulerPosition = ascRuler?.let { ruler -> natalPositions.firstOrNull { it.body == ruler } }

        val dominantPlanet = computeDominantPlanet(natalPositions, aspects, ascRuler)
        val mainNatalAspects = if (aspects.any { !it.isTransitToNatal && !it.isSynastry }) {
            aspects.filter { !it.isTransitToNatal && !it.isSynastry }
        } else {
            emptyList()
        }
        val configurations = detectConfigurations(natalPositions, mainNatalAspects)

        val (northPct, eastPct) = computeHemispheres(natalPositions, houseResult)

        val harmonicCount = aspects.count { it.aspectType.tone == AspectTone.HARMONIC }
        val dynamicCount = aspects.count { it.aspectType.tone == AspectTone.DYNAMIC }
        val neutralCount = aspects.count { it.aspectType.tone == AspectTone.NEUTRAL }

        return AstrologySynthesis(
            elementPercentages = elementPercentages,
            modalityPercentages = modalityPercentages,
            dominantElement = dominantElement,
            dominantModality = dominantModality,
            excessElements = excessElements,
            lackingElements = lackingElements,
            sunSign = sunSign,
            moonSign = moonSign,
            ascendantSign = ascSign,
            ascendantRuler = ascRuler,
            ascendantRulerPosition = ascRulerPosition,
            dominantPlanet = dominantPlanet,
            configurations = configurations,
            hemisphereNorthPercent = northPct,
            hemisphereEastPercent = eastPct,
            harmonicAspectCount = harmonicCount,
            dynamicAspectCount = dynamicCount,
            neutralAspectCount = neutralCount,
            lunarPhase = lunarPhase,
            synastryHarmonyPercent = synastryHarmony
        )
    }

    private fun computeDominantPlanet(
        positions: List<PlanetPosition>,
        aspects: List<AstroAspect>,
        ascRuler: CelestialBody?
    ): CelestialBody {
        val scores = mutableMapOf<CelestialBody, Float>()
        positions.filter { it.body.isMainPlanet }.forEach { pos ->
            var score = pos.body.weight
            if (pos.body == ascRuler) score += 2.5f
            if (pos.houseNumber in listOf(1, 4, 7, 10)) score += 2.0f
            scores[pos.body] = score
        }
        aspects.forEach { aspect ->
            val bonus = if (aspect.isExact) 1.5f else 0.8f
            if (aspect.body1.isMainPlanet) {
                scores[aspect.body1] = (scores[aspect.body1] ?: 0f) + bonus
            }
            if (aspect.body2.isMainPlanet) {
                scores[aspect.body2] = (scores[aspect.body2] ?: 0f) + bonus
            }
        }
        return scores.maxByOrNull { it.value }?.key ?: CelestialBody.SUN
    }

    private fun detectConfigurations(
        positions: List<PlanetPosition>,
        aspects: List<AstroAspect>
    ): List<DetectedAstroConfiguration> {
        val detected = mutableListOf<DetectedAstroConfiguration>()
        val mainPlanets = positions.filter { it.body.isMainPlanet }

        // 1. Stellium (>= 3 main planets in the same sign or same house)
        mainPlanets.groupBy { it.sign }.forEach { (sign, group) ->
            if (group.size >= 3) {
                detected += DetectedAstroConfiguration(
                    type = AstroConfigurationType.STELLIUM,
                    bodies = group.map { it.body },
                    detailTextKey = sign.id
                )
            }
        }
        mainPlanets.filter { it.houseNumber != null }.groupBy { it.houseNumber }.forEach { (house, group) ->
            if (group.size >= 3 && house != null) {
                val bodies = group.map { it.body }
                if (detected.none { it.type == AstroConfigurationType.STELLIUM && it.bodies.toSet() == bodies.toSet() }) {
                    detected += DetectedAstroConfiguration(
                        type = AstroConfigurationType.STELLIUM,
                        bodies = bodies,
                        detailTextKey = "HOUSE_$house"
                    )
                }
            }
        }

        val aspectByPair = mutableMapOf<Set<CelestialBody>, AstroAspectType>()
        aspects.filter { it.body1.isMainPlanet && it.body2.isMainPlanet }.forEach { a ->
            aspectByPair[setOf(a.body1, a.body2)] = a.aspectType
        }

        // 2. Grand Trine (3 planets mutually trine)
        val bodies = mainPlanets.map { it.body }
        for (i in 0 until bodies.size) {
            for (j in i + 1 until bodies.size) {
                if (aspectByPair[setOf(bodies[i], bodies[j])] != AstroAspectType.TRINE) continue
                for (k in j + 1 until bodies.size) {
                    if (aspectByPair[setOf(bodies[i], bodies[k])] == AstroAspectType.TRINE &&
                        aspectByPair[setOf(bodies[j], bodies[k])] == AstroAspectType.TRINE
                    ) {
                        val signElem = mainPlanets[i].sign.element.name
                        detected += DetectedAstroConfiguration(
                            type = AstroConfigurationType.GRAND_TRINE,
                            bodies = listOf(bodies[i], bodies[j], bodies[k]),
                            detailTextKey = signElem
                        )
                    }
                }
            }
        }

        // 3. T-Square (2 in opposition + 1 in square to both)
        aspects.filter {
            it.aspectType == AstroAspectType.OPPOSITION && it.body1.isMainPlanet && it.body2.isMainPlanet
        }.forEach { opp ->
            bodies.filter { it != opp.body1 && it != opp.body2 }.forEach { apex ->
                if (aspectByPair[setOf(opp.body1, apex)] == AstroAspectType.SQUARE &&
                    aspectByPair[setOf(opp.body2, apex)] == AstroAspectType.SQUARE
                ) {
                    detected += DetectedAstroConfiguration(
                        type = AstroConfigurationType.T_SQUARE,
                        bodies = listOf(opp.body1, opp.body2, apex),
                        detailTextKey = apex.id
                    )
                }
            }
        }

        // 4. Yod (2 in sextile + 1 in quincunx to both)
        aspects.filter {
            it.aspectType == AstroAspectType.SEXTILE && it.body1.isMainPlanet && it.body2.isMainPlanet
        }.forEach { sextile ->
            bodies.filter { it != sextile.body1 && it != sextile.body2 }.forEach { apex ->
                val a1 = aspectByPair[setOf(sextile.body1, apex)]
                val a2 = aspectByPair[setOf(sextile.body2, apex)]
                val hasQuincunx = (a1 == AstroAspectType.QUINCUNX || isDirectQuincunx(mainPlanets, sextile.body1, apex)) &&
                    (a2 == AstroAspectType.QUINCUNX || isDirectQuincunx(mainPlanets, sextile.body2, apex))
                if (hasQuincunx) {
                    detected += DetectedAstroConfiguration(
                        type = AstroConfigurationType.YOD,
                        bodies = listOf(sextile.body1, sextile.body2, apex),
                        detailTextKey = apex.id
                    )
                }
            }
        }

        return detected
    }

    private fun isDirectQuincunx(
        planets: List<PlanetPosition>,
        b1: CelestialBody,
        b2: CelestialBody
    ): Boolean {
        val p1 = planets.firstOrNull { it.body == b1 } ?: return false
        val p2 = planets.firstOrNull { it.body == b2 } ?: return false
        val dist = AstroEphemerisEngine.angularDistance(p1.longitudeDeg, p2.longitudeDeg)
        return abs(dist - 150.0) <= 3.0
    }

    private fun computeHemispheres(
        positions: List<PlanetPosition>,
        houseResult: HouseCalculationResult
    ): Pair<Float?, Float?> {
        if (!houseResult.housesAvailable) return null to null
        val mainWithHouse = positions.filter { it.body.isMainPlanet && it.houseNumber != null }
        if (mainWithHouse.isEmpty()) return null to null
        val total = mainWithHouse.size.toFloat()
        val north = mainWithHouse.count { it.houseNumber in 7..12 } / total * 100f
        val east = mainWithHouse.count { it.houseNumber in listOf(10, 11, 12, 1, 2, 3) } / total * 100f
        return north to east
    }

    private fun computeSynastryHarmony(aspects: List<AstroAspect>): Int {
        if (aspects.isEmpty()) return 50
        var score = 55.0
        aspects.forEach { aspect ->
            val tightness = (1.0 - (aspect.orbDeg / aspect.aspectType.defaultOrbDeg)).coerceIn(0.2, 1.0)
            score += when (aspect.aspectType.tone) {
                AspectTone.HARMONIC -> 5.5 * tightness
                AspectTone.NEUTRAL -> 3.5 * tightness
                AspectTone.DYNAMIC -> -3.2 * tightness
            }
        }
        return score.toInt().coerceIn(15, 98)
    }

    private val PlanetPosition.isMainPlanetOrNode: Boolean
        get() = body.isMainPlanet || body == CelestialBody.NORTH_NODE
}
