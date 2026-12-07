package fr.antoinehory.divination.domain.stats

import fr.antoinehory.divination.data.database.entity.DivinationReadingEntity
import fr.antoinehory.divination.data.database.entity.DrawnItemRecord
import fr.antoinehory.divination.data.database.entity.DrawnItemsJsonCodec
import fr.antoinehory.divination.data.database.entity.LaunchLog
import fr.antoinehory.divination.data.model.GameType
import fr.antoinehory.divination.domain.divination.astragalomancy.AstragalAuguryGrade
import fr.antoinehory.divination.domain.divination.astragalomancy.AstragalDeity
import fr.antoinehory.divination.domain.divination.astragalomancy.AstragalFace
import fr.antoinehory.divination.domain.divination.astragalomancy.AstragalSpreadType
import fr.antoinehory.divination.domain.divination.astragalomancy.GreekOracleLetter
import fr.antoinehory.divination.domain.divination.astrology.AstroElement
import fr.antoinehory.divination.domain.divination.astrology.AstroModality
import fr.antoinehory.divination.domain.divination.astrology.AstrologyMode
import fr.antoinehory.divination.domain.divination.astrology.ZodiacSign
import fr.antoinehory.divination.domain.divination.charms.CharmElement
import fr.antoinehory.divination.domain.divination.charms.CharmMatZone
import fr.antoinehory.divination.domain.divination.charms.CharmSpreadType
import fr.antoinehory.divination.domain.divination.charms.CharmSymbol
import fr.antoinehory.divination.domain.divination.conchyomancy.ConchyomancySpreadType
import fr.antoinehory.divination.domain.divination.conchyomancy.CowrieToken
import fr.antoinehory.divination.domain.divination.conchyomancy.ObiFigure
import fr.antoinehory.divination.domain.divination.conchyomancy.OduSign
import fr.antoinehory.divination.domain.divination.kaucim.InterpretKauCimUseCase
import fr.antoinehory.divination.domain.divination.kaucim.JiaobeiResult
import fr.antoinehory.divination.domain.divination.kaucim.KauCimFortuneGrade
import fr.antoinehory.divination.domain.divination.kaucim.KauCimLots
import fr.antoinehory.divination.domain.divination.kaucim.KauCimSpreadType
import fr.antoinehory.divination.domain.divination.kaucim.KauCimTopic
import fr.antoinehory.divination.domain.divination.lithomancy.LithomancyElement
import fr.antoinehory.divination.domain.divination.lithomancy.LithomancySpreadType
import fr.antoinehory.divination.domain.divination.lithomancy.LithomancyStone
import fr.antoinehory.divination.domain.divination.model.DivinationSystem
import fr.antoinehory.divination.domain.divination.model.FluidityLevel
import fr.antoinehory.divination.domain.divination.runes.Rune
import fr.antoinehory.divination.domain.divination.runes.RuneAett
import fr.antoinehory.divination.domain.divination.runes.RuneElement
import fr.antoinehory.divination.domain.divination.spatial.MatZone
import fr.antoinehory.divination.domain.divination.tarot.TarotCard
import fr.antoinehory.divination.domain.divination.tarot.TarotElement
import fr.antoinehory.divination.domain.divination.tarot.TarotMajorArcana
import fr.antoinehory.divination.domain.divination.tarot.TarotRank
import fr.antoinehory.divination.domain.divination.tarot.TarotSuit
import fr.antoinehory.divination.domain.divination.yijing.YiJingLineSymbol
import fr.antoinehory.divination.domain.divination.yijing.YiJingTrigram
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDateTime
import java.time.ZoneOffset
import java.util.Date

class ComputeAdvancedStatsUseCaseTest {

    private val useCase = ComputeAdvancedStatsUseCase()
    private val utcZone = ZoneOffset.UTC
    private val nowMillis = LocalDateTime.of(2026, 6, 15, 18, 0).toInstant(utcZone).toEpochMilli()

    private fun dateAt(daysAgo: Long, hour: Int = 14): Date {
        val millis = LocalDateTime.of(2026, 6, 15, hour, 0)
            .minusDays(daysAgo)
            .toInstant(utcZone)
            .toEpochMilli()
        return Date(millis)
    }

    @Test
    fun globalStats_computesStreakPeakHourFavoriteAndTimeWindow() {
        val logs = listOf(
            LaunchLog(1, GameType.COIN_FLIP, "HEADS", dateAt(daysAgo = 0, hour = 20)),
            LaunchLog(2, GameType.COIN_FLIP, "TAILS", dateAt(daysAgo = 1, hour = 20)),
            LaunchLog(3, GameType.RUNES, "DAILY_ONE:FEHU+", dateAt(daysAgo = 2, hour = 10)),
            // Older than 7 days, within 30 days
            LaunchLog(4, GameType.DICE_ROLL, "Rolled 2d6. Total: 7.\nDetails: 3/6, 4/6", dateAt(daysAgo = 15, hour = 20))
        )

        val summary7d = useCase(
            allLogs = logs,
            allReadings = emptyList(),
            timeFilter = StatsTimeFilter.SEVEN_DAYS,
            unknownDiceSetLabel = "Unknown",
            nowMillis = nowMillis,
            zoneId = utcZone
        )
        assertEquals(3, summary7d.globalStats.totalSessions)
        assertEquals(3, summary7d.globalStats.currentDayStreak)
        assertEquals(GameType.COIN_FLIP, summary7d.globalStats.favoriteGameType)
        assertEquals(20, summary7d.globalStats.peakHourBucket)
        assertEquals(7, summary7d.globalStats.dailyActivityTrend.points.size)
        val periodAxes7d = requireNotNull(summary7d.globalStats.dayPeriodRadar?.axes?.associateBy { it.key })
        assertEquals(1f, periodAxes7d["MORNING"]?.value)
        assertEquals(2f, periodAxes7d["EVENING"]?.value)
        assertEquals(0f, periodAxes7d["AFTERNOON"]?.value)

        val summaryAll = useCase(
            allLogs = logs,
            allReadings = emptyList(),
            timeFilter = StatsTimeFilter.ALL,
            unknownDiceSetLabel = "Unknown",
            nowMillis = nowMillis,
            zoneId = utcZone
        )
        assertEquals(4, summaryAll.globalStats.totalSessions)
        assertNotNull(summaryAll.diceRollStats)
        val periodAxesAll = requireNotNull(summaryAll.globalStats.dayPeriodRadar?.axes?.associateBy { it.key })
        assertEquals(3f, periodAxesAll["EVENING"]?.value)
    }

