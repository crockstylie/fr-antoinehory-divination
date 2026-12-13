package fr.antoinehory.divination.domain.divination

import fr.antoinehory.divination.domain.divination.astrology.AspectTone
import fr.antoinehory.divination.domain.divination.astrology.AstroAspectType
import fr.antoinehory.divination.domain.divination.astrology.AstroEphemerisEngine
import fr.antoinehory.divination.domain.divination.astrology.AstroProfileInput
import fr.antoinehory.divination.domain.divination.astrology.AstrologyMode
import fr.antoinehory.divination.domain.divination.astrology.CalculateHousesUseCase
import fr.antoinehory.divination.domain.divination.astrology.CelestialBody
import fr.antoinehory.divination.domain.divination.astrology.CityGazetteerParser
import fr.antoinehory.divination.domain.divination.astrology.ComputeAspectsUseCase
import fr.antoinehory.divination.domain.divination.astrology.HouseSystem
import fr.antoinehory.divination.domain.divination.astrology.InterpretAstrologyChartUseCase
import fr.antoinehory.divination.domain.divination.astrology.PlanetPosition
import fr.antoinehory.divination.domain.divination.astrology.ZodiacSign
import fr.antoinehory.divination.domain.model.EntropyRawSample
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.time.Instant
import java.util.zip.GZIPOutputStream
import kotlin.math.abs

class AstrologyDomainTest {

    private val calculateHousesUseCase = CalculateHousesUseCase()
    private val computeAspectsUseCase = ComputeAspectsUseCase()
    private val interpretUseCase = InterpretAstrologyChartUseCase(
        calculateHousesUseCase = calculateHousesUseCase,
        computeAspectsUseCase = computeAspectsUseCase
    )

    @Test
    fun ephemeris_j2000AndModernDates_matchAstronomicalReferencesAndDetectRetrograde() {
        // J2000.0 = 2000-01-01 12:00 UT (JD 2451545.0)
        val jdJ2000 = AstroEphemerisEngine.toJulianDayUtc(2000, 1, 1, 12, 0, "UTC")
        assertEquals(2451545.0, jdJ2000, 1e-6)
        val jdTTJ2000 = AstroEphemerisEngine.julianDayTT(jdJ2000)

        // Sun at J2000 is ~280.37° (Capricorn ~10°22')
        val sunJ2000 = AstroEphemerisEngine.bodyLongitudeDeg(CelestialBody.SUN, jdTTJ2000)
        assertEquals(280.37, sunJ2000, 0.25)
        assertEquals(ZodiacSign.CAPRICORN, ZodiacSign.fromLongitude(sunJ2000))

        // Moon at J2000 is ~223.3° (Scorpio ~13°)
        val moonJ2000 = AstroEphemerisEngine.bodyLongitudeDeg(CelestialBody.MOON, jdTTJ2000)
        assertEquals(ZodiacSign.SCORPIO, ZodiacSign.fromLongitude(moonJ2000))

        // All 14 chart bodies must return valid longitudes in [0, 360)
        CelestialBody.CHART_BODIES.forEach { body ->
            val lon = AstroEphemerisEngine.bodyLongitudeDeg(body, jdTTJ2000)
            assertTrue("Expected finite lon for $body", lon.isFinite())
            assertTrue("Expected 0 <= lon < 360 for $body, got $lon", lon >= 0.0 && lon < 360.0)
        }

        // Summer Solstice 2024-06-21 12:00 UT -> Sun ~90.5° (early Cancer)
        val jdSolstice = AstroEphemerisEngine.toJulianDayUtc(2024, 6, 21, 12, 0, "UTC")
        val sunSolstice = AstroEphemerisEngine.bodyLongitudeDeg(
            CelestialBody.SUN,
            AstroEphemerisEngine.julianDayTT(jdSolstice)
        )
        assertEquals(ZodiacSign.CANCER, ZodiacSign.fromLongitude(sunSolstice))
        assertEquals(90.4, sunSolstice, 0.4)

        // Mercury retrograde window: 2024-04-10 12:00 UT (retrograde Apr 1 - Apr 25, 2024)
        val jdMercuryRetro = AstroEphemerisEngine.toJulianDayUtc(2024, 4, 10, 12, 0, "UTC")
        val mercurySpeed = AstroEphemerisEngine.bodyDailySpeedDeg(
            CelestialBody.MERCURY,
            AstroEphemerisEngine.julianDayTT(jdMercuryRetro)
        )
        assertTrue("Expected negative Mercury speed on 2024-04-10, got $mercurySpeed", mercurySpeed < 0.0)

        // Sun & Moon never go retrograde
        assertTrue(AstroEphemerisEngine.bodyDailySpeedDeg(CelestialBody.SUN, jdTTJ2000) > 0.0)
        assertTrue(AstroEphemerisEngine.bodyDailySpeedDeg(CelestialBody.MOON, jdTTJ2000) > 10.0)
    }

