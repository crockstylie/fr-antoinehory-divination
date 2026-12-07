package fr.antoinehory.divination.domain.stats

import fr.antoinehory.divination.data.database.entity.DivinationReadingEntity
import fr.antoinehory.divination.data.database.entity.DrawnItemsJsonCodec
import fr.antoinehory.divination.data.database.entity.LaunchLog
import fr.antoinehory.divination.data.model.GameType
import fr.antoinehory.divination.domain.divination.astragalomancy.AstragalAuguryGrade
import fr.antoinehory.divination.domain.divination.astragalomancy.AstragalDeity
import fr.antoinehory.divination.domain.divination.astragalomancy.AstragalFace
import fr.antoinehory.divination.domain.divination.astragalomancy.AstragalTables
import fr.antoinehory.divination.domain.divination.astragalomancy.GreekOracleLetter
import fr.antoinehory.divination.domain.divination.astrology.AstroElement
import fr.antoinehory.divination.domain.divination.astrology.AstroModality
import fr.antoinehory.divination.domain.divination.astrology.AstrologyMode
import fr.antoinehory.divination.domain.divination.astrology.ZodiacSign
import fr.antoinehory.divination.domain.divination.charms.CharmElement
import fr.antoinehory.divination.domain.divination.charms.CharmMatZone
import fr.antoinehory.divination.domain.divination.charms.CharmSpreadType
import fr.antoinehory.divination.domain.divination.charms.CharmSymbol
import fr.antoinehory.divination.domain.divination.conchyomancy.ConchyElement
import fr.antoinehory.divination.domain.divination.conchyomancy.ConchyomancySpreadType
import fr.antoinehory.divination.domain.divination.conchyomancy.ObiFigure
import fr.antoinehory.divination.domain.divination.conchyomancy.OduSign
import fr.antoinehory.divination.domain.divination.conchyomancy.ShellSymbol
import fr.antoinehory.divination.domain.divination.kaucim.InterpretKauCimUseCase
import fr.antoinehory.divination.domain.divination.kaucim.JiaobeiResult
import fr.antoinehory.divination.domain.divination.kaucim.KauCimFortuneGrade
import fr.antoinehory.divination.domain.divination.kaucim.KauCimLots
import fr.antoinehory.divination.domain.divination.kaucim.KauCimTopic
import fr.antoinehory.divination.domain.divination.lithomancy.LithomancyElement
import fr.antoinehory.divination.domain.divination.lithomancy.LithomancySpreadType
import fr.antoinehory.divination.domain.divination.lithomancy.LithomancyStone
import fr.antoinehory.divination.domain.divination.model.DivinationSystem
import fr.antoinehory.divination.domain.divination.model.FluidityLevel
import fr.antoinehory.divination.domain.divination.numerology.NumerologyNumber
import fr.antoinehory.divination.domain.divination.numerology.NumerologyReadingCodec
import fr.antoinehory.divination.domain.divination.numerology.PythagoreanTable
import fr.antoinehory.divination.domain.divination.runes.Rune
import fr.antoinehory.divination.domain.divination.runes.RuneAett
import fr.antoinehory.divination.domain.divination.runes.RuneElement
import fr.antoinehory.divination.domain.divination.spatial.MatZone
import fr.antoinehory.divination.domain.divination.spatial.MatZoneConfig
import fr.antoinehory.divination.domain.divination.tarot.TarotCard
import fr.antoinehory.divination.domain.divination.tarot.TarotElement
import fr.antoinehory.divination.domain.divination.yijing.YiJingHexagram
import fr.antoinehory.divination.domain.divination.yijing.YiJingLineSymbol
import fr.antoinehory.divination.domain.divination.yijing.YiJingLineValue
import fr.antoinehory.divination.domain.divination.yijing.YiJingTrigram
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import kotlin.math.hypot

/**
 * Pure Kotlin use case computing rich analytics across `launch_logs` and `divination_readings`
 * with configurable temporal windows (`7d`, `30d`, `All`), testable directly on the JVM.
 */
class ComputeAdvancedStatsUseCase @Inject constructor() {

    private val diceSetNameRegex = Regex("Rolled\\s(.*?)(?:\\.\\sTotal:|\\sTotal:)")
    private val diceTotalRegex = Regex("Total:\\s*(-?\\d+)")
    private val diceSidesRegex = Regex("/(\\d+)")
    private val diceIndividualRegex = Regex("(\\d+)(?:\\(L\\))?/(\\d+)")
    private val shortDateFormatter = DateTimeFormatter.ofPattern("dd/MM")

    operator fun invoke(
        allLogs: List<LaunchLog>,
        allReadings: List<DivinationReadingEntity>,
        timeFilter: StatsTimeFilter,
        unknownDiceSetLabel: String,
        nowMillis: Long = System.currentTimeMillis(),
        zoneId: ZoneId = ZoneId.systemDefault()
    ): AdvancedStatsSummary {
        val cutoffMillis = timeFilter.daysWindow?.let { days ->
            nowMillis - (days * MILLIS_PER_DAY)
        }

        val filteredLogs = if (cutoffMillis != null) {
            allLogs.filter { it.timestamp.time >= cutoffMillis }
        } else {
            allLogs
        }.sortedBy { it.timestamp.time }

        val filteredReadings = if (cutoffMillis != null) {
            allReadings.filter { it.timestamp.time >= cutoffMillis }
        } else {
            allReadings
        }.sortedBy { it.timestamp.time }

        val globalStats = computeGlobalStats(
            allLogsForStreak = allLogs,
            filteredLogs = filteredLogs,
            filteredReadings = filteredReadings,
            timeFilter = timeFilter,
            nowMillis = nowMillis,
            zoneId = zoneId
        )

        val runesStats = computeRunesStats(
            runeLogs = filteredLogs.filter { it.gameType == GameType.RUNES },
            runeReadings = filteredReadings.filter { it.systemType == DivinationSystem.RUNES.name }
        )

        val tarotStats = computeTarotStats(
            tarotLogs = filteredLogs.filter { it.gameType == GameType.TAROT },
            tarotReadings = filteredReadings.filter { it.systemType == DivinationSystem.TAROT.name }
        )

        val yijingStats = computeYiJingStats(
            yijingLogs = filteredLogs.filter { it.gameType == GameType.YIJING },
            yijingReadings = filteredReadings.filter { it.systemType == DivinationSystem.YIJING.name }
        )

        val lithomancyStats = computeLithomancyStats(
            lithomancyLogs = filteredLogs.filter { it.gameType == GameType.LITHOMANCY },
            lithomancyReadings = filteredReadings.filter { it.systemType == DivinationSystem.LITHOMANCY.name }
        )

        val charmCastingStats = computeCharmCastingStats(
            charmLogs = filteredLogs.filter { it.gameType == GameType.CHARM_CASTING },
            charmReadings = filteredReadings.filter { it.systemType == DivinationSystem.CHARM_CASTING.name }
        )

        val conchyomancyStats = computeConchyomancyStats(
            conchyLogs = filteredLogs.filter { it.gameType == GameType.CONCHYOMANCY },
            conchyReadings = filteredReadings.filter { it.systemType == DivinationSystem.CONCHYOMANCY.name }
        )

        val astragalomancyStats = computeAstragalomancyStats(
            astragalLogs = filteredLogs.filter { it.gameType == GameType.ASTRAGALOMANCY },
            astragalReadings = filteredReadings.filter { it.systemType == DivinationSystem.ASTRAGALOMANCY.name }
        )

        val kauCimStats = computeKauCimStats(
            kauCimLogs = filteredLogs.filter { it.gameType == GameType.KAU_CIM },
            kauCimReadings = filteredReadings.filter { it.systemType == DivinationSystem.KAU_CIM.name }
        )

        val astrologyStats = computeAstrologyStats(
            astroLogs = filteredLogs.filter { it.gameType == GameType.ASTROLOGY },
            astroReadings = filteredReadings.filter { it.systemType == DivinationSystem.ASTROLOGY.name }
        )

        val numerologyStats = computeNumerologyStats(
            numerologyLogs = filteredLogs.filter { it.gameType == GameType.NUMEROLOGY },
            numerologyReadings = filteredReadings.filter { it.systemType == DivinationSystem.NUMEROLOGY.name }
        )

        val magicBallStats = computeMagicBallStats(
            logs = filteredLogs.filter { it.gameType == GameType.MAGIC_EIGHT_BALL }
        )

        val coinFlipStats = computeCoinFlipStats(
            logs = filteredLogs.filter { it.gameType == GameType.COIN_FLIP }
        )

        val rpsStats = computeRpsStats(
            logs = filteredLogs.filter { it.gameType == GameType.ROCK_PAPER_SCISSORS }
        )

        val diceRollStats = computeDiceRollStats(
            logs = filteredLogs.filter { it.gameType == GameType.DICE_ROLL },
            unknownDiceSetLabel = unknownDiceSetLabel
        )

        return AdvancedStatsSummary(
            timeFilter = timeFilter,
            globalStats = globalStats,
            runesStats = runesStats,
            tarotStats = tarotStats,
            yijingStats = yijingStats,
            lithomancyStats = lithomancyStats,
            charmCastingStats = charmCastingStats,
            conchyomancyStats = conchyomancyStats,
            astragalomancyStats = astragalomancyStats,
            kauCimStats = kauCimStats,
            astrologyStats = astrologyStats,
            numerologyStats = numerologyStats,
            magicBallStats = magicBallStats,
            coinFlipStats = coinFlipStats,
            rpsStats = rpsStats,
            diceRollStats = diceRollStats
        )
    }

    private fun computeGlobalStats(
        allLogsForStreak: List<LaunchLog>,
        filteredLogs: List<LaunchLog>,
        filteredReadings: List<DivinationReadingEntity>,
        timeFilter: StatsTimeFilter,
        nowMillis: Long,
        zoneId: ZoneId
    ): GlobalAdvancedStats {
        val streak = computeCurrentDayStreak(allLogsForStreak, nowMillis, zoneId)
        val favoriteGame = filteredLogs
            .groupBy { it.gameType }
            .maxByOrNull { it.value.size }
            ?.key

        val peakHour = filteredLogs
            .groupBy {
                Instant.ofEpochMilli(it.timestamp.time).atZone(zoneId).hour
            }
            .maxByOrNull { it.value.size }
            ?.key

        val activityTrend = buildDailyActivityTrend(
            logs = filteredLogs,
            timeFilter = timeFilter,
            nowMillis = nowMillis,
            zoneId = zoneId
        )

        val divinationCount = filteredLogs.count {
            it.gameType == GameType.RUNES ||
                it.gameType == GameType.TAROT ||
                it.gameType == GameType.YIJING ||
                it.gameType == GameType.LITHOMANCY ||
                it.gameType == GameType.CHARM_CASTING ||
                it.gameType == GameType.CONCHYOMANCY ||
                it.gameType == GameType.ASTRAGALOMANCY ||
                it.gameType == GameType.KAU_CIM ||
                it.gameType == GameType.ASTROLOGY ||
                it.gameType == GameType.NUMEROLOGY
        }
        val miniGameCount = filteredLogs.size - divinationCount
        val total = filteredLogs.size.coerceAtLeast(1)
        val categoryMixBar = if (filteredLogs.isEmpty()) {
            StackedBarData(emptyList())
        } else {
            StackedBarData(
                listOf(
                    StackedBarSegment(
                        key = "DIVINATION",
                        label = "DIVINATION",
                        count = divinationCount,
                        percentage = (divinationCount.toFloat() / total) * 100f
                    ),
                    StackedBarSegment(
                        key = "MINI_GAMES",
                        label = "MINI_GAMES",
                        count = miniGameCount,
                        percentage = (miniGameCount.toFloat() / total) * 100f
                    )
                )
            )
        }

        // Hub Pole Radar: 4 axes (Oracles, Casting, Stars & Numbers, Mini-Games)
        val oraclesCount = filteredLogs.count {
            it.gameType == GameType.RUNES ||
                it.gameType == GameType.TAROT ||
                it.gameType == GameType.YIJING ||
                it.gameType == GameType.KAU_CIM
        }.toFloat()
        val castingCount = filteredLogs.count {
            it.gameType == GameType.LITHOMANCY ||
                it.gameType == GameType.CHARM_CASTING ||
                it.gameType == GameType.CONCHYOMANCY ||
                it.gameType == GameType.ASTRAGALOMANCY
        }.toFloat()
        val starsNumbersCount = filteredLogs.count {
            it.gameType == GameType.ASTROLOGY ||
                it.gameType == GameType.NUMEROLOGY
        }.toFloat()
        val miniGamesCount = miniGameCount.toFloat()
        val maxPole = maxOf(oraclesCount, castingCount, starsNumbersCount, miniGamesCount, 1f)
        val hubPoleRadar = RadarChartData(
            axes = listOf(
                RadarAxisValue("ORACLES", "ORACLES", oraclesCount),
                RadarAxisValue("CASTING", "CASTING", castingCount),
                RadarAxisValue("STARS_NUMBERS", "STARS_NUMBERS", starsNumbersCount),
                RadarAxisValue("MINI_GAMES", "MINI_GAMES", miniGamesCount)
            ),
            maxValue = maxPole
        )

        val elementRadar = computeGlobalElementRadar(filteredReadings)
        val dayPeriodRadar = computeDayPeriodRadar(filteredLogs, zoneId)

        return GlobalAdvancedStats(
            totalSessions = filteredLogs.size,
            currentDayStreak = streak,
            favoriteGameType = favoriteGame,
            peakHourBucket = peakHour,
            dailyActivityTrend = activityTrend,
            categoryMixBar = categoryMixBar,
            hubPoleRadar = hubPoleRadar,
            elementRadar = elementRadar,
            dayPeriodRadar = dayPeriodRadar
        )
    }

