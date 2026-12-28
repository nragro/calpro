package com.bengalbytes.calpro.engine

import org.junit.Assert.*
import org.junit.Test

class CalEngineTest {

    @Test
    fun testBasicArithmetic() {
        assertEquals("0.3", CalEngine.evaluateOrNull("0.1 + 0.2"))
        assertEquals("15", CalEngine.evaluateOrNull("3 * 5"))
        assertEquals("4", CalEngine.evaluateOrNull("12 / 3"))
        assertEquals("7", CalEngine.evaluateOrNull("10 - 3"))
        assertEquals("8", CalEngine.evaluateOrNull("2 ^ 3"))
        assertEquals("120", CalEngine.evaluateOrNull("5!"))
    }

    @Test
    fun testParenthesesAndPrecedence() {
        assertEquals("14", CalEngine.evaluateOrNull("2 + 3 * 4"))
        assertEquals("20", CalEngine.evaluateOrNull("(2 + 3) * 4"))
        assertEquals("18", CalEngine.evaluateOrNull("2 * (3 + 6)"))
    }

    @Test
    fun testExactFractions() {
        val res = CalEngine.evaluate("3/8 + 1/6").getOrThrow()
        assertTrue(res is CalValue.Number)
        val num = res as CalValue.Number
        assertNotNull(num.fraction)
        assertEquals("13", num.fraction?.numerator.toString())
        assertEquals("24", num.fraction?.denominator.toString())
        assertEquals("13/24", num.formatAsFraction())
    }

    @Test
    fun testUnitsAndDimensionalAnalysis() {
        assertEquals("8 km", CalEngine.evaluateOrNull("5 km + 3 km"))
        assertEquals("5000 m", CalEngine.evaluateOrNull("5 km in m"))
        assertEquals("12 in", CalEngine.evaluateOrNull("1 ft in in"))
        assertTrue(CalEngine.evaluateOrNull("1 kg in lb")?.startsWith("2.204") == true)
    }

    @Test
    fun testDimensionMismatchError() {
        val result = CalEngine.evaluate("5 kg + 3 m")
        assertTrue(result.isFailure)
        val err = result.exceptionOrNull()
        assertTrue(err is CalError.DimensionMismatch)
        assertTrue(err?.message?.contains("Can't add/combine kg") == true)
    }

    @Test
    fun testFunctions() {
        assertEquals("5", CalEngine.evaluateOrNull("sqrt(25)"))
        assertEquals("10", CalEngine.evaluateOrNull("abs(-10)"))
    }

    @Test
    fun testVariableAssignmentAndReference() {
        assertEquals("135", CalEngine.evaluateOrNull("x = 45 * 3"))
        assertEquals("270", CalEngine.evaluateOrNull("x * 2"))
    }

    @Test
    fun testGoldenSuite() {
        val cases = listOf(
            "10 + 20" to "30",
            "100 - 45" to "55",
            "6 * 7" to "42",
            "81 / 9" to "9",
            "2^10" to "1024",
            "0.5 + 0.5" to "1",
            "100 * 0.15" to "15",
            "10 kg + 5 kg" to "15 kg",
            "1000 g in kg" to "1 kg",
            "60 min in h" to "1 h"
        )
        for ((expr, expected) in cases) {
            val res = CalEngine.evaluateOrNull(expr)
            assertEquals("Failed for $expr", expected, res)
        }
    }
}
