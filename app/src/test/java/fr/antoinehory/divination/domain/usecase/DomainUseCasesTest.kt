package fr.antoinehory.divination.domain.usecase

import fr.antoinehory.divination.data.database.entity.DrawnItemRecord
import fr.antoinehory.divination.data.database.entity.DrawnItemsJsonCodec
import fr.antoinehory.divination.data.database.entity.LaunchLog
import fr.antoinehory.divination.data.model.DiceConfig
import fr.antoinehory.divination.data.model.DiceType
import fr.antoinehory.divination.data.model.GameType
import fr.antoinehory.divination.domain.divination.astragalomancy.AstragalAuguryGrade
import fr.antoinehory.divination.domain.divination.astragalomancy.AstragalDeity
import fr.antoinehory.divination.domain.divination.astragalomancy.AstragalFace
import fr.antoinehory.divination.domain.divination.astragalomancy.AstragalSpreadType
import fr.antoinehory.divination.domain.divination.astragalomancy.AstragalTables
import fr.antoinehory.divination.domain.divination.astragalomancy.GreekOracleLetter
import fr.antoinehory.divination.domain.divination.astrology.AstroElement
import fr.antoinehory.divination.domain.divination.astrology.AstroModality
import fr.antoinehory.divination.domain.divination.astrology.AstrologyMode
import fr.antoinehory.divination.domain.divination.astrology.CelestialBody
import fr.antoinehory.divination.domain.divination.astrology.HouseSystem
import fr.antoinehory.divination.domain.divination.astrology.ZodiacSign
import fr.antoinehory.divination.domain.divination.conchyomancy.ConchyomancySpreadType
import fr.antoinehory.divination.domain.divination.conchyomancy.ObiFigure
import fr.antoinehory.divination.domain.divination.conchyomancy.OduSign
import fr.antoinehory.divination.domain.divination.conchyomancy.ShellSymbol
import fr.antoinehory.divination.domain.divination.kaucim.JiaobeiResult
import fr.antoinehory.divination.domain.divination.kaucim.KauCimFortuneGrade
import fr.antoinehory.divination.domain.divination.kaucim.KauCimSpreadType
import fr.antoinehory.divination.domain.divination.kaucim.KauCimTopic
import fr.antoinehory.divination.domain.divination.numerology.NumerologyMode
import fr.antoinehory.divination.domain.divination.numerology.NumerologyReadingCodec
import fr.antoinehory.divination.ui.divination.astragalomancy.parseAstragalLaunchLogResult
import fr.antoinehory.divination.ui.divination.astrology.parseAstroLaunchLogResult
import fr.antoinehory.divination.ui.divination.conchyomancy.parseConchyLaunchLogResult
import fr.antoinehory.divination.ui.divination.kaucim.parseKauCimLaunchLogResult
import fr.antoinehory.divination.ui.divination.runes.formatRuneLaunchLogResult
import fr.antoinehory.divination.ui.divination.runes.parseRuneLaunchLogResult
import fr.antoinehory.divination.domain.divination.runes.Rune
import fr.antoinehory.divination.domain.divination.runes.RuneSpreadType
import fr.antoinehory.divination.viewmodels.CoinFace
import fr.antoinehory.divination.viewmodels.IndividualDiceRollResult
import fr.antoinehory.divination.viewmodels.RPSOutcome
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Date
import kotlin.random.Random

class DomainUseCasesTest {

    @Test
    fun getCoinFlipResult_producesBothFacesAcrossSeeds() {
        val useCase = GetCoinFlipResultUseCase()
        val random = Random(42)
        val results = (1..40).map { useCase(random) }.toSet()
        assertTrue(results.contains(CoinFace.HEADS))
        assertTrue(results.contains(CoinFace.TAILS))
    }

    @Test
    fun getRpsOutcome_producesAllOutcomesAcrossSeeds() {
        val useCase = GetRpsOutcomeUseCase()
        val random = Random(7)
        val results = (1..50).map { useCase(random) }.toSet()
        assertEquals(RPSOutcome.entries.toSet(), results)
    }