    private fun computeDayPeriodRadar(
        logs: List<LaunchLog>,
        zoneId: ZoneId
    ): RadarChartData? {
        if (logs.isEmpty()) return null
        var morning = 0
        var afternoon = 0
        var evening = 0
        var night = 0
        logs.forEach { log ->
            val hour = Instant.ofEpochMilli(log.timestamp.time).atZone(zoneId).hour
            when (hour) {
                in 6..11 -> morning++
                in 12..17 -> afternoon++
                in 18..23 -> evening++
                else -> night++
            }
        }
        val maxPeriod = maxOf(morning, afternoon, evening, night, 1).toFloat()
        return RadarChartData(
            axes = listOf(
                RadarAxisValue("MORNING", "MORNING", morning.toFloat()),
                RadarAxisValue("AFTERNOON", "AFTERNOON", afternoon.toFloat()),
                RadarAxisValue("EVENING", "EVENING", evening.toFloat()),
                RadarAxisValue("NIGHT", "NIGHT", night.toFloat())
            ),
            maxValue = maxPeriod
        )
    }

    private fun computeCurrentDayStreak(
        logs: List<LaunchLog>,
        nowMillis: Long,
        zoneId: ZoneId
    ): Int {
        if (logs.isEmpty()) return 0
        val activeDays = logs.map {
            Instant.ofEpochMilli(it.timestamp.time).atZone(zoneId).toLocalDate()
        }.toSet()

        val today = Instant.ofEpochMilli(nowMillis).atZone(zoneId).toLocalDate()
        var cursor = when {
            today in activeDays -> today
            today.minusDays(1) in activeDays -> today.minusDays(1)
            else -> return 0
        }

        var streak = 0
        while (cursor in activeDays) {
            streak++
            cursor = cursor.minusDays(1)
        }
        return streak
    }

    private fun buildDailyActivityTrend(
        logs: List<LaunchLog>,
        timeFilter: StatsTimeFilter,
        nowMillis: Long,
        zoneId: ZoneId
    ): TrendSeriesData {
        if (logs.isEmpty()) return TrendSeriesData(emptyList())

        val today = Instant.ofEpochMilli(nowMillis).atZone(zoneId).toLocalDate()
        val countsByDay = logs.groupBy {
            Instant.ofEpochMilli(it.timestamp.time).atZone(zoneId).toLocalDate()
        }.mapValues { it.value.size }

        val daysList: List<LocalDate> = when (timeFilter) {
            StatsTimeFilter.SEVEN_DAYS -> (6 downTo 0).map { today.minusDays(it.toLong()) }
            StatsTimeFilter.THIRTY_DAYS -> (29 downTo 0).map { today.minusDays(it.toLong()) }
            StatsTimeFilter.ALL -> {
                val earliest = countsByDay.keys.minOrNull() ?: today
                val totalSpan = java.time.temporal.ChronoUnit.DAYS.between(earliest, today)
                    .coerceIn(6L, 29L)
                (totalSpan downTo 0L).map { today.minusDays(it) }
            }
        }

        val points = daysList.map { date ->
            TrendPoint(
                key = date.toString(),
                label = shortDateFormatter.format(date),
                value = (countsByDay[date] ?: 0).toFloat()
            )
        }
        val maxVal = (points.maxOfOrNull { it.value } ?: 1f).coerceAtLeast(1f)
        return TrendSeriesData(points = points, minValue = 0f, maxValue = maxVal)
    }

    private fun computeGlobalElementRadar(readings: List<DivinationReadingEntity>): RadarChartData? {
        if (readings.isEmpty()) return null
        val elementCounts = mutableMapOf(
            RuneElement.FIRE to 0f,
            RuneElement.EARTH to 0f,
            RuneElement.AIR to 0f,
            RuneElement.WATER to 0f
        )
        var totalSymbols = 0
        readings.forEach { entity ->
            when (entity.systemType) {
                DivinationSystem.RUNES.name -> {
                    DrawnItemsJsonCodec.decode(entity.drawnItemsJson).forEach { record ->
                        val rune = Rune.fromId(record.symbolId) ?: return@forEach
                        elementCounts[rune.element] = (elementCounts[rune.element] ?: 0f) + 1f
                        totalSymbols++
                    }
                }
                DivinationSystem.TAROT.name -> {
                    DrawnItemsJsonCodec.decode(entity.drawnItemsJson).forEach { record ->
                        val card = TarotCard.fromId(record.symbolId) ?: return@forEach
                        val mapped = when (card.element) {
                            TarotElement.FIRE -> RuneElement.FIRE
                            TarotElement.EARTH -> RuneElement.EARTH
                            TarotElement.AIR -> RuneElement.AIR
                            TarotElement.WATER -> RuneElement.WATER
                        }
                        elementCounts[mapped] = (elementCounts[mapped] ?: 0f) + 1f
                        totalSymbols++
                    }
                }
                DivinationSystem.YIJING.name -> {
                    val records = DrawnItemsJsonCodec.decode(entity.drawnItemsJson).sortedBy { it.slotIndex }
                    val lines = records.mapNotNull { YiJingLineSymbol.fromId(it.symbolId)?.value }
                    if (lines.size == 6) {
                        val hex = YiJingHexagram.fromSixLines(lines.map { it.isYang })
                        listOf(hex.lowerTrigram, hex.upperTrigram).forEach { trigram ->
                            val mapped = when (trigram.elementKey) {
                                "FIRE" -> RuneElement.FIRE
                                "EARTH" -> RuneElement.EARTH
                                "AIR" -> RuneElement.AIR
                                else -> RuneElement.WATER
                            }
                            elementCounts[mapped] = (elementCounts[mapped] ?: 0f) + 1f
                            totalSymbols++
                        }
                    }
                }
                DivinationSystem.LITHOMANCY.name -> {
                    DrawnItemsJsonCodec.decode(entity.drawnItemsJson).forEach { record ->
                        val stone = LithomancyStone.fromId(record.symbolId) ?: return@forEach
                        val zoneMultiplier = if (record.x != null && record.y != null) {
                            val zone = MatZone.fromName(record.zone)
                                ?: classifyLithomancyZone(hypot(record.x, record.y))
                            zone.weight.toFloat()
                        } else {
                            1f
                        }
                        if (zoneMultiplier > 0f) {
                            stone.elementWeights().forEach { (el, w) ->
                                val mapped = when (el) {
                                    LithomancyElement.FIRE -> RuneElement.FIRE
                                    LithomancyElement.EARTH -> RuneElement.EARTH
                                    LithomancyElement.AIR -> RuneElement.AIR
                                    LithomancyElement.WATER -> RuneElement.WATER
                                }
                                elementCounts[mapped] = (elementCounts[mapped] ?: 0f) + (w * zoneMultiplier)
                            }
                            totalSymbols++
                        }
                    }
                }
                DivinationSystem.CHARM_CASTING.name -> {
                    DrawnItemsJsonCodec.decode(entity.drawnItemsJson).forEach { record ->
                        val charm = CharmSymbol.fromId(record.symbolId) ?: return@forEach
                        val zoneMultiplier = if (record.x != null && record.y != null) {
                            CharmMatZone.fromName(record.zone)?.weight?.toFloat() ?: 1f
                        } else {
                            1f
                        }
                        if (zoneMultiplier > 0f) {
                            val mapped = when (charm.primaryElement) {
                                CharmElement.FIRE -> RuneElement.FIRE
                                CharmElement.EARTH -> RuneElement.EARTH
                                CharmElement.AIR -> RuneElement.AIR
                                CharmElement.WATER -> RuneElement.WATER
                            }
                            elementCounts[mapped] = (elementCounts[mapped] ?: 0f) + zoneMultiplier
                            totalSymbols++
                        }
                    }
                }
                DivinationSystem.CONCHYOMANCY.name -> {
                    DrawnItemsJsonCodec.decode(entity.drawnItemsJson).forEach { record ->
                        val shell = ShellSymbol.fromId(record.symbolId)
                        if (shell != null) {
                            val mapped = when (shell.element) {
                                ConchyElement.FIRE -> RuneElement.FIRE
                                ConchyElement.EARTH -> RuneElement.EARTH
                                ConchyElement.AIR -> RuneElement.AIR
                                ConchyElement.WATER -> RuneElement.WATER
                            }
                            elementCounts[mapped] = (elementCounts[mapped] ?: 0f) + 1f
                            totalSymbols++
                        } else {
                            val mapped = if (record.isReversed) RuneElement.EARTH else RuneElement.WATER
                            elementCounts[mapped] = (elementCounts[mapped] ?: 0f) + 1f
                            totalSymbols++
                        }
                    }
                }
                DivinationSystem.ASTROLOGY.name -> {
                    val elem = runCatching { AstroElement.valueOf(entity.dominantGroup) }.getOrNull()
                        ?: DrawnItemsJsonCodec.decode(entity.drawnItemsJson).firstOrNull()?.let {
                            ZodiacSign.fromId(it.symbolId)?.element
                        }
                    if (elem != null) {
                        val mapped = when (elem) {
                            AstroElement.FIRE -> RuneElement.FIRE
                            AstroElement.EARTH -> RuneElement.EARTH
                            AstroElement.AIR -> RuneElement.AIR
                            AstroElement.WATER -> RuneElement.WATER
                        }
                        elementCounts[mapped] = (elementCounts[mapped] ?: 0f) + 1f
                        totalSymbols++
                    }
                }
                DivinationSystem.NUMEROLOGY.name -> {
                    val num = DrawnItemsJsonCodec.decode(entity.drawnItemsJson).firstOrNull()?.let {
                        NumerologyNumber.fromId(it.symbolId)
                    }
                    if (num != null) {
                        val mapped = when (num.baseValue) {
                            1, 9 -> RuneElement.FIRE
                            2, 6 -> RuneElement.WATER
                            3, 5, 7 -> RuneElement.AIR
                            else -> RuneElement.EARTH
                        }
                        elementCounts[mapped] = (elementCounts[mapped] ?: 0f) + 1f
                        totalSymbols++
                    }
                }
            }
        }
        if (totalSymbols == 0) return null
        val maxVal = elementCounts.values.maxOrNull()?.coerceAtLeast(1f) ?: 1f
        return RadarChartData(
            axes = listOf(
                RuneElement.FIRE,
                RuneElement.AIR,
                RuneElement.WATER,
                RuneElement.EARTH
            ).map { element ->
                RadarAxisValue(
                    key = element.name,
                    label = element.name,
                    value = elementCounts[element] ?: 0f
                )
            },
            maxValue = maxVal
        )
    }

    private fun computeRunesStats(
        runeLogs: List<LaunchLog>,
        runeReadings: List<DivinationReadingEntity>
    ): RunesAdvancedStats? {
        if (runeLogs.isEmpty() && runeReadings.isEmpty()) return null

        val aettCounts = mutableMapOf(
            RuneAett.FREYR to 0,
            RuneAett.HEIMDALL to 0,
            RuneAett.TYR to 0
        )
        val runeCounts = mutableMapOf<Rune, Int>()
        var uprightCount = 0
        var reversedCount = 0
        val spreadCounts = mutableMapOf<String, Int>()
        val fluidityPoints = mutableListOf<TrendPoint>()

        if (runeReadings.isNotEmpty()) {
            runeReadings.forEachIndexed { idx, entity ->
                spreadCounts[entity.spreadId] = (spreadCounts[entity.spreadId] ?: 0) + 1
                val fluidityScore = when (entity.fluidityLevel) {
                    FluidityLevel.FLOWING.name -> 3f
                    FluidityLevel.BALANCED.name -> 2f
                    FluidityLevel.CHALLENGING.name -> 1f
                    else -> 2f
                }
                fluidityPoints.add(
                    TrendPoint(
                        key = "reading_${entity.id}_$idx",
                        label = "#${idx + 1}",
                        value = fluidityScore
                    )
                )
                DrawnItemsJsonCodec.decode(entity.drawnItemsJson).forEach { item ->
                    val rune = Rune.fromId(item.symbolId) ?: return@forEach
                    aettCounts[rune.aett] = (aettCounts[rune.aett] ?: 0) + 1
                    runeCounts[rune] = (runeCounts[rune] ?: 0) + 1
                    if (item.isReversed) reversedCount++ else uprightCount++
                }
            }
        } else {
            runeLogs.forEach { log ->
                val spreadPart = log.result.substringBefore(':').trim()
                if (spreadPart.isNotEmpty()) {
                    spreadCounts[spreadPart] = (spreadCounts[spreadPart] ?: 0) + 1
                }
                val tokens = log.result.substringAfter(':', "").split(',')
                tokens.forEach { rawToken ->
                    val token = rawToken.trim()
                    if (token.isEmpty()) return@forEach
                    val isRev = token.endsWith("-")
                    val id = token.removeSuffix("+").removeSuffix("-")
                    val rune = Rune.fromId(id) ?: return@forEach
                    aettCounts[rune.aett] = (aettCounts[rune.aett] ?: 0) + 1
                    runeCounts[rune] = (runeCounts[rune] ?: 0) + 1
                    if (isRev) reversedCount++ else uprightCount++
                }
            }
        }

        val maxAett = aettCounts.values.maxOrNull()?.toFloat()?.coerceAtLeast(1f) ?: 1f
        val aettRadar = RadarChartData(
            axes = listOf(RuneAett.FREYR, RuneAett.HEIMDALL, RuneAett.TYR).map { aett ->
                RadarAxisValue(aett.name, aett.name, (aettCounts[aett] ?: 0).toFloat())
            },
            maxValue = maxAett
        )

        val totalOrientation = (uprightCount + reversedCount).coerceAtLeast(1)
        val orientationBar = StackedBarData(
            listOf(
                StackedBarSegment(
                    key = "UPRIGHT",
                    label = "UPRIGHT",
                    count = uprightCount,
                    percentage = (uprightCount.toFloat() / totalOrientation) * 100f
                ),
                StackedBarSegment(
                    key = "REVERSED",
                    label = "REVERSED",
                    count = reversedCount,
                    percentage = (reversedCount.toFloat() / totalOrientation) * 100f
                )
            )
        )

        val totalDrawnRunes = runeCounts.values.sum().coerceAtLeast(1)
        val topRunesBar = runeCounts.entries
            .sortedWith(compareByDescending<Map.Entry<Rune, Int>> { it.value }.thenBy { it.key.order })
            .take(6)
            .map { (rune, count) ->
                HorizontalBarItem(
                    key = rune.id,
                    label = rune.id,
                    count = count,
                    percentage = (count.toFloat() / totalDrawnRunes) * 100f
                )
            }

        val totalSpreads = spreadCounts.values.sum().coerceAtLeast(1)
        val spreadFormatBar = spreadCounts.entries
            .sortedByDescending { it.value }
            .map { (spreadId, count) ->
                HorizontalBarItem(
                    key = spreadId,
                    label = spreadId,
                    count = count,
                    percentage = (count.toFloat() / totalSpreads) * 100f
                )
            }

        val recentFluidity = fluidityPoints.takeLast(12)
        val fluidityTrend = TrendSeriesData(
            points = recentFluidity,
            minValue = 1f,
            maxValue = 3f,
            referenceLineValue = 2f
        )

        return RunesAdvancedStats(
            aettRadar = aettRadar,
            orientationBar = orientationBar,
            fluidityTrend = fluidityTrend,
            topRunesBar = topRunesBar,
            spreadFormatBar = spreadFormatBar
        )
    }