    @Test
    fun runesStats_computesAettOrientationElementsAndTopRunesFromReadings() {
        val reading1 = DivinationReadingEntity(
            id = 1L,
            systemType = DivinationSystem.RUNES.name,
            spreadId = "NORNS_THREE",
            allowReversals = true,
            drawnItemsJson = DrawnItemsJsonCodec.encode(
                listOf(
                    DrawnItemRecord(Rune.FEHU.id, 0, isReversed = false),
                    DrawnItemRecord(Rune.FEHU.id, 1, isReversed = true),
                    DrawnItemRecord(Rune.TIWAZ.id, 2, isReversed = false)
                )
            ),
            dominantGroup = RuneAett.FREYR.name,
            fluidityLevel = FluidityLevel.FLOWING.name,
            seedHex = "AA11",
            timestamp = dateAt(1)
        )
        val reading2 = DivinationReadingEntity(
            id = 2L,
            systemType = DivinationSystem.RUNES.name,
            spreadId = "DAILY_ONE",
            allowReversals = true,
            drawnItemsJson = DrawnItemsJsonCodec.encode(
                listOf(DrawnItemRecord(Rune.HAGALAZ.id, 0, isReversed = false))
            ),
            dominantGroup = RuneAett.HEIMDALL.name,
            fluidityLevel = FluidityLevel.CHALLENGING.name,
            seedHex = "BB22",
            timestamp = dateAt(0)
        )

        val summary = useCase(
            allLogs = listOf(LaunchLog(1, GameType.RUNES, "DAILY_ONE:HAGALAZ+", dateAt(0))),
            allReadings = listOf(reading1, reading2),
            timeFilter = StatsTimeFilter.ALL,
            unknownDiceSetLabel = "Unknown",
            nowMillis = nowMillis,
            zoneId = utcZone
        )

        val runes = requireNotNull(summary.runesStats)
        // 3 upright (FEHU, TIWAZ, HAGALAZ), 1 reversed (FEHU) -> 75% / 25%
        assertEquals(3, runes.orientationBar.segments.first { it.key == "UPRIGHT" }.count)
        assertEquals(1, runes.orientationBar.segments.first { it.key == "REVERSED" }.count)
        assertEquals(Rune.FEHU.id, runes.topRunesBar.first().key)
        assertEquals(2, runes.topRunesBar.first().count)
        assertEquals(2, runes.fluidityTrend.points.size)

        val elementAxes = requireNotNull(summary.globalStats.elementRadar?.axes?.associateBy { it.key })
        // FEHU (FIRE) x2, TIWAZ (AIR) x1, HAGALAZ (WATER) x1
        assertEquals(2f, elementAxes[RuneElement.FIRE.name]?.value)
        assertEquals(1f, elementAxes[RuneElement.AIR.name]?.value)
        assertEquals(1f, elementAxes[RuneElement.WATER.name]?.value)
    }

    @Test
    fun miniGamesStats_computesMagicBallCoinFlipRpsAndDiceRollAnalytics() {
        val logs = listOf(
            // Magic 8-Ball: 2 positive (0, 5), 1 hazy (12), 1 negative (17)
            LaunchLog(1, GameType.MAGIC_EIGHT_BALL, "0", dateAt(0, 10)),
            LaunchLog(2, GameType.MAGIC_EIGHT_BALL, "5", dateAt(0, 11)),
            LaunchLog(3, GameType.MAGIC_EIGHT_BALL, "12", dateAt(0, 12)),
            LaunchLog(4, GameType.MAGIC_EIGHT_BALL, "17", dateAt(0, 13)),
            // Coin Flip: H, H, H, T, H -> streaks: 3, 1, 1 -> longest = 3
            LaunchLog(5, GameType.COIN_FLIP, "HEADS", dateAt(0, 10)),
            LaunchLog(6, GameType.COIN_FLIP, "HEADS", dateAt(0, 11)),
            LaunchLog(7, GameType.COIN_FLIP, "HEADS", dateAt(0, 12)),
            LaunchLog(8, GameType.COIN_FLIP, "TAILS", dateAt(0, 13)),
            LaunchLog(9, GameType.COIN_FLIP, "HEADS", dateAt(0, 14)),
            // RPS
            LaunchLog(10, GameType.ROCK_PAPER_SCISSORS, "ROCK", dateAt(0, 10)),
            LaunchLog(11, GameType.ROCK_PAPER_SCISSORS, "PAPER", dateAt(0, 11)),
            LaunchLog(12, GameType.ROCK_PAPER_SCISSORS, "SCISSORS", dateAt(0, 12)),
            // Dice Roll: sums 4, 8, 12 -> min 4, max 12, mean 8.0, median 8.0
            LaunchLog(13, GameType.DICE_ROLL, "Rolled Adventurer. Total: 4.\nDetails: 2/6, 2/20", dateAt(0, 10)),
            LaunchLog(14, GameType.DICE_ROLL, "Rolled Adventurer. Total: 8.\nDetails: 4/6, 4/20", dateAt(0, 11)),
            LaunchLog(15, GameType.DICE_ROLL, "Rolled Boss. Total: 12.\nDetails: 6/6, 6/6", dateAt(0, 12))
        )

        val summary = useCase(
            allLogs = logs,
            allReadings = emptyList(),
            timeFilter = StatsTimeFilter.ALL,
            unknownDiceSetLabel = "Unknown",
            nowMillis = nowMillis,
            zoneId = utcZone
        )

        val mb = requireNotNull(summary.magicBallStats)
        assertEquals(2, mb.polarityBar.segments.first { it.key == "POSITIVE" }.count)
        assertEquals(1, mb.polarityBar.segments.first { it.key == "HAZY" }.count)
        assertEquals(1, mb.polarityBar.segments.first { it.key == "NEGATIVE" }.count)
        assertEquals(50f, mb.positivityTrend.points.last().value, 0.01f)

        val cf = requireNotNull(summary.coinFlipStats)
        assertEquals(3, cf.longestStreak)
        assertEquals(80f, cf.convergenceTrend.points.last().value, 0.01f)
        assertEquals(2, cf.streakHistogram.bins.first { it.label == "1" }.count)
        assertEquals(1, cf.streakHistogram.bins.first { it.label == "3" }.count)

        val rps = requireNotNull(summary.rpsStats)
        assertEquals(3, rps.moveRadar.axes.size)
        assertEquals(1, rps.longestStreak)
        assertEquals("ROCK", rps.favoriteMove)
        assertEquals(100f, rps.balanceScorePercent, 0.01f)
        assertEquals(100f, rps.recentTrend.points.last().value, 0.01f)

        val dice = requireNotNull(summary.diceRollStats)
        assertEquals(4, dice.minSum)
        assertEquals(12, dice.maxSum)
        assertEquals(8.0f, dice.meanSum, 0.01f)
        assertEquals(8.0f, dice.medianSum, 0.01f)
        assertEquals("Adventurer", dice.topSetsBar.first().key)
        assertEquals("D6", dice.diceTypesBar.first().key)
        assertEquals(4, dice.diceTypesBar.first().count)
        assertEquals(3, dice.totalSessions)
        assertEquals(6, dice.totalDiceRolled)
    }

