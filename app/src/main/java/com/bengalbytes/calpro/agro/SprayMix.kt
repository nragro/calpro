package com.bengalbytes.calpro.agro

object SprayMix {
    /** Product amount to add per full spray tank. */
    fun productPerTank(ratePerHa: Double, sprayLitresPerHa: Double, tankLitres: Double): Double {
        require(sprayLitresPerHa > 0.0) { "Spray litres per hectare must be positive" }
        val hectaresPerTank = tankLitres / sprayLitresPerHa
        return ratePerHa * hectaresPerTank
    }

    /** Total tanks required for a field of given size in hectares. */
    fun tanksRequired(fieldHectares: Double, sprayLitresPerHa: Double, tankLitres: Double): Double {
        require(tankLitres > 0.0)
        val totalVolume = fieldHectares * sprayLitresPerHa
        return totalVolume / tankLitres
    }
}
