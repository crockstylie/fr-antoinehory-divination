package fr.antoinehory.divination.domain.divination

import fr.antoinehory.divination.data.database.entity.DrawnItemsJsonCodec
import fr.antoinehory.divination.domain.divination.numerology.ArrowStatus
import fr.antoinehory.divination.domain.divination.numerology.CalculateNumerologyProfileUseCase
import fr.antoinehory.divination.domain.divination.numerology.InclusionHouseLevel
import fr.antoinehory.divination.domain.divination.numerology.InterpretNumerologyProfileUseCase
import fr.antoinehory.divination.domain.divination.numerology.KarmicDebt
import fr.antoinehory.divination.domain.divination.numerology.NumerologyMode
import fr.antoinehory.divination.domain.divination.numerology.NumerologyNumber
import fr.antoinehory.divination.domain.divination.numerology.NumerologyProfileInput
import fr.antoinehory.divination.domain.divination.numerology.NumerologyReadingCodec
import fr.antoinehory.divination.domain.divination.numerology.PythagoreanArrowType
import fr.antoinehory.divination.domain.divination.numerology.PythagoreanTable
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NumerologyDomainTest {

    private val calculateUseCase = CalculateNumerologyProfileUseCase()
    private val interpretUseCase = InterpretNumerologyProfileUseCase(calculateUseCase)

    @Test
    fun pythagoreanTable_normalizesUnicodeLigaturesVowelsMastersAndKarmicDebts() {
        assertEquals(
            "ELEONORECOEURASSNERAEOLDTH",
            PythagoreanTable.normalizeLetters("Éléonore Cœur-Aßner æøłðþ")
        )
        assertEquals("", PythagoreanTable.normalizeLetters("   1234 !? "))

        // Pythagorean grid 1..9
        assertEquals(1, PythagoreanTable.valueOf('A'))
        assertEquals(1, PythagoreanTable.valueOf('J'))
        assertEquals(1, PythagoreanTable.valueOf('S'))
        assertEquals(5, PythagoreanTable.valueOf('E'))
        assertEquals(7, PythagoreanTable.valueOf('Y'))
        assertEquals(9, PythagoreanTable.valueOf('R'))

        // Master numbers & Karmic debts
        val m11 = PythagoreanTable.reduceNumber(11, preserveMasterNumbers = true)
        assertEquals(NumerologyNumber.ELEVEN, m11.number)
        assertNull(m11.karmicDebt)

        val m22Reduced = PythagoreanTable.reduceNumber(22, preserveMasterNumbers = false)
        assertEquals(NumerologyNumber.FOUR, m22Reduced.number)

        val m33 = PythagoreanTable.reduceNumber(33, preserveMasterNumbers = true)
        assertEquals(NumerologyNumber.THIRTY_THREE, m33.number)

        val k13From49 = PythagoreanTable.reduceNumber(49, preserveMasterNumbers = true)
        assertEquals(NumerologyNumber.FOUR, k13From49.number)
        assertEquals(KarmicDebt.DEBT_13, k13From49.karmicDebt)

        val k14 = PythagoreanTable.reduceNumber(14, preserveMasterNumbers = true)
        assertEquals(NumerologyNumber.FIVE, k14.number)
        assertEquals(KarmicDebt.DEBT_14, k14.karmicDebt)

        val k16 = PythagoreanTable.reduceNumber(16, preserveMasterNumbers = true)
        assertEquals(NumerologyNumber.SEVEN, k16.number)
        assertEquals(KarmicDebt.DEBT_16, k16.karmicDebt)

        val k19 = PythagoreanTable.reduceNumber(19, preserveMasterNumbers = true)
        assertEquals(NumerologyNumber.ONE, k19.number)
        assertEquals(KarmicDebt.DEBT_19, k19.karmicDebt)

        // Y-as-vowel toggle on "MARY" (M=4, A=1, R=9, Y=7)
        val vowelsYTrue = PythagoreanTable.reduceText("MARY", yAsVowel = true, filter = PythagoreanTable.LetterFilter.VOWELS)
        val consYTrue = PythagoreanTable.reduceText("MARY", yAsVowel = true, filter = PythagoreanTable.LetterFilter.CONSONANTS)
        assertEquals(NumerologyNumber.EIGHT, vowelsYTrue.number) // 1 + 7 = 8
        assertEquals(NumerologyNumber.FOUR, consYTrue.number) // 4 + 9 = 13 -> 4
        assertEquals(KarmicDebt.DEBT_13, consYTrue.karmicDebt)

        val vowelsYFalse = PythagoreanTable.reduceText("MARY", yAsVowel = false, filter = PythagoreanTable.LetterFilter.VOWELS)
        val consYFalse = PythagoreanTable.reduceText("MARY", yAsVowel = false, filter = PythagoreanTable.LetterFilter.CONSONANTS)
        assertEquals(NumerologyNumber.ONE, vowelsYFalse.number) // A = 1
        assertEquals(NumerologyNumber.TWO, consYFalse.number) // 4 + 9 + 7 = 20 -> 2
    }

    @Test
    fun calculateProfile_computesLifePathPinnaclesInclusionArrowsAndCycleMasterToggle() {
        val (first, usual, last) = CalculateNumerologyProfileUseCase.splitFullBirthName(
            fullBirthName = "Jean-Luc Marie Dupont",
            fallbackDisplayName = "JL"
        )
        assertEquals("Jean-Luc Marie", first)
        assertEquals("Jean-Luc", usual)
        assertEquals("Dupont", last)

        // Birth date 1985-11-29: day=29->11, month=11->11, year=1985->23->5 => 11+11+5=27->9
        val input = NumerologyProfileInput(
            displayName = "Camille",
            firstNames = "Camille",
            usualFirstName = "Camille",
            birthLastName = "Morel",
            birthYear = 1985,
            birthMonth = 11,
            birthDay = 29
        )
        val calc = calculateUseCase(
            input = input,
            referenceYear = 2026,
            referenceMonth = 6,
            referenceDay = 15,
            yAsVowel = true,
            reduceMastersInCycles = true
        )

        assertEquals(NumerologyNumber.NINE, calc.lifePath.number)
        assertEquals(12, calc.monthlyForecast.size)
        assertEquals((1..12).toList(), calc.monthlyForecast.map { it.month })
        assertEquals(4, calc.pinnacles.size)
        assertEquals(0, calc.pinnacles[0].startAge)
        assertNull(calc.pinnacles[3].endAge)
        assertEquals(9, calc.inclusionGrid.size)
        assertEquals((1..9).toList(), calc.inclusionGrid.map { it.digit })

        // Verify empty vs balanced vs excess classification
        assertEquals(
            calc.inclusionGrid.filter { it.level == InclusionHouseLevel.EMPTY }.map { it.digit },
            calc.karmicLessons
        )
        assertEquals(
            calc.inclusionGrid.filter { it.level == InclusionHouseLevel.EXCESS }.map { it.digit },
            calc.excessHouses
        )

        // Cycle Master preservation toggle: 1990-04-05 on refYear 2027 (2+0+2+7=11 -> 2): 5 + 4 + 2 = 11
        val cycleInput = NumerologyProfileInput(
            displayName = "Test",
            firstNames = "Ada",
            usualFirstName = "Ada",
            birthLastName = "Lovelace",
            birthYear = 1990,
            birthMonth = 4,
            birthDay = 5
        )
        val reducedCycles = calculateUseCase(cycleInput, 2027, 1, 1, reduceMastersInCycles = true)
        val preservedCycles = calculateUseCase(cycleInput, 2027, 1, 1, reduceMastersInCycles = false)
        assertEquals(NumerologyNumber.TWO, reducedCycles.personalYear.number)
        assertEquals(NumerologyNumber.ELEVEN, preservedCycles.personalYear.number)

        // Arrows detection on "AAA EEE III" -> 1(A), 5(E), 9(I) present => DETERMINATION_159 PRESENT
        val arrowInput = NumerologyProfileInput(
            displayName = "Arrow",
            firstNames = "AAA",
            usualFirstName = "AAA",
            birthLastName = "EEE III",
            birthYear = 1990,
            birthMonth = 1,
            birthDay = 1
        )
        val arrowCalc = calculateUseCase(arrowInput, 2026, 1, 1)
        assertTrue(arrowCalc.arrows.any {
            it.type == PythagoreanArrowType.DETERMINATION_159 && it.status == ArrowStatus.PRESENT
        })

        // Missing arrow detection on "BBB" (only digit 2 present -> 1, 4, 7 all 0 => ACTION_147 MISSING)
        val missingArrowInput = NumerologyProfileInput(
            displayName = "Missing",
            firstNames = "BBB",
            usualFirstName = "BBB",
            birthLastName = "KKK",
            birthYear = 1990,
            birthMonth = 1,
            birthDay = 1
        )
        val missingArrowCalc = calculateUseCase(missingArrowInput, 2026, 1, 1)
        assertTrue(missingArrowCalc.arrows.any {
            it.type == PythagoreanArrowType.ACTION_147 && it.status == ArrowStatus.MISSING
        })
    }

    @Test
    fun interpretProfile_handlesAllFourModesAndCodecRoundTrips() {
        val alice = NumerologyProfileInput(
            displayName = "Alice;1=2%3",
            firstNames = "Alice",
            usualFirstName = "Alice",
            birthLastName = "Lovelace",
            birthYear = 1992,
            birthMonth = 7,
            birthDay = 18
        )
        val bob = NumerologyProfileInput(
            displayName = "Bob",
            firstNames = "Robert",
            usualFirstName = "Bob",
            birthLastName = "Martin",
            birthYear = 1990,
            birthMonth = 11,
            birthDay = 4
        )

        // 1) FULL_PROFILE
        val full = interpretUseCase(
            mode = NumerologyMode.FULL_PROFILE,
            primaryInput = alice,
            referenceYear = 2026,
            referenceMonth = 5,
            referenceDay = 1
        )
        val fullProfile = requireNotNull(full.primaryProfile)
        assertEquals(fullProfile.lifePath.number, full.synthesis.highlightKeyNumber)

        val fullJson = DrawnItemsJsonCodec.encode(NumerologyReadingCodec.encodeRecords(full))
        val decodedFull = requireNotNull(NumerologyReadingCodec.decodeRecords(DrawnItemsJsonCodec.decode(fullJson)))
        assertEquals(NumerologyMode.FULL_PROFILE, decodedFull.mode)
        assertEquals("Alice;1=2%3", decodedFull.primaryInput?.displayName)
        assertEquals(fullProfile.lifePath.number.value, decodedFull.lifePathValue)

        val parsedFullLog = NumerologyReadingCodec.parseLaunchLogResult(NumerologyReadingCodec.formatLaunchLogResult(full))
        assertEquals(NumerologyMode.FULL_PROFILE, parsedFullLog.mode)
        assertEquals(fullProfile.lifePath.number.value, parsedFullLog.primaryNumberValue)

        // 2) PERSONAL_WEATHER
        val weather = interpretUseCase(
            mode = NumerologyMode.PERSONAL_WEATHER,
            primaryInput = alice,
            referenceYear = 2026,
            referenceMonth = 5,
            referenceDay = 1
        )
        val weatherProfile = requireNotNull(weather.primaryProfile)
        assertEquals(weatherProfile.personalYear.number, weather.synthesis.highlightKeyNumber)
        val parsedWeatherLog = NumerologyReadingCodec.parseLaunchLogResult(NumerologyReadingCodec.formatLaunchLogResult(weather))
        assertEquals(NumerologyMode.PERSONAL_WEATHER, parsedWeatherLog.mode)
        assertEquals(weatherProfile.personalYear.number.value, parsedWeatherLog.primaryNumberValue)

        // 3) COMPATIBILITY
        val compat = interpretUseCase(
            mode = NumerologyMode.COMPATIBILITY,
            primaryInput = alice,
            secondaryInput = bob,
            referenceYear = 2026,
            referenceMonth = 5,
            referenceDay = 1
        )
        val summary = requireNotNull(compat.compatibility)
        assertTrue(summary.harmonyScorePercent in 50..98)
        assertEquals(alice.birthYear, compat.primaryProfile?.input?.birthYear)
        assertEquals(bob.birthYear, compat.secondaryProfile?.input?.birthYear)
        val parsedCompatLog = NumerologyReadingCodec.parseLaunchLogResult(NumerologyReadingCodec.formatLaunchLogResult(compat))
        assertEquals(NumerologyMode.COMPATIBILITY, parsedCompatLog.mode)
        assertEquals(summary.harmonyScorePercent, parsedCompatLog.primaryNumberValue)

        // 4) WORD_VIBRATION with Guide Number
        val wordRes = interpretUseCase(
            mode = NumerologyMode.WORD_VIBRATION,
            wordInput = "Oraknium",
            guideNumber = NumerologyNumber.ELEVEN,
            referenceYear = 2026,
            referenceMonth = 5,
            referenceDay = 1
        )
        val wordVib = requireNotNull(wordRes.wordVibration)
        assertEquals("ORAKNIUM", wordVib.normalizedText)
        assertEquals(NumerologyNumber.ELEVEN, wordVib.guideNumber)
        assertEquals(NumerologyNumber.ELEVEN, wordRes.synthesis.highlightKeyNumber)

        val decodedWord = requireNotNull(NumerologyReadingCodec.decodeRecords(NumerologyReadingCodec.encodeRecords(wordRes)))
        assertEquals("Oraknium", decodedWord.wordInput)
        assertEquals(NumerologyNumber.ELEVEN, decodedWord.guideNumber)

        val parsedWordLog = NumerologyReadingCodec.parseLaunchLogResult(NumerologyReadingCodec.formatLaunchLogResult(wordRes))
        assertEquals(NumerologyMode.WORD_VIBRATION, parsedWordLog.mode)
        assertEquals(wordVib.totalValue.number.value, parsedWordLog.primaryNumberValue)
        assertEquals(11, parsedWordLog.secondaryNumberValue)
    }
}