    @Test
    fun diceStats_isolatesPerSetAndPerDieTypeAndParsesLockedDice() {
        val chaosDetails = List(20) { "6/6" }.joinToString(", ")
        val logs = listOf(
            LaunchLog(1, GameType.DICE_ROLL, "Rolled Chaos. Total: 120.\nDetails: $chaosDetails", dateAt(0, 10)),
            LaunchLog(2, GameType.DICE_ROLL, "Rolled Adventurer. Total: 7.\nDetails: 1(L)/6, 6/6", dateAt(0, 11)),
            LaunchLog(3, GameType.DICE_ROLL, "Rolled Adventurer. Total: 12.\nDetails: 6(L)/6, 6/6", dateAt(0, 12)),
            LaunchLog(4, GameType.DICE_ROLL, "Rolled OracleD20. Total: 20.\nDetails: 20/20", dateAt(0, 13)),
            LaunchLog(5, GameType.DICE_ROLL, "Rolled OracleD20. Total: 1.\nDetails: 1/20", dateAt(0, 14))
        )

        val summary = useCase(
            allLogs = logs,
            allReadings = emptyList(),
            timeFilter = StatsTimeFilter.ALL,
            unknownDiceSetLabel = "Unknown",
            nowMillis = nowMillis,
            zoneId = utcZone
        )

        val dice = requireNotNull(summary.diceRollStats)
        assertEquals(5, dice.totalSessions)
        assertEquals(26, dice.totalDiceRolled)
        assertEquals(3, dice.perSetStats.size)

        // Adventurer remains isolated from the 20d6 Chaos set (minSum=7, maxSum=12, mean=9.5, theo=7.0, luck=75%)
        val adventurer = dice.perSetStats.first { it.setName == "Adventurer" }
        assertEquals(2, adventurer.rollCount)
        assertEquals(7, adventurer.minSum)
        assertEquals(12, adventurer.maxSum)
        assertEquals(9.5f, adventurer.meanSum, 0.01f)
        assertEquals(7.0f, adventurer.theoreticalMean, 0.01f)
        assertEquals(75.0f, adventurer.meanLuckPercent, 0.01f)

        // Per die type stats: D6 (24 dice across 3 sessions) & D20 (2 dice across 2 sessions)
        val d6 = dice.perDieTypeStats.first { it.sides == 6 }
        assertEquals(3, d6.sessionsCount)
        assertEquals(24, d6.totalDiceRolled)
        assertEquals(23, d6.maxCritCount)
        assertEquals(1, d6.minFumbleCount)
        assertEquals(3.5f, d6.theoreticalMean, 0.01f)
        assertEquals(6, d6.faceHistogram.bins.size)
        assertEquals(4.0f, requireNotNull(d6.faceHistogram.bins.first().theoreticalCount), 0.01f)

        val d20 = dice.perDieTypeStats.first { it.sides == 20 }
        assertEquals(2, d20.sessionsCount)
        assertEquals(2, d20.totalDiceRolled)
        assertEquals(10.5f, d20.observedMean, 0.01f)
        assertEquals(10.5f, d20.theoreticalMean, 0.01f)
        assertEquals(1, d20.maxCritCount)
        assertEquals(1, d20.minFumbleCount)
        assertEquals(5, d20.faceHistogram.bins.size)
    }

    @Test
    fun tarotStats_computesSuitsMajorMinorOrientationTopCardsAndContributesToGlobalElements() {
        val reading = DivinationReadingEntity(
            id = 10L,
            systemType = DivinationSystem.TAROT.name,
            spreadId = "THREE_LINE",
            allowReversals = true,
            drawnItemsJson = DrawnItemsJsonCodec.encode(
                listOf(
                    DrawnItemRecord(TarotCard.Major(TarotMajorArcana.LE_SOLEIL).id, 0, isReversed = false),
                    DrawnItemRecord(TarotCard.Minor(TarotSuit.BATONS, TarotRank.AS).id, 1, isReversed = false),
                    DrawnItemRecord(TarotCard.Minor(TarotSuit.COUPES, TarotRank.REINE).id, 2, isReversed = true)
                )
            ),
            dominantGroup = "FIRE",
            fluidityLevel = FluidityLevel.FLOWING.name,
            seedHex = "FF99",
            timestamp = dateAt(0)
        )

        val summary = useCase(
            allLogs = listOf(LaunchLog(20, GameType.TAROT, "THREE_LINE:LE_SOLEIL+,BATONS_AS+,COUPES_REINE-", dateAt(0))),
            allReadings = listOf(reading),
            timeFilter = StatsTimeFilter.ALL,
            unknownDiceSetLabel = "Unknown",
            nowMillis = nowMillis,
            zoneId = utcZone
        )

        val tarot = requireNotNull(summary.tarotStats)
        assertEquals(1, tarot.majorMinorBar.segments.first { it.key == "MAJOR" }.count)
        assertEquals(2, tarot.majorMinorBar.segments.first { it.key == "MINOR" }.count)
        assertEquals(2, tarot.orientationBar.segments.first { it.key == "UPRIGHT" }.count)
        assertEquals(1, tarot.orientationBar.segments.first { it.key == "REVERSED" }.count)
        assertEquals("THREE_LINE", tarot.spreadFormatBar.first().key)
        assertEquals(1, tarot.spreadFormatBar.first().count)

        val suitAxes = tarot.suitElementRadar.axes.associateBy { it.key }
        assertEquals(2f, suitAxes[TarotElement.FIRE.name]?.value)
        assertEquals(1f, suitAxes[TarotElement.WATER.name]?.value)

        // Global element radar: LE_SOLEIL (FIRE) + BATONS_AS (FIRE) = 2 FIRE, COUPES_REINE (WATER) = 1 WATER
        val elementAxes = requireNotNull(summary.globalStats.elementRadar?.axes?.associateBy { it.key })
        assertEquals(2f, elementAxes[RuneElement.FIRE.name]?.value)
        assertEquals(1f, elementAxes[RuneElement.WATER.name]?.value)
    }

