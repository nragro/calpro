package com.bengalbytes.calpro.agro

import org.junit.Assert.assertEquals
import org.junit.Test
import java.math.BigDecimal
import java.time.LocalDate

class FarmMathTest {

    @Test
    fun testFieldAreaSquareIsOneHectare() {
        val d = 100.0 / 111_195.0 // degrees of latitude per 100 m
        val square = listOf(
            LatLng(0.0, 0.0),
            LatLng(d, 0.0),
            LatLng(d, d),
            LatLng(0.0, d)
        )
        assertEquals(1.0, FieldArea.hectares(square), 0.01)
    }

    @Test
    fun testSeedRateWorkedExample() {
        val kg = SeedRate.kgPerHectare(SeedInput(25.0, 350.0, 0.90, 0.98))
        assertEquals(99.2, kg, 0.05)
    }

    @Test
    fun testFertilizerBlendUreaWorkedExample() {
        val urea = Product("Urea", mapOf(Nutrient.N to 0.46))
        val kg = FertilizerBlend.productKgPerHa(100.0, urea, Nutrient.N)
        assertEquals(217.4, kg, 0.05)
    }

    @Test
    fun testSprayMixProductPerTank() {
        val perTank = SprayMix.productPerTank(2.0, 200.0, 400.0)
        assertEquals(4.0, perTank, 0.001)
    }

    @Test
    fun testWeeklyIrrigationWorkedExample() {
        val et0 = Irrigation.et0Hargreaves(20.0, 32.0, 35.0)
        assertEquals(4.99, et0, 0.02)
        val grossM3 = Irrigation.grossM3PerHa(5.0, 1.1, 7, 10.0, 0.8)
        assertEquals(356.25, grossM3, 0.01)
    }

    @Test
    fun testGrowingDegreeDaysClamped() {
        val gdd = GrowingDegreeDays.daily(5.0, 32.0, 10.0, 30.0)
        assertEquals(10.0, gdd, 1e-6)
    }

    @Test
    fun testSafeHarvestDate() {
        val applied = LocalDate.of(2027, 6, 1)
        val safe = SafeHarvest.safeDate(applied, 14)
        assertEquals(LocalDate.of(2027, 6, 15), safe)
    }

    @Test
    fun testGrossMarginCalculation() {
        val margin = FarmMoney.grossMarginPerHa(
            yieldKg = BigDecimal("10500"),
            pricePerKg = BigDecimal("0.25"),
            costsPerHa = BigDecimal("1800")
        )
        assertEquals(BigDecimal("825.00"), margin)
    }
}
