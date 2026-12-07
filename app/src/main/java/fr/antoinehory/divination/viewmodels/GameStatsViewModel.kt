package fr.antoinehory.divination.viewmodels

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import fr.antoinehory.divination.R
import fr.antoinehory.divination.data.database.entity.LaunchLog
import fr.antoinehory.divination.data.model.GameType
import fr.antoinehory.divination.data.model.displayNameResourceId
import fr.antoinehory.divination.data.repository.DivinationReadingRepository
import fr.antoinehory.divination.data.repository.LaunchLogRepository
import fr.antoinehory.divination.di.AppDispatchers
import fr.antoinehory.divination.domain.divination.astragalomancy.AstragalAuguryGrade
import fr.antoinehory.divination.domain.divination.astragalomancy.AstragalDeity
import fr.antoinehory.divination.domain.divination.astragalomancy.AstragalFace
import fr.antoinehory.divination.domain.divination.astragalomancy.AstragalSpreadType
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
import fr.antoinehory.divination.domain.divination.conchyomancy.ConchyomancySpreadType
import fr.antoinehory.divination.domain.divination.conchyomancy.ObiFigure
import fr.antoinehory.divination.domain.divination.kaucim.KauCimFortuneGrade
import fr.antoinehory.divination.domain.divination.kaucim.KauCimSpreadType
import fr.antoinehory.divination.domain.divination.kaucim.KauCimTopic
import fr.antoinehory.divination.domain.divination.lithomancy.LithomancyElement
import fr.antoinehory.divination.domain.divination.lithomancy.LithomancySpreadType
import fr.antoinehory.divination.domain.divination.lithomancy.LithomancyStone
import fr.antoinehory.divination.domain.divination.numerology.NumerologyMode
import fr.antoinehory.divination.domain.divination.numerology.NumerologyNumber
import fr.antoinehory.divination.domain.divination.runes.Rune
import fr.antoinehory.divination.domain.divination.runes.RuneAett
import fr.antoinehory.divination.domain.divination.runes.RuneElement
import fr.antoinehory.divination.domain.divination.runes.RuneSpreadType
import fr.antoinehory.divination.domain.divination.spatial.MatZone
import fr.antoinehory.divination.domain.divination.tarot.TarotCard
import fr.antoinehory.divination.domain.divination.tarot.TarotElement
import fr.antoinehory.divination.domain.divination.tarot.TarotSpreadType
import fr.antoinehory.divination.domain.divination.yijing.YiJingHexagram
import fr.antoinehory.divination.domain.divination.yijing.YiJingSpreadType
import fr.antoinehory.divination.domain.divination.yijing.YiJingTrigram
import fr.antoinehory.divination.domain.stats.AdvancedStatsSummary
import fr.antoinehory.divination.domain.stats.ComputeAdvancedStatsUseCase
import fr.antoinehory.divination.domain.stats.HistogramData
import fr.antoinehory.divination.domain.stats.HorizontalBarItem
import fr.antoinehory.divination.domain.stats.RadarChartData
import fr.antoinehory.divination.domain.stats.StackedBarData
import fr.antoinehory.divination.domain.stats.StatsTimeFilter
import fr.antoinehory.divination.domain.usecase.ComputeGameStatsUseCase
import fr.antoinehory.divination.navigation.AppDestinations
import fr.antoinehory.divination.ui.common.StringProvider
import fr.antoinehory.divination.ui.divination.astragalomancy.astragalTitleRes
import fr.antoinehory.divination.ui.divination.astragalomancy.nameRes as astraDeityNameRes
import fr.antoinehory.divination.ui.divination.astragalomancy.resBundle as astraResBundle
import fr.antoinehory.divination.ui.divination.astrology.labelRes as astroLabelRes
import fr.antoinehory.divination.ui.divination.astrology.modeTitleRes as astroModeTitleRes
import fr.antoinehory.divination.ui.divination.astrology.titleRes as astroSignTitleRes
import fr.antoinehory.divination.ui.divination.charms.labelRes as charmZoneLabelRes
import fr.antoinehory.divination.ui.divination.charms.nameRes as charmNameRes
import fr.antoinehory.divination.ui.divination.charms.titleRes as charmTitleRes
import fr.antoinehory.divination.ui.divination.conchyomancy.conchyTitleRes
import fr.antoinehory.divination.ui.divination.conchyomancy.obiNameRes
import fr.antoinehory.divination.ui.divination.kaucim.kauCimTitleRes
import fr.antoinehory.divination.ui.divination.kaucim.labelRes as kauCimTopicLabelRes
import fr.antoinehory.divination.ui.divination.lithomancy.labelRes as lithoZoneLabelRes
import fr.antoinehory.divination.ui.divination.lithomancy.nameRes as lithoStoneNameRes
import fr.antoinehory.divination.ui.divination.lithomancy.titleRes as lithoTitleRes
import fr.antoinehory.divination.ui.divination.numerology.modeTitleRes as numModeTitleRes
import fr.antoinehory.divination.ui.divination.numerology.numerologyMonthShortRes
import fr.antoinehory.divination.ui.divination.numerology.titleRes as numTitleRes
import fr.antoinehory.divination.ui.divination.runes.nameRes
import fr.antoinehory.divination.ui.divination.runes.runeAettLabelRes
import fr.antoinehory.divination.ui.divination.runes.titleRes
import fr.antoinehory.divination.ui.divination.tarot.localizedName
import fr.antoinehory.divination.ui.divination.tarot.titleRes
import fr.antoinehory.divination.ui.divination.yijing.nameRes as yiJingNameRes
import fr.antoinehory.divination.ui.divination.yijing.titleRes as yiJingTitleRes
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.ZoneId
import javax.inject.Inject