    private fun computeTarotStats(
        tarotLogs: List<LaunchLog>,
        tarotReadings: List<DivinationReadingEntity>
    ): TarotAdvancedStats? {
        if (tarotLogs.isEmpty() && tarotReadings.isEmpty()) return null

        val elementCounts = mutableMapOf(
            TarotElement.FIRE to 0,
            TarotElement.AIR to 0,
            TarotElement.WATER to 0,
            TarotElement.EARTH to 0
        )
        val cardCounts = mutableMapOf<TarotCard, Int>()
        var majorCount = 0
        var minorCount = 0
        var uprightCount = 0
        var reversedCount = 0
        val spreadCounts = mutableMapOf<String, Int>()
        val fluidityPoints = mutableListOf<TrendPoint>()

        if (tarotReadings.isNotEmpty()) {
            tarotReadings.forEachIndexed { idx, entity ->
                spreadCounts[entity.spreadId] = (spreadCounts[entity.spreadId] ?: 0) + 1
                val fluidityScore = when (entity.fluidityLevel) {
                    FluidityLevel.FLOWING.name -> 3f
                    FluidityLevel.BALANCED.name -> 2f
                    FluidityLevel.CHALLENGING.name -> 1f
                    else -> 2f
                }
                fluidityPoints.add(
                    TrendPoint(
                        key = "tarot_reading_${entity.id}_$idx",
                        label = "#${idx + 1}",
                        value = fluidityScore
                    )
                )
                DrawnItemsJsonCodec.decode(entity.drawnItemsJson).forEach { item ->
                    val card = TarotCard.fromId(item.symbolId) ?: return@forEach
                    elementCounts[card.element] = (elementCounts[card.element] ?: 0) + 1
                    cardCounts[card] = (cardCounts[card] ?: 0) + 1
                    if (card.isMajor) majorCount++ else minorCount++
                    if (item.isReversed) reversedCount++ else uprightCount++
                }
            }
        } else {
            tarotLogs.forEach { log ->
                val spreadPart = log.result.substringBefore(':').trim()
                if (spreadPart.isNotEmpty()) {
                    spreadCounts[spreadPart] = (spreadCounts[spreadPart] ?: 0) + 1
                }
                val tokens = log.result.substringAfter(':', "").split(',')
                tokens.forEach { rawToken ->
                    val token = rawToken.trim()
                    if (token.isEmpty()) return@forEach
                    val isRev = token.endsWith("-")
                    val id = token.removeSuffix("+").removeSuffix("-")
                    val card = TarotCard.fromId(id) ?: return@forEach
                    elementCounts[card.element] = (elementCounts[card.element] ?: 0) + 1
                    cardCounts[card] = (cardCounts[card] ?: 0) + 1
                    if (card.isMajor) majorCount++ else minorCount++
                    if (isRev) reversedCount++ else uprightCount++
                }
            }
        }

        val maxElement = elementCounts.values.maxOrNull()?.toFloat()?.coerceAtLeast(1f) ?: 1f
        val suitElementRadar = RadarChartData(
            axes = listOf(
                TarotElement.FIRE,
                TarotElement.AIR,
                TarotElement.WATER,
                TarotElement.EARTH
            ).map { element ->
                RadarAxisValue(element.name, element.name, (elementCounts[element] ?: 0).toFloat())
            },
            maxValue = maxElement
        )

        val totalMajMin = (majorCount + minorCount).coerceAtLeast(1)
        val majorMinorBar = StackedBarData(
            listOf(
                StackedBarSegment("MAJOR", "MAJOR", majorCount, (majorCount.toFloat() / totalMajMin) * 100f),
                StackedBarSegment("MINOR", "MINOR", minorCount, (minorCount.toFloat() / totalMajMin) * 100f)
            )
        )

        val totalOrientation = (uprightCount + reversedCount).coerceAtLeast(1)
        val orientationBar = StackedBarData(
            listOf(
                StackedBarSegment("UPRIGHT", "UPRIGHT", uprightCount, (uprightCount.toFloat() / totalOrientation) * 100f),
                StackedBarSegment("REVERSED", "REVERSED", reversedCount, (reversedCount.toFloat() / totalOrientation) * 100f)
            )
        )

        val totalDrawnCards = cardCounts.values.sum().coerceAtLeast(1)
        val topCardsBar = cardCounts.entries
            .sortedWith(compareByDescending<Map.Entry<TarotCard, Int>> { it.value }.thenBy { it.key.order })
            .take(6)
            .map { (card, count) ->
                HorizontalBarItem(
                    key = card.id,
                    label = card.id,
                    count = count,
                    percentage = (count.toFloat() / totalDrawnCards) * 100f
                )
            }

        val totalSpreads = spreadCounts.values.sum().coerceAtLeast(1)
        val spreadFormatBar = spreadCounts.entries
            .sortedByDescending { it.value }
            .map { (spreadId, count) ->
                HorizontalBarItem(
                    key = spreadId,
                    label = spreadId,
                    count = count,
                    percentage = (count.toFloat() / totalSpreads) * 100f
                )
            }

        val recentFluidity = fluidityPoints.takeLast(12)
        val fluidityTrend = TrendSeriesData(
            points = recentFluidity,
            minValue = 1f,
            maxValue = 3f,
            referenceLineValue = 2f
        )

        return TarotAdvancedStats(
            suitElementRadar = suitElementRadar,
            majorMinorBar = majorMinorBar,
            orientationBar = orientationBar,
            fluidityTrend = fluidityTrend,
            topCardsBar = topCardsBar,
            spreadFormatBar = spreadFormatBar
        )
    }

    private fun computeYiJingStats(
        yijingLogs: List<LaunchLog>,
        yijingReadings: List<DivinationReadingEntity>
    ): YiJingAdvancedStats? {
        if (yijingLogs.isEmpty() && yijingReadings.isEmpty()) return null

        val trigramCounts = YiJingTrigram.entries.associateWith { 0 }.toMutableMap()
        val hexagramCounts = mutableMapOf<YiJingHexagram, Int>()
        val mutantHistogramCounts = (0..6).associateWith { 0 }.toMutableMap()
        var yangCount = 0
        var yinCount = 0
        var stableCount = 0
        var mutantCount = 0
        val mutationTrendPoints = mutableListOf<TrendPoint>()

        fun recordLines(lines: List<YiJingLineValue>, pointKey: String, pointLabel: String) {
            val hex = YiJingHexagram.fromSixLines(lines.map { it.isYang })
            hexagramCounts[hex] = (hexagramCounts[hex] ?: 0) + 1
            trigramCounts[hex.lowerTrigram] = (trigramCounts[hex.lowerTrigram] ?: 0) + 1
            trigramCounts[hex.upperTrigram] = (trigramCounts[hex.upperTrigram] ?: 0) + 1

            var mutantsInReading = 0
            lines.forEach { line ->
                if (line.isYang) yangCount++ else yinCount++
                if (line.isMutant) {
                    mutantCount++
                    mutantsInReading++
                } else {
                    stableCount++
                }
            }
            mutantHistogramCounts[mutantsInReading] = (mutantHistogramCounts[mutantsInReading] ?: 0) + 1
            mutationTrendPoints.add(
                TrendPoint(
                    key = pointKey,
                    label = pointLabel,
                    value = mutantsInReading.toFloat()
                )
            )
        }

        if (yijingReadings.isNotEmpty()) {
            yijingReadings.forEachIndexed { idx, entity ->
                val records = DrawnItemsJsonCodec.decode(entity.drawnItemsJson).sortedBy { it.slotIndex }
                val lines = records.mapNotNull { YiJingLineSymbol.fromId(it.symbolId)?.value }
                if (lines.size == 6) {
                    recordLines(
                        lines = lines,
                        pointKey = "yijing_reading_${entity.id}_$idx",
                        pointLabel = "#${idx + 1}"
                    )
                }
            }
        } else {
            yijingLogs.forEachIndexed { idx, log ->
                val parts = log.result.split(':')
                val digits = parts.getOrNull(2).orEmpty()
                val lines = digits.mapNotNull { ch ->
                    ch.digitToIntOrNull()?.let { YiJingLineValue.fromNumeric(it) }
                }
                if (lines.size == 6) {
                    recordLines(
                        lines = lines,
                        pointKey = "yijing_log_${log.id}_$idx",
                        pointLabel = "#${idx + 1}"
                    )
                } else {
                    val hexId = parts.getOrNull(1)?.substringBefore("->")
                    val hex = hexId?.let { YiJingHexagram.fromId(it) }
                    if (hex != null) {
                        hexagramCounts[hex] = (hexagramCounts[hex] ?: 0) + 1
                        trigramCounts[hex.lowerTrigram] = (trigramCounts[hex.lowerTrigram] ?: 0) + 1
                        trigramCounts[hex.upperTrigram] = (trigramCounts[hex.upperTrigram] ?: 0) + 1
                    }
                }
            }
        }

        val maxTrigram = trigramCounts.values.maxOrNull()?.toFloat()?.coerceAtLeast(1f) ?: 1f
        val trigramRadar = RadarChartData(
            axes = YiJingTrigram.entries.map { trigram ->
                RadarAxisValue(trigram.name, trigram.name, (trigramCounts[trigram] ?: 0).toFloat())
            },
            maxValue = maxTrigram
        )

        val totalPolarity = (yangCount + yinCount).coerceAtLeast(1)
        val yinYangBar = StackedBarData(
            listOf(
                StackedBarSegment("YANG", "YANG", yangCount, (yangCount.toFloat() / totalPolarity) * 100f),
                StackedBarSegment("YIN", "YIN", yinCount, (yinCount.toFloat() / totalPolarity) * 100f)
            )
        )

        val totalStability = (stableCount + mutantCount).coerceAtLeast(1)
        val stabilityBar = StackedBarData(
            listOf(
                StackedBarSegment("STABLE", "STABLE", stableCount, (stableCount.toFloat() / totalStability) * 100f),
                StackedBarSegment("MUTANT", "MUTANT", mutantCount, (mutantCount.toFloat() / totalStability) * 100f)
            )
        )

        val readingsCount = mutationTrendPoints.size
        val meanMutants = if (readingsCount > 0) mutantCount.toFloat() / readingsCount.toFloat() else null
        val mutantCountHistogram = HistogramData(
            bins = (0..6).map { count ->
                HistogramBin(
                    key = "mut_$count",
                    label = count.toString(),
                    count = mutantHistogramCounts[count] ?: 0
                )
            },
            mean = meanMutants
        )

        val totalHexes = hexagramCounts.values.sum().coerceAtLeast(1)
        val topHexagramsBar = hexagramCounts.entries
            .sortedWith(compareByDescending<Map.Entry<YiJingHexagram, Int>> { it.value }.thenBy { it.key.number })
            .take(6)
            .map { (hex, count) ->
                HorizontalBarItem(
                    key = hex.id,
                    label = hex.id,
                    count = count,
                    percentage = (count.toFloat() / totalHexes) * 100f
                )
            }

        val mutationTrend = TrendSeriesData(
            points = mutationTrendPoints.takeLast(12),
            minValue = 0f,
            maxValue = 6f,
            referenceLineValue = 1.5f
        )

        return YiJingAdvancedStats(
            trigramRadar = trigramRadar,
            yinYangBar = yinYangBar,
            stabilityBar = stabilityBar,
            mutantCountHistogram = mutantCountHistogram,
            topHexagramsBar = topHexagramsBar,
            mutationTrend = mutationTrend
        )
    }