    @Test
    fun calculateHouses_supportsFourSystemsPolarFallbackAndUnknownBirthTime() {
        val jdUtc = AstroEphemerisEngine.toJulianDayUtc(1990, 5, 15, 14, 30, "Europe/Paris")
        val jdTT = AstroEphemerisEngine.julianDayTT(jdUtc)

        // 1) All 4 systems at mid-latitude (Paris)
        HouseSystem.entries.forEach { system ->
            val res = calculateHousesUseCase(
                jdUtc = jdUtc,
                jdTT = jdTT,
                latitudeDeg = 48.8566,
                longitudeDeg = 2.3522,
                hasBirthTime = true,
                requestedSystem = system
            )
            assertTrue(res.housesAvailable)
            assertFalse(res.polarFallbackApplied)
            assertEquals(system, res.effectiveSystem)
            assertEquals(12, res.cusps.size)
            assertNotNull(res.ascendantDeg)
            assertNotNull(res.mcDeg)

            when (system) {
                HouseSystem.WHOLE_SIGN -> {
                    val ascSignStart = ZodiacSign.fromLongitude(res.ascendantDeg!!).startDegree
                    res.cusps.forEachIndexed { idx, cusp ->
                        assertEquals(
                            AstroEphemerisEngine.normalizeDeg(ascSignStart + idx * 30.0),
                            cusp.longitudeDeg,
                            1e-4
                        )
                    }
                }
                HouseSystem.EQUAL -> {
                    res.cusps.forEachIndexed { idx, cusp ->
                        assertEquals(
                            AstroEphemerisEngine.normalizeDeg(res.ascendantDeg!! + idx * 30.0),
                            cusp.longitudeDeg,
                            1e-4
                        )
                    }
                }
                HouseSystem.PLACIDUS, HouseSystem.PORPHYRY -> {
                    assertEquals(res.ascendantDeg!!, res.cusps[0].longitudeDeg, 1e-4)
                    assertEquals(res.mcDeg!!, res.cusps[9].longitudeDeg, 1e-4)
                }
            }
        }

        // 2) Polar fallback at |lat| >= 66.5° (Tromsø, Norway)
        val polar = calculateHousesUseCase(
            jdUtc = jdUtc,
            jdTT = jdTT,
            latitudeDeg = 69.6492,
            longitudeDeg = 18.9553,
            hasBirthTime = true,
            requestedSystem = HouseSystem.PLACIDUS
        )
        assertTrue(polar.housesAvailable)
        assertTrue(polar.polarFallbackApplied)
        assertEquals(HouseSystem.PLACIDUS, polar.requestedSystem)
        assertEquals(HouseSystem.PORPHYRY, polar.effectiveSystem)
        assertEquals(12, polar.cusps.size)

        // 3) Unknown birth time disables houses, ASC, MC
        val noTime = calculateHousesUseCase(
            jdUtc = jdUtc,
            jdTT = jdTT,
            latitudeDeg = 48.8566,
            longitudeDeg = 2.3522,
            hasBirthTime = false,
            requestedSystem = HouseSystem.PLACIDUS
        )
        assertFalse(noTime.housesAvailable)
        assertTrue(noTime.cusps.isEmpty())
        assertNull(noTime.ascendantDeg)
        assertNull(noTime.mcDeg)
    }

