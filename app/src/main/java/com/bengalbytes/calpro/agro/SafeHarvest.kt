package com.bengalbytes.calpro.agro

import java.time.LocalDate

object SafeHarvest {
    /** Safe harvest date based on application date + product label pre-harvest interval (PHI). */
    fun safeDate(appliedOn: LocalDate, labelIntervalDays: Int): LocalDate {
        require(labelIntervalDays >= 0) { "Label pre-harvest interval must be non-negative" }
        return appliedOn.plusDays(labelIntervalDays.toLong())
    }
}