    private fun computeLithomancyStats(
        lithomancyLogs: List<LaunchLog>,
        lithomancyReadings: List<DivinationReadingEntity>
    ): LithomancyAdvancedStats? {
        if (lithomancyLogs.isEmpty() && lithomancyReadings.isEmpty()) return null

        val elementCounts = mutableMapOf(
            LithomancyElement.FIRE to 0f,
            LithomancyElement.AIR to 0f,
            LithomancyElement.WATER to 0f,
            LithomancyElement.EARTH to 0f
        )
        val zoneCounts = MatZone.entries.associateWith { 0 }.toMutableMap()
        val pivotCounts = mutableMapOf<LithomancyStone, Int>()
        val spreadCounts = mutableMapOf<String, Int>()
        var spatialCastsCount = 0
        var castsWithClusterCount = 0
        val zoneConfig = MatZoneConfig()

        if (lithomancyReadings.isNotEmpty()) {
            lithomancyReadings.forEach { entity ->
                spreadCounts[entity.spreadId] = (spreadCounts[entity.spreadId] ?: 0) + 1
                val records = DrawnItemsJsonCodec.decode(entity.drawnItemsJson).sortedBy { it.slotIndex }
                val isSpatial = records.any { it.x != null && it.y != null }
                if (isSpatial) {
                    spatialCastsCount++
                    val spatialRecords = records.filter { it.x != null && it.y != null }
                    var hasAnyWeightedElement = false
                    spatialRecords.forEach { rec ->
                        val stone = LithomancyStone.fromId(rec.symbolId) ?: return@forEach
                        val r = hypot(rec.x!!, rec.y!!)
                        val zone = MatZone.fromName(rec.zone) ?: classifyLithomancyZone(r, zoneConfig)
                        zoneCounts[zone] = (zoneCounts[zone] ?: 0) + 1
                        val weight = zone.weight.toFloat()
                        if (weight > 0f) {
                            hasAnyWeightedElement = true
                            stone.elementWeights().forEach { (el, w) ->
                                elementCounts[el] = (elementCounts[el] ?: 0f) + (w * weight)
                            }
                        }
                    }
                    if (!hasAnyWeightedElement) {
                        spatialRecords.forEach { rec ->
                            val stone = LithomancyStone.fromId(rec.symbolId) ?: return@forEach
                            stone.elementWeights().forEach { (el, w) ->
                                elementCounts[el] = (elementCounts[el] ?: 0f) + w
                            }
                        }
                    }

                    var hasCluster = false
                    for (i in spatialRecords.indices) {
                        val a = spatialRecords[i]
                        for (j in (i + 1) until spatialRecords.size) {
                            val b = spatialRecords[j]
                            if (hypot(a.x!! - b.x!!, a.y!! - b.y!!) < zoneConfig.clusterDistance) {
                                hasCluster = true
                                break
                            }
                        }
                        if (hasCluster) break
                    }
                    if (hasCluster) castsWithClusterCount++

                    val sortedByRadius = spatialRecords.sortedBy { hypot(it.x!!, it.y!!) }
                    val pivotTake = if (entity.spreadId == LithomancySpreadType.YES_NO.id) 1 else 3
                    sortedByRadius.take(pivotTake).forEach { rec ->
                        val stone = LithomancyStone.fromId(rec.symbolId) ?: return@forEach
                        pivotCounts[stone] = (pivotCounts[stone] ?: 0) + 1
                    }
                } else {
                    records.forEach { rec ->
                        val stone = LithomancyStone.fromId(rec.symbolId) ?: return@forEach
                        stone.elementWeights().forEach { (el, w) ->
                            elementCounts[el] = (elementCounts[el] ?: 0f) + w
                        }
                        pivotCounts[stone] = (pivotCounts[stone] ?: 0) + 1
                    }
                }
            }
        } else {
            lithomancyLogs.forEach { log ->
                val parts = log.result.split(':')
                val spreadId = parts.getOrNull(0)?.trim().orEmpty()
                if (spreadId.isNotEmpty()) {
                    spreadCounts[spreadId] = (spreadCounts[spreadId] ?: 0) + 1
                }
                val stones = parts.getOrNull(1)
                    ?.split(',')
                    ?.mapNotNull { LithomancyStone.fromId(it.trim()) }
                    .orEmpty()
                stones.forEach { stone ->
                    stone.elementWeights().forEach { (el, w) ->
                        elementCounts[el] = (elementCounts[el] ?: 0f) + w
                    }
                }
                val pivotTake = when (spreadId) {
                    LithomancySpreadType.CAST_MAT.id -> 3
                    LithomancySpreadType.YES_NO.id -> 1
                    else -> stones.size
                }
                stones.take(pivotTake).forEach { stone ->
                    pivotCounts[stone] = (pivotCounts[stone] ?: 0) + 1
                }
            }
        }

        val maxElement = elementCounts.values.maxOrNull()?.coerceAtLeast(1f) ?: 1f
        val elementRadar = RadarChartData(
            axes = listOf(
                LithomancyElement.FIRE,
                LithomancyElement.AIR,
                LithomancyElement.WATER,
                LithomancyElement.EARTH
            ).map { el ->
                RadarAxisValue(el.name, el.name, elementCounts[el] ?: 0f)
            },
            maxValue = maxElement
        )

        val zoneRadar = if (spatialCastsCount > 0) {
            val maxZone = zoneCounts.values.maxOrNull()?.toFloat()?.coerceAtLeast(1f) ?: 1f
            RadarChartData(
                axes = listOf(
                    MatZone.HEART,
                    MatZone.ACTIVE,
                    MatZone.PERIPHERY,
                    MatZone.OUTSIDE
                ).map { zone ->
                    RadarAxisValue(zone.name, zone.name, (zoneCounts[zone] ?: 0).toFloat())
                },
                maxValue = maxZone
            )
        } else {
            null
        }

        val clusterRateBar = if (spatialCastsCount > 0) {
            val dispersed = (spatialCastsCount - castsWithClusterCount).coerceAtLeast(0)
            StackedBarData(
                listOf(
                    StackedBarSegment(
                        key = "WITH_CLUSTER",
                        label = "WITH_CLUSTER",
                        count = castsWithClusterCount,
                        percentage = (castsWithClusterCount.toFloat() / spatialCastsCount.toFloat()) * 100f
                    ),
                    StackedBarSegment(
                        key = "WITHOUT_CLUSTER",
                        label = "WITHOUT_CLUSTER",
                        count = dispersed,
                        percentage = (dispersed.toFloat() / spatialCastsCount.toFloat()) * 100f
                    )
                )
            )
        } else {
            null
        }

        val totalPivots = pivotCounts.values.sum().coerceAtLeast(1)
        val topPivotStonesBar = pivotCounts.entries
            .sortedWith(compareByDescending<Map.Entry<LithomancyStone, Int>> { it.value }.thenBy { it.key.order })
            .take(6)
            .map { (stone, count) ->
                HorizontalBarItem(
                    key = stone.id,
                    label = stone.id,
                    count = count,
                    percentage = (count.toFloat() / totalPivots) * 100f
                )
            }

        val totalSpreads = spreadCounts.values.sum().coerceAtLeast(1)
        val spreadFormatBar = spreadCounts.entries
            .sortedByDescending { it.value }
            .map { (spreadId, count) ->
                HorizontalBarItem(
                    key = spreadId,
                    label = spreadId,
                    count = count,
                    percentage = (count.toFloat() / totalSpreads) * 100f
                )
            }

        return LithomancyAdvancedStats(
            elementRadar = elementRadar,
            zoneRadar = zoneRadar,
            clusterRateBar = clusterRateBar,
            topPivotStonesBar = topPivotStonesBar,
            spreadFormatBar = spreadFormatBar
        )
    }

    private fun classifyLithomancyZone(
        radius: Float,
        config: MatZoneConfig = MatZoneConfig()
    ): MatZone = when {
        radius <= config.heartRadius -> MatZone.HEART
        radius <= config.activeRadius -> MatZone.ACTIVE
        radius <= config.outerRadius -> MatZone.PERIPHERY
        else -> MatZone.OUTSIDE
    }

    private fun computeCharmCastingStats(
        charmLogs: List<LaunchLog>,
        charmReadings: List<DivinationReadingEntity>
    ): CharmCastingAdvancedStats? {
        if (charmLogs.isEmpty() && charmReadings.isEmpty()) return null

        val elementCounts = mutableMapOf(
            CharmElement.FIRE to 0f,
            CharmElement.AIR to 0f,
            CharmElement.WATER to 0f,
            CharmElement.EARTH to 0f
        )
        val zoneCounts = mutableMapOf<CharmMatZone, Int>()
        val charmCounts = mutableMapOf<CharmSymbol, Int>()
        val spreadCounts = mutableMapOf<String, Int>()
        var faceUpCount = 0
        var faceDownCount = 0

        if (charmReadings.isNotEmpty()) {
            charmReadings.forEach { entity ->
                spreadCounts[entity.spreadId] = (spreadCounts[entity.spreadId] ?: 0) + 1
                val spread = CharmSpreadType.fromId(entity.spreadId)
                val matType = spread?.matType
                val records = DrawnItemsJsonCodec.decode(entity.drawnItemsJson).sortedBy { it.slotIndex }
                val hasNonSignifier = records.any {
                    val charm = CharmSymbol.fromId(it.symbolId)
                    charm != null && !charm.isSignifier
                }
                var hasWeightedElement = false
                records.forEach { rec ->
                    val charm = CharmSymbol.fromId(rec.symbolId) ?: return@forEach
                    if (!charm.isSignifier || !hasNonSignifier) {
                        charmCounts[charm] = (charmCounts[charm] ?: 0) + 1
                    }
                    if (rec.isReversed) faceDownCount++ else faceUpCount++

                    if (rec.x != null && rec.y != null) {
                        val zone = CharmMatZone.fromName(rec.zone)
                            ?: matType?.let { CharmMatZone.classify(it, rec.x, rec.y) }
                        if (zone != null) {
                            zoneCounts[zone] = (zoneCounts[zone] ?: 0) + 1
                            val weight = zone.weight.toFloat()
                            if (weight > 0f) {
                                hasWeightedElement = true
                                elementCounts[charm.primaryElement] =
                                    (elementCounts[charm.primaryElement] ?: 0f) + weight
                            }
                        } else {
                            hasWeightedElement = true
                            elementCounts[charm.primaryElement] =
                                (elementCounts[charm.primaryElement] ?: 0f) + 1f
                        }
                    } else {
                        hasWeightedElement = true
                        elementCounts[charm.primaryElement] =
                            (elementCounts[charm.primaryElement] ?: 0f) + 1f
                    }
                }
                if (!hasWeightedElement) {
                    records.forEach { rec ->
                        val charm = CharmSymbol.fromId(rec.symbolId) ?: return@forEach
                        elementCounts[charm.primaryElement] =
                            (elementCounts[charm.primaryElement] ?: 0f) + 1f
                    }
                }
            }
        } else {
            charmLogs.forEach { log ->
                val parts = log.result.split(':')
                val spreadId = parts.getOrNull(0)?.trim().orEmpty()
                if (spreadId.isNotEmpty()) {
                    spreadCounts[spreadId] = (spreadCounts[spreadId] ?: 0) + 1
                }
                val tokens = parts.getOrNull(1)?.split(',').orEmpty()
                val parsed = tokens.mapNotNull { rawToken ->
                    val token = rawToken.trim()
                    if (token.isEmpty()) return@mapNotNull null
                    val isFaceDown = token.endsWith("-")
                    val id = token.removeSuffix("+").removeSuffix("-")
                    CharmSymbol.fromId(id)?.let { it to isFaceDown }
                }
                val hasNonSignifier = parsed.any { !it.first.isSignifier }
                parsed.forEach { (charm, isFaceDown) ->
                    if (!charm.isSignifier || !hasNonSignifier) {
                        charmCounts[charm] = (charmCounts[charm] ?: 0) + 1
                    }
                    if (isFaceDown) faceDownCount++ else faceUpCount++
                    elementCounts[charm.primaryElement] =
                        (elementCounts[charm.primaryElement] ?: 0f) + 1f
                }
            }
        }

        val maxElement = elementCounts.values.maxOrNull()?.coerceAtLeast(1f) ?: 1f
        val elementRadar = RadarChartData(
            axes = listOf(
                CharmElement.FIRE,
                CharmElement.AIR,
                CharmElement.WATER,
                CharmElement.EARTH
            ).map { el ->
                RadarAxisValue(el.name, el.name, elementCounts[el] ?: 0f)
            },
            maxValue = maxElement
        )

        val totalOrientation = faceUpCount + faceDownCount
        val faceOrientationBar = if (totalOrientation > 0) {
            StackedBarData(
                listOf(
                    StackedBarSegment(
                        key = "FACE_UP",
                        label = "FACE_UP",
                        count = faceUpCount,
                        percentage = (faceUpCount.toFloat() / totalOrientation.toFloat()) * 100f
                    ),
                    StackedBarSegment(
                        key = "FACE_DOWN",
                        label = "FACE_DOWN",
                        count = faceDownCount,
                        percentage = (faceDownCount.toFloat() / totalOrientation.toFloat()) * 100f
                    )
                )
            )
        } else {
            null
        }

        val totalZones = zoneCounts.values.sum().coerceAtLeast(1)
        val zoneBar = zoneCounts.entries
            .filter { it.value > 0 }
            .sortedWith(compareByDescending<Map.Entry<CharmMatZone, Int>> { it.value }.thenBy { it.key.ordinal })
            .take(8)
            .map { (zone, count) ->
                HorizontalBarItem(
                    key = zone.name,
                    label = zone.name,
                    count = count,
                    percentage = (count.toFloat() / totalZones.toFloat()) * 100f
                )
            }

        val totalCharms = charmCounts.values.sum().coerceAtLeast(1)
        val topCharmsBar = charmCounts.entries
            .sortedWith(compareByDescending<Map.Entry<CharmSymbol, Int>> { it.value }.thenBy { it.key.order })
            .take(6)
            .map { (charm, count) ->
                HorizontalBarItem(
                    key = charm.id,
                    label = charm.id,
                    count = count,
                    percentage = (count.toFloat() / totalCharms.toFloat()) * 100f
                )
            }

        val totalSpreads = spreadCounts.values.sum().coerceAtLeast(1)
        val spreadFormatBar = spreadCounts.entries
            .sortedByDescending { it.value }
            .map { (spreadId, count) ->
                HorizontalBarItem(
                    key = spreadId,
                    label = spreadId,
                    count = count,
                    percentage = (count.toFloat() / totalSpreads.toFloat()) * 100f
                )
            }

        return CharmCastingAdvancedStats(
            elementRadar = elementRadar,
            faceOrientationBar = faceOrientationBar,
            zoneBar = zoneBar,
            topCharmsBar = topCharmsBar,
            spreadFormatBar = spreadFormatBar
        )
    }

