package com.bengalbytes.calpro.agro

import java.math.BigDecimal
import java.math.RoundingMode

data class SeedInput(
    val plantsPerSquareMetre: Double,
    val thousandSeedWeightG: Double, // TKW in grams per 1000 seeds
    val germination: Double,         // 0.0 to 1.0
    val purity: Double               // 0.0 to 1.0
)

object SeedRate {
    /** Seed to buy, in kilograms per hectare. */
    fun kgPerHectare(input: SeedInput): Double {
        require(input.germination > 0.0 && input.purity > 0.0) { "Germination and purity must be greater than zero" }
        val seedsPerHa = input.plantsPerSquareMetre * 10_000.0
        val kgOfSeed = seedsPerHa * (input.thousandSeedWeightG / 1000.0) / 1000.0
        return kgOfSeed / (input.germination * input.purity)
    }

    /** Total seed in kg for a field, rounded up to whole units. */
    fun totalKgToBuy(kgPerHa: Double, fieldHectares: Double): BigDecimal {
        val total = kgPerHa * fieldHectares
        return BigDecimal(total).setScale(0, RoundingMode.CEILING)
    }
}