    @Test
    fun pickMagicBallAnswer_avoidsImmediateRepetitionAndHandlesEmptyPool() {
        val useCase = PickMagicBallAnswerUseCase()
        val pool = listOf("Yes", "No", "Maybe")
        val random = Random(123)

        repeat(20) {
            val picked = useCase(
                possibleAnswers = pool,
                currentResponse = "Yes",
                shufflingMessage = "Predicting...",
                initialMessage = "Ask me",
                defaultAnswerIfEmpty = "Empty",
                random = random
            )
            assertNotEquals("Yes", picked)
            assertTrue(picked in pool)
        }

        val fallback = useCase(
            possibleAnswers = emptyList(),
            currentResponse = "Ask me",
            shufflingMessage = "Predicting...",
            initialMessage = "Ask me",
            defaultAnswerIfEmpty = "Empty",
            random = random
        )
        assertEquals("Empty", fallback)
    }

    @Test
    fun rollDiceSet_respectsDiceBoundsAndLockedDice() {
        val useCase = RollDiceSetUseCase()
        val configs = listOf(
            DiceConfig(diceType = DiceType.D6, count = 2),
            DiceConfig(diceType = DiceType.D20, count = 1)
        )
        val initialOutcome = useCase(
            diceConfigs = configs,
            previousResults = emptyList(),
            random = Random(99)
        )

        assertEquals(3, initialOutcome.results.size)
        assertEquals(initialOutcome.results.sumOf { it.value }, initialOutcome.totalSum)
        assertTrue(initialOutcome.results[0].value in 1..6)
        assertTrue(initialOutcome.results[1].value in 1..6)
        assertTrue(initialOutcome.results[2].value in 1..20)
        assertFalse(initialOutcome.logSummaryDetails.contains("(L)"))

        val lockedPrevious = listOf(
            IndividualDiceRollResult(DiceType.D6, value = 6, configIndex = 0, rollIndex = 0, isLocked = true),
            IndividualDiceRollResult(DiceType.D6, value = 2, configIndex = 0, rollIndex = 1, isLocked = false),
            IndividualDiceRollResult(DiceType.D20, value = 10, configIndex = 1, rollIndex = 0, isLocked = false)
        )
        val rerollOutcome = useCase(
            diceConfigs = configs,
            previousResults = lockedPrevious,
            random = Random(2026)
        )

        assertEquals(6, rerollOutcome.results[0].value)
        assertTrue(rerollOutcome.results[0].isLocked)
        assertFalse(rerollOutcome.results[1].isLocked)
        assertEquals(rerollOutcome.results.sumOf { it.value }, rerollOutcome.totalSum)
        assertTrue(rerollOutcome.logSummaryDetails.contains("6(L)/6"))
    }

    @Test
    fun computeGameStats_aggregatesGlobalAndDiceSpecificCorrectly() {
        val useCase = ComputeGameStatsUseCase()
        val t1 = Date(1000L)
        val t2 = Date(2000L)
        val t3 = Date(3000L)
        val t4 = Date(4000L)

        val logs = listOf(
            LaunchLog(1, GameType.COIN_FLIP, "HEADS", t1),
            LaunchLog(2, GameType.COIN_FLIP, "TAILS", t2),
            LaunchLog(3, GameType.DICE_ROLL, "Rolled Combat Set. Total: 15.\nDetails: 5/6, 10/20", t3),
            LaunchLog(4, GameType.DICE_ROLL, "Rolled BadFormat", t4)
        )

        val global = useCase(logs, specificGameType = null, unknownDiceSetLabel = "Unknown Set")
        assertEquals(4, global.totalPlays)
        assertTrue(global.fullHistoryLogs.isEmpty())
        assertEquals(2, global.globalShares.size)
        assertEquals(50f, global.globalShares[0].sharePercentage, 0.01f)

        val diceOnly = useCase(logs, specificGameType = GameType.DICE_ROLL, unknownDiceSetLabel = "Unknown Set")
        assertEquals(2, diceOnly.totalPlays)
        assertEquals(listOf(4L, 3L), diceOnly.fullHistoryLogs.map { it.id })
        val keys = diceOnly.statEntries.associate { it.resultKey to it.count }
        assertEquals(1, keys["Combat Set"])
        assertEquals(1, keys["Unknown Set"])
    }