    private fun computeConchyomancyStats(
        conchyLogs: List<LaunchLog>,
        conchyReadings: List<DivinationReadingEntity>
    ): ConchyomancyAdvancedStats? {
        if (conchyLogs.isEmpty() && conchyReadings.isEmpty()) return null

        var openCount = 0
        var closedCount = 0
        var ireCount = 0
        var balancedCount = 0
        var osogboCount = 0
        val obiCounts = mutableMapOf<ObiFigure, Int>()
        val oduCounts = mutableMapOf<OduSign, Int>()
        val spreadCounts = mutableMapOf<String, Int>()
        val trendPoints = mutableListOf<TrendPoint>()

        if (conchyReadings.isNotEmpty()) {
            conchyReadings.forEachIndexed { idx, entity ->
                spreadCounts[entity.spreadId] = (spreadCounts[entity.spreadId] ?: 0) + 1
                val records = DrawnItemsJsonCodec.decode(entity.drawnItemsJson)
                if (entity.spreadId != ConchyomancySpreadType.CONCHY_SHELL_PICK.id) {
                    val readingOpen = records.count { !it.isReversed }
                    val readingClosed = records.count { it.isReversed }
                    openCount += readingOpen
                    closedCount += readingClosed
                }

                when (entity.fluidityLevel) {
                    FluidityLevel.FLOWING.name -> ireCount++
                    FluidityLevel.CHALLENGING.name -> osogboCount++
                    else -> balancedCount++
                }
                val trendValue = when (entity.fluidityLevel) {
                    FluidityLevel.FLOWING.name -> 3f
                    FluidityLevel.CHALLENGING.name -> 1f
                    else -> 2f
                }
                trendPoints.add(
                    TrendPoint(
                        key = "conchy_${entity.id}_$idx",
                        label = "#${idx + 1}",
                        value = trendValue
                    )
                )

                val dom = entity.dominantGroup
                if (dom.startsWith("OBI_")) {
                    val parts = dom.removePrefix("OBI_").split("_")
                    ObiFigure.fromId(parts.firstOrNull().orEmpty())?.let { fig ->
                        obiCounts[fig] = (obiCounts[fig] ?: 0) + 1
                    }
                } else if (dom.startsWith("ODU_")) {
                    val raw = dom.removePrefix("ODU_")
                    val firstOdu = OduSign.entries.firstOrNull { raw == it.name || raw.startsWith("${it.name}_") }
                    firstOdu?.let { odu ->
                        oduCounts[odu] = (oduCounts[odu] ?: 0) + 1
                    }
                }
            }
        } else {
            conchyLogs.forEachIndexed { idx, log ->
                val parts = log.result.split(':')
                val spreadId = parts.getOrNull(0)?.trim().orEmpty()
                if (spreadId.isNotEmpty()) {
                    spreadCounts[spreadId] = (spreadCounts[spreadId] ?: 0) + 1
                }
                val payload = parts.getOrNull(1)?.trim().orEmpty()
                val tokens = payload.split(',')
                var inferredScore = 2f
                tokens.forEach { rawToken ->
                    val token = rawToken.trim()
                    when {
                        token.startsWith("OPEN=") -> openCount += token.removePrefix("OPEN=").toIntOrNull() ?: 0
                        token.startsWith("CLOSED=") -> closedCount += token.removePrefix("CLOSED=").toIntOrNull() ?: 0
                        token.startsWith("OBI=") -> {
                            ObiFigure.fromId(token.removePrefix("OBI="))?.let { fig ->
                                obiCounts[fig] = (obiCounts[fig] ?: 0) + 1
                                inferredScore = when (fig) {
                                    ObiFigure.ALAFIA, ObiFigure.EYEIFE -> 3f
                                    ObiFigure.ETAWA -> 2f
                                    ObiFigure.OKANA, ObiFigure.OYEKUN -> 1f
                                }
                            }
                        }
                        token.startsWith("ODU=") -> {
                            OduSign.fromId(token.removePrefix("ODU="))?.let { odu ->
                                oduCounts[odu] = (oduCounts[odu] ?: 0) + 1
                                inferredScore = if (odu.isFavorable) 3f else 1f
                            }
                        }
                        token.startsWith("POL=") -> {
                            when (token.removePrefix("POL=")) {
                                "IRE" -> {
                                    ireCount++
                                    inferredScore = 3f
                                }
                                "OSOGBO" -> {
                                    osogboCount++
                                    inferredScore = 1f
                                }
                                else -> {
                                    balancedCount++
                                    inferredScore = 2f
                                }
                            }
                        }
                    }
                }
                if (spreadId == ConchyomancySpreadType.CONCHY_SHELL_PICK.id && !payload.contains("POL=")) {
                    ireCount++
                    inferredScore = 3f
                }
                trendPoints.add(
                    TrendPoint(
                        key = "conchy_log_${log.id}_$idx",
                        label = "#${idx + 1}",
                        value = inferredScore
                    )
                )
            }
        }

        val totalCowries = openCount + closedCount
        val openClosedBar = if (totalCowries > 0) {
            StackedBarData(
                listOf(
                    StackedBarSegment(
                        key = "COWRIE_OPEN",
                        label = "COWRIE_OPEN",
                        count = openCount,
                        percentage = (openCount.toFloat() / totalCowries.toFloat()) * 100f
                    ),
                    StackedBarSegment(
                        key = "COWRIE_CLOSED",
                        label = "COWRIE_CLOSED",
                        count = closedCount,
                        percentage = (closedCount.toFloat() / totalCowries.toFloat()) * 100f
                    )
                )
            )
        } else {
            null
        }

        val totalPolarity = (ireCount + balancedCount + osogboCount).coerceAtLeast(1)
        val ireOsogboBar = StackedBarData(
            buildList {
                add(
                    StackedBarSegment(
                        key = "IRE",
                        label = "IRE",
                        count = ireCount,
                        percentage = (ireCount.toFloat() / totalPolarity.toFloat()) * 100f
                    )
                )
                if (balancedCount > 0) {
                    add(
                        StackedBarSegment(
                            key = "BALANCED",
                            label = "BALANCED",
                            count = balancedCount,
                            percentage = (balancedCount.toFloat() / totalPolarity.toFloat()) * 100f
                        )
                    )
                }
                add(
                    StackedBarSegment(
                        key = "OSOGBO",
                        label = "OSOGBO",
                        count = osogboCount,
                        percentage = (osogboCount.toFloat() / totalPolarity.toFloat()) * 100f
                    )
                )
            }
        )

        val obiHistogram = if (obiCounts.values.sum() > 0) {
            HistogramData(
                bins = ObiFigure.entries.map { fig ->
                    HistogramBin(
                        key = fig.id,
                        label = fig.id,
                        count = obiCounts[fig] ?: 0
                    )
                }
            )
        } else {
            null
        }

        val oduHistogram = if (oduCounts.values.sum() > 0) {
            HistogramData(
                bins = OduSign.entries.map { odu ->
                    HistogramBin(
                        key = odu.id,
                        label = odu.openCount.toString(),
                        count = oduCounts[odu] ?: 0
                    )
                }
            )
        } else {
            null
        }

        val totalSpreads = spreadCounts.values.sum().coerceAtLeast(1)
        val spreadFormatBar = spreadCounts.entries
            .sortedByDescending { it.value }
            .map { (spreadId, count) ->
                HorizontalBarItem(
                    key = spreadId,
                    label = spreadId,
                    count = count,
                    percentage = (count.toFloat() / totalSpreads.toFloat()) * 100f
                )
            }

        return ConchyomancyAdvancedStats(
            openClosedBar = openClosedBar,
            ireOsogboBar = ireOsogboBar,
            yesNoTrend = TrendSeriesData(
                points = trendPoints.takeLast(16),
                minValue = 1f,
                maxValue = 3f,
                referenceLineValue = 2f
            ),
            obiHistogram = obiHistogram,
            oduHistogram = oduHistogram,
            spreadFormatBar = spreadFormatBar
        )
    }

    private fun computeAstragalomancyStats(
        astragalLogs: List<LaunchLog>,
        astragalReadings: List<DivinationReadingEntity>
    ): AstragalomancyAdvancedStats? {
        if (astragalLogs.isEmpty() && astragalReadings.isEmpty()) return null

        val faceCounts = mutableMapOf<AstragalFace, Int>()
        val gradeCounts = mutableMapOf<AstragalAuguryGrade, Int>()
        val deityCounts = mutableMapOf<AstragalDeity, Int>()
        val comboCounts = mutableMapOf<String, Int>()
        val spreadCounts = mutableMapOf<String, Int>()
        val trendPoints = mutableListOf<TrendPoint>()

        var totalSum = 0
        var totalCasts = 0
        var aphroditeCount = 0

        if (astragalReadings.isNotEmpty()) {
            astragalReadings.forEachIndexed { idx, entity ->
                totalCasts++
                spreadCounts[entity.spreadId] = (spreadCounts[entity.spreadId] ?: 0) + 1
                val records = DrawnItemsJsonCodec.decode(entity.drawnItemsJson).sortedBy { it.slotIndex }
                val faces = records.mapNotNull { AstragalFace.fromId(it.symbolId) }
                faces.forEach { face ->
                    faceCounts[face] = (faceCounts[face] ?: 0) + 1
                    totalSum += face.value
                }
                if (faces.toSet().size == 4) {
                    aphroditeCount++
                }

                val dom = entity.dominantGroup
                var deity: AstragalDeity? = null
                var grade: AstragalAuguryGrade? = null
                var comboKey: String? = null

                when {
                    dom.startsWith("BOURA_") -> {
                        val key = dom.removePrefix("BOURA_")
                        val entry = AstragalTables.BOURA_BY_KEY[key]
                        if (entry != null) {
                            deity = entry.deity
                            grade = entry.grade
                            comboKey = "BOURA:$key"
                        }
                    }
                    dom.startsWith("ASIA_") -> {
                        val key = dom.removePrefix("ASIA_")
                        val entry = AstragalTables.ASIA_MINOR_BY_KEY[key]
                        if (entry != null) {
                            deity = entry.deity
                            grade = entry.grade
                            comboKey = "ASIA:$key"
                        }
                    }
                    dom.startsWith("ALPHA_") -> {
                        val name = dom.removePrefix("ALPHA_")
                        val letter = GreekOracleLetter.fromId(name)
                        if (letter != null) {
                            grade = letter.grade
                            deity = if (faces.isNotEmpty()) AstragalTables.lookupBoura(faces).deity else null
                            comboKey = "ALPHA:$name"
                        }
                    }
                }

                if (grade == null) {
                    grade = when (entity.fluidityLevel) {
                        FluidityLevel.FLOWING.name -> AstragalAuguryGrade.FAVORABLE
                        FluidityLevel.CHALLENGING.name -> AstragalAuguryGrade.CAUTION
                        else -> AstragalAuguryGrade.BALANCED
                    }
                }

                gradeCounts[grade] = (gradeCounts[grade] ?: 0) + 1
                if (deity != null) {
                    deityCounts[deity] = (deityCounts[deity] ?: 0) + 1
                }
                if (comboKey != null) {
                    comboCounts[comboKey] = (comboCounts[comboKey] ?: 0) + 1
                }
                trendPoints.add(
                    TrendPoint(
                        key = "astra_${entity.id}_$idx",
                        label = "#${idx + 1}",
                        value = grade.score.toFloat()
                    )
                )
            }
        } else {
            astragalLogs.forEachIndexed { idx, log ->
                totalCasts++
                val parts = log.result.split(':')
                val spreadId = parts.getOrNull(0)?.trim().orEmpty()
                if (spreadId.isNotEmpty()) {
                    spreadCounts[spreadId] = (spreadCounts[spreadId] ?: 0) + 1
                }
                val payload = parts.getOrNull(1)?.trim().orEmpty()
                val tokens = payload.split(',')
                val faces = mutableListOf<AstragalFace>()
                var sumValue: Int? = null
                var deity: AstragalDeity? = null
                var grade: AstragalAuguryGrade? = null
                var comboKey: String? = null

                tokens.forEach { rawToken ->
                    val token = rawToken.trim()
                    when {
                        token.startsWith("FACES=") -> {
                            token.removePrefix("FACES=").split('-').forEach { numStr ->
                                numStr.toIntOrNull()?.let { v ->
                                    AstragalFace.fromValue(v)?.let { faces.add(it) }
                                }
                            }
                        }
                        token.startsWith("SUM=") -> sumValue = token.removePrefix("SUM=").toIntOrNull()
                        token.startsWith("DEITY=") -> {
                            deity = AstragalDeity.entries.firstOrNull { it.name == token.removePrefix("DEITY=") }
                        }
                        token.startsWith("GRADE=") -> {
                            grade = AstragalAuguryGrade.entries.firstOrNull { it.name == token.removePrefix("GRADE=") }
                        }
                        token.startsWith("KEY=") -> {
                            val key = token.removePrefix("KEY=")
                            when {
                                AstragalTables.BOURA_BY_KEY.containsKey(key) -> comboKey = "BOURA:$key"
                                AstragalTables.ASIA_MINOR_BY_KEY.containsKey(key) -> comboKey = "ASIA:$key"
                            }
                        }
                        token.startsWith("ALPHA=") -> {
                            val name = token.removePrefix("ALPHA=")
                            if (GreekOracleLetter.fromId(name) != null) {
                                comboKey = "ALPHA:$name"
                            }
                        }
                    }
                }

                faces.forEach { face ->
                    faceCounts[face] = (faceCounts[face] ?: 0) + 1
                }
                totalSum += sumValue ?: faces.sumOf { it.value }
                if (faces.toSet().size == 4) {
                    aphroditeCount++
                }
                val resolvedGrade = grade ?: AstragalAuguryGrade.BALANCED
                gradeCounts[resolvedGrade] = (gradeCounts[resolvedGrade] ?: 0) + 1
                if (deity != null) {
                    deityCounts[deity] = (deityCounts[deity] ?: 0) + 1
                }
                if (comboKey != null) {
                    comboCounts[comboKey] = (comboCounts[comboKey] ?: 0) + 1
                }
                trendPoints.add(
                    TrendPoint(
                        key = "astra_log_${log.id}_$idx",
                        label = "#${idx + 1}",
                        value = resolvedGrade.score.toFloat()
                    )
                )
            }
        }

        val totalFaces = faceCounts.values.sum()
        val faceHistogram = HistogramData(
            bins = AstragalFace.entries.map { face ->
                HistogramBin(
                    key = face.id,
                    label = "${face.romanNumeral} (${face.value})",
                    count = faceCounts[face] ?: 0,
                    theoreticalCount = if (totalFaces > 0) {
                        totalFaces.toFloat() * face.realisticWeight.toFloat()
                    } else {
                        null
                    }
                )
            }
        )

        val totalGrades = gradeCounts.values.sum().coerceAtLeast(1)
        val auguryGradeBar = StackedBarData(
            segments = AstragalAuguryGrade.entries.mapNotNull { grade ->
                val count = gradeCounts[grade] ?: 0
                if (count == 0) null
                else StackedBarSegment(
                    key = grade.name,
                    label = grade.name,
                    count = count,
                    percentage = (count.toFloat() / totalGrades.toFloat()) * 100f
                )
            }
        )

        val totalDeities = deityCounts.values.sum().coerceAtLeast(1)
        val topDeitiesBar = deityCounts.entries
            .sortedWith(compareByDescending<Map.Entry<AstragalDeity, Int>> { it.value }.thenBy { it.key.ordinal })
            .take(6)
            .map { (deity, count) ->
                HorizontalBarItem(
                    key = deity.name,
                    label = deity.name,
                    count = count,
                    percentage = (count.toFloat() / totalDeities.toFloat()) * 100f
                )
            }

        val totalCombos = comboCounts.values.sum().coerceAtLeast(1)
        val topCombosBar = comboCounts.entries
            .sortedWith(compareByDescending<Map.Entry<String, Int>> { it.value }.thenBy { it.key })
            .take(6)
            .map { (comboKey, count) ->
                HorizontalBarItem(
                    key = comboKey,
                    label = comboKey,
                    count = count,
                    percentage = (count.toFloat() / totalCombos.toFloat()) * 100f
                )
            }

        val totalSpreads = spreadCounts.values.sum().coerceAtLeast(1)
        val spreadFormatBar = spreadCounts.entries
            .sortedByDescending { it.value }
            .map { (spreadId, count) ->
                HorizontalBarItem(
                    key = spreadId,
                    label = spreadId,
                    count = count,
                    percentage = (count.toFloat() / totalSpreads.toFloat()) * 100f
                )
            }

        val avgSum = if (totalCasts > 0) totalSum.toFloat() / totalCasts.toFloat() else 0f

        return AstragalomancyAdvancedStats(
            faceHistogram = faceHistogram,
            auguryGradeBar = auguryGradeBar,
            gradeTrend = TrendSeriesData(
                points = trendPoints.takeLast(16),
                minValue = 1f,
                maxValue = 5f,
                referenceLineValue = 3f
            ),
            topDeitiesBar = topDeitiesBar,
            topCombosBar = topCombosBar,
            spreadFormatBar = spreadFormatBar,
            averageSum = avgSum,
            aphroditeCount = aphroditeCount,
            totalCasts = totalCasts
        )
    }

