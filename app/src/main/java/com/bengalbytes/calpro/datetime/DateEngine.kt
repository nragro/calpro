package com.bengalbytes.calpro.datetime

import java.time.DayOfWeek
import java.time.LocalDate

data class CountryHolidays(val countryCode: String, val countryName: String, val holidays: Set<LocalDate>)

object DateEngine {
    private val holidaysMap = mapOf(
        "US" to CountryHolidays(
            "US", "United States", setOf(
                LocalDate.of(2027, 1, 1),   // New Year's Day
                LocalDate.of(2027, 1, 18),  // MLK Day
                LocalDate.of(2027, 2, 15),  // Presidents' Day
                LocalDate.of(2027, 5, 31),  // Memorial Day
                LocalDate.of(2027, 6, 19),  // Juneteenth
                LocalDate.of(2027, 7, 4),   // Independence Day
                LocalDate.of(2027, 9, 6),   // Labor Day
                LocalDate.of(2027, 10, 11), // Columbus Day
                LocalDate.of(2027, 11, 11), // Veterans Day
                LocalDate.of(2027, 11, 25), // Thanksgiving
                LocalDate.of(2027, 12, 25)  // Christmas
            )
        ),
        "UK" to CountryHolidays(
            "UK", "United Kingdom", setOf(
                LocalDate.of(2027, 1, 1),
                LocalDate.of(2027, 3, 26),
                LocalDate.of(2027, 3, 29),
                LocalDate.of(2027, 5, 3),
                LocalDate.of(2027, 5, 31),
                LocalDate.of(2027, 8, 30),
                LocalDate.of(2027, 12, 25),
                LocalDate.of(2027, 12, 26)
            )
        ),
        "GLOBAL" to CountryHolidays("GLOBAL", "Standard Weekend Only", emptySet())
    )

    fun getCountries(): List<String> = listOf("US", "UK", "GLOBAL")

    fun calculateWorkingDays(startDate: LocalDate, endDate: LocalDate, countryCode: String = "US"): Long {
        if (startDate.isAfter(endDate)) return 0
        val holidays = holidaysMap[countryCode]?.holidays ?: emptySet()

        var count = 0L
        var current = startDate
        while (!current.isAfter(endDate)) {
            val isWeekend = current.dayOfWeek == DayOfWeek.SATURDAY || current.dayOfWeek == DayOfWeek.SUNDAY
            val isHoliday = holidays.contains(current)
            if (!isWeekend && !isHoliday) {
                count++
            }
            current = current.plusDays(1)
        }
        return count
    }

    fun addWorkingDays(startDate: LocalDate, workingDays: Int, countryCode: String = "US"): LocalDate {
        val holidays = holidaysMap[countryCode]?.holidays ?: emptySet()
        var current = startDate
        var added = 0
        val step = if (workingDays >= 0) 1L else -1L
        val target = Math.abs(workingDays)

        while (added < target) {
            current = current.plusDays(step)
            val isWeekend = current.dayOfWeek == DayOfWeek.SATURDAY || current.dayOfWeek == DayOfWeek.SUNDAY
            val isHoliday = holidays.contains(current)
            if (!isWeekend && !isHoliday) {
                added++
            }
        }
        return current
    }
}