    @Test
    fun computeGameStats_aggregatesRunesBySpreadId() {
        val useCase = ComputeGameStatsUseCase()
        val logs = listOf(
            LaunchLog(1, GameType.RUNES, "DAILY_ONE:FEHU+", Date(1000L)),
            LaunchLog(2, GameType.RUNES, "DAILY_ONE:URUZ-", Date(2000L)),
            LaunchLog(3, GameType.RUNES, "NORNS_THREE:FEHU+,GEBO+,OTHALA+", Date(3000L))
        )

        val runesStats = useCase(logs, specificGameType = GameType.RUNES, unknownDiceSetLabel = "Unknown")
        assertEquals(3, runesStats.totalPlays)
        val bySpread = runesStats.statEntries.associate { it.resultKey to it.count }
        assertEquals(2, bySpread["DAILY_ONE"])
        assertEquals(1, bySpread["NORNS_THREE"])
    }

    @Test
    fun computeGameStats_aggregatesLithomancyBySpreadId() {
        val useCase = ComputeGameStatsUseCase()
        val logs = listOf(
            LaunchLog(1, GameType.LITHOMANCY, "LITHOMANCY_CAST_MAT:SUN_TIGER_EYE,MOON_WHITE_QUARTZ", Date(1000L)),
            LaunchLog(2, GameType.LITHOMANCY, "LITHOMANCY_YES_NO:SUN_TIGER_EYE,SATURN_OBSIDIAN:YES", Date(2000L)),
            LaunchLog(3, GameType.LITHOMANCY, "LITHOMANCY_YES_NO:SUN_TIGER_EYE,SATURN_OBSIDIAN:NO", Date(3000L))
        )

        val lithoStats = useCase(logs, specificGameType = GameType.LITHOMANCY, unknownDiceSetLabel = "Unknown")
        assertEquals(3, lithoStats.totalPlays)
        val bySpread = lithoStats.statEntries.associate { it.resultKey to it.count }
        assertEquals(1, bySpread["LITHOMANCY_CAST_MAT"])
        assertEquals(2, bySpread["LITHOMANCY_YES_NO"])
    }

    @Test
    fun computeGameStats_aggregatesCharmCastingBySpreadId() {
        val useCase = ComputeGameStatsUseCase()
        val logs = listOf(
            LaunchLog(1, GameType.CHARM_CASTING, "CHARM_SELF_CONCENTRIC:SIGNIFIER_RING+,KEY+", Date(1000L)),
            LaunchLog(2, GameType.CHARM_CASTING, "CHARM_BAG_THREE:KEY+,ANCHOR-,HEART+", Date(2000L)),
            LaunchLog(3, GameType.CHARM_CASTING, "CHARM_BAG_THREE:STAR+,OWL+,SUN+", Date(3000L))
        )

        val charmStats = useCase(logs, specificGameType = GameType.CHARM_CASTING, unknownDiceSetLabel = "Unknown")
        assertEquals(3, charmStats.totalPlays)
        val bySpread = charmStats.statEntries.associate { it.resultKey to it.count }
        assertEquals(1, bySpread["CHARM_SELF_CONCENTRIC"])
        assertEquals(2, bySpread["CHARM_BAG_THREE"])
    }

    @Test
    fun drawnItemsJsonCodec_andLaunchLogFormatter_roundTripCleanly() {
        val records = listOf(
            DrawnItemRecord(symbolId = "FEHU", slotIndex = 0, isReversed = false),
            DrawnItemRecord(symbolId = "THURISAZ", slotIndex = 1, isReversed = true)
        )
        val encoded = DrawnItemsJsonCodec.encode(records)
        assertEquals(records, DrawnItemsJsonCodec.decode(encoded))
        assertTrue(DrawnItemsJsonCodec.decode("").isEmpty())

        val formatted = formatRuneLaunchLogResult(
            spreadId = RuneSpreadType.NORNS_THREE.id,
            drawn = listOf(
                Rune.FEHU to false,
                Rune.GEBO to false,
                Rune.OTHALA to true
            )
        )
        assertEquals("NORNS_THREE:FEHU+,GEBO+,OTHALA-", formatted)

        val (parsedSpread, parsedRunes) = parseRuneLaunchLogResult(formatted)
        assertEquals(RuneSpreadType.NORNS_THREE, parsedSpread)
        assertEquals(
            listOf(Rune.FEHU to false, Rune.GEBO to false, Rune.OTHALA to true),
            parsedRunes
        )
    }