    private fun computeKauCimStats(
        kauCimLogs: List<LaunchLog>,
        kauCimReadings: List<DivinationReadingEntity>
    ): KauCimAdvancedStats? {
        if (kauCimLogs.isEmpty() && kauCimReadings.isEmpty()) return null

        val gradeCounts = mutableMapOf<KauCimFortuneGrade, Int>()
        val jiaobeiCounts = mutableMapOf<JiaobeiResult, Int>()
        val topicCounts = mutableMapOf<KauCimTopic, Int>()
        val spreadCounts = mutableMapOf<String, Int>()
        val trendPoints = mutableListOf<TrendPoint>()
        var totalScore = 0
        var totalDraws = 0

        if (kauCimReadings.isNotEmpty()) {
            kauCimReadings.forEachIndexed { idx, entity ->
                totalDraws++
                if (entity.spreadId.isNotBlank()) {
                    spreadCounts[entity.spreadId] = (spreadCounts[entity.spreadId] ?: 0) + 1
                }
                val firstRec = DrawnItemsJsonCodec.decode(entity.drawnItemsJson)
                    .sortedBy { it.slotIndex }
                    .firstOrNull()
                val lot = firstRec?.let { KauCimLots.fromId(it.symbolId) }
                val grade = lot?.grade
                    ?: KauCimFortuneGrade.fromId(entity.dominantGroup)
                    ?: KauCimFortuneGrade.ZHONG_JI
                val meta = InterpretKauCimUseCase.decodeZoneMeta(firstRec?.zone)

                gradeCounts[grade] = (gradeCounts[grade] ?: 0) + 1
                totalScore += grade.score
                topicCounts[meta.topic] = (topicCounts[meta.topic] ?: 0) + 1
                meta.jiaobeiThrows.forEach { throwResult ->
                    jiaobeiCounts[throwResult] = (jiaobeiCounts[throwResult] ?: 0) + 1
                }
                trendPoints.add(
                    TrendPoint(
                        key = "kc_${entity.id}_$idx",
                        label = "#${idx + 1}",
                        value = grade.score.toFloat()
                    )
                )
            }
        } else {
            kauCimLogs.forEachIndexed { idx, log ->
                totalDraws++
                val parts = log.result.split(':')
                val spreadId = parts.getOrNull(0)?.trim().orEmpty()
                if (spreadId.isNotBlank()) {
                    spreadCounts[spreadId] = (spreadCounts[spreadId] ?: 0) + 1
                }
                val payload = parts.getOrNull(1)?.trim().orEmpty()
                val tokens = payload.split(',')
                var parsedLotNumber: Int? = null
                var parsedGrade: KauCimFortuneGrade? = null
                var parsedTopic: KauCimTopic? = null
                val parsedJiaobei = mutableListOf<JiaobeiResult>()

                tokens.forEach { rawToken ->
                    val token = rawToken.trim()
                    when {
                        token.startsWith("LOT=") -> {
                            parsedLotNumber = token.removePrefix("LOT=").toIntOrNull()
                        }
                        token.startsWith("GRADE=") -> {
                            parsedGrade = KauCimFortuneGrade.fromId(token.removePrefix("GRADE="))
                        }
                        token.startsWith("TOPIC=") -> {
                            parsedTopic = KauCimTopic.fromId(token.removePrefix("TOPIC="))
                        }
                        token.startsWith("JIAOBEI=") -> {
                            val rawThrows = token.removePrefix("JIAOBEI=")
                            if (rawThrows.isNotBlank()) {
                                rawThrows.split('-').forEach { j ->
                                    JiaobeiResult.fromId(j.trim())?.let { parsedJiaobei.add(it) }
                                }
                            }
                        }
                    }
                }

                val lot = parsedLotNumber?.let { KauCimLots.fromNumber(it) }
                val grade = parsedGrade ?: lot?.grade ?: KauCimFortuneGrade.ZHONG_JI
                val topic = parsedTopic ?: KauCimTopic.GENERAL

                gradeCounts[grade] = (gradeCounts[grade] ?: 0) + 1
                totalScore += grade.score
                topicCounts[topic] = (topicCounts[topic] ?: 0) + 1
                parsedJiaobei.forEach { throwResult ->
                    jiaobeiCounts[throwResult] = (jiaobeiCounts[throwResult] ?: 0) + 1
                }
                trendPoints.add(
                    TrendPoint(
                        key = "kc_log_${log.id}_$idx",
                        label = "#${idx + 1}",
                        value = grade.score.toFloat()
                    )
                )
            }
        }

        val gradeHistogram = HistogramData(
            bins = KauCimFortuneGrade.entries.map { grade ->
                HistogramBin(
                    key = grade.name,
                    label = grade.chineseBadge,
                    count = gradeCounts[grade] ?: 0,
                    theoreticalCount = if (totalDraws > 0) {
                        totalDraws.toFloat() * (grade.theoreticalPercent / 100f)
                    } else {
                        null
                    }
                )
            }
        )

        val totalJiaobei = jiaobeiCounts.values.sum()
        val shengCount = jiaobeiCounts[JiaobeiResult.SHENG_JIAO] ?: 0
        val jiaobeiBar = if (totalJiaobei > 0) {
            StackedBarData(
                segments = JiaobeiResult.entries.map { result ->
                    val count = jiaobeiCounts[result] ?: 0
                    StackedBarSegment(
                        key = result.name,
                        label = result.name,
                        count = count,
                        percentage = (count.toFloat() / totalJiaobei.toFloat()) * 100f
                    )
                }
            )
        } else {
            null
        }
        val shengJiaoRatePercent = if (totalJiaobei > 0) {
            (shengCount.toFloat() / totalJiaobei.toFloat()) * 100f
        } else {
            0f
        }

        val totalTopics = topicCounts.values.sum().coerceAtLeast(1)
        val topTopicsBar = topicCounts.entries
            .sortedWith(compareByDescending<Map.Entry<KauCimTopic, Int>> { it.value }.thenBy { it.key.ordinal })
            .take(5)
            .map { (topic, count) ->
                HorizontalBarItem(
                    key = topic.name,
                    label = topic.name,
                    count = count,
                    percentage = (count.toFloat() / totalTopics.toFloat()) * 100f
                )
            }

        val totalSpreads = spreadCounts.values.sum().coerceAtLeast(1)
        val spreadFormatBar = spreadCounts.entries
            .sortedByDescending { it.value }
            .map { (spreadId, count) ->
                HorizontalBarItem(
                    key = spreadId,
                    label = spreadId,
                    count = count,
                    percentage = (count.toFloat() / totalSpreads.toFloat()) * 100f
                )
            }

        val averageScore = if (totalDraws > 0) totalScore.toFloat() / totalDraws.toFloat() else 0f

        return KauCimAdvancedStats(
            gradeHistogram = gradeHistogram,
            jiaobeiBar = jiaobeiBar,
            fortuneTrend = TrendSeriesData(
                points = trendPoints.takeLast(16),
                minValue = 1f,
                maxValue = 5f,
                referenceLineValue = 3f
            ),
            topTopicsBar = topTopicsBar,
            spreadFormatBar = spreadFormatBar,
            averageGradeScore = averageScore,
            shengJiaoRatePercent = shengJiaoRatePercent,
            totalDraws = totalDraws
        )
    }

    private fun computeAstrologyStats(
        astroLogs: List<LaunchLog>,
        astroReadings: List<DivinationReadingEntity>
    ): AstrologyAdvancedStats? {
        if (astroLogs.isEmpty() && astroReadings.isEmpty()) return null

        val elementCounts = mutableMapOf(
            AstroElement.FIRE to 0,
            AstroElement.AIR to 0,
            AstroElement.WATER to 0,
            AstroElement.EARTH to 0
        )
        val modalityCounts = mutableMapOf(
            AstroModality.CARDINAL to 0,
            AstroModality.FIXED to 0,
            AstroModality.MUTABLE to 0
        )
        val signCounts = mutableMapOf<ZodiacSign, Int>()
        val modeCounts = mutableMapOf<String, Int>()
        var harmonicTotal = 0
        var dynamicTotal = 0
        var totalCharts = 0

        if (astroLogs.isNotEmpty()) {
            astroLogs.forEach { log ->
                totalCharts++
                val parts = log.result.split(':')
                val modeId = parts.getOrNull(0)?.trim().orEmpty()
                if (modeId.isNotEmpty()) {
                    modeCounts[modeId] = (modeCounts[modeId] ?: 0) + 1
                }
                val tokens = parts.getOrNull(1)?.split(',')?.map { it.trim() }.orEmpty()
                var parsedSign: ZodiacSign? = null
                var parsedElem: AstroElement? = null
                var parsedMod: AstroModality? = null
                tokens.forEach { t ->
                    when {
                        t.startsWith("SUN=") -> parsedSign = ZodiacSign.fromId(t.removePrefix("SUN="))
                        t.startsWith("ELEM=") -> parsedElem = runCatching { AstroElement.valueOf(t.removePrefix("ELEM=")) }.getOrNull()
                        t.startsWith("MOD=") -> parsedMod = runCatching { AstroModality.valueOf(t.removePrefix("MOD=")) }.getOrNull()
                        t.startsWith("HARM=") -> harmonicTotal += t.removePrefix("HARM=").toIntOrNull() ?: 0
                        t.startsWith("DYN=") -> dynamicTotal += t.removePrefix("DYN=").toIntOrNull() ?: 0
                        t.startsWith("DICE=") && parsedSign == null -> {
                            val dp = t.removePrefix("DICE=").split('/')
                            parsedSign = dp.getOrNull(1)?.let { ZodiacSign.fromId(it) }
                        }
                    }
                }
                parsedSign?.let { sign ->
                    signCounts[sign] = (signCounts[sign] ?: 0) + 1
                    val el = parsedElem ?: sign.element
                    val mod = parsedMod ?: sign.modality
                    elementCounts[el] = (elementCounts[el] ?: 0) + 1
                    modalityCounts[mod] = (modalityCounts[mod] ?: 0) + 1
                } ?: run {
                    parsedElem?.let { elementCounts[it] = (elementCounts[it] ?: 0) + 1 }
                    parsedMod?.let { modalityCounts[it] = (modalityCounts[it] ?: 0) + 1 }
                }
            }
        } else {
            astroReadings.forEach { entity ->
                totalCharts++
                modeCounts[entity.spreadId] = (modeCounts[entity.spreadId] ?: 0) + 1
                val firstSign = DrawnItemsJsonCodec.decode(entity.drawnItemsJson).firstOrNull()?.let {
                    ZodiacSign.fromId(it.symbolId)
                }
                firstSign?.let { signCounts[it] = (signCounts[it] ?: 0) + 1 }
                val el = runCatching { AstroElement.valueOf(entity.dominantGroup) }.getOrNull() ?: firstSign?.element
                el?.let { elementCounts[it] = (elementCounts[it] ?: 0) + 1 }
                firstSign?.modality?.let { modalityCounts[it] = (modalityCounts[it] ?: 0) + 1 }
                when (entity.fluidityLevel) {
                    FluidityLevel.FLOWING.name -> harmonicTotal += 2
                    FluidityLevel.CHALLENGING.name -> dynamicTotal += 2
                    else -> {
                        harmonicTotal += 1
                        dynamicTotal += 1
                    }
                }
            }
        }

        val maxElem = elementCounts.values.maxOrNull()?.toFloat()?.coerceAtLeast(1f) ?: 1f
        val elementRadar = RadarChartData(
            axes = listOf(
                AstroElement.FIRE,
                AstroElement.AIR,
                AstroElement.WATER,
                AstroElement.EARTH
            ).map { el ->
                RadarAxisValue(el.name, el.name, (elementCounts[el] ?: 0).toFloat())
            },
            maxValue = maxElem
        )

        val maxMod = modalityCounts.values.maxOrNull()?.toFloat()?.coerceAtLeast(1f) ?: 1f
        val modalityRadar = RadarChartData(
            axes = listOf(
                AstroModality.CARDINAL,
                AstroModality.FIXED,
                AstroModality.MUTABLE
            ).map { mod ->
                RadarAxisValue(mod.name, mod.name, (modalityCounts[mod] ?: 0).toFloat())
            },
            maxValue = maxMod
        )

        val totalAspects = harmonicTotal + dynamicTotal
        val aspectToneBar = if (totalAspects > 0) {
            StackedBarData(
                listOf(
                    StackedBarSegment(
                        key = "HARMONIC",
                        label = "HARMONIC",
                        count = harmonicTotal,
                        percentage = (harmonicTotal.toFloat() / totalAspects.toFloat()) * 100f
                    ),
                    StackedBarSegment(
                        key = "DYNAMIC",
                        label = "DYNAMIC",
                        count = dynamicTotal,
                        percentage = (dynamicTotal.toFloat() / totalAspects.toFloat()) * 100f
                    )
                )
            )
        } else {
            null
        }

        val totalSigns = signCounts.values.sum().coerceAtLeast(1)
        val topSignsBar = signCounts.entries
            .sortedWith(compareByDescending<Map.Entry<ZodiacSign, Int>> { it.value }.thenBy { it.key.index })
            .take(5)
            .map { (sign, count) ->
                HorizontalBarItem(
                    key = sign.id,
                    label = sign.id,
                    count = count,
                    percentage = (count.toFloat() / totalSigns.toFloat()) * 100f
                )
            }

        val totalModes = modeCounts.values.sum().coerceAtLeast(1)
        val modeBar = modeCounts.entries
            .sortedByDescending { it.value }
            .map { (modeId, count) ->
                HorizontalBarItem(
                    key = modeId,
                    label = modeId,
                    count = count,
                    percentage = (count.toFloat() / totalModes.toFloat()) * 100f
                )
            }

        return AstrologyAdvancedStats(
            elementRadar = elementRadar,
            modalityRadar = modalityRadar,
            aspectToneBar = aspectToneBar,
            topSignsBar = topSignsBar,
            modeBar = modeBar,
            totalCharts = totalCharts
        )
    }