    @Test
    fun yijingStats_computesTrigramsYinYangStabilityMutantHistogramAndGlobalElements() {
        // Reading 1: #11 Tai -> lower QIAN (111 = 7,9,7), upper KUN (000 = 8,6,8) -> 2 mutants, 3 Yang, 3 Yin
        val reading1 = DivinationReadingEntity(
            id = 30L,
            systemType = DivinationSystem.YIJING.name,
            spreadId = "THREE_COINS",
            allowReversals = true,
            drawnItemsJson = DrawnItemsJsonCodec.encode(
                listOf(
                    DrawnItemRecord(YiJingLineSymbol.LINE_7.id, 0, isReversed = false),
                    DrawnItemRecord(YiJingLineSymbol.LINE_9.id, 1, isReversed = true),
                    DrawnItemRecord(YiJingLineSymbol.LINE_7.id, 2, isReversed = false),
                    DrawnItemRecord(YiJingLineSymbol.LINE_8.id, 3, isReversed = false),
                    DrawnItemRecord(YiJingLineSymbol.LINE_6.id, 4, isReversed = true),
                    DrawnItemRecord(YiJingLineSymbol.LINE_8.id, 5, isReversed = false)
                )
            ),
            dominantGroup = "HEX_11",
            fluidityLevel = FluidityLevel.BALANCED.name,
            seedHex = "CC33",
            timestamp = dateAt(1)
        )
        // Reading 2: #1 Qian -> lower QIAN, upper QIAN (7,7,7,7,7,7) -> 0 mutants, 6 Yang, 0 Yin
        val reading2 = DivinationReadingEntity(
            id = 31L,
            systemType = DivinationSystem.YIJING.name,
            spreadId = "YARROW_STALKS",
            allowReversals = true,
            drawnItemsJson = DrawnItemsJsonCodec.encode(
                (0..5).map { DrawnItemRecord(YiJingLineSymbol.LINE_7.id, it, isReversed = false) }
            ),
            dominantGroup = "HEX_01",
            fluidityLevel = FluidityLevel.FLOWING.name,
            seedHex = "DD44",
            timestamp = dateAt(0)
        )

        val summary = useCase(
            allLogs = listOf(
                LaunchLog(30, GameType.YIJING, "THREE_COINS:HEX_11->HEX_11:797868", dateAt(1)),
                LaunchLog(31, GameType.YIJING, "YARROW_STALKS:HEX_01->HEX_01:777777", dateAt(0))
            ),
            allReadings = listOf(reading1, reading2),
            timeFilter = StatsTimeFilter.ALL,
            unknownDiceSetLabel = "Unknown",
            nowMillis = nowMillis,
            zoneId = utcZone
        )

        val yj = requireNotNull(summary.yijingStats)
        assertEquals(9, yj.yinYangBar.segments.first { it.key == "YANG" }.count)
        assertEquals(3, yj.yinYangBar.segments.first { it.key == "YIN" }.count)
        assertEquals(10, yj.stabilityBar.segments.first { it.key == "STABLE" }.count)
        assertEquals(2, yj.stabilityBar.segments.first { it.key == "MUTANT" }.count)
        assertEquals(1, yj.mutantCountHistogram.bins.first { it.label == "0" }.count)
        assertEquals(1, yj.mutantCountHistogram.bins.first { it.label == "2" }.count)
        assertEquals(2, yj.mutationTrend.points.size)

        val trigramAxes = yj.trigramRadar.axes.associateBy { it.key }
        assertEquals(3f, trigramAxes[YiJingTrigram.QIAN.name]?.value)
        assertEquals(1f, trigramAxes[YiJingTrigram.KUN.name]?.value)

        // Global element radar: QIAN (AIR) x3, KUN (EARTH) x1
        val elementAxes = requireNotNull(summary.globalStats.elementRadar?.axes?.associateBy { it.key })
        assertEquals(3f, elementAxes[RuneElement.AIR.name]?.value)
        assertEquals(1f, elementAxes[RuneElement.EARTH.name]?.value)
        assertEquals(2, summary.globalStats.categoryMixBar.segments.first { it.key == "DIVINATION" }.count)
    }

    @Test
    fun lithomancyStats_computesSpatialZonesClustersPivotsAndCastingPole() {
        // Spatial cast with tight cluster in HEART (SUN_TIGER_EYE & LIFE_CARNELIAN) + SATURN_OBSIDIAN OUTSIDE
        val spatialReading = DivinationReadingEntity(
            id = 40L,
            systemType = DivinationSystem.LITHOMANCY.name,
            spreadId = LithomancySpreadType.CAST_MAT.id,
            allowReversals = false,
            drawnItemsJson = DrawnItemsJsonCodec.encode(
                listOf(
                    DrawnItemRecord(
                        symbolId = LithomancyStone.SUN_TIGER_EYE.id,
                        slotIndex = 0,
                        isReversed = false,
                        x = 0.10f,
                        y = 0.05f,
                        zone = MatZone.HEART.name
                    ),
                    DrawnItemRecord(
                        symbolId = LithomancyStone.LIFE_CARNELIAN.id,
                        slotIndex = 1,
                        isReversed = false,
                        x = 0.18f,
                        y = 0.08f,
                        zone = MatZone.HEART.name
                    ),
                    DrawnItemRecord(
                        symbolId = LithomancyStone.MOON_WHITE_QUARTZ.id,
                        slotIndex = 2,
                        isReversed = false,
                        x = 0.55f,
                        y = 0.10f,
                        zone = MatZone.ACTIVE.name
                    ),
                    DrawnItemRecord(
                        symbolId = LithomancyStone.SATURN_OBSIDIAN.id,
                        slotIndex = 3,
                        isReversed = true,
                        x = 1.05f,
                        y = 0.10f,
                        zone = MatZone.OUTSIDE.name
                    )
                )
            ),
            dominantGroup = LithomancyElement.FIRE.name,
            fluidityLevel = FluidityLevel.FLOWING.name,
            seedHex = "LITH01",
            timestamp = dateAt(1)
        )
        // Bag 3-stone reading (no spatial coords)
        val bagReading = DivinationReadingEntity(
            id = 41L,
            systemType = DivinationSystem.LITHOMANCY.name,
            spreadId = LithomancySpreadType.BAG_THREE.id,
            allowReversals = false,
            drawnItemsJson = DrawnItemsJsonCodec.encode(
                listOf(
                    DrawnItemRecord(LithomancyStone.SUN_TIGER_EYE.id, 0, isReversed = false),
                    DrawnItemRecord(LithomancyStone.JUPITER_AMETHYST.id, 1, isReversed = true),
                    DrawnItemRecord(LithomancyStone.LOVE_ROSE_QUARTZ.id, 2, isReversed = false)
                )
            ),
            dominantGroup = LithomancyElement.WATER.name,
            fluidityLevel = FluidityLevel.BALANCED.name,
            seedHex = "LITH02",
            timestamp = dateAt(0)
        )

        val summary = useCase(
            allLogs = listOf(
                LaunchLog(40, GameType.LITHOMANCY, "${LithomancySpreadType.CAST_MAT.id}:SUN_TIGER_EYE", dateAt(1)),
                LaunchLog(41, GameType.LITHOMANCY, "${LithomancySpreadType.BAG_THREE.id}:SUN_TIGER_EYE", dateAt(0))
            ),
            allReadings = listOf(spatialReading, bagReading),
            timeFilter = StatsTimeFilter.ALL,
            unknownDiceSetLabel = "Unknown",
            nowMillis = nowMillis,
            zoneId = utcZone
        )

        val litho = requireNotNull(summary.lithomancyStats)
        val zoneAxes = requireNotNull(litho.zoneRadar?.axes?.associateBy { it.key })
        assertEquals(2f, zoneAxes[MatZone.HEART.name]?.value)
        assertEquals(1f, zoneAxes[MatZone.ACTIVE.name]?.value)
        assertEquals(1f, zoneAxes[MatZone.OUTSIDE.name]?.value)

        val clusterBar = requireNotNull(litho.clusterRateBar)
        assertEquals(1, clusterBar.segments.first { it.key == "WITH_CLUSTER" }.count)
        assertEquals(0, clusterBar.segments.first { it.key == "WITHOUT_CLUSTER" }.count)

        assertEquals(LithomancyStone.SUN_TIGER_EYE.id, litho.topPivotStonesBar.first().key)
        assertEquals(2, litho.topPivotStonesBar.first().count)
        assertEquals(2, litho.spreadFormatBar.size)

        val poleAxes = summary.globalStats.hubPoleRadar.axes.associateBy { it.key }
        assertEquals(2f, poleAxes["CASTING"]?.value)
        assertEquals(2, summary.globalStats.categoryMixBar.segments.first { it.key == "DIVINATION" }.count)

        val globalElAxes = requireNotNull(summary.globalStats.elementRadar?.axes?.associateBy { it.key })
        // SUN_TIGER_EYE (3x1 + 1) + LIFE_CARNELIAN (3x1) = 7 FIRE
        assertEquals(7f, requireNotNull(globalElAxes[RuneElement.FIRE.name]?.value), 0.01f)
    }