    @Test
    fun computeAspects_handlesMajorMinorExactnessApplyingAndSkipsNodeOpposition() {
        val posSun = PositionFactory(CelestialBody.SUN, 10.0, 0.98)
        val posMoonExactTrine = PositionFactory(CelestialBody.MOON, 130.5, 13.2) // 120.5° -> orb 0.5°
        val posVenusQuincunx = PositionFactory(CelestialBody.VENUS, 160.2, 1.2) // 150.2° from Sun (minor)
        val posNorthNode = PositionFactory(CelestialBody.NORTH_NODE, 45.0, -0.05)
        val posSouthNode = PositionFactory(CelestialBody.SOUTH_NODE, 225.0, -0.05)

        val positions = listOf(posSun, posMoonExactTrine, posVenusQuincunx, posNorthNode, posSouthNode)

        val majorOnly = computeAspectsUseCase.computeNatalAspects(positions, includeMinorAspects = false)
        assertTrue(majorOnly.any {
            it.body1 == CelestialBody.SUN &&
                it.body2 == CelestialBody.MOON &&
                it.aspectType == AstroAspectType.TRINE &&
                it.isExact
        })
        assertFalse("Should skip NN opposite SN tautology", majorOnly.any {
            (it.body1 == CelestialBody.NORTH_NODE && it.body2 == CelestialBody.SOUTH_NODE) ||
                (it.body2 == CelestialBody.NORTH_NODE && it.body1 == CelestialBody.SOUTH_NODE)
        })
        assertFalse("Minor aspects excluded when flag is false", majorOnly.any { !it.aspectType.isMajor })

        val withMinor = computeAspectsUseCase.computeNatalAspects(positions, includeMinorAspects = true)
        assertTrue(withMinor.any {
            it.body1 == CelestialBody.SUN &&
                it.body2 == CelestialBody.VENUS &&
                it.aspectType == AstroAspectType.QUINCUNX
        })
    }

    @Test
    fun interpretAstrologyChart_supportsNatalTransitsSynastryAndDeterministicAstroDice() {
        val alice = AstroProfileInput(
            profileId = 1L,
            displayName = "Alice",
            year = 1992,
            month = 7,
            day = 18,
            hour = 9,
            minute = 15,
            latitude = 48.8566,
            longitude = 2.3522,
            timeZoneId = "Europe/Paris",
            cityName = "Paris"
        )
        val bob = AstroProfileInput(
            profileId = 2L,
            displayName = "Bob",
            year = 1990,
            month = 11,
            day = 4,
            hour = null,
            minute = null,
            latitude = 45.7640,
            longitude = 4.8357,
            timeZoneId = "Europe/Paris",
            cityName = "Lyon"
        )

        val refMillis = Instant.parse("2026-05-01T12:00:00Z").toEpochMilli()

        // 1) Natal chart with birth time
        val natal = interpretUseCase.calculateChart(
            mode = AstrologyMode.NATAL_CHART,
            primaryProfile = alice,
            houseSystem = HouseSystem.PLACIDUS,
            includeMinorAspects = false,
            includeSecondaryPoints = true,
            referenceEpochMillis = refMillis
        )
        assertEquals(AstrologyMode.NATAL_CHART, natal.mode)
        assertEquals(14, natal.natalPositions.size)
        assertTrue(natal.housesAvailable)
        assertNotNull(natal.synthesis.ascendantSign)
        assertEquals(ZodiacSign.CANCER, natal.synthesis.sunSign)
        assertTrue(abs(natal.synthesis.elementPercentages.values.sum() - 100f) < 0.5f)
        assertTrue(abs(natal.synthesis.modalityPercentages.values.sum() - 100f) < 0.5f)

        // 2) Unknown birth time hides houses & ASC
        val natalNoTime = interpretUseCase.calculateChart(
            mode = AstrologyMode.NATAL_CHART,
            primaryProfile = bob,
            referenceEpochMillis = refMillis
        )
        assertFalse(natalNoTime.housesAvailable)
        assertNull(natalNoTime.synthesis.ascendantSign)
        assertTrue(natalNoTime.natalPositions.all { it.houseNumber == null })

        // 3) Daily transits
        val transits = interpretUseCase.calculateChart(
            mode = AstrologyMode.DAILY_TRANSITS,
            primaryProfile = alice,
            referenceEpochMillis = refMillis
        )
        assertEquals(14, transits.secondaryPositions.size)
        assertTrue(transits.aspects.all { it.isTransitToNatal })

        // 4) Synastry
        val synastry = interpretUseCase.calculateChart(
            mode = AstrologyMode.SYNASTRY,
            primaryProfile = alice,
            secondaryProfile = bob,
            referenceEpochMillis = refMillis
        )
        assertEquals("Bob", synastry.secondaryProfileName)
        assertNotNull(synastry.synthesis.synastryHarmonyPercent)
        assertTrue(synastry.synthesis.synastryHarmonyPercent!! in 15..98)
        assertTrue(synastry.aspects.all { it.isSynastry })

        // 5) Astro-Dice deterministic SHA-256
        val sample = EntropyRawSample(
            epochMillis = 1710000000000L,
            nanoTime = 123456789L,
            uptimeNanos = 987654321L,
            touchX = 320f,
            touchY = 640f,
            pressDurationMs = 180L,
            rollCounter = 3,
            secureSaltHex = "DEADBEEF",
            triggeredByShake = true
        )
        val diceA = interpretUseCase.calculateChart(
            mode = AstrologyMode.ASTRO_DICE,
            primaryProfile = alice,
            entropySample = sample,
            referenceEpochMillis = refMillis
        )
        val diceB = interpretUseCase.calculateChart(
            mode = AstrologyMode.ASTRO_DICE,
            primaryProfile = alice,
            entropySample = sample,
            referenceEpochMillis = refMillis
        )
        val outcome = requireNotNull(diceA.astroDiceOutcome)
        assertEquals(outcome, diceB.astroDiceOutcome)
        assertTrue(outcome.planet in CelestialBody.DICE_BODIES)
        assertTrue(outcome.houseNumber in 1..12)
        assertEquals(
            diceA.synthesis.harmonicAspectCount + diceA.synthesis.dynamicAspectCount + diceA.synthesis.neutralAspectCount,
            diceA.aspects.size
        )
        assertTrue(
            diceA.aspects.none { it.aspectType.tone == AspectTone.NEUTRAL && it.orbDeg > 10.0 }
        )
    }

