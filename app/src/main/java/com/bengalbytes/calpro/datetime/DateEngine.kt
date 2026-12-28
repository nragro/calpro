package com.bengalbytes.calpro.datetime

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.Month
import java.time.temporal.TemporalAdjusters

data class CountryHolidays(val countryCode: String, val countryName: String, val holidays: Set<LocalDate>)

object DateEngine {

    fun getCountries(): List<String> = listOf("US", "UK", "BD", "GLOBAL")

    fun countryName(code: String): String = when (code) {
        "US" -> "United States"
        "UK" -> "United Kingdom"
        "BD" -> "Bangladesh"
        else -> "Weekends only"
    }

    /** Public holidays for [code] in [year], computed from the rules (not a fixed list). */
    fun holidaysFor(code: String, year: Int): Set<LocalDate> = when (code) {
        "US" -> usHolidays(year)
        "UK" -> ukHolidays(year)
        "BD" -> bdHolidays(year)
        else -> emptySet()
    }

    private fun nthWeekday(year: Int, month: Month, day: DayOfWeek, n: Int): LocalDate =
        LocalDate.of(year, month, 1).with(TemporalAdjusters.dayOfWeekInMonth(n, day))

    private fun lastWeekday(year: Int, month: Month, day: DayOfWeek): LocalDate =
        LocalDate.of(year, month, 1).with(TemporalAdjusters.lastInMonth(day))

    private fun usHolidays(year: Int): Set<LocalDate> = setOf(
        LocalDate.of(year, 1, 1), // New Year's Day
        nthWeekday(year, Month.JANUARY, DayOfWeek.MONDAY, 3), // MLK Day
        nthWeekday(year, Month.FEBRUARY, DayOfWeek.MONDAY, 3), // Presidents' Day
        lastWeekday(year, Month.MAY, DayOfWeek.MONDAY), // Memorial Day
        LocalDate.of(year, 6, 19), // Juneteenth
        LocalDate.of(year, 7, 4), // Independence Day
        nthWeekday(year, Month.SEPTEMBER, DayOfWeek.MONDAY, 1), // Labor Day
        nthWeekday(year, Month.OCTOBER, DayOfWeek.MONDAY, 2), // Columbus Day
        LocalDate.of(year, 11, 11), // Veterans Day
        nthWeekday(year, Month.NOVEMBER, DayOfWeek.THURSDAY, 4), // Thanksgiving
        LocalDate.of(year, 12, 25) // Christmas
    )

    private fun ukHolidays(year: Int): Set<LocalDate> = setOf(
        LocalDate.of(year, 1, 1), // New Year's Day
        // Good Friday & Easter Monday (Computus).
        easterSunday(year).minusDays(2),
        easterSunday(year).plusDays(1),
        nthWeekday(year, Month.MAY, DayOfWeek.MONDAY, 1), // Early May bank holiday
        lastWeekday(year, Month.MAY, DayOfWeek.MONDAY), // Spring bank holiday
        lastWeekday(year, Month.AUGUST, DayOfWeek.MONDAY), // Summer bank holiday
        LocalDate.of(year, 12, 25), // Christmas Day
        LocalDate.of(year, 12, 26) // Boxing Day
    )

    private fun bdHolidays(year: Int): Set<LocalDate> = setOf(
        LocalDate.of(year, 2, 21), // Language Movement Day
        LocalDate.of(year, 3, 17), // Birth of Bangabandhu Sheikh Mujibur Rahman
        LocalDate.of(year, 3, 26), // Independence Day
        LocalDate.of(year, 4, 14), // Pahela Baishakh (Bengali New Year)
        LocalDate.of(year, 5, 1), // May Day
        LocalDate.of(year, 12, 16), // Victory Day
        LocalDate.of(year, 12, 25), // Christmas (Christian community)
        LocalDate.of(year, 12, 31) // New Year's Eve (Christian community)
    )

    /** Western Easter Sunday via the Anonymous Gregorian Computus. */
    fun easterSunday(year: Int): LocalDate {
        val a = year % 19
        val b = year / 100
        val c = year % 100
        val d = b / 4
        val e = b % 4
        val f = (b + 8) / 25
        val g = (b - f + 1) / 3
        val h = (19 * a + b - d - g + 15) % 30
        val i = c / 4
        val k = c % 4
        val l = (32 + 2 * e + 2 * i - h - k) % 7
        val m = (a + 11 * h + 22 * l) / 451
        val month = (h + l - 7 * m + 114) / 31
        val day = ((h + l - 7 * m + 114) % 31) + 1
        return LocalDate.of(year, month, day)
    }

    fun isWorkingDay(date: LocalDate, countryCode: String = "US"): Boolean {
        val isWeekend = date.dayOfWeek == DayOfWeek.SATURDAY || date.dayOfWeek == DayOfWeek.SUNDAY
        if (isWeekend) return false
        return !holidaysFor(countryCode, date.year).contains(date)
    }

    fun calculateWorkingDays(startDate: LocalDate, endDate: LocalDate, countryCode: String = "US"): Long {
        if (startDate.isAfter(endDate)) return 0
        var count = 0L
        var current = startDate
        while (!current.isAfter(endDate)) {
            if (isWorkingDay(current, countryCode)) {
                count++
            }
            current = current.plusDays(1)
        }
        return count
    }

    fun addWorkingDays(startDate: LocalDate, workingDays: Int, countryCode: String = "US"): LocalDate {
        var current = startDate
        var added = 0
        val step = if (workingDays >= 0) 1L else -1L
        val target = Math.abs(workingDays)

        while (added < target) {
            current = current.plusDays(step)
            if (isWorkingDay(current, countryCode)) {
                added++
            }
        }
        return current
    }
}
