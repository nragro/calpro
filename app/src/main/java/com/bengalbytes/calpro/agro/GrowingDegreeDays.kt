package com.bengalbytes.calpro.agro

object GrowingDegreeDays {
    /** One day of growing degree days. Clamps daily extremes to [baseC, upperC]. */
    fun daily(tMinC: Double, tMaxC: Double, baseC: Double, upperC: Double): Double {
        require(upperC > baseC) { "Upper temperature limit must be greater than base" }
        val lo = tMinC.coerceIn(baseC, upperC)
        val hi = tMaxC.coerceIn(baseC, upperC)
        return ((lo + hi) / 2.0 - baseC).coerceAtLeast(0.0)
    }

    /** Cumulative season total GDD. */
    fun total(days: List<Pair<Double, Double>>, baseC: Double, upperC: Double): Double =
        days.sumOf { (tMin, tMax) -> daily(tMin, tMax, baseC, upperC) }
}