/**
 * Represents a single statistical item for a game result.
 */
data class StatItem(
    val gameType: GameType,
    val resultKey: String,
    val displayResult: String,
    val count: Int,
    val percentage: Float
)

/**
 * Encapsulates all data required to display game statistics on a screen.
 */
data class GameStatsData(
    val title: String,
    val totalPlays: Int,
    val statItems: List<StatItem>,
    val isEmpty: Boolean = statItems.isEmpty() && totalPlays == 0
)

/**
 * Represents the share of plays for a specific game type in the global statistics.
 */
data class GameGlobalShareEntry(
    val gameType: GameType,
    val gameDisplayName: String,
    val totalPlaysForGame: Int,
    val sharePercentage: Float
)

/**
 * ViewModel responsible for loading, filtering, localizing, and providing both basic and
 * advanced analytics across all mini-games and divination modules.
 */
@HiltViewModel
class GameStatsViewModel internal constructor(
    private val stringProvider: StringProvider,
    private val launchLogRepository: LaunchLogRepository,
    private val divinationReadingRepository: DivinationReadingRepository,
    private val computeGameStatsUseCase: ComputeGameStatsUseCase,
    private val computeAdvancedStatsUseCase: ComputeAdvancedStatsUseCase,
    savedStateHandle: SavedStateHandle,
    private val nowProvider: () -> Long,
    private val zoneId: ZoneId,
    private val dispatchers: AppDispatchers
) : ViewModel() {

    internal constructor(
        stringProvider: StringProvider,
        launchLogRepository: LaunchLogRepository,
        divinationReadingRepository: DivinationReadingRepository,
        computeGameStatsUseCase: ComputeGameStatsUseCase,
        computeAdvancedStatsUseCase: ComputeAdvancedStatsUseCase,
        savedStateHandle: SavedStateHandle,
        nowProvider: () -> Long = { System.currentTimeMillis() },
        zoneId: ZoneId = ZoneId.systemDefault()
    ) : this(
        stringProvider = stringProvider,
        launchLogRepository = launchLogRepository,
        divinationReadingRepository = divinationReadingRepository,
        computeGameStatsUseCase = computeGameStatsUseCase,
        computeAdvancedStatsUseCase = computeAdvancedStatsUseCase,
        savedStateHandle = savedStateHandle,
        nowProvider = nowProvider,
        zoneId = zoneId,
        dispatchers = AppDispatchers(
            io = Dispatchers.Main.immediate,
            default = Dispatchers.Main.immediate,
            main = Dispatchers.Main.immediate
        )
    )

    @Inject
    constructor(
        stringProvider: StringProvider,
        launchLogRepository: LaunchLogRepository,
        divinationReadingRepository: DivinationReadingRepository,
        computeGameStatsUseCase: ComputeGameStatsUseCase,
        computeAdvancedStatsUseCase: ComputeAdvancedStatsUseCase,
        savedStateHandle: SavedStateHandle,
        dispatchers: AppDispatchers
    ) : this(
        stringProvider = stringProvider,
        launchLogRepository = launchLogRepository,
        divinationReadingRepository = divinationReadingRepository,
        computeGameStatsUseCase = computeGameStatsUseCase,
        computeAdvancedStatsUseCase = computeAdvancedStatsUseCase,
        savedStateHandle = savedStateHandle,
        nowProvider = { System.currentTimeMillis() },
        zoneId = ZoneId.systemDefault(),
        dispatchers = dispatchers
    )

    private val specificGameType: GameType? = savedStateHandle
        .get<String>(AppDestinations.STATS_GAME_TYPE_ARG)
        ?.let { runCatching { GameType.valueOf(it) }.getOrNull() }

    private val _timeFilter = MutableStateFlow(StatsTimeFilter.ALL)
    val timeFilter: StateFlow<StatsTimeFilter> = _timeFilter.asStateFlow()

    private val _statsData = MutableStateFlow<GameStatsData?>(null)
    val statsData: StateFlow<GameStatsData?> = _statsData.asStateFlow()

    private val _globalGameSharesData = MutableStateFlow<List<GameGlobalShareEntry>>(emptyList())
    val globalGameSharesData: StateFlow<List<GameGlobalShareEntry>> = _globalGameSharesData.asStateFlow()

    private val _fullHistoryLogs = MutableStateFlow<List<LaunchLog>>(emptyList())
    val fullHistoryLogs: StateFlow<List<LaunchLog>> = _fullHistoryLogs.asStateFlow()

    private val _historyTotalCount = MutableStateFlow(0)
    val historyTotalCount: StateFlow<Int> = _historyTotalCount.asStateFlow()

    private val _hasMoreHistory = MutableStateFlow(false)
    val hasMoreHistory: StateFlow<Boolean> = _hasMoreHistory.asStateFlow()

    private val _isLoadingMoreHistory = MutableStateFlow(false)
    val isLoadingMoreHistory: StateFlow<Boolean> = _isLoadingMoreHistory.asStateFlow()

    private val _advancedStats = MutableStateFlow<AdvancedStatsSummary?>(null)
    val advancedStats: StateFlow<AdvancedStatsSummary?> = _advancedStats.asStateFlow()

    init {
        loadStats()
        observePaginatedHistory()
    }

    fun selectTimeFilter(filter: StatsTimeFilter) {
        _timeFilter.value = filter
    }

    fun loadNextHistoryPage() {
        val gameType = specificGameType ?: return
        if (_isLoadingMoreHistory.value || !_hasMoreHistory.value) return
        val offset = _fullHistoryLogs.value.size
        viewModelScope.launch {
            _isLoadingMoreHistory.value = true
            try {
                val nextPage = withContext(dispatchers.io) {
                    launchLogRepository.getLogsByGameTypePaged(
                        gameType = gameType,
                        limit = HISTORY_PAGE_SIZE,
                        offset = offset
                    )
                }
                val existingIds = _fullHistoryLogs.value.asSequence().map { it.id }.toHashSet()
                val merged = _fullHistoryLogs.value + nextPage.filter { it.id !in existingIds }
                _fullHistoryLogs.value = merged
                _hasMoreHistory.value = merged.size < _historyTotalCount.value && nextPage.isNotEmpty()
            } finally {
                _isLoadingMoreHistory.value = false
            }
        }
    }

    private fun observePaginatedHistory() {
        val gameType = specificGameType ?: return
        viewModelScope.launch {
            launchLogRepository.observeLogsCountByGameType(gameType).collectLatest { total ->
                _historyTotalCount.value = total
                if (total <= 0) {
                    _fullHistoryLogs.value = emptyList()
                    _hasMoreHistory.value = false
                    return@collectLatest
                }
                val currentLoadedTarget = maxOf(HISTORY_PAGE_SIZE, _fullHistoryLogs.value.size)
                    .coerceAtMost(total)
                val firstSlice = withContext(dispatchers.io) {
                    launchLogRepository.getLogsByGameTypePaged(
                        gameType = gameType,
                        limit = currentLoadedTarget,
                        offset = 0
                    )
                }
                _fullHistoryLogs.value = firstSlice
                _hasMoreHistory.value = firstSlice.size < total
            }
        }
    }

    private fun loadStats() {
        viewModelScope.launch {
            val screenTitle = if (specificGameType != null) {
                stringProvider.getString(
                    R.string.stats_screen_title_specific,
                    stringProvider.getString(specificGameType.displayNameResourceId)
                )
            } else {
                stringProvider.getString(R.string.stats_screen_title_global)
            }
            val unknownSetLabel = stringProvider.getString(R.string.stats_unknown_dice_set)

            combine(
                launchLogRepository.getAllLogs(),
                divinationReadingRepository.getAllReadingsAllSystems(),
                _timeFilter
            ) { allLogs, allReadings, activeFilter ->
                Triple(allLogs, allReadings, activeFilter)
            }.collectLatest { (allLogs, allReadings, activeFilter) ->
                val computedPayload = withContext(dispatchers.default) {
                    val nowMillis = nowProvider()
                    val cutoffMillis = activeFilter.daysWindow?.let { days ->
                        nowMillis - (days * MILLIS_PER_DAY)
                    }
                    val filteredLogs = if (cutoffMillis != null) {
                        allLogs.filter { it.timestamp.time >= cutoffMillis }
                    } else {
                        allLogs
                    }

                    val computed = computeGameStatsUseCase(
                        allLogs = filteredLogs,
                        specificGameType = specificGameType,
                        unknownDiceSetLabel = unknownSetLabel
                    )

                    val localizedStatItems = computed.statEntries
                        .map { entry ->
                            StatItem(
                                gameType = entry.gameType,
                                resultKey = entry.resultKey,
                                displayResult = getDisplayStringForResult(entry.gameType, entry.resultKey),
                                count = entry.count,
                                percentage = entry.percentage
                            )
                        }
                        .sortedWith(compareBy({ it.gameType.name }, { -it.count }, { it.displayResult }))

                    val statsData = GameStatsData(
                        title = screenTitle,
                        totalPlays = computed.totalPlays,
                        statItems = localizedStatItems
                    )

                    val shares = computed.globalShares.map { share ->
                        GameGlobalShareEntry(
                            gameType = share.gameType,
                            gameDisplayName = stringProvider.getString(share.gameType.displayNameResourceId),
                            totalPlaysForGame = share.totalPlaysForGame,
                            sharePercentage = share.sharePercentage
                        )
                    }

                    val rawAdvanced = computeAdvancedStatsUseCase(
                        allLogs = allLogs,
                        allReadings = allReadings,
                        timeFilter = activeFilter,
                        unknownDiceSetLabel = unknownSetLabel,
                        nowMillis = nowMillis,
                        zoneId = zoneId
                    )
                    val localizedAdvanced = localizeAdvancedStats(rawAdvanced)

                    Triple(statsData, shares, localizedAdvanced)
                }

                _statsData.value = computedPayload.first
                _globalGameSharesData.value = computedPayload.second
                _advancedStats.value = computedPayload.third
            }
        }
    }

    private fun localizeAdvancedStats(raw: AdvancedStatsSummary): AdvancedStatsSummary {
        val localizedGlobal = raw.globalStats.copy(
            categoryMixBar = raw.globalStats.categoryMixBar.localize { key ->
                when (key) {
                    "DIVINATION" -> stringProvider.getString(R.string.stats_category_divination)
                    "MINI_GAMES" -> stringProvider.getString(R.string.stats_category_mini_games)
                    else -> key
                }
            },
            hubPoleRadar = raw.globalStats.hubPoleRadar.localize { key ->
                when (key) {
                    "ORACLES" -> stringProvider.getString(R.string.stats_pole_oracles)
                    "CASTING" -> stringProvider.getString(R.string.stats_pole_casting)
                    "STARS_NUMBERS" -> stringProvider.getString(R.string.stats_pole_stars_numbers)
                    "MINI_GAMES" -> stringProvider.getString(R.string.stats_pole_mini_games)
                    else -> key
                }
            },
            elementRadar = raw.globalStats.elementRadar?.localize { key ->
                when (key) {
                    RuneElement.FIRE.name -> stringProvider.getString(R.string.oracle_element_fire)
                    RuneElement.EARTH.name -> stringProvider.getString(R.string.oracle_element_earth)
                    RuneElement.AIR.name -> stringProvider.getString(R.string.oracle_element_air)
                    RuneElement.WATER.name -> stringProvider.getString(R.string.oracle_element_water)
                    else -> key
                }
            },
            dayPeriodRadar = raw.globalStats.dayPeriodRadar?.localize { key ->
                when (key) {
                    "MORNING" -> stringProvider.getString(R.string.stats_period_morning)
                    "AFTERNOON" -> stringProvider.getString(R.string.stats_period_afternoon)
                    "EVENING" -> stringProvider.getString(R.string.stats_period_evening)
                    "NIGHT" -> stringProvider.getString(R.string.stats_period_night)
                    else -> key
                }
            }
        )

        val localizedRunes = raw.runesStats?.let { r ->
            r.copy(
                aettRadar = r.aettRadar.localize { key ->
                    when (key) {
                        RuneAett.FREYR.name -> stringProvider.getString(runeAettLabelRes(key))
                        RuneAett.HEIMDALL.name -> stringProvider.getString(runeAettLabelRes(key))
                        RuneAett.TYR.name -> stringProvider.getString(runeAettLabelRes(key))
                        else -> key
                    }
                },
                orientationBar = r.orientationBar.localize { key ->
                    when (key) {
                        "UPRIGHT" -> stringProvider.getString(R.string.stats_runes_upright_short)
                        "REVERSED" -> stringProvider.getString(R.string.stats_runes_reversed_short)
                        else -> key
                    }
                },
                topRunesBar = r.topRunesBar.localize { key ->
                    Rune.fromId(key)?.let { stringProvider.getString(it.nameRes) } ?: key
                },
                spreadFormatBar = r.spreadFormatBar.localize { key ->
                    RuneSpreadType.fromId(key)?.let { stringProvider.getString(it.titleRes) } ?: key
                }
            )
        }

        val localizedTarot = raw.tarotStats?.let { t ->
            t.copy(
                suitElementRadar = t.suitElementRadar.localize { key ->
                    when (key) {
                        TarotElement.FIRE.name -> stringProvider.getString(R.string.oracle_element_fire)
                        TarotElement.AIR.name -> stringProvider.getString(R.string.oracle_element_air)
                        TarotElement.WATER.name -> stringProvider.getString(R.string.oracle_element_water)
                        TarotElement.EARTH.name -> stringProvider.getString(R.string.oracle_element_earth)
                        else -> key
                    }
                },
                majorMinorBar = t.majorMinorBar.localize { key ->
                    when (key) {
                        "MAJOR" -> stringProvider.getString(R.string.stats_tarot_major_short)
                        "MINOR" -> stringProvider.getString(R.string.stats_tarot_minor_short)
                        else -> key
                    }
                },
                orientationBar = t.orientationBar.localize { key ->
                    when (key) {
                        "UPRIGHT" -> stringProvider.getString(R.string.stats_runes_upright_short)
                        "REVERSED" -> stringProvider.getString(R.string.stats_runes_reversed_short)
                        else -> key
                    }
                },
                topCardsBar = t.topCardsBar.localize { key ->
                    TarotCard.fromId(key)?.localizedName(stringProvider) ?: key
                },
                spreadFormatBar = t.spreadFormatBar.localize { key ->
                    TarotSpreadType.fromId(key)?.let { stringProvider.getString(it.titleRes) } ?: key
                }
            )
        }

        val localizedMagicBall = raw.magicBallStats?.let { mb ->
            mb.copy(
                polarityBar = mb.polarityBar.localize { key ->
                    when (key) {
                        "POSITIVE" -> stringProvider.getString(R.string.stats_magic_polarity_positive)
                        "HAZY" -> stringProvider.getString(R.string.stats_magic_polarity_hazy)
                        "NEGATIVE" -> stringProvider.getString(R.string.stats_magic_polarity_negative)
                        else -> key
                    }
                },
                topAnswersBar = mb.topAnswersBar.localize { key ->
                    getDisplayStringForResult(GameType.MAGIC_EIGHT_BALL, key)
                }
            )
        }

        val localizedCoinFlip = raw.coinFlipStats?.let { cf ->
            cf.copy(
                headsTailsBar = cf.headsTailsBar.localize { key ->
                    getDisplayStringForResult(GameType.COIN_FLIP, key)
                }
            )
        }

        val localizedRps = raw.rpsStats?.let { rps ->
            rps.copy(
                moveRadar = rps.moveRadar.localize { key ->
                    getDisplayStringForResult(GameType.ROCK_PAPER_SCISSORS, key)
                },
                moveDistributionBar = rps.moveDistributionBar.localize { key ->
                    getDisplayStringForResult(GameType.ROCK_PAPER_SCISSORS, key)
                },
                favoriteMove = rps.favoriteMove?.let {
                    getDisplayStringForResult(GameType.ROCK_PAPER_SCISSORS, it)
                }
            )
        }

        val localizedYiJing = raw.yijingStats?.let { yj ->
            yj.copy(
                trigramRadar = yj.trigramRadar.localize { key ->
                    YiJingTrigram.fromId(key)?.let { stringProvider.getString(it.yiJingNameRes) } ?: key
                },
                yinYangBar = yj.yinYangBar.localize { key ->
                    when (key) {
                        "YANG" -> stringProvider.getString(R.string.stats_yijing_yang_short)
                        "YIN" -> stringProvider.getString(R.string.stats_yijing_yin_short)
                        else -> key
                    }
                },
                stabilityBar = yj.stabilityBar.localize { key ->
                    when (key) {
                        "STABLE" -> stringProvider.getString(R.string.stats_yijing_stable_short)
                        "MUTANT" -> stringProvider.getString(R.string.stats_yijing_mutant_short)
                        else -> key
                    }
                },
                topHexagramsBar = yj.topHexagramsBar.localize { key ->
                    YiJingHexagram.fromId(key)?.let {
                        "#${it.number} ${stringProvider.getString(it.yiJingNameRes)}"
                    } ?: key
                }
            )
        }

        val localizedLithomancy = raw.lithomancyStats?.let { litho ->
            litho.copy(
                elementRadar = litho.elementRadar.localize { key ->
                    when (key) {
                        LithomancyElement.FIRE.name -> stringProvider.getString(R.string.oracle_element_fire)
                        LithomancyElement.AIR.name -> stringProvider.getString(R.string.oracle_element_air)
                        LithomancyElement.WATER.name -> stringProvider.getString(R.string.oracle_element_water)
                        LithomancyElement.EARTH.name -> stringProvider.getString(R.string.oracle_element_earth)
                        else -> key
                    }
                },
                zoneRadar = litho.zoneRadar?.localize { key ->
                    MatZone.fromName(key)?.let { stringProvider.getString(it.lithoZoneLabelRes) } ?: key
                },
                clusterRateBar = litho.clusterRateBar?.localize { key ->
                    when (key) {
                        "WITH_CLUSTER" -> stringProvider.getString(R.string.stats_lithomancy_with_cluster)
                        "WITHOUT_CLUSTER" -> stringProvider.getString(R.string.stats_lithomancy_without_cluster)
                        else -> key
                    }
                },
                topPivotStonesBar = litho.topPivotStonesBar.localize { key ->
                    LithomancyStone.fromId(key)?.let { stringProvider.getString(it.lithoStoneNameRes) } ?: key
                },
                spreadFormatBar = litho.spreadFormatBar.localize { key ->
                    LithomancySpreadType.fromId(key)?.let { stringProvider.getString(it.lithoTitleRes) } ?: key
                }
            )
        }

        val localizedCharmCasting = raw.charmCastingStats?.let { charms ->
            charms.copy(
                elementRadar = charms.elementRadar.localize { key ->
                    when (key) {
                        CharmElement.FIRE.name -> stringProvider.getString(R.string.oracle_element_fire)
                        CharmElement.AIR.name -> stringProvider.getString(R.string.oracle_element_air)
                        CharmElement.WATER.name -> stringProvider.getString(R.string.oracle_element_water)
                        CharmElement.EARTH.name -> stringProvider.getString(R.string.oracle_element_earth)
                        else -> key
                    }
                },
                faceOrientationBar = charms.faceOrientationBar?.localize { key ->
                    when (key) {
                        "FACE_UP" -> stringProvider.getString(R.string.stats_charms_face_up_short)
                        "FACE_DOWN" -> stringProvider.getString(R.string.stats_charms_face_down_short)
                        else -> key
                    }
                },
                zoneBar = charms.zoneBar.localize { key ->
                    CharmMatZone.fromName(key)?.let { stringProvider.getString(it.charmZoneLabelRes) } ?: key
                },
                topCharmsBar = charms.topCharmsBar.localize { key ->
                    CharmSymbol.fromId(key)?.let { stringProvider.getString(it.charmNameRes) } ?: key
                },
                spreadFormatBar = charms.spreadFormatBar.localize { key ->
                    CharmSpreadType.fromId(key)?.let { stringProvider.getString(it.charmTitleRes) } ?: key
                }
            )
        }

        val localizedConchyomancy = raw.conchyomancyStats?.let { conchy ->
            conchy.copy(
                openClosedBar = conchy.openClosedBar?.localize { key ->
                    when (key) {
                        "COWRIE_OPEN" -> stringProvider.getString(R.string.stats_conchy_open_short)
                        "COWRIE_CLOSED" -> stringProvider.getString(R.string.stats_conchy_closed_short)
                        else -> key
                    }
                },
                ireOsogboBar = conchy.ireOsogboBar.localize { key ->
                    when (key) {
                        "IRE" -> stringProvider.getString(R.string.stats_conchy_ire_short)
                        "BALANCED" -> stringProvider.getString(R.string.stats_conchy_balanced_short)
                        "OSOGBO" -> stringProvider.getString(R.string.stats_conchy_osogbo_short)
                        else -> key
                    }
                },
                obiHistogram = conchy.obiHistogram?.localize { key ->
                    ObiFigure.fromId(key)?.let { stringProvider.getString(it.obiNameRes) } ?: key
                },
                spreadFormatBar = conchy.spreadFormatBar.localize { key ->
                    ConchyomancySpreadType.fromId(key)?.let { stringProvider.getString(it.conchyTitleRes) } ?: key
                }
            )
        }

        val localizedAstragalomancy = raw.astragalomancyStats?.let { astra ->
            astra.copy(
                faceHistogram = astra.faceHistogram.localize { key ->
                    AstragalFace.fromId(key)?.let { "${it.romanNumeral} (${it.value})" } ?: key
                },
                auguryGradeBar = astra.auguryGradeBar.localize { key ->
                    when (key) {
                        AstragalAuguryGrade.AUSPICIOUS.name ->
                            stringProvider.getString(R.string.stats_astragal_grade_auspicious_short)
                        AstragalAuguryGrade.FAVORABLE.name ->
                            stringProvider.getString(R.string.stats_astragal_grade_favorable_short)
                        AstragalAuguryGrade.BALANCED.name ->
                            stringProvider.getString(R.string.stats_astragal_grade_balanced_short)
                        AstragalAuguryGrade.CAUTION.name ->
                            stringProvider.getString(R.string.stats_astragal_grade_caution_short)
                        AstragalAuguryGrade.UNFAVORABLE.name ->
                            stringProvider.getString(R.string.stats_astragal_grade_unfavorable_short)
                        else -> key
                    }
                },
                topDeitiesBar = astra.topDeitiesBar.localize { key ->
                    AstragalDeity.entries.firstOrNull { it.name == key }?.let {
                        stringProvider.getString(it.astraDeityNameRes)
                    } ?: key
                },
                topCombosBar = astra.topCombosBar.localize { key ->
                    when {
                        key.startsWith("BOURA:") -> {
                            val bKey = key.removePrefix("BOURA:")
                            AstragalTables.BOURA_BY_KEY[bKey]?.let {
                                stringProvider.getString(it.astraResBundle.titleRes)
                            } ?: key
                        }
                        key.startsWith("ASIA:") -> {
                            val aKey = key.removePrefix("ASIA:")
                            AstragalTables.ASIA_MINOR_BY_KEY[aKey]?.let {
                                stringProvider.getString(it.astraResBundle.titleRes)
                            } ?: key
                        }
                        key.startsWith("ALPHA:") -> {
                            val alphaName = key.removePrefix("ALPHA:")
                            GreekOracleLetter.fromId(alphaName)?.let {
                                stringProvider.getString(it.astraResBundle.nameRes)
                            } ?: key
                        }
                        else -> key
                    }
                },
                spreadFormatBar = astra.spreadFormatBar.localize { key ->
                    AstragalSpreadType.fromId(key)?.let { stringProvider.getString(it.astragalTitleRes) } ?: key
                }
            )
        }

        val localizedKauCim = raw.kauCimStats?.let { kc ->
            kc.copy(
                gradeHistogram = kc.gradeHistogram.localize { key ->
                    when (KauCimFortuneGrade.fromId(key)) {
                        KauCimFortuneGrade.SHANG_SHANG -> stringProvider.getString(R.string.stats_kau_cim_grade_ss_short)
                        KauCimFortuneGrade.SHANG_JI -> stringProvider.getString(R.string.stats_kau_cim_grade_sj_short)
                        KauCimFortuneGrade.ZHONG_JI -> stringProvider.getString(R.string.stats_kau_cim_grade_zj_short)
                        KauCimFortuneGrade.ZHONG_PING -> stringProvider.getString(R.string.stats_kau_cim_grade_zp_short)
                        KauCimFortuneGrade.XIA_XIA -> stringProvider.getString(R.string.stats_kau_cim_grade_xx_short)
                        null -> key
                    }
                },
                jiaobeiBar = kc.jiaobeiBar?.localize { key ->
                    when (key) {
                        "SHENG_JIAO" -> stringProvider.getString(R.string.stats_kau_cim_sheng_short)
                        "XIAO_JIAO" -> stringProvider.getString(R.string.stats_kau_cim_xiao_short)
                        "YIN_JIAO" -> stringProvider.getString(R.string.stats_kau_cim_yin_short)
                        else -> key
                    }
                },
                topTopicsBar = kc.topTopicsBar.localize { key ->
                    KauCimTopic.fromId(key)?.let { stringProvider.getString(it.kauCimTopicLabelRes) } ?: key
                },
                spreadFormatBar = kc.spreadFormatBar.localize { key ->
                    KauCimSpreadType.fromId(key)?.let { stringProvider.getString(it.kauCimTitleRes) } ?: key
                }
            )
        }

        val localizedAstrology = raw.astrologyStats?.let { astro ->
            astro.copy(
                elementRadar = astro.elementRadar.localize { key ->
                    runCatching { AstroElement.valueOf(key) }.getOrNull()?.let {
                        stringProvider.getString(it.astroLabelRes)
                    } ?: key
                },
                modalityRadar = astro.modalityRadar.localize { key ->
                    runCatching { AstroModality.valueOf(key) }.getOrNull()?.let {
                        stringProvider.getString(it.astroLabelRes)
                    } ?: key
                },
                aspectToneBar = astro.aspectToneBar?.localize { key ->
                    when (key) {
                        "HARMONIC" -> stringProvider.getString(R.string.stats_astro_harmonic_short)
                        "DYNAMIC" -> stringProvider.getString(R.string.stats_astro_dynamic_short)
                        else -> key
                    }
                },
                topSignsBar = astro.topSignsBar.localize { key ->
                    ZodiacSign.fromId(key)?.let { stringProvider.getString(it.astroSignTitleRes) } ?: key
                },
                modeBar = astro.modeBar.localize { key ->
                    AstrologyMode.fromId(key)?.let { stringProvider.getString(it.astroModeTitleRes) } ?: key
                }
            )
        }

        val localizedNumerology = raw.numerologyStats?.let { num ->
            num.copy(
                personalYearMonthlyTrend = num.personalYearMonthlyTrend.copy(
                    points = num.personalYearMonthlyTrend.points.map { pt ->
                        val month = pt.key.removePrefix("pm_").toIntOrNull()
                        if (month != null) {
                            pt.copy(label = stringProvider.getString(numerologyMonthShortRes(month)))
                        } else {
                            pt
                        }
                    }
                ),
                topKeyNumbersBar = num.topKeyNumbersBar.localize { key ->
                    NumerologyNumber.fromId(key)?.let { stringProvider.getString(it.numTitleRes) } ?: key
                },
                modeBar = num.modeBar.localize { key ->
                    NumerologyMode.fromId(key)?.let { stringProvider.getString(it.numModeTitleRes) } ?: key
                }
            )
        }

        return raw.copy(
            globalStats = localizedGlobal,
            runesStats = localizedRunes,
            tarotStats = localizedTarot,
            yijingStats = localizedYiJing,
            lithomancyStats = localizedLithomancy,
            charmCastingStats = localizedCharmCasting,
            conchyomancyStats = localizedConchyomancy,
            astragalomancyStats = localizedAstragalomancy,
            kauCimStats = localizedKauCim,
            astrologyStats = localizedAstrology,
            numerologyStats = localizedNumerology,
            magicBallStats = localizedMagicBall,
            coinFlipStats = localizedCoinFlip,
            rpsStats = localizedRps
        )
    }

    private fun StackedBarData.localize(mapper: (String) -> String): StackedBarData =
        copy(segments = segments.map { it.copy(label = mapper(it.key)) })

    private fun HistogramData.localize(mapper: (String) -> String): HistogramData =
        copy(bins = bins.map { it.copy(label = mapper(it.key)) })

    private fun RadarChartData.localize(mapper: (String) -> String): RadarChartData =
        copy(axes = axes.map { it.copy(label = mapper(it.key)) })

    private fun List<HorizontalBarItem>.localize(mapper: (String) -> String): List<HorizontalBarItem> =
        map { it.copy(label = mapper(it.key)) }

    private fun getDisplayStringForResult(gameType: GameType, resultKey: String): String {
        return when (gameType) {
            GameType.COIN_FLIP -> when (resultKey) {
                "HEADS" -> stringProvider.getString(R.string.coin_flip_result_heads)
                "TAILS" -> stringProvider.getString(R.string.coin_flip_result_tails)
                else -> resultKey
            }
            GameType.MAGIC_EIGHT_BALL -> {
                val index = resultKey.toIntOrNull()
                if (index != null) {
                    val possibleAnswers = stringProvider.getStringArray(R.array.magic_ball_possible_answers)
                    possibleAnswers.getOrNull(index) ?: resultKey
                } else if (resultKey == "FALLBACK") {
                    val fallbackDisplay = stringProvider.getString(R.string.magic_ball_default_answer_if_empty)
                    fallbackDisplay.ifBlank { stringProvider.getString(R.string.stats_fallback_answer_display) }
                } else {
                    resultKey
                }
            }
            GameType.DICE_ROLL -> resultKey
            GameType.ROCK_PAPER_SCISSORS -> when (resultKey) {
                RPSOutcome.ROCK.name -> stringProvider.getString(R.string.rps_result_rock)
                RPSOutcome.PAPER.name -> stringProvider.getString(R.string.rps_result_paper)
                RPSOutcome.SCISSORS.name -> stringProvider.getString(R.string.rps_result_scissors)
                else -> resultKey
            }
            GameType.RUNES -> {
                val spread = RuneSpreadType.fromId(resultKey)
                if (spread != null) {
                    stringProvider.getString(spread.titleRes)
                } else {
                    resultKey
                }
            }
            GameType.TAROT -> {
                val spread = TarotSpreadType.fromId(resultKey)
                if (spread != null) {
                    stringProvider.getString(spread.titleRes)
                } else {
                    resultKey
                }
            }
            GameType.YIJING -> {
                val spread = YiJingSpreadType.fromId(resultKey)
                if (spread != null) {
                    stringProvider.getString(spread.yiJingTitleRes)
                } else {
                    resultKey
                }
            }
            GameType.LITHOMANCY -> {
                val spread = LithomancySpreadType.fromId(resultKey)
                if (spread != null) {
                    stringProvider.getString(spread.lithoTitleRes)
                } else {
                    resultKey
                }
            }
            GameType.CHARM_CASTING -> {
                val spread = CharmSpreadType.fromId(resultKey)
                if (spread != null) {
                    stringProvider.getString(spread.charmTitleRes)
                } else {
                    resultKey
                }
            }
            GameType.CONCHYOMANCY -> {
                val spread = ConchyomancySpreadType.fromId(resultKey)
                if (spread != null) {
                    stringProvider.getString(spread.conchyTitleRes)
                } else {
                    resultKey
                }
            }
            GameType.ASTRAGALOMANCY -> {
                val spread = AstragalSpreadType.fromId(resultKey)
                if (spread != null) {
                    stringProvider.getString(spread.astragalTitleRes)
                } else {
                    resultKey
                }
            }
            GameType.KAU_CIM -> {
                val spread = KauCimSpreadType.fromId(resultKey)
                if (spread != null) {
                    stringProvider.getString(spread.kauCimTitleRes)
                } else {
                    resultKey
                }
            }
            GameType.ASTROLOGY -> {
                val mode = AstrologyMode.fromId(resultKey)
                if (mode != null) {
                    stringProvider.getString(mode.astroModeTitleRes)
                } else {
                    resultKey
                }
            }
            GameType.NUMEROLOGY -> {
                val mode = NumerologyMode.fromId(resultKey)
                if (mode != null) {
                    stringProvider.getString(mode.numModeTitleRes)
                } else {
                    resultKey
                }
            }
        }
    }

    companion object {
        private const val MILLIS_PER_DAY = 86_400_000L
        const val HISTORY_PAGE_SIZE = 50
    }
}
