package com.bengalbytes.calpro.engine

import org.junit.Assert.*
import org.junit.Test

class CalEngineImprovementsTest {

    @Test
    fun testPostfixPercent() {
        assertEquals("0.5", CalEngine.evaluateOrNull("50%"))
        assertEquals("30", CalEngine.evaluateOrNull("15% of 200"))
        assertEquals("20", CalEngine.evaluateOrNull("200 * 10%"))
    }

    @Test
    fun testPercentOfForPlusAndMinus() {
        // Phone-calculator behaviour: percent applies to the left operand.
        assertEquals("220", CalEngine.evaluateOrNull("200 + 10%"))
        assertEquals("180", CalEngine.evaluateOrNull("200 - 10%"))
        assertEquals("80", CalEngine.evaluateOrNull("100 - 20%"))
        // Two plain percents still add as numbers.
        assertEquals("0.1", CalEngine.evaluateOrNull("5% + 5%"))
        assertEquals("0.5", CalEngine.evaluateOrNull("100% - 50%"))
        // A percent after an operator without a left base is just "divide by 100".
        assertEquals("-9.5", CalEngine.evaluateOrNull("50% - 10"))
    }

    @Test
    fun testModuloStillWorks() {
        assertEquals("1", CalEngine.evaluateOrNull("10 % 3"))
        assertEquals("1", CalEngine.evaluateOrNull("10 mod 3"))
    }

    @Test
    fun testScientificNotation() {
        assertEquals("1500", CalEngine.evaluateOrNull("1.5e3"))
        assertEquals("0.0002", CalEngine.evaluateOrNull("2E-4"))
        // "2e" is 2 * e, not a broken exponent.
        val twoE = CalEngine.evaluateOrNull("2e")
        assertNotNull(twoE)
        assertTrue(twoE!!.startsWith("5.436"))
    }

    @Test
    fun testFractionalPower() {
        assertEquals("2", CalEngine.evaluateOrNull("4 ^ 0.5"))
        assertEquals("3", CalEngine.evaluateOrNull("27 ^ (1/3)"))
        assertEquals("4", CalEngine.evaluateOrNull("pow(2, 2)"))
    }

    @Test
    fun testFactorialEdgeCases() {
        assertEquals("120", CalEngine.evaluateOrNull("5.0!"))
        assertEquals("1", CalEngine.evaluateOrNull("0!"))
        assertTrue(CalEngine.evaluate("2000!").isFailure)
        assertTrue(CalEngine.evaluate("(-3)!").isFailure)
    }

    @Test
    fun testNewFunctions() {
        assertEquals("2", CalEngine.evaluateOrNull("min(5, 2, 8)"))
        assertEquals("8", CalEngine.evaluateOrNull("max(5, 2, 8)"))
        assertEquals("3", CalEngine.evaluateOrNull("floor(3.7)"))
        assertEquals("4", CalEngine.evaluateOrNull("ceil(3.2)"))
        assertEquals("3", CalEngine.evaluateOrNull("round(2.6)"))
    }

    @Test
    fun testThousandSeparatorAndTrailingGarbage() {
        assertEquals("1002", CalEngine.evaluateOrNull("1,000 + 2"))
        assertTrue(CalEngine.evaluate("2 + 3 )").isFailure)
        assertTrue(CalEngine.evaluate("2 + @").isFailure)
    }

    @Test
    fun testRepeatingDecimalDisplayIsRounded() {
        assertEquals("0.333333333333", CalEngine.evaluateOrNull("1/3"))
    }

    @Test
    fun testBangladeshLandUnits() {
        // 1 bigha = 20 katha, 1 katha = 1.653 decimals (Dhaka standard).
        assertEquals("20 katha", CalEngine.evaluateOrNull("1 bigha in katha"))
        val decimals = CalEngine.evaluateOrNull("1 bigha in decimal")
        assertNotNull(decimals)
        assertTrue(decimals!!.startsWith("33.05"))
        val sqft = CalEngine.evaluateOrNull("1 decimal in sqft")
        assertNotNull(sqft)
        assertTrue(sqft!!.startsWith("435.6"))
    }

    @Test
    fun testSpeedAliases() {
        assertEquals("36 kmh", CalEngine.evaluateOrNull("10 mps in kmh"))
    }

    @Test
    fun testLivePreviewDoesNotCommitVariables() {
        CalEngine.clearVariables()
        // Preview must not store the assignment...
        CalEngine.previewOrNull("y = 99")
        assertTrue(CalEngine.evaluate("y", commitVariables = false).isFailure)
        // ...while committed evaluation does.
        CalEngine.evaluate("y = 99")
        assertEquals("99", CalEngine.evaluateOrNull("y"))
        CalEngine.clearVariables()
    }
}