    @Test
    fun charmCastingStats_computesWeightedElementsZonesFaceRatioAndCastingPole() {
        val spatialReading = DivinationReadingEntity(
            id = 50L,
            systemType = DivinationSystem.CHARM_CASTING.name,
            spreadId = CharmSpreadType.SELF_CONCENTRIC.id,
            allowReversals = true,
            drawnItemsJson = DrawnItemsJsonCodec.encode(
                listOf(
                    DrawnItemRecord(
                        symbolId = CharmSymbol.SIGNIFIER_RING.id,
                        slotIndex = 0,
                        isReversed = false,
                        x = 0.05f,
                        y = 0.05f,
                        zone = CharmMatZone.SELF_HEART.name,
                        angleDeg = 0f,
                        layerIndex = 0
                    ),
                    DrawnItemRecord(
                        symbolId = CharmSymbol.KEY.id,
                        slotIndex = 1,
                        isReversed = false,
                        x = 0.15f,
                        y = 0.10f,
                        zone = CharmMatZone.SELF_HEART.name,
                        angleDeg = 45f,
                        layerIndex = 1
                    ),
                    DrawnItemRecord(
                        symbolId = CharmSymbol.SCISSORS.id,
                        slotIndex = 2,
                        isReversed = true,
                        x = 0.55f,
                        y = 0.00f,
                        zone = CharmMatZone.SELF_ACTIVE.name,
                        angleDeg = 90f,
                        layerIndex = 2
                    )
                )
            ),
            dominantGroup = CharmElement.AIR.name,
            fluidityLevel = FluidityLevel.BALANCED.name,
            seedHex = "CHRM01",
            timestamp = dateAt(1)
        )
        val bagReading = DivinationReadingEntity(
            id = 51L,
            systemType = DivinationSystem.CHARM_CASTING.name,
            spreadId = CharmSpreadType.BAG_THREE.id,
            allowReversals = true,
            drawnItemsJson = DrawnItemsJsonCodec.encode(
                listOf(
                    DrawnItemRecord(CharmSymbol.KEY.id, 0, isReversed = false),
                    DrawnItemRecord(CharmSymbol.ANCHOR.id, 1, isReversed = false),
                    DrawnItemRecord(CharmSymbol.HEART.id, 2, isReversed = true)
                )
            ),
            dominantGroup = CharmElement.AIR.name,
            fluidityLevel = FluidityLevel.FLOWING.name,
            seedHex = "CHRM02",
            timestamp = dateAt(0)
        )

        val summary = useCase(
            allLogs = listOf(
                LaunchLog(50, GameType.CHARM_CASTING, "${CharmSpreadType.SELF_CONCENTRIC.id}:SIGNIFIER_RING+,KEY+,SCISSORS-", dateAt(1)),
                LaunchLog(51, GameType.CHARM_CASTING, "${CharmSpreadType.BAG_THREE.id}:KEY+,ANCHOR+,HEART-", dateAt(0))
            ),
            allReadings = listOf(spatialReading, bagReading),
            timeFilter = StatsTimeFilter.ALL,
            unknownDiceSetLabel = "Unknown",
            nowMillis = nowMillis,
            zoneId = utcZone
        )

        val charms = requireNotNull(summary.charmCastingStats)
        // 4 face-up (SIGNIFIER_RING, KEY x2, ANCHOR), 2 face-down (SCISSORS, HEART)
        val faceBar = requireNotNull(charms.faceOrientationBar)
        assertEquals(4, faceBar.segments.first { it.key == "FACE_UP" }.count)
        assertEquals(2, faceBar.segments.first { it.key == "FACE_DOWN" }.count)

        val zonesByKey = charms.zoneBar.associateBy { it.key }
        assertEquals(2, zonesByKey[CharmMatZone.SELF_HEART.name]?.count)
        assertEquals(1, zonesByKey[CharmMatZone.SELF_ACTIVE.name]?.count)

        // SIGNIFIER_RING excluded from top charms because non-signifier charms exist
        assertEquals(CharmSymbol.KEY.id, charms.topCharmsBar.first().key)
        assertEquals(2, charms.topCharmsBar.first().count)
        assertEquals(2, charms.spreadFormatBar.size)

        val poleAxes = summary.globalStats.hubPoleRadar.axes.associateBy { it.key }
        assertEquals(2f, poleAxes["CASTING"]?.value)
        assertEquals(2, summary.globalStats.categoryMixBar.segments.first { it.key == "DIVINATION" }.count)

        // Global element radar: AIR = KEY(3) + SCISSORS(2) + KEY(1) = 6; FIRE = SIGNIFIER_RING(3); EARTH = ANCHOR(1); WATER = HEART(1)
        val globalElAxes = requireNotNull(summary.globalStats.elementRadar?.axes?.associateBy { it.key })
        assertEquals(6f, requireNotNull(globalElAxes[RuneElement.AIR.name]?.value), 0.01f)
        assertEquals(3f, requireNotNull(globalElAxes[RuneElement.FIRE.name]?.value), 0.01f)
        assertEquals(1f, requireNotNull(globalElAxes[RuneElement.EARTH.name]?.value), 0.01f)
        assertEquals(1f, requireNotNull(globalElAxes[RuneElement.WATER.name]?.value), 0.01f)
    }

