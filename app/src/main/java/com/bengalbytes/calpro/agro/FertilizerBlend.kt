package com.bengalbytes.calpro.agro

import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.math.ceil

enum class Nutrient { N, P, K }

/** elementFraction is the share of each nutrient by element weight (e.g. Urea N = 0.46). */
data class Product(val name: String, val elementFraction: Map<Nutrient, Double>)

object FertilizerBlend {
    const val P2O5_TO_P = 0.436  // Phosphate oxide to elemental phosphorus
    const val K2O_TO_K = 0.830   // Potash oxide to elemental potassium

    /** Product in kg per hectare that supplies the nutrient need. */
    fun productKgPerHa(nutrientKgPerHa: Double, product: Product, nutrient: Nutrient): Double {
        val fraction = requireNotNull(product.elementFraction[nutrient]) { "Nutrient missing from product" }
        require(fraction > 0.0) { "Nutrient fraction must be greater than zero" }
        return nutrientKgPerHa / fraction
    }

    /** Whole bags to order for the field, rounded up to ensure the crop is never short. */
    fun bagsNeeded(totalKg: Double, bagKg: Double): Int {
        require(bagKg > 0.0)
        return ceil(totalKg / bagKg).toInt()
    }

    fun convertP2O5toP(p2o5Kg: Double): Double = p2o5Kg * P2O5_TO_P
    fun convertK2OtoK(k2oKg: Double): Double = k2oKg * K2O_TO_K
}
