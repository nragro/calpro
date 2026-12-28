package com.bengalbytes.calpro.engine

class SafetyBudget(
    val maxRecursionDepth: Int = 100,
    val maxSteps: Int = 1000,
    val maxExponent: Int = 10000
) {
    private var currentDepth = 0
    private var stepCount = 0

    fun enterRecursion() {
        currentDepth++
        if (currentDepth > maxRecursionDepth) {
            throw CalError.SafetyLimitExceeded("Maximum recursion depth ($maxRecursionDepth) exceeded")
        }
    }

    fun exitRecursion() {
        if (currentDepth > 0) currentDepth--
    }

    fun tickStep() {
        stepCount++
        if (stepCount > maxSteps) {
            throw CalError.SafetyLimitExceeded("Maximum evaluation steps ($maxSteps) exceeded")
        }
    }

    fun checkExponent(exponent: Long) {
        if (Math.abs(exponent) > maxExponent) {
            throw CalError.SafetyLimitExceeded("Exponent $exponent exceeds maximum limit of $maxExponent")
        }
    }
}