    @Test
    fun conchyomancyStats_computesOpenClosedIreOsogboObiOduAndCastingPole() {
        // 1) Obi Alafia (4 open, 0 closed) -> IRE / dominantGroupKey = OBI_ALAFIA
        val obiReading = DivinationReadingEntity(
            id = 60L,
            systemType = DivinationSystem.CONCHYOMANCY.name,
            spreadId = ConchyomancySpreadType.CONCHY_OBI_FOUR.id,
            allowReversals = true,
            drawnItemsJson = DrawnItemsJsonCodec.encode(
                CowrieToken.FOUR.mapIndexed { idx, token ->
                    DrawnItemRecord(symbolId = token.id, slotIndex = idx, isReversed = false)
                }
            ),
            dominantGroup = "OBI_${ObiFigure.ALAFIA.name}",
            fluidityLevel = FluidityLevel.FLOWING.name,
            seedHex = "CNCH01",
            timestamp = dateAt(1)
        )
        // 2) Merindinlogun 16 cowries: 3 open, 13 closed (Ogunda) -> OSOGBO / dominantGroupKey = ODU_OGUNDA
        val oduReading = DivinationReadingEntity(
            id = 61L,
            systemType = DivinationSystem.CONCHYOMANCY.name,
            spreadId = ConchyomancySpreadType.CONCHY_ODU_SIXTEEN.id,
            allowReversals = true,
            drawnItemsJson = DrawnItemsJsonCodec.encode(
                CowrieToken.ALL_SIXTEEN.mapIndexed { idx, token ->
                    DrawnItemRecord(symbolId = token.id, slotIndex = idx, isReversed = idx >= 3)
                }
            ),
            dominantGroup = "ODU_${OduSign.OGUNDA.name}",
            fluidityLevel = FluidityLevel.CHALLENGING.name,
            seedHex = "CNCH02",
            timestamp = dateAt(0)
        )

        val summary = useCase(
            allLogs = listOf(
                LaunchLog(60, GameType.CONCHYOMANCY, "${ConchyomancySpreadType.CONCHY_OBI_FOUR.id}:OBI=ALAFIA,OPEN=4,CLOSED=0,POL=IRE", dateAt(1)),
                LaunchLog(61, GameType.CONCHYOMANCY, "${ConchyomancySpreadType.CONCHY_ODU_SIXTEEN.id}:ODU=OGUNDA,OPEN=3,CLOSED=13,POL=OSOGBO", dateAt(0))
            ),
            allReadings = listOf(obiReading, oduReading),
            timeFilter = StatsTimeFilter.ALL,
            unknownDiceSetLabel = "Unknown",
            nowMillis = nowMillis,
            zoneId = utcZone
        )

        val conchy = requireNotNull(summary.conchyomancyStats)
        val openClosed = requireNotNull(conchy.openClosedBar)
        assertEquals(7, openClosed.segments.first { it.key == "COWRIE_OPEN" }.count)
        assertEquals(13, openClosed.segments.first { it.key == "COWRIE_CLOSED" }.count)

        assertEquals(1, conchy.ireOsogboBar.segments.first { it.key == "IRE" }.count)
        assertEquals(1, conchy.ireOsogboBar.segments.first { it.key == "OSOGBO" }.count)
        assertEquals(1, conchy.obiHistogram?.bins?.first { it.key == ObiFigure.ALAFIA.id }?.count)
        assertEquals(1, conchy.oduHistogram?.bins?.first { it.key == OduSign.OGUNDA.id }?.count)
        assertEquals(2, conchy.spreadFormatBar.size)

        val poleAxes = summary.globalStats.hubPoleRadar.axes.associateBy { it.key }
        assertEquals(2f, poleAxes["CASTING"]?.value)
    }

    @Test
    fun astragalomancyStats_computesFaceHistogramTheoreticalCountsAphroditeAndCastingPole() {
        // 1) Boura Aphrodite (1, 3, 4, 6) -> sum = 14, deity = APHRODITE, grade = AUSPICIOUS
        val bouraAphrodite = DivinationReadingEntity(
            id = 70L,
            systemType = DivinationSystem.ASTRAGALOMANCY.name,
            spreadId = AstragalSpreadType.BOURA_4.id,
            allowReversals = true,
            drawnItemsJson = DrawnItemsJsonCodec.encode(
                listOf(
                    DrawnItemRecord(AstragalFace.CHIOS_1.id, 0, isReversed = false),
                    DrawnItemRecord(AstragalFace.HYPTIOS_3.id, 1, isReversed = false),
                    DrawnItemRecord(AstragalFace.PRANES_4.id, 2, isReversed = false),
                    DrawnItemRecord(AstragalFace.KOOS_6.id, 3, isReversed = false)
                )
            ),
            dominantGroup = "BOURA_B_1_3_4_6",
            fluidityLevel = FluidityLevel.FLOWING.name,
            seedHex = "ASTR01",
            timestamp = dateAt(1)
        )
        // 2) Asia Minor (3, 3, 4, 4, 6) -> sum = 20, deity = TYCHE, grade = FAVORABLE
        val asiaThrow = DivinationReadingEntity(
            id = 71L,
            systemType = DivinationSystem.ASTRAGALOMANCY.name,
            spreadId = AstragalSpreadType.ASIA_MINOR_5.id,
            allowReversals = true,
            drawnItemsJson = DrawnItemsJsonCodec.encode(
                listOf(
                    DrawnItemRecord(AstragalFace.HYPTIOS_3.id, 0, isReversed = false),
                    DrawnItemRecord(AstragalFace.HYPTIOS_3.id, 1, isReversed = false),
                    DrawnItemRecord(AstragalFace.PRANES_4.id, 2, isReversed = false),
                    DrawnItemRecord(AstragalFace.PRANES_4.id, 3, isReversed = false),
                    DrawnItemRecord(AstragalFace.KOOS_6.id, 4, isReversed = false)
                )
            ),
            dominantGroup = "ASIA_AM_3_3_4_4_6",
            fluidityLevel = FluidityLevel.FLOWING.name,
            seedHex = "ASTR02",
            timestamp = dateAt(0)
        )

        val summary = useCase(
            allLogs = listOf(
                LaunchLog(70, GameType.ASTRAGALOMANCY, "ASTRAGAL_BOURA_4:FACES=1-3-4-6,SUM=14,DEITY=APHRODITE,GRADE=AUSPICIOUS,REAL=1,KEY=B_1_3_4_6", dateAt(1)),
                LaunchLog(71, GameType.ASTRAGALOMANCY, "ASTRAGAL_ASIA_MINOR_5:FACES=3-3-4-4-6,SUM=20,DEITY=TYCHE,GRADE=FAVORABLE,REAL=1,KEY=AM_3_3_4_4_6", dateAt(0))
            ),
            allReadings = listOf(bouraAphrodite, asiaThrow),
            timeFilter = StatsTimeFilter.ALL,
            unknownDiceSetLabel = "Unknown",
            nowMillis = nowMillis,
            zoneId = utcZone
        )

        val astra = requireNotNull(summary.astragalomancyStats)
        assertEquals(2, astra.totalCasts)
        assertEquals(1, astra.aphroditeCount)
        assertEquals(17.0f, astra.averageSum, 0.01f)

        // 9 faces total: CHIOS_1=1, HYPTIOS_3=3, PRANES_4=3, KOOS_6=2
        val bins = astra.faceHistogram.bins.associateBy { it.key }
        assertEquals(1, bins[AstragalFace.CHIOS_1.id]?.count)
        assertEquals(0.9f, requireNotNull(bins[AstragalFace.CHIOS_1.id]?.theoreticalCount), 0.01f)
        assertEquals(3, bins[AstragalFace.HYPTIOS_3.id]?.count)
        assertEquals(3.6f, requireNotNull(bins[AstragalFace.HYPTIOS_3.id]?.theoreticalCount), 0.01f)
        assertEquals(3, bins[AstragalFace.PRANES_4.id]?.count)
        assertEquals(2, bins[AstragalFace.KOOS_6.id]?.count)

        assertEquals(1, astra.auguryGradeBar.segments.first { it.key == AstragalAuguryGrade.AUSPICIOUS.name }.count)
        assertEquals(1, astra.auguryGradeBar.segments.first { it.key == AstragalAuguryGrade.FAVORABLE.name }.count)
        assertTrue(astra.topDeitiesBar.any { it.key == AstragalDeity.APHRODITE.name })
        assertTrue(astra.topDeitiesBar.any { it.key == AstragalDeity.TYCHE.name })
        assertEquals(2, astra.spreadFormatBar.size)

        val poleAxes = summary.globalStats.hubPoleRadar.axes.associateBy { it.key }
        assertEquals(2f, poleAxes["CASTING"]?.value)
        assertEquals(2, summary.globalStats.categoryMixBar.segments.first { it.key == "DIVINATION" }.count)

        // Fallback path when only LaunchLogs exist
        val logOnlySummary = useCase(
            allLogs = listOf(
                LaunchLog(72, GameType.ASTRAGALOMANCY, "ASTRAGAL_ALPHABET_24:FACES=1-3-4-6,SUM=14,DEITY=APHRODITE,GRADE=AUSPICIOUS,REAL=1,ALPHA=${GreekOracleLetter.ALPHA.name}", dateAt(0))
            ),
            allReadings = emptyList(),
            timeFilter = StatsTimeFilter.ALL,
            unknownDiceSetLabel = "Unknown",
            nowMillis = nowMillis,
            zoneId = utcZone
        )
        val astraFallback = requireNotNull(logOnlySummary.astragalomancyStats)
        assertEquals(1, astraFallback.totalCasts)
        assertEquals(1, astraFallback.aphroditeCount)
        assertEquals("ALPHA:${GreekOracleLetter.ALPHA.name}", astraFallback.topCombosBar.first().key)
    }