    @Test
    fun computeGameStats_aggregatesConchyomancyBySpreadId() {
        val useCase = ComputeGameStatsUseCase()
        val logs = listOf(
            LaunchLog(1, GameType.CONCHYOMANCY, "CONCHY_OBI_FOUR:OBI=EYEIFE,OPEN=2,CLOSED=2,POL=IRE", Date(1000L)),
            LaunchLog(2, GameType.CONCHYOMANCY, "CONCHY_ODU_SIXTEEN:ODU=EJIONLE,OPEN=8,CLOSED=8,POL=IRE", Date(2000L)),
            LaunchLog(3, GameType.CONCHYOMANCY, "CONCHY_ODU_SIXTEEN:ODU=OSHE,ODU2=OBARA,OPEN=11,CLOSED=21,POL=IRE", Date(3000L))
        )

        val conchyStats = useCase(logs, specificGameType = GameType.CONCHYOMANCY, unknownDiceSetLabel = "Unknown")
        assertEquals(3, conchyStats.totalPlays)
        val bySpread = conchyStats.statEntries.associate { it.resultKey to it.count }
        assertEquals(1, bySpread["CONCHY_OBI_FOUR"])
        assertEquals(2, bySpread["CONCHY_ODU_SIXTEEN"])

        val parsedObi = parseConchyLaunchLogResult(logs[0].result)
        assertEquals(ConchyomancySpreadType.CONCHY_OBI_FOUR, parsedObi.spread)
        assertEquals(ObiFigure.EYEIFE, parsedObi.obiPrimary)
        assertEquals(2, parsedObi.openCount)

        val parsedDoubleOdu = parseConchyLaunchLogResult(logs[2].result)
        assertEquals(ConchyomancySpreadType.CONCHY_ODU_SIXTEEN, parsedDoubleOdu.spread)
        assertEquals(OduSign.OSHE, parsedDoubleOdu.oduPrimary)
        assertEquals(OduSign.OBARA, parsedDoubleOdu.oduSecondary)

        val parsedShells = parseConchyLaunchLogResult(
            "CONCHY_SHELL_PICK:SHELL_COWRIE,SHELL_SCALLOP,SHELL_CONCH,POL=IRE"
        )
        assertEquals(listOf(ShellSymbol.COWRIE, ShellSymbol.SCALLOP, ShellSymbol.CONCH), parsedShells.shells)
    }