    @Test
    fun cityGazetteerParser_parsesPlainAndGzipStreamsAndSearchesAccentInsensitively() {
        val rawText = """
            # Offline Cities Header
            Paris|FR|48.8566|2.3522|Europe/Paris
            São Paulo|BR|-23.5505|-46.6333|America/Sao_Paulo
            New York|US|40.7128|-74.0060|America/New_York
            Saint-Étienne|FR|45.4397|4.3872|Europe/Paris
            MalformedLine|MissingFields
        """.trimIndent()

        val plainCities = CityGazetteerParser.parse(ByteArrayInputStream(rawText.toByteArray(Charsets.UTF_8)))
        assertEquals(4, plainCities.size)

        val baos = ByteArrayOutputStream()
        GZIPOutputStream(baos).use { gz ->
            gz.write(rawText.toByteArray(Charsets.UTF_8))
        }
        val gzipCities = CityGazetteerParser.parse(ByteArrayInputStream(baos.toByteArray()))
        assertEquals(plainCities, gzipCities)

        // Accent-insensitive search
        val saoMatches = CityGazetteerParser.search(gzipCities, "sao paulo")
        assertEquals(1, saoMatches.size)
        assertEquals("São Paulo", saoMatches.first().name)

        val saintMatches = CityGazetteerParser.search(gzipCities, "Saint-Etienne")
        assertEquals(1, saintMatches.size)
        assertEquals("Saint-Étienne", saintMatches.first().name)

        // Prefix + country code + limit
        val frMatches = CityGazetteerParser.search(gzipCities, "FR", limit = 1)
        assertEquals(1, frMatches.size)
        assertTrue(CityGazetteerParser.search(gzipCities, "   ").isEmpty())
    }