    @Test
    fun kauCimStats_computesGradeHistogramTheoreticalCountsJiaobeiAndOraclesPole() {
        val lot1 = KauCimLots.fromNumber(1)!! // SHANG_SHANG (score 5)
        val lot7 = KauCimLots.fromNumber(7)!! // XIA_XIA (score 1)

        val ritualReading = DivinationReadingEntity(
            id = 80L,
            systemType = DivinationSystem.KAU_CIM.name,
            spreadId = KauCimSpreadType.TEMPLE_RITUAL.id,
            allowReversals = false,
            drawnItemsJson = DrawnItemsJsonCodec.encode(
                listOf(
                    DrawnItemRecord(
                        symbolId = lot1.id,
                        slotIndex = 0,
                        isReversed = false,
                        zone = InterpretKauCimUseCase.encodeZoneMeta(
                            topic = KauCimTopic.CAREER,
                            jiaobeiThrows = listOf(JiaobeiResult.YIN_JIAO, JiaobeiResult.SHENG_JIAO),
                            rejectedLotsCount = 1
                        )
                    )
                )
            ),
            dominantGroup = lot1.grade.name,
            fluidityLevel = FluidityLevel.FLOWING.name,
            seedHex = "KC0001",
            timestamp = dateAt(1)
        )
        val quickReading = DivinationReadingEntity(
            id = 81L,
            systemType = DivinationSystem.KAU_CIM.name,
            spreadId = KauCimSpreadType.QUICK_DRAW.id,
            allowReversals = false,
            drawnItemsJson = DrawnItemsJsonCodec.encode(
                listOf(
                    DrawnItemRecord(
                        symbolId = lot7.id,
                        slotIndex = 0,
                        isReversed = false,
                        zone = InterpretKauCimUseCase.encodeZoneMeta(
                            topic = KauCimTopic.FINANCE,
                            jiaobeiThrows = emptyList(),
                            rejectedLotsCount = 0
                        )
                    )
                )
            ),
            dominantGroup = lot7.grade.name,
            fluidityLevel = FluidityLevel.CHALLENGING.name,
            seedHex = "KC0002",
            timestamp = dateAt(0)
        )

        val summary = useCase(
            allLogs = listOf(
                LaunchLog(80, GameType.KAU_CIM, "KAU_CIM_TEMPLE_RITUAL:LOT=1,GRADE=SHANG_SHANG,TOPIC=CAREER,JIAOBEI=YIN_JIAO-SHENG_JIAO,REJECTED=1", dateAt(1)),
                LaunchLog(81, GameType.KAU_CIM, "KAU_CIM_QUICK_DRAW:LOT=7,GRADE=XIA_XIA,TOPIC=FINANCE,JIAOBEI=,REJECTED=0", dateAt(0))
            ),
            allReadings = listOf(ritualReading, quickReading),
            timeFilter = StatsTimeFilter.ALL,
            unknownDiceSetLabel = "Unknown",
            nowMillis = nowMillis,
            zoneId = utcZone
        )

        val kc = requireNotNull(summary.kauCimStats)
        assertEquals(2, kc.totalDraws)
        assertEquals(3.0f, kc.averageGradeScore, 0.01f)
        assertEquals(50.0f, kc.shengJiaoRatePercent, 0.01f)

        val bins = kc.gradeHistogram.bins.associateBy { it.key }
        assertEquals(1, bins[KauCimFortuneGrade.SHANG_SHANG.name]?.count)
        assertEquals(0.12f, requireNotNull(bins[KauCimFortuneGrade.SHANG_SHANG.name]?.theoreticalCount), 0.01f)
        assertEquals(1, bins[KauCimFortuneGrade.XIA_XIA.name]?.count)
        assertEquals(0.28f, requireNotNull(bins[KauCimFortuneGrade.XIA_XIA.name]?.theoreticalCount), 0.01f)
        assertEquals(0.60f, requireNotNull(bins[KauCimFortuneGrade.ZHONG_JI.name]?.theoreticalCount), 0.01f)

        val jiaobei = requireNotNull(kc.jiaobeiBar)
        assertEquals(1, jiaobei.segments.first { it.key == JiaobeiResult.SHENG_JIAO.name }.count)
        assertEquals(0, jiaobei.segments.first { it.key == JiaobeiResult.XIAO_JIAO.name }.count)
        assertEquals(1, jiaobei.segments.first { it.key == JiaobeiResult.YIN_JIAO.name }.count)
        assertEquals(2, kc.fortuneTrend.points.size)
        assertEquals(2, kc.topTopicsBar.size)
        assertEquals(2, kc.spreadFormatBar.size)

        val poleAxes = summary.globalStats.hubPoleRadar.axes.associateBy { it.key }
        assertEquals(2f, poleAxes["ORACLES"]?.value)
        assertEquals(2, summary.globalStats.categoryMixBar.segments.first { it.key == "DIVINATION" }.count)

        // Fallback path when only LaunchLogs exist
        val logOnly = useCase(
            allLogs = listOf(
                LaunchLog(82, GameType.KAU_CIM, "KAU_CIM_TEMPLE_RITUAL:LOT=18,GRADE=SHANG_SHANG,TOPIC=LOVE,JIAOBEI=XIAO_JIAO-SHENG_JIAO,REJECTED=0", dateAt(0))
            ),
            allReadings = emptyList(),
            timeFilter = StatsTimeFilter.ALL,
            unknownDiceSetLabel = "Unknown",
            nowMillis = nowMillis,
            zoneId = utcZone
        )
        val kcFallback = requireNotNull(logOnly.kauCimStats)
        assertEquals(1, kcFallback.totalDraws)
        assertEquals(5.0f, kcFallback.averageGradeScore, 0.01f)
        assertEquals(50.0f, kcFallback.shengJiaoRatePercent, 0.01f)
        assertEquals(KauCimTopic.LOVE.name, kcFallback.topTopicsBar.first().key)
    }

