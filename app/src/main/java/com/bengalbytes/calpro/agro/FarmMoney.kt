package com.bengalbytes.calpro.agro

import java.math.BigDecimal
import kotlin.math.PI

object FarmMoney {
    /** Yield in kg per hectare (e.g. Maize plants/ha * ears/plant * kernels/ear * g/kernel). */
    fun yieldKgPerHa(
        plantsPerHa: Double,
        earsPerPlant: Double,
        kernelsPerEar: Double,
        gramsPerKernel: Double
    ): Double = plantsPerHa * earsPerPlant * kernelsPerEar * gramsPerKernel / 1000.0

    /** Cylindrical bin storage capacity in tonnes. */
    fun cylinderTonnes(radiusM: Double, heightM: Double, bulkDensityTPerM3: Double): Double =
        PI * radiusM * radiusM * heightM * bulkDensityTPerM3

    /** Gross margin per hectare in BigDecimal for exact monetary calculations. */
    fun grossMarginPerHa(yieldKg: BigDecimal, pricePerKg: BigDecimal, costsPerHa: BigDecimal): BigDecimal =
        (yieldKg * pricePerKg) - costsPerHa
}