    @Test
    fun computeGameStats_aggregatesAstragalomancyBySpreadIdAndParsesLogs() {
        val useCase = ComputeGameStatsUseCase()
        val logs = listOf(
            LaunchLog(1, GameType.ASTRAGALOMANCY, "ASTRAGAL_BOURA_4:FACES=1-3-4-6,SUM=14,DEITY=APHRODITE,GRADE=AUSPICIOUS,REAL=1,KEY=B_1_3_4_6", Date(1000L)),
            LaunchLog(2, GameType.ASTRAGALOMANCY, "ASTRAGAL_ASIA_MINOR_5:FACES=3-3-4-4-6,SUM=20,DEITY=TYCHE,GRADE=FAVORABLE,REAL=1,KEY=AM_3_3_4_4_6", Date(2000L)),
            LaunchLog(3, GameType.ASTRAGALOMANCY, "ASTRAGAL_ALPHABET_24:FACES=1-1-3-4,SUM=9,DEITY=CRONUS,GRADE=BALANCED,REAL=0,ALPHA=OMEGA", Date(3000L))
        )

        val astraStats = useCase(logs, specificGameType = GameType.ASTRAGALOMANCY, unknownDiceSetLabel = "Unknown")
        assertEquals(3, astraStats.totalPlays)
        val bySpread = astraStats.statEntries.associate { it.resultKey to it.count }
        assertEquals(1, bySpread[AstragalSpreadType.BOURA_4.id])
        assertEquals(1, bySpread[AstragalSpreadType.ASIA_MINOR_5.id])
        assertEquals(1, bySpread[AstragalSpreadType.ALPHABET_24.id])

        val parsedBoura = parseAstragalLaunchLogResult(logs[0].result)
        assertEquals(AstragalSpreadType.BOURA_4, parsedBoura.spread)
        assertEquals(
            listOf(AstragalFace.CHIOS_1, AstragalFace.HYPTIOS_3, AstragalFace.PRANES_4, AstragalFace.KOOS_6),
            parsedBoura.faces
        )
        assertEquals(14, parsedBoura.sum)
        assertEquals(AstragalDeity.APHRODITE, parsedBoura.deity)
        assertEquals(AstragalAuguryGrade.AUSPICIOUS, parsedBoura.grade)
        assertTrue(parsedBoura.realisticPhysics)
        assertEquals(AstragalTables.BOURA_BY_KEY["B_1_3_4_6"], parsedBoura.bouraEntry)

        val parsedAlpha = parseAstragalLaunchLogResult(logs[2].result)
        assertEquals(AstragalSpreadType.ALPHABET_24, parsedAlpha.spread)
        assertFalse(parsedAlpha.realisticPhysics)
        assertEquals(GreekOracleLetter.OMEGA, parsedAlpha.greekLetter)
    }

    @Test
    fun computeGameStats_aggregatesKauCimBySpreadIdAndParsesLogs() {
        val useCase = ComputeGameStatsUseCase()
        val logs = listOf(
            LaunchLog(1, GameType.KAU_CIM, "KAU_CIM_TEMPLE_RITUAL:LOT=1,GRADE=SHANG_SHANG,TOPIC=CAREER,JIAOBEI=YIN_JIAO-SHENG_JIAO,REJECTED=1", Date(1000L)),
            LaunchLog(2, GameType.KAU_CIM, "KAU_CIM_QUICK_DRAW:LOT=36,GRADE=SHANG_SHANG,TOPIC=GENERAL,JIAOBEI=,REJECTED=0", Date(2000L)),
            LaunchLog(3, GameType.KAU_CIM, "KAU_CIM_TEMPLE_RITUAL:LOT=7,GRADE=XIA_XIA,TOPIC=FINANCE,JIAOBEI=SHENG_JIAO,REJECTED=0", Date(3000L))
        )

        val kcStats = useCase(logs, specificGameType = GameType.KAU_CIM, unknownDiceSetLabel = "Unknown")
        assertEquals(3, kcStats.totalPlays)
        val bySpread = kcStats.statEntries.associate { it.resultKey to it.count }
        assertEquals(2, bySpread[KauCimSpreadType.TEMPLE_RITUAL.id])
        assertEquals(1, bySpread[KauCimSpreadType.QUICK_DRAW.id])

        val parsedRitual = parseKauCimLaunchLogResult(logs[0].result)
        assertEquals(KauCimSpreadType.TEMPLE_RITUAL, parsedRitual.spread)
        assertEquals(1, parsedRitual.lot?.number)
        assertEquals(KauCimFortuneGrade.SHANG_SHANG, parsedRitual.grade)
        assertEquals(KauCimTopic.CAREER, parsedRitual.topic)
        assertEquals(listOf(JiaobeiResult.YIN_JIAO, JiaobeiResult.SHENG_JIAO), parsedRitual.jiaobeiThrows)
        assertEquals(1, parsedRitual.rejectedLotsCount)

        val parsedQuick = parseKauCimLaunchLogResult(logs[1].result)
        assertEquals(KauCimSpreadType.QUICK_DRAW, parsedQuick.spread)
        assertEquals(36, parsedQuick.lot?.number)
        assertTrue(parsedQuick.jiaobeiThrows.isEmpty())
    }