    @Test
    fun cityGazetteerParser_supports7Columns_abbreviations_countryFilter_andPopulationRanking() {
        val rawText = """
            # Extended GeoNames 7-column format mixed with legacy 5-column
            Paris|US|Texas|33.6609|-95.5555|America/Chicago|24782
            Paris|FR|Paris|48.8534|2.3488|Europe/Paris|2138551
            Parisiaville|US|Ohio|40.1000|-83.1000|America/New_York|500000
            New Paris|US|Indiana|41.5000|-85.8300|America/Indiana/Indianapolis|1500
            Saint-Malo|FR|Ille-et-Vilaine|48.6474|-2.0088|Europe/Paris|50676
            Saint-Malo-du-Bois|FR|Vendée|46.9292|-0.9000|Europe/Paris|1600
            Saint-Étienne|FR|Loire|45.4339|4.3900|Europe/Paris|176280
            Saint-Lô|FR|Manche|49.1150|-1.0908|Europe/Paris|19400
            LegacyTown|BE|50.8503|4.3517|Europe/Brussels
            Sainte-Maxime|FR|Var|43.3088|6.6383|Europe/Paris|14000
            Strasbourg|FR|Bas-Rhin|48.5734|7.7521|Europe/Paris|280966
        """.trimIndent()

        val cities = CityGazetteerParser.parse(ByteArrayInputStream(rawText.toByteArray(Charsets.UTF_8)))
        assertEquals(11, cities.size)

        val legacy = cities.first { it.name == "LegacyTown" }
        assertEquals("", legacy.region)
        assertEquals(0, legacy.population)

        // Exact > prefix (weighted by population) > substring inclusion
        val parisResults = CityGazetteerParser.search(cities, "paris")
        assertEquals(listOf("Paris", "Paris", "Parisiaville", "New Paris"), parisResults.map { it.name })
        assertEquals("FR", parisResults[0].countryCode)
        assertEquals("US", parisResults[1].countryCode)

        // Combined City + Country filtering
        val parisFr = CityGazetteerParser.search(cities, "Paris FR")
        assertEquals(1, parisFr.size)
        assertEquals("FR", parisFr.first().countryCode)

        val parisUs = CityGazetteerParser.search(cities, "Paris US")
        assertTrue(parisUs.isNotEmpty())
        assertTrue(parisUs.all { it.countryCode == "US" })
        assertEquals("Texas", parisUs.first().region)

        // st / ste abbreviations, hyphens, accents, spaces
        val stMalo = CityGazetteerParser.search(cities, "st malo")
        assertEquals("Saint-Malo", stMalo.first().name)
        assertEquals("Ille-et-Vilaine • FR", stMalo.first().formatLocationSubtitle())

        val stEtienne = CityGazetteerParser.search(cities, "st etienne")
        assertEquals("Saint-Étienne", stEtienne.first().name)

        val steMaxime = CityGazetteerParser.search(cities, "ste maxime")
        assertEquals("Sainte-Maxime", steMaxime.first().name)

        // Trailing 2-letter token that is part of the city name must NOT break matching
        val saintLo = CityGazetteerParser.search(cities, "saint lo")
        assertEquals("Saint-Lô", saintLo.first().name)

        // Word starting with "st" must remain intact (not rewritten to "saint...")
        val stras = CityGazetteerParser.search(cities, "strasbourg")
        assertEquals("Strasbourg", stras.first().name)
    }

    @Test
    fun bundledOfflineGazetteer_isValidGzipUnderOneMbAndCoversKeyLocales() {
        val candidates = listOf(
            java.io.File("src/main/assets/cities_offline.bin"),
            java.io.File("app/src/main/assets/cities_offline.bin")
        )
        val assetFile = candidates.firstOrNull { it.exists() }
        assertNotNull("assets/cities_offline.bin must exist", assetFile)
        val sizeBytes = assetFile!!.length()
        assertTrue("Expected < 1 MB GZIP asset, was $sizeBytes bytes", sizeBytes in 100_000L..1_048_576L)

        val cities = assetFile.inputStream().use { CityGazetteerParser.parse(it) }
        assertTrue("Expected >= 35000 cities, was ${cities.size}", cities.size >= 35_000)

        val stMalo = CityGazetteerParser.search(cities, "st malo", limit = 5)
        assertEquals("Saint-Malo", stMalo.first().name)
        assertEquals("FR", stMalo.first().countryCode)
        assertEquals("Ille-et-Vilaine", stMalo.first().region)

        val stEtienne = CityGazetteerParser.search(cities, "st etienne", limit = 5)
        assertEquals("Saint-Étienne", stEtienne.first().name)
        assertEquals("FR", stEtienne.first().countryCode)

        val paris = CityGazetteerParser.search(cities, "paris", limit = 5)
        assertEquals("FR", paris.first().countryCode)

        val parisUs = CityGazetteerParser.search(cities, "paris us", limit = 5)
        assertTrue(parisUs.isNotEmpty())
        assertTrue(parisUs.all { it.countryCode == "US" })
    }

    @Suppress("TestFunctionName")
    private fun PositionFactory(
        body: CelestialBody,
        longitudeDeg: Double,
        speedDegPerDay: Double
    ): PlanetPosition {
        val norm = AstroEphemerisEngine.normalizeDeg(longitudeDeg)
        val degInSign = norm % 30.0
        val degInt = degInSign.toInt()
        val minInt = ((degInSign - degInt) * 60.0).toInt()
        return PlanetPosition(
            body = body,
            longitudeDeg = norm,
            sign = ZodiacSign.fromLongitude(norm),
            degreeInSign = degInSign,
            degreeInt = degInt,
            minuteInt = minInt,
            houseNumber = 1,
            isRetrograde = body.canRetrograde && speedDegPerDay < 0.0,
            speedDegPerDay = speedDegPerDay
        )
    }
}