    private fun computeNumerologyStats(
        numerologyLogs: List<LaunchLog>,
        numerologyReadings: List<DivinationReadingEntity>
    ): NumerologyAdvancedStats? {
        if (numerologyLogs.isEmpty() && numerologyReadings.isEmpty()) return null

        val houseTotals = (1..9).associateWith { 0 }.toMutableMap()
        var houseSamples = 0
        val keyNumberCounts = mutableMapOf<NumerologyNumber, Int>()
        val modeCounts = mutableMapOf<String, Int>()
        var latestPersonalYear: Int? = null
        var latestReduceMastersInCycles = true
        var totalReadings = 0

        numerologyReadings.forEach { entity ->
            val records = DrawnItemsJsonCodec.decode(entity.drawnItemsJson)
            val payload = NumerologyReadingCodec.decodeRecords(records)
            if (payload != null) {
                if (payload.inclusionCounts.values.any { it > 0 }) {
                    houseSamples++
                    (1..9).forEach { digit ->
                        houseTotals[digit] = (houseTotals[digit] ?: 0) + (payload.inclusionCounts[digit] ?: 0)
                    }
                }
                if (payload.personalYearValue != null) {
                    latestPersonalYear = payload.personalYearValue
                    latestReduceMastersInCycles = payload.reduceMastersInCycles
                }
                listOfNotNull(
                    payload.lifePathValue,
                    payload.expressionValue,
                    payload.soulUrgeValue,
                    payload.personalityValue,
                    payload.personalYearValue,
                    payload.guideNumber?.value
                ).forEach { value ->
                    val num = NumerologyNumber.fromValue(value)
                    keyNumberCounts[num] = (keyNumberCounts[num] ?: 0) + 1
                }
            } else {
                records.firstOrNull()?.let { rec ->
                    NumerologyNumber.fromId(rec.symbolId)?.let { num ->
                        keyNumberCounts[num] = (keyNumberCounts[num] ?: 0) + 1
                    }
                }
            }
        }

        if (numerologyLogs.isNotEmpty()) {
            numerologyLogs.forEach { log ->
                totalReadings++
                val parsed = NumerologyReadingCodec.parseLaunchLogResult(log.result)
                val modeId = parsed.mode?.id ?: log.result.substringBefore(':').trim()
                if (modeId.isNotEmpty()) {
                    modeCounts[modeId] = (modeCounts[modeId] ?: 0) + 1
                }
                if (numerologyReadings.isEmpty()) {
                    parsed.primaryNumberValue?.let { v ->
                        if (v in 1..33) {
                            val num = NumerologyNumber.fromValue(v)
                            keyNumberCounts[num] = (keyNumberCounts[num] ?: 0) + 1
                        }
                    }
                    parsed.secondaryNumberValue?.let { v ->
                        if (v in 1..33) {
                            val num = NumerologyNumber.fromValue(v)
                            keyNumberCounts[num] = (keyNumberCounts[num] ?: 0) + 1
                        }
                    }
                    if (parsed.mode?.name == "PERSONAL_WEATHER" && parsed.primaryNumberValue != null) {
                        latestPersonalYear = parsed.primaryNumberValue
                    }
                }
            }
        } else {
            numerologyReadings.forEach { entity ->
                totalReadings++
                modeCounts[entity.spreadId] = (modeCounts[entity.spreadId] ?: 0) + 1
            }
        }

        val maxHouseVal = houseTotals.values.maxOrNull()?.toFloat()?.coerceAtLeast(1f) ?: 1f
        val inclusionRadar = RadarChartData(
            axes = (1..9).map { digit ->
                RadarAxisValue(
                    key = digit.toString(),
                    label = digit.toString(),
                    value = (houseTotals[digit] ?: 0).toFloat()
                )
            },
            maxValue = maxHouseVal
        )

        val totalLetters = houseTotals.values.sum()
        val meanPerHouse = if (houseSamples > 0 && totalLetters > 0) totalLetters.toFloat() / 9f else null
        val inclusionHistogram = HistogramData(
            bins = (1..9).map { digit ->
                HistogramBin(
                    key = digit.toString(),
                    label = digit.toString(),
                    count = houseTotals[digit] ?: 0,
                    theoreticalCount = meanPerHouse
                )
            },
            mean = meanPerHouse
        )

        val monthlyPoints = latestPersonalYear?.let { pyValue ->
            val pyBase = NumerologyNumber.fromValue(pyValue).baseValue
            (1..12).map { month ->
                val pm = PythagoreanTable.reduceNumber(
                    input = pyBase + month,
                    preserveMasterNumbers = !latestReduceMastersInCycles
                ).number.baseValue
                TrendPoint(
                    key = "pm_$month",
                    label = month.toString(),
                    value = pm.toFloat()
                )
            }
        }.orEmpty()

        val personalYearMonthlyTrend = TrendSeriesData(
            points = monthlyPoints,
            minValue = 1f,
            maxValue = 9f,
            referenceLineValue = 5f
        )

        val totalNumbers = keyNumberCounts.values.sum().coerceAtLeast(1)
        val topKeyNumbersBar = keyNumberCounts.entries
            .sortedWith(compareByDescending<Map.Entry<NumerologyNumber, Int>> { it.value }.thenBy { it.key.value })
            .take(5)
            .map { (num, count) ->
                HorizontalBarItem(
                    key = num.id,
                    label = num.formattedLabel,
                    count = count,
                    percentage = (count.toFloat() / totalNumbers.toFloat()) * 100f
                )
            }

        val totalModes = modeCounts.values.sum().coerceAtLeast(1)
        val modeBar = modeCounts.entries
            .sortedByDescending { it.value }
            .map { (modeId, count) ->
                HorizontalBarItem(
                    key = modeId,
                    label = modeId,
                    count = count,
                    percentage = (count.toFloat() / totalModes.toFloat()) * 100f
                )
            }

        val dominantHouse = houseTotals.entries
            .filter { it.value > 0 }
            .maxByOrNull { it.value }
            ?.key

        return NumerologyAdvancedStats(
            inclusionRadar = inclusionRadar,
            inclusionHistogram = inclusionHistogram,
            personalYearMonthlyTrend = personalYearMonthlyTrend,
            topKeyNumbersBar = topKeyNumbersBar,
            modeBar = modeBar,
            dominantHouse = dominantHouse,
            latestPersonalYear = latestPersonalYear,
            totalReadings = totalReadings
        )
    }

    private fun computeMagicBallStats(logs: List<LaunchLog>): MagicBallAdvancedStats? {
        if (logs.isEmpty()) return null
        var positive = 0
        var hazy = 0
        var negative = 0
        val answerCounts = mutableMapOf<String, Int>()
        val positivityPoints = mutableListOf<TrendPoint>()
        var cumulativePositive = 0

        logs.forEachIndexed { idx, log ->
            val idxValue = log.result.toIntOrNull()
            val isPositive = when (idxValue) {
                in 0..9 -> {
                    positive++
                    true
                }
                in 10..14 -> {
                    hazy++
                    false
                }
                in 15..19 -> {
                    negative++
                    false
                }
                else -> {
                    hazy++
                    false
                }
            }
            if (isPositive) cumulativePositive++
            answerCounts[log.result] = (answerCounts[log.result] ?: 0) + 1
            val runningPct = (cumulativePositive.toFloat() / (idx + 1).toFloat()) * 100f
            positivityPoints.add(
                TrendPoint(
                    key = "mb_${log.id}_$idx",
                    label = "#${idx + 1}",
                    value = runningPct
                )
            )
        }

        val total = logs.size.coerceAtLeast(1)
        val polarityBar = StackedBarData(
            listOf(
                StackedBarSegment("POSITIVE", "POSITIVE", positive, (positive.toFloat() / total) * 100f),
                StackedBarSegment("HAZY", "HAZY", hazy, (hazy.toFloat() / total) * 100f),
                StackedBarSegment("NEGATIVE", "NEGATIVE", negative, (negative.toFloat() / total) * 100f)
            )
        )

        val topAnswersBar = answerCounts.entries
            .sortedByDescending { it.value }
            .take(5)
            .map { (key, count) ->
                HorizontalBarItem(
                    key = key,
                    label = key,
                    count = count,
                    percentage = (count.toFloat() / total) * 100f
                )
            }

        return MagicBallAdvancedStats(
            polarityBar = polarityBar,
            positivityTrend = TrendSeriesData(
                points = positivityPoints.takeLast(16),
                minValue = 0f,
                maxValue = 100f,
                referenceLineValue = 50f
            ),
            topAnswersBar = topAnswersBar
        )
    }

    private fun computeCoinFlipStats(logs: List<LaunchLog>): CoinFlipAdvancedStats? {
        if (logs.isEmpty()) return null
        var heads = 0
        var tails = 0
        val convergencePoints = mutableListOf<TrendPoint>()
        val streakLengths = mutableMapOf<Int, Int>()
        var currentSide: String? = null
        var currentRun = 0
        var longestStreak = 0

        logs.forEachIndexed { idx, log ->
            val side = log.result
            if (side == "HEADS") heads++ else if (side == "TAILS") tails++

            if (side == currentSide) {
                currentRun++
            } else {
                if (currentRun > 0) {
                    val bucket = currentRun.coerceAtMost(5)
                    streakLengths[bucket] = (streakLengths[bucket] ?: 0) + 1
                    if (currentRun > longestStreak) longestStreak = currentRun
                }
                currentSide = side
                currentRun = 1
            }

            val totalSoFar = (heads + tails).coerceAtLeast(1)
            val headsPct = (heads.toFloat() / totalSoFar.toFloat()) * 100f
            convergencePoints.add(
                TrendPoint(
                    key = "cf_${log.id}_$idx",
                    label = "#${idx + 1}",
                    value = headsPct
                )
            )
        }
        if (currentRun > 0) {
            val bucket = currentRun.coerceAtMost(5)
            streakLengths[bucket] = (streakLengths[bucket] ?: 0) + 1
            if (currentRun > longestStreak) longestStreak = currentRun
        }

        val total = (heads + tails).coerceAtLeast(1)
        val headsTailsBar = StackedBarData(
            listOf(
                StackedBarSegment("HEADS", "HEADS", heads, (heads.toFloat() / total) * 100f),
                StackedBarSegment("TAILS", "TAILS", tails, (tails.toFloat() / total) * 100f)
            )
        )

        val streakBins = (1..5).map { len ->
            val label = if (len == 5) "5+" else "$len"
            HistogramBin(
                key = "streak_$len",
                label = label,
                count = streakLengths[len] ?: 0
            )
        }

        return CoinFlipAdvancedStats(
            headsTailsBar = headsTailsBar,
            convergenceTrend = TrendSeriesData(
                points = convergencePoints.takeLast(20),
                minValue = 0f,
                maxValue = 100f,
                referenceLineValue = 50f
            ),
            streakHistogram = HistogramData(bins = streakBins),
            longestStreak = longestStreak
        )
    }