    @Test
    fun computeGameStats_aggregatesAstrologyByModeAndParsesLogs() {
        val useCase = ComputeGameStatsUseCase()
        val logs = listOf(
            LaunchLog(1, GameType.ASTROLOGY, "NATAL_CHART:SUN=CANCER,MOON=PISCES,ASC=LIBRA,HS=PLACIDUS,ELEM=WATER,MOD=CARDINAL,HARM=5,DYN=2", Date(1000L)),
            LaunchLog(2, GameType.ASTROLOGY, "ASTRO_DICE:SUN=LEO,MOON=ARIES,HS=WHOLE_SIGN,DICE=JUPITER/LEO/9,ELEM=FIRE,MOD=FIXED,HARM=3,DYN=1", Date(2000L)),
            LaunchLog(3, GameType.ASTROLOGY, "NATAL_CHART:SUN=ARIES,MOON=TAURUS,HS=PLACIDUS,ELEM=FIRE,MOD=CARDINAL,HARM=4,DYN=4", Date(3000L))
        )

        val astroStats = useCase(logs, specificGameType = GameType.ASTROLOGY, unknownDiceSetLabel = "Unknown")
        assertEquals(3, astroStats.totalPlays)
        val byMode = astroStats.statEntries.associate { it.resultKey to it.count }
        assertEquals(2, byMode[AstrologyMode.NATAL_CHART.id])
        assertEquals(1, byMode[AstrologyMode.ASTRO_DICE.id])

        val parsedNatal = parseAstroLaunchLogResult(logs[0].result)
        assertEquals(AstrologyMode.NATAL_CHART, parsedNatal.mode)
        assertEquals(ZodiacSign.CANCER, parsedNatal.sunSign)
        assertEquals(ZodiacSign.PISCES, parsedNatal.moonSign)
        assertEquals(ZodiacSign.LIBRA, parsedNatal.ascSign)
        assertEquals(HouseSystem.PLACIDUS, parsedNatal.houseSystem)
        assertEquals(AstroElement.WATER, parsedNatal.dominantElement)
        assertEquals(AstroModality.CARDINAL, parsedNatal.dominantModality)
        assertEquals(5, parsedNatal.harmonicCount)
        assertEquals(2, parsedNatal.dynamicCount)

        val parsedDice = parseAstroLaunchLogResult(logs[1].result)
        assertEquals(AstrologyMode.ASTRO_DICE, parsedDice.mode)
        assertEquals(CelestialBody.JUPITER, parsedDice.dicePlanet)
        assertEquals(ZodiacSign.LEO, parsedDice.diceSign)
        assertEquals(9, parsedDice.diceHouse)
    }

    @Test
    fun computeGameStats_aggregatesNumerologyByModeAndParsesLogs() {
        val useCase = ComputeGameStatsUseCase()
        val logs = listOf(
            LaunchLog(1, GameType.NUMEROLOGY, "FULL_PROFILE:LP=7,EX=11,PY=5", Date(1000L)),
            LaunchLog(2, GameType.NUMEROLOGY, "WORD_VIBRATION:WORD=9,GUIDE=22", Date(2000L)),
            LaunchLog(3, GameType.NUMEROLOGY, "FULL_PROFILE:LP=3,EX=6,PY=8", Date(3000L))
        )

        val numStats = useCase(logs, specificGameType = GameType.NUMEROLOGY, unknownDiceSetLabel = "Unknown")
        assertEquals(3, numStats.totalPlays)
        val byMode = numStats.statEntries.associate { it.resultKey to it.count }
        assertEquals(2, byMode[NumerologyMode.FULL_PROFILE.id])
        assertEquals(1, byMode[NumerologyMode.WORD_VIBRATION.id])

        val parsedFull = NumerologyReadingCodec.parseLaunchLogResult(logs[0].result)
        assertEquals(NumerologyMode.FULL_PROFILE, parsedFull.mode)
        assertEquals(7, parsedFull.primaryNumberValue)
        assertEquals(11, parsedFull.secondaryNumberValue)

        val parsedWord = NumerologyReadingCodec.parseLaunchLogResult(logs[1].result)
        assertEquals(NumerologyMode.WORD_VIBRATION, parsedWord.mode)
        assertEquals(9, parsedWord.primaryNumberValue)
        assertEquals(22, parsedWord.secondaryNumberValue)
    }
}
