package fr.antoinehory.divination.domain.stats

import fr.antoinehory.divination.data.database.entity.DivinationReadingEntity
import fr.antoinehory.divination.data.database.entity.DrawnItemsJsonCodec
import fr.antoinehory.divination.data.database.entity.LaunchLog
import fr.antoinehory.divination.data.model.GameType
import fr.antoinehory.divination.domain.divination.model.DivinationSystem
import fr.antoinehory.divination.domain.divination.model.FluidityLevel
import fr.antoinehory.divination.domain.divination.runes.Rune
import fr.antoinehory.divination.domain.divination.runes.RuneAett
import fr.antoinehory.divination.domain.divination.runes.RuneElement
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

/**
 * Pure Kotlin use case computing rich analytics across `launch_logs` and `divination_readings`
 * with configurable temporal windows (`7d`, `30d`, `All`), testable directly on the JVM.
 */
class ComputeAdvancedStatsUseCase @Inject constructor() {

    private val diceSetNameRegex = Regex("Rolled\\s(.*?)(?:\\.\\sTotal:|\\sTotal:)")
    private val diceTotalRegex = Regex("Total:\\s*(-?\\d+)")
    private val diceSidesRegex = Regex("/(\\d+)")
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
            it.gameType == GameType.RUNES || it.gameType == GameType.TAROT || it.gameType == GameType.YIJING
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
            it.gameType == GameType.RUNES || it.gameType == GameType.TAROT || it.gameType == GameType.YIJING
        }.toFloat()
        val castingCount = 0f
        val starsNumbersCount = 0f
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

        return GlobalAdvancedStats(
            totalSessions = filteredLogs.size,
            currentDayStreak = streak,
            favoriteGameType = favoriteGame,
            peakHourBucket = peakHour,
            dailyActivityTrend = activityTrend,
            categoryMixBar = categoryMixBar,
            hubPoleRadar = hubPoleRadar,
            elementRadar = elementRadar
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
            RuneElement.FIRE to 0,
            RuneElement.EARTH to 0,
            RuneElement.AIR to 0,
            RuneElement.WATER to 0
        )
        var totalSymbols = 0
        readings.forEach { entity ->
            when (entity.systemType) {
                DivinationSystem.RUNES.name -> {
                    DrawnItemsJsonCodec.decode(entity.drawnItemsJson).forEach { record ->
                        val rune = Rune.fromId(record.symbolId) ?: return@forEach
                        elementCounts[rune.element] = (elementCounts[rune.element] ?: 0) + 1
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
                        elementCounts[mapped] = (elementCounts[mapped] ?: 0) + 1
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
                            elementCounts[mapped] = (elementCounts[mapped] ?: 0) + 1
                            totalSymbols++
                        }
                    }
                }
            }
        }
        if (totalSymbols == 0) return null
        val maxVal = elementCounts.values.maxOrNull()?.toFloat()?.coerceAtLeast(1f) ?: 1f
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
                    value = (elementCounts[element] ?: 0).toFloat()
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

        logs.forEachIndexed { idx, log ->
            counts[log.result] = (counts[log.result] ?: 0) + 1
            val rockShare = ((counts["ROCK"] ?: 0).toFloat() / (idx + 1).toFloat()) * 100f
            trendPoints.add(
                TrendPoint(
                    key = "rps_${log.id}_$idx",
                    label = "#${idx + 1}",
                    value = rockShare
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

        return RpsAdvancedStats(
            moveRadar = moveRadar,
            recentTrend = TrendSeriesData(
                points = trendPoints.takeLast(16),
                minValue = 0f,
                maxValue = 100f,
                referenceLineValue = 33.3f
            ),
            moveDistributionBar = moveDistributionBar
        )
    }

    private fun computeDiceRollStats(
        logs: List<LaunchLog>,
        unknownDiceSetLabel: String
    ): DiceRollAdvancedStats? {
        if (logs.isEmpty()) return null
        val sums = mutableListOf<Int>()
        val setCounts = mutableMapOf<String, Int>()
        val dieTypeCounts = mutableMapOf<Int, Int>()
        val sumPoints = mutableListOf<TrendPoint>()

        logs.forEachIndexed { idx, log ->
            val setName = diceSetNameRegex.find(log.result)?.groups?.get(1)?.value?.trim()
                ?.takeIf { it.isNotEmpty() }
                ?: unknownDiceSetLabel
            setCounts[setName] = (setCounts[setName] ?: 0) + 1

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
            }

            diceSidesRegex.findAll(log.result).forEach { match ->
                val sides = match.groups[1]?.value?.toIntOrNull() ?: return@forEach
                dieTypeCounts[sides] = (dieTypeCounts[sides] ?: 0) + 1
            }
        }

        if (sums.isEmpty()) return null
        val sortedSums = sums.sorted()
        val minSum = sortedSums.first()
        val maxSum = sortedSums.last()
        val meanSum = sortedSums.average().toFloat()
        val medianSum = if (sortedSums.size % 2 == 1) {
            sortedSums[sortedSums.size / 2].toFloat()
        } else {
            (sortedSums[sortedSums.size / 2 - 1] + sortedSums[sortedSums.size / 2]) / 2f
        }

        // Build histogram bins (up to 7 clean intervals)
        val bins = buildSumHistogramBins(sortedSums, minSum, maxSum)
        val totalSets = setCounts.values.sum().coerceAtLeast(1)
        val topSetsBar = setCounts.entries
            .sortedByDescending { it.value }
            .take(5)
            .map { (name, count) ->
                HorizontalBarItem(name, name, count, (count.toFloat() / totalSets) * 100f)
            }

        val totalDiceRolled = dieTypeCounts.values.sum().coerceAtLeast(1)
        val diceTypesBar = dieTypeCounts.entries
            .sortedByDescending { it.value }
            .map { (sides, count) ->
                HorizontalBarItem(
                    key = "D$sides",
                    label = "D$sides",
                    count = count,
                    percentage = (count.toFloat() / totalDiceRolled) * 100f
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
            diceTypesBar = diceTypesBar
        )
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