    private fun computeRpsStats(logs: List<LaunchLog>): RpsAdvancedStats? {
        if (logs.isEmpty()) return null
        val counts = mutableMapOf("ROCK" to 0, "PAPER" to 0, "SCISSORS" to 0)
        val trendPoints = mutableListOf<TrendPoint>()
        var currentMove: String? = null
        var currentRun = 0
        var longestStreak = 0
        val ln3 = kotlin.math.ln(3.0)

        logs.forEachIndexed { idx, log ->
            val move = log.result
            counts[move] = (counts[move] ?: 0) + 1
            if (move == currentMove) {
                currentRun++
            } else {
                currentMove = move
                currentRun = 1
            }
            if (currentRun > longestStreak) longestStreak = currentRun

            val totalSoFar = (idx + 1).toDouble()
            val entropy = counts.values.sumOf { count ->
                if (count <= 0) 0.0
                else {
                    val p = count.toDouble() / totalSoFar
                    -p * kotlin.math.ln(p)
                }
            }
            val balancePct = ((entropy / ln3) * 100.0).toFloat().coerceIn(0f, 100f)
            trendPoints.add(
                TrendPoint(
                    key = "rps_${log.id}_$idx",
                    label = "#${idx + 1}",
                    value = balancePct
                )
            )
        }

        val total = logs.size.coerceAtLeast(1)
        val maxVal = counts.values.maxOrNull()?.toFloat()?.coerceAtLeast(1f) ?: 1f
        val moveRadar = RadarChartData(
            axes = listOf("ROCK", "PAPER", "SCISSORS").map { move ->
                RadarAxisValue(move, move, (counts[move] ?: 0).toFloat())
            },
            maxValue = maxVal
        )

        val moveDistributionBar = listOf("ROCK", "PAPER", "SCISSORS").map { move ->
            val c = counts[move] ?: 0
            HorizontalBarItem(move, move, c, (c.toFloat() / total) * 100f)
        }

        val favoriteMove = counts.entries
            .filter { it.value > 0 }
            .maxByOrNull { it.value }
            ?.key
        val finalBalance = trendPoints.lastOrNull()?.value ?: 0f

        return RpsAdvancedStats(
            moveRadar = moveRadar,
            recentTrend = TrendSeriesData(
                points = trendPoints.takeLast(16),
                minValue = 0f,
                maxValue = 100f,
                referenceLineValue = 90f
            ),
            moveDistributionBar = moveDistributionBar,
            longestStreak = longestStreak,
            favoriteMove = favoriteMove,
            balanceScorePercent = finalBalance
        )
    }

    private data class SetRollEntry(
        val logId: Long,
        val indexInSet: Int,
        val sum: Int,
        val theoreticalMean: Float,
        val luckPercent: Float?
    )

    private fun computeDiceRollStats(
        logs: List<LaunchLog>,
        unknownDiceSetLabel: String
    ): DiceRollAdvancedStats? {
        if (logs.isEmpty()) return null
        val sums = mutableListOf<Int>()
        val setCounts = mutableMapOf<String, Int>()
        val dieTypeCounts = mutableMapOf<Int, Int>()
        val sumPoints = mutableListOf<TrendPoint>()
        val luckValues = mutableListOf<Float>()
        val luckPoints = mutableListOf<TrendPoint>()
        val setRollsMap = mutableMapOf<String, MutableList<SetRollEntry>>()
        val dieTypeValuesMap = mutableMapOf<Int, MutableList<Int>>()
        val dieTypeSessionsMap = mutableMapOf<Int, Int>()

        logs.forEachIndexed { idx, log ->
            val setName = diceSetNameRegex.find(log.result)?.groups?.get(1)?.value?.trim()
                ?.takeIf { it.isNotEmpty() }
                ?: unknownDiceSetLabel
            setCounts[setName] = (setCounts[setName] ?: 0) + 1

            val parsedDice = diceIndividualRegex.findAll(log.result).mapNotNull { match ->
                val value = match.groups[1]?.value?.toIntOrNull() ?: return@mapNotNull null
                val sides = match.groups[2]?.value?.toIntOrNull() ?: return@mapNotNull null
                if (sides < 2) return@mapNotNull null
                value.coerceIn(1, sides) to sides
            }.toList()

            if (parsedDice.isNotEmpty()) {
                val sidesInThisSession = mutableSetOf<Int>()
                parsedDice.forEach { (value, sides) ->
                    dieTypeCounts[sides] = (dieTypeCounts[sides] ?: 0) + 1
                    dieTypeValuesMap.getOrPut(sides) { mutableListOf() }.add(value)
                    sidesInThisSession.add(sides)
                }
                sidesInThisSession.forEach { sides ->
                    dieTypeSessionsMap[sides] = (dieTypeSessionsMap[sides] ?: 0) + 1
                }
            } else {
                diceSidesRegex.findAll(log.result).forEach { match ->
                    val sides = match.groups[1]?.value?.toIntOrNull() ?: return@forEach
                    dieTypeCounts[sides] = (dieTypeCounts[sides] ?: 0) + 1
                }
            }

            val totalVal = diceTotalRegex.find(log.result)?.groups?.get(1)?.value?.toIntOrNull()
            if (totalVal != null) {
                sums.add(totalVal)
                sumPoints.add(
                    TrendPoint(
                        key = "dice_${log.id}_$idx",
                        label = "#${idx + 1}",
                        value = totalVal.toFloat()
                    )
                )

                val theoMin = parsedDice.size
                val theoMax = parsedDice.sumOf { it.second }
                val theoMean = parsedDice.sumOf { (it.second + 1) / 2.0 }.toFloat()
                val rollLuck = if (parsedDice.isNotEmpty() && theoMax > theoMin) {
                    (((totalVal - theoMin).toFloat() / (theoMax - theoMin).toFloat()) * 100f)
                        .coerceIn(0f, 100f)
                } else {
                    null
                }
                if (rollLuck != null) {
                    luckValues.add(rollLuck)
                    luckPoints.add(
                        TrendPoint(
                            key = "dice_luck_${log.id}_$idx",
                            label = "#${idx + 1}",
                            value = rollLuck
                        )
                    )
                }

                val setList = setRollsMap.getOrPut(setName) { mutableListOf() }
                setList.add(
                    SetRollEntry(
                        logId = log.id,
                        indexInSet = setList.size + 1,
                        sum = totalVal,
                        theoreticalMean = if (parsedDice.isNotEmpty()) theoMean else totalVal.toFloat(),
                        luckPercent = rollLuck
                    )
                )
            }
        }

        if (sums.isEmpty()) return null
        val sortedSums = sums.sorted()
        val minSum = sortedSums.first()
        val maxSum = sortedSums.last()
        val meanSum = sortedSums.average().toFloat()
        val medianSum = computeMedian(sortedSums)

        val bins = buildSumHistogramBins(sortedSums, minSum, maxSum)
        val totalSets = setCounts.values.sum().coerceAtLeast(1)
        val topSetsBar = setCounts.entries
            .sortedByDescending { it.value }
            .take(5)
            .map { (name, count) ->
                HorizontalBarItem(name, name, count, (count.toFloat() / totalSets) * 100f)
            }

        val totalDiceRolled = dieTypeCounts.values.sum()
        val safeTotalDice = totalDiceRolled.coerceAtLeast(1)
        val diceTypesBar = dieTypeCounts.entries
            .sortedByDescending { it.value }
            .map { (sides, count) ->
                HorizontalBarItem(
                    key = "D$sides",
                    label = "D$sides",
                    count = count,
                    percentage = (count.toFloat() / safeTotalDice) * 100f
                )
            }

        val meanLuckPercent = if (luckValues.isNotEmpty()) luckValues.average().toFloat() else 50f
        val bestLuckPercent = luckValues.maxOrNull() ?: 0f

        val perSetStats = setRollsMap.entries
            .sortedWith(compareByDescending<Map.Entry<String, MutableList<SetRollEntry>>> { it.value.size }.thenBy { it.key })
            .map { (setName, entries) ->
                val setSortedSums = entries.map { it.sum }.sorted()
                val setMin = setSortedSums.first()
                val setMax = setSortedSums.last()
                val setMean = setSortedSums.average().toFloat()
                val setMedian = computeMedian(setSortedSums)
                val setTheoMean = entries.map { it.theoreticalMean }.average().toFloat()
                val setLucks = entries.mapNotNull { it.luckPercent }
                val setLuckMean = if (setLucks.isNotEmpty()) setLucks.average().toFloat() else 50f
                val setPoints = entries.takeLast(16).map { entry ->
                    TrendPoint(
                        key = "set_${setName}_${entry.logId}_${entry.indexInSet}",
                        label = "#${entry.indexInSet}",
                        value = entry.sum.toFloat()
                    )
                }
                DiceSetDetailStats(
                    setName = setName,
                    rollCount = entries.size,
                    minSum = setMin,
                    maxSum = setMax,
                    meanSum = setMean,
                    medianSum = setMedian,
                    theoreticalMean = setTheoMean,
                    meanLuckPercent = setLuckMean,
                    sumHistogram = HistogramData(
                        bins = buildSumHistogramBins(setSortedSums, setMin, setMax),
                        mean = setMean,
                        median = setMedian
                    ),
                    sumTrend = TrendSeriesData(
                        points = setPoints,
                        minValue = minOf(setMin.toFloat(), setTheoMean),
                        maxValue = maxOf(setMax.toFloat(), setTheoMean, 1f),
                        referenceLineValue = setTheoMean
                    )
                )
            }

        val perDieTypeStats = dieTypeValuesMap.entries
            .sortedBy { it.key }
            .map { (sides, values) ->
                val rolledCount = values.size
                val observedMean = values.average().toFloat()
                val theoreticalMean = (sides + 1) / 2f
                val maxCritCount = values.count { it == sides }
                val minFumbleCount = values.count { it == 1 }
                val faceBins = buildDieFaceHistogramBins(values, sides)
                DiceTypeDetailStats(
                    sides = sides,
                    sessionsCount = dieTypeSessionsMap[sides] ?: 0,
                    totalDiceRolled = rolledCount,
                    observedMean = observedMean,
                    theoreticalMean = theoreticalMean,
                    maxCritCount = maxCritCount,
                    minFumbleCount = minFumbleCount,
                    faceHistogram = HistogramData(bins = faceBins, mean = observedMean)
                )
            }

        return DiceRollAdvancedStats(
            minSum = minSum,
            maxSum = maxSum,
            meanSum = meanSum,
            medianSum = medianSum,
            sumHistogram = HistogramData(bins = bins, mean = meanSum, median = medianSum),
            sumTrend = TrendSeriesData(
                points = sumPoints.takeLast(16),
                minValue = minSum.toFloat().coerceAtMost(meanSum),
                maxValue = maxSum.toFloat().coerceAtLeast(1f),
                referenceLineValue = meanSum
            ),
            topSetsBar = topSetsBar,
            diceTypesBar = diceTypesBar,
            totalSessions = sums.size,
            totalDiceRolled = totalDiceRolled,
            meanLuckPercent = meanLuckPercent,
            bestLuckPercent = bestLuckPercent,
            luckTrend = TrendSeriesData(
                points = luckPoints.takeLast(16),
                minValue = 0f,
                maxValue = 100f,
                referenceLineValue = 50f
            ),
            perSetStats = perSetStats,
            perDieTypeStats = perDieTypeStats
        )
    }

    private fun computeMedian(sortedValues: List<Int>): Float {
        if (sortedValues.isEmpty()) return 0f
        return if (sortedValues.size % 2 == 1) {
            sortedValues[sortedValues.size / 2].toFloat()
        } else {
            (sortedValues[sortedValues.size / 2 - 1] + sortedValues[sortedValues.size / 2]) / 2f
        }
    }

    private fun buildDieFaceHistogramBins(values: List<Int>, sides: Int): List<HistogramBin> {
        val total = values.size.toFloat()
        if (sides <= 12) {
            return (1..sides).map { face ->
                HistogramBin(
                    key = "d${sides}_$face",
                    label = face.toString(),
                    count = values.count { it == face },
                    theoreticalCount = total / sides.toFloat()
                )
            }
        }
        val step = kotlin.math.ceil(sides / 5.0).toInt().coerceAtLeast(1)
        val bins = mutableListOf<HistogramBin>()
        var start = 1
        while (start <= sides) {
            val end = (start + step - 1).coerceAtMost(sides)
            val width = (end - start + 1)
            val label = if (start == end) "$start" else "$start–$end"
            bins.add(
                HistogramBin(
                    key = "d${sides}_${start}_$end",
                    label = label,
                    count = values.count { it in start..end },
                    theoreticalCount = total * (width.toFloat() / sides.toFloat())
                )
            )
            start = end + 1
        }
        return bins
    }

    private fun buildSumHistogramBins(sortedSums: List<Int>, minSum: Int, maxSum: Int): List<HistogramBin> {
        val span = (maxSum - minSum).coerceAtLeast(0)
        if (span <= 6) {
            return (minSum..maxSum).map { value ->
                HistogramBin(
                    key = "bin_$value",
                    label = value.toString(),
                    count = sortedSums.count { it == value }
                )
            }
        }
        val bucketCount = 6
        val step = kotlin.math.ceil((span + 1).toDouble() / bucketCount).toInt().coerceAtLeast(1)
        val bins = mutableListOf<HistogramBin>()
        var start = minSum
        while (start <= maxSum) {
            val end = (start + step - 1).coerceAtMost(maxSum)
            val label = if (start == end) "$start" else "$start–$end"
            val count = sortedSums.count { it in start..end }
            bins.add(HistogramBin(key = "bin_${start}_$end", label = label, count = count))
            start = end + 1
        }
        return bins
    }

    companion object {
        private const val MILLIS_PER_DAY = 86_400_000L
    }
}
