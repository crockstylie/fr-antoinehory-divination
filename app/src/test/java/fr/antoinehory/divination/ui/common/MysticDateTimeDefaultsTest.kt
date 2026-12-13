package fr.antoinehory.divination.ui.common

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.util.Locale

class MysticDateTimeDefaultsTest {

    @Test
    fun `daysInMonth handles leap years and century rules`() {
        assertEquals(29, MysticDateTimeDefaults.daysInMonth(2024, 2))
        assertEquals(28, MysticDateTimeDefaults.daysInMonth(2023, 2))
        assertEquals(29, MysticDateTimeDefaults.daysInMonth(2000, 2))
        assertEquals(28, MysticDateTimeDefaults.daysInMonth(1900, 2))
        assertEquals(30, MysticDateTimeDefaults.daysInMonth(2024, 4))
        assertEquals(31, MysticDateTimeDefaults.daysInMonth(2024, 1))
        assertEquals(31, MysticDateTimeDefaults.daysInMonth(2024, 12))
    }

    @Test
    fun `clampDayToMonth constrains overflowing and underflowing days`() {
        assertEquals(29, MysticDateTimeDefaults.clampDayToMonth(2024, 2, 31))
        assertEquals(28, MysticDateTimeDefaults.clampDayToMonth(2023, 2, 29))
        assertEquals(30, MysticDateTimeDefaults.clampDayToMonth(2024, 11, 31))
        assertEquals(15, MysticDateTimeDefaults.clampDayToMonth(2024, 6, 15))
        assertEquals(1, MysticDateTimeDefaults.clampDayToMonth(2024, 6, 0))
    }

    @Test
    fun `decadeShortcuts returns expected range bounded by min and max year`() {
        assertEquals(
            listOf(1940, 1950, 1960, 1970, 1980, 1990, 2000, 2010, 2020),
            MysticDateTimeDefaults.decadeShortcuts()
        )
        assertEquals(
            listOf(1980, 1990, 2000),
            MysticDateTimeDefaults.decadeShortcuts(minYear = 1975, maxYear = 2005)
        )
    }

    @Test
    fun `parseBirthDateIso and formatBirthDateIso round-trip strictly`() {
        val date = LocalDate.of(1992, 7, 14)
        val iso = MysticDateTimeDefaults.formatBirthDateIso(date)
        assertEquals("1992-07-14", iso)
        assertEquals(date, MysticDateTimeDefaults.parseBirthDateIso(" 1992-07-14 "))

        assertNull(MysticDateTimeDefaults.parseBirthDateIso(""))
        assertNull(MysticDateTimeDefaults.parseBirthDateIso("1992-02-30"))
        assertNull(MysticDateTimeDefaults.parseBirthDateIso("not-a-date"))
    }

    @Test
    fun `formatBirthDateDisplay adapts to locale and safely falls back`() {
        val fr = MysticDateTimeDefaults.formatBirthDateDisplay("1990-06-21", Locale.FRANCE)
        assertTrue("Expected French formatted date, got '$fr'", fr.contains("1990") && fr.contains("21"))

        val en = MysticDateTimeDefaults.formatBirthDateDisplay("1990-06-21", Locale.US)
        assertTrue("Expected US formatted date, got '$en'", en.contains("June") && en.contains("1990"))

        assertEquals("invalid-iso", MysticDateTimeDefaults.formatBirthDateDisplay("invalid-iso", Locale.FRANCE))
    }

    @Test
    fun `monthDisplayName capitalizes standalone localized names`() {
        val frJune = MysticDateTimeDefaults.monthDisplayName(6, Locale.FRANCE)
        assertEquals("Juin", frJune)

        val enFebruary = MysticDateTimeDefaults.monthDisplayName(2, Locale.US)
        assertEquals("February", enFebruary)

        val deMarch = MysticDateTimeDefaults.monthDisplayName(3, Locale.GERMANY)
        assertTrue(deMarch.first().isUpperCase())
    }

    @Test
    fun `parseBirthTimeIso and formatBirthTimeIso validate boundaries`() {
        assertEquals(0 to 0, MysticDateTimeDefaults.parseBirthTimeIso("00:00"))
        assertEquals(9 to 5, MysticDateTimeDefaults.parseBirthTimeIso("09:05"))
        assertEquals(23 to 59, MysticDateTimeDefaults.parseBirthTimeIso("23:59"))
        assertEquals("08:04", MysticDateTimeDefaults.formatBirthTimeIso(8, 4))

        assertNull(MysticDateTimeDefaults.parseBirthTimeIso(null))
        assertNull(MysticDateTimeDefaults.parseBirthTimeIso(""))
        assertNull(MysticDateTimeDefaults.parseBirthTimeIso("24:00"))
        assertNull(MysticDateTimeDefaults.parseBirthTimeIso("12:60"))
        assertNull(MysticDateTimeDefaults.parseBirthTimeIso("12"))
        assertNotNull(MysticDateTimeDefaults.formatBirthTimeLocalized(9, 15, Locale.FRANCE))
    }
}
