package com.bengalbytes.calpro.agro

import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

object Irrigation {
    private const val GSC = 0.0820 // Solar constant, MJ per m² per minute

    /** Extraterrestrial radiation Ra in MJ per m² per day (FAO-56). */
    fun extraterrestrialRadiation(latitudeDeg: Double, dayOfYear: Int): Double {
        val phi = latitudeDeg * PI / 180.0
        val dr = 1.0 + 0.033 * cos(2.0 * PI * dayOfYear / 365.0)
        val delta = 0.409 * sin(2.0 * PI * dayOfYear / 365.0 - 1.39)
        val omegaS = acos((-tan(phi) * tan(delta)).coerceIn(-1.0, 1.0))
        return (24.0 * 60.0 / PI) * GSC * dr *
            (omegaS * sin(phi) * sin(delta) + cos(phi) * cos(delta) * sin(omegaS))
    }

    /** Reference Evapotranspiration ET0 in mm per day (Hargreaves-Samani). */
    fun et0Hargreaves(tMinC: Double, tMaxC: Double, raMJ: Double): Double {
        require(tMaxC >= tMinC) { "tMaxC must be >= tMinC" }
        val tMean = (tMinC + tMaxC) / 2.0
        val raMm = raMJ / 2.45 // Radiation as equivalent evaporation, mm per day
        return 0.0023 * raMm * (tMean + 17.8) * sqrt(tMaxC - tMinC)
    }

    /** Gross irrigation in cubic metres per hectare. (1 mm over 1 ha = 10 m³). */
    fun grossM3PerHa(
        et0MmPerDay: Double,
        cropCoefficient: Double,
        days: Int,
        effectiveRainMm: Double,
        efficiency: Double
    ): Double {
        require(efficiency > 0.0 && efficiency <= 1.0) { "Efficiency must be in (0.0, 1.0]" }
        val cropUseMm = et0MmPerDay * cropCoefficient * days
        val netMm = (cropUseMm - effectiveRainMm).coerceAtLeast(0.0)
        return netMm * 10.0 / efficiency
    }
}