    @Test
    fun astrologyStats_computesElementModalityAspectToneAndStarsNumbersPole() {
        val summary = useCase(
            allLogs = listOf(
                LaunchLog(90, GameType.ASTROLOGY, "NATAL_CHART:SUN=CANCER,MOON=PISCES,ASC=LIBRA,HS=PLACIDUS,ELEM=WATER,MOD=CARDINAL,HARM=6,DYN=2", dateAt(1)),
                LaunchLog(91, GameType.ASTROLOGY, "ASTRO_DICE:SUN=LEO,MOON=ARIES,HS=WHOLE_SIGN,DICE=JUPITER/LEO/9,ELEM=FIRE,MOD=FIXED,HARM=3,DYN=4", dateAt(0))
            ),
            allReadings = emptyList(),
            timeFilter = StatsTimeFilter.ALL,
            unknownDiceSetLabel = "Unknown",
            nowMillis = nowMillis,
            zoneId = utcZone
        )

        val astro = requireNotNull(summary.astrologyStats)
        assertEquals(2, astro.totalCharts)

        val elemAxes = astro.elementRadar.axes.associateBy { it.key }
        assertEquals(1f, elemAxes[AstroElement.WATER.name]?.value)
        assertEquals(1f, elemAxes[AstroElement.FIRE.name]?.value)

        val modAxes = astro.modalityRadar.axes.associateBy { it.key }
        assertEquals(1f, modAxes[AstroModality.CARDINAL.name]?.value)
        assertEquals(1f, modAxes[AstroModality.FIXED.name]?.value)

        val toneBar = requireNotNull(astro.aspectToneBar)
        assertEquals(9, toneBar.segments.first { it.key == "HARMONIC" }.count)
        assertEquals(6, toneBar.segments.first { it.key == "DYNAMIC" }.count)
        assertEquals(2, astro.topSignsBar.size)
        assertEquals(2, astro.modeBar.size)

        val poleAxes = summary.globalStats.hubPoleRadar.axes.associateBy { it.key }
        assertEquals(2f, poleAxes["STARS_NUMBERS"]?.value)

        // Fallback path when only DivinationReadingEntity exists (also populates global elementRadar)
        val readingOnly = useCase(
            allLogs = emptyList(),
            allReadings = listOf(
                DivinationReadingEntity(
                    id = 92L,
                    systemType = DivinationSystem.ASTROLOGY.name,
                    spreadId = AstrologyMode.DAILY_TRANSITS.id,
                    allowReversals = false,
                    drawnItemsJson = DrawnItemsJsonCodec.encode(
                        listOf(DrawnItemRecord(ZodiacSign.ARIES.id, 0, isReversed = false))
                    ),
                    dominantGroup = AstroElement.FIRE.name,
                    fluidityLevel = FluidityLevel.FLOWING.name,
                    seedHex = "OFFLINE",
                    timestamp = dateAt(0)
                )
            ),
            timeFilter = StatsTimeFilter.ALL,
            unknownDiceSetLabel = "Unknown",
            nowMillis = nowMillis,
            zoneId = utcZone
        )
        val astroFallback = requireNotNull(readingOnly.astrologyStats)
        assertEquals(1, astroFallback.totalCharts)
        assertEquals(ZodiacSign.ARIES.id, astroFallback.topSignsBar.first().key)
        assertEquals(2, astroFallback.aspectToneBar?.segments?.first { it.key == "HARMONIC" }?.count)
        val globalElemAxes = requireNotNull(readingOnly.globalStats.elementRadar).axes.associateBy { it.key }
        assertEquals(1f, globalElemAxes["FIRE"]?.value)
    }

    @Test
    fun numerologyStats_computesInclusionGridMonthlyTrendAndStarsNumbersPole() {
        val zonePayload = "m=FULL_PROFILE;yv=1;rm=1;ry=2026;rmt=5;rd=1;pN=Alice;pF=Alice;pU=Alice;pL=Lovelace;pY=1992;pM=7;pD=18;lp=7;ex=11;su=3;pe=8;py=5;inc=2,0,3,0,4,1,1,0,2"
        val summary = useCase(
            allLogs = listOf(
                LaunchLog(100, GameType.NUMEROLOGY, "FULL_PROFILE:LP=7,EX=11,PY=5", dateAt(1)),
                LaunchLog(101, GameType.NUMEROLOGY, "WORD_VIBRATION:WORD=9,GUIDE=22", dateAt(0))
            ),
            allReadings = listOf(
                DivinationReadingEntity(
                    id = 100L,
                    systemType = DivinationSystem.NUMEROLOGY.name,
                    spreadId = "FULL_PROFILE",
                    allowReversals = true,
                    drawnItemsJson = DrawnItemsJsonCodec.encode(
                        listOf(DrawnItemRecord("NUM_7", 0, isReversed = false, zone = zonePayload))
                    ),
                    dominantGroup = "FUNDAMENTAL",
                    fluidityLevel = FluidityLevel.FLOWING.name,
                    seedHex = "OFFLINE",
                    timestamp = dateAt(1)
                )
            ),
            timeFilter = StatsTimeFilter.ALL,
            unknownDiceSetLabel = "Unknown",
            nowMillis = nowMillis,
            zoneId = utcZone
        )

        val num = requireNotNull(summary.numerologyStats)
        assertEquals(2, num.totalReadings)
        assertEquals(5, num.dominantHouse)
        assertEquals(5, num.latestPersonalYear)
        assertEquals(9, num.inclusionRadar.axes.size)
        assertEquals(9, num.inclusionHistogram.bins.size)
        assertEquals(4, num.inclusionHistogram.bins.first { it.key == "5" }.count)
        assertEquals(12, num.personalYearMonthlyTrend.points.size)
        assertEquals(2, num.modeBar.size)
        assertTrue(num.topKeyNumbersBar.any { it.key == "NUM_7" })
        assertTrue(num.topKeyNumbersBar.any { it.key == "NUM_11" })

        val poleAxes = summary.globalStats.hubPoleRadar.axes.associateBy { it.key }
        assertEquals(2f, poleAxes["STARS_NUMBERS"]?.value)

        // Fallback path when only LaunchLogs exist
        val logOnly = useCase(
            allLogs = listOf(
                LaunchLog(102, GameType.NUMEROLOGY, "PERSONAL_WEATHER:PY=8,PM=2,PD=7", dateAt(0))
            ),
            allReadings = emptyList(),
            timeFilter = StatsTimeFilter.ALL,
            unknownDiceSetLabel = "Unknown",
            nowMillis = nowMillis,
            zoneId = utcZone
        )
        val fallback = requireNotNull(logOnly.numerologyStats)
        assertEquals(1, fallback.totalReadings)
        assertEquals(8, fallback.latestPersonalYear)
        assertEquals(12, fallback.personalYearMonthlyTrend.points.size)
        assertTrue(fallback.topKeyNumbersBar.any { it.key == "NUM_8" })
    }
}
