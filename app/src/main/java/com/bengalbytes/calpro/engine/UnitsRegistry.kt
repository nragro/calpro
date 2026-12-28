package com.bengalbytes.calpro.engine

import java.math.BigDecimal
import java.math.MathContext

enum class Dimension {
    LENGTH, MASS, VOLUME, AREA, SPEED, TIME, TEMPERATURE, DATA_SIZE
}

data class UnitRef(
    val symbol: String,
    val name: String,
    val dimension: Dimension,
    val baseFactor: BigDecimal,
    val offset: BigDecimal = BigDecimal.ZERO
) {
    fun convertTo(target: UnitRef, value: BigDecimal, mc: MathContext = MathContext.DECIMAL128): BigDecimal {
        require(dimension == target.dimension) { "Dimension mismatch" }
        if (this == target) return value

        // Temperature linear conversion
        if (dimension == Dimension.TEMPERATURE) {
            val baseVal = (value + offset) * baseFactor
            return (baseVal / target.baseFactor) - target.offset
        }

        val baseVal = value * baseFactor
        return baseVal.divide(target.baseFactor, mc)
    }
}

object UnitsRegistry {
    private val unitsMap = mutableMapOf<String, UnitRef>()

    /** 1 km/h in m/s = 1000/3600, kept at full DECIMAL128 precision. */
    private val KPH_IN_MPS: BigDecimal =
        BigDecimal("1000").divide(BigDecimal("3600"), MathContext.DECIMAL128)

    /** 1 knot = 1852 m/h = 1852/3600 m/s. */
    private val KNOT_IN_MPS: BigDecimal =
        BigDecimal("1852").divide(BigDecimal("3600"), MathContext.DECIMAL128)

    init {
        // Length (base = meter)
        register("m", "meter", Dimension.LENGTH, BigDecimal("1"))
        register("km", "kilometer", Dimension.LENGTH, BigDecimal("1000"))
        register("cm", "centimeter", Dimension.LENGTH, BigDecimal("0.01"))
        register("mm", "millimeter", Dimension.LENGTH, BigDecimal("0.001"))
        register("mi", "mile", Dimension.LENGTH, BigDecimal("1609.344"))
        register("yd", "yard", Dimension.LENGTH, BigDecimal("0.9144"))
        register("ft", "foot", Dimension.LENGTH, BigDecimal("0.3048"))
        register("in", "inch", Dimension.LENGTH, BigDecimal("0.0254"))

        // Mass (base = kg)
        register("kg", "kilogram", Dimension.MASS, BigDecimal("1"))
        register("g", "gram", Dimension.MASS, BigDecimal("0.001"))
        register("mg", "milligram", Dimension.MASS, BigDecimal("0.000001"))
        register("lb", "pound", Dimension.MASS, BigDecimal("0.45359237"))
        register("oz", "ounce", Dimension.MASS, BigDecimal("0.028349523125"))
        register("ton", "ton", Dimension.MASS, BigDecimal("1000"))
        register("tonne", "metric ton", Dimension.MASS, BigDecimal("1000"))
        // South Asian market weights (Bangladesh standard).
        register("quintal", "quintal", Dimension.MASS, BigDecimal("100"))
        register("maund", "maund", Dimension.MASS, BigDecimal("40"))
        register("seer", "seer", Dimension.MASS, BigDecimal("1"))
        // 1 seer = 16 chatak, metric seer = 1 kg.
        register("chatak", "chatak", Dimension.MASS, BigDecimal("0.0625"))
        register("tola", "tola", Dimension.MASS, BigDecimal("0.0116638"))

        // Volume (base = liter)
        register("l", "liter", Dimension.VOLUME, BigDecimal("1"))
        register("ml", "milliliter", Dimension.VOLUME, BigDecimal("0.001"))
        register("m3", "cubic meter", Dimension.VOLUME, BigDecimal("1000"))
        register("gal", "gallon", Dimension.VOLUME, BigDecimal("3.785411784"))
        register("qt", "quart", Dimension.VOLUME, BigDecimal("0.946352946"))
        register("pt", "pint", Dimension.VOLUME, BigDecimal("0.473176473"))
        register("cup", "cup", Dimension.VOLUME, BigDecimal("0.24"))
        register("tbsp", "tablespoon", Dimension.VOLUME, BigDecimal("0.015"))
        register("tsp", "teaspoon", Dimension.VOLUME, BigDecimal("0.005"))

        // Area (base = m2)
        register("m2", "square meter", Dimension.AREA, BigDecimal("1"))
        register("km2", "square kilometer", Dimension.AREA, BigDecimal("1000000"))
        register("cm2", "square centimeter", Dimension.AREA, BigDecimal("0.0001"))
        register("ha", "hectare", Dimension.AREA, BigDecimal("10000"))
        register("acre", "acre", Dimension.AREA, BigDecimal("4046.8564224"))
        register("ft2", "square foot", Dimension.AREA, BigDecimal("0.09290304"))
        register("sqft", "square foot", Dimension.AREA, BigDecimal("0.09290304"))
        register("sqm", "square meter", Dimension.AREA, BigDecimal("1"))
        register("sqkm", "square kilometer", Dimension.AREA, BigDecimal("1000000"))
        register("sqyd", "square yard", Dimension.AREA, BigDecimal("0.83612736"))
        // Bangladesh land units on the Dhaka standard, defined exactly from 1 sq ft
        // = 0.09290304 m² (see docs/farm-guide.md):
        // 1 decimal = 435.6 sq ft, 1 katha = 720 sq ft = 16 chotak, 1 bigha = 20 katha.
        register("decimal", "decimal (shotangsho)", Dimension.AREA, BigDecimal("40.468564224"))
        register("shatak", "shatak", Dimension.AREA, BigDecimal("40.468564224"))
        register("katha", "katha", Dimension.AREA, BigDecimal("66.8901888"))
        register("bigha", "bigha", Dimension.AREA, BigDecimal("1337.803776"))
        register("chatak_area", "chotak (area)", Dimension.AREA, BigDecimal("4.1806368"))
        register("chotak", "chotak (area)", Dimension.AREA, BigDecimal("4.1806368"))

        // Speed (base = m/s)
        register("m_s", "meters per second", Dimension.SPEED, BigDecimal("1"))
        register("km_h", "kilometers per hour", Dimension.SPEED, KPH_IN_MPS)
        register("mph", "miles per hour", Dimension.SPEED, BigDecimal("0.44704"))
        register("knot", "knot", Dimension.SPEED, KNOT_IN_MPS)
        // Typing-friendly aliases without slashes.
        register("mps", "meters per second", Dimension.SPEED, BigDecimal("1"))
        register("kmh", "kilometers per hour", Dimension.SPEED, KPH_IN_MPS)
        register("kph", "kilometers per hour", Dimension.SPEED, KPH_IN_MPS)

        // Time (base = second)
        register("s", "second", Dimension.TIME, BigDecimal("1"))
        register("sec", "second", Dimension.TIME, BigDecimal("1"))
        register("min", "minute", Dimension.TIME, BigDecimal("60"))
        register("mins", "minute", Dimension.TIME, BigDecimal("60"))
        register("h", "hour", Dimension.TIME, BigDecimal("3600"))
        register("hr", "hour", Dimension.TIME, BigDecimal("3600"))
        register("hrs", "hour", Dimension.TIME, BigDecimal("3600"))
        register("day", "day", Dimension.TIME, BigDecimal("86400"))
        register("week", "week", Dimension.TIME, BigDecimal("604800"))
        register("month", "month", Dimension.TIME, BigDecimal("2592000")) // 30 days
        register("year", "year", Dimension.TIME, BigDecimal("31536000")) // 365 days

        // Temperature
        register("C", "Celsius", Dimension.TEMPERATURE, BigDecimal("1"), BigDecimal.ZERO)
        register("F", "Fahrenheit", Dimension.TEMPERATURE, BigDecimal("0.5555555555555556"), BigDecimal("-32"))
        register("K", "Kelvin", Dimension.TEMPERATURE, BigDecimal("1"), BigDecimal("-273.15"))

        // Data Size (base = Byte)
        register("B", "Byte", Dimension.DATA_SIZE, BigDecimal("1"))
        register("KB", "Kilobyte", Dimension.DATA_SIZE, BigDecimal("1024"))
        register("MB", "Megabyte", Dimension.DATA_SIZE, BigDecimal("1048576"))
        register("GB", "Gigabyte", Dimension.DATA_SIZE, BigDecimal("1073741824"))
        register("TB", "Terabyte", Dimension.DATA_SIZE, BigDecimal("1099511627776"))
    }

    private fun register(
        symbol: String,
        name: String,
        dim: Dimension,
        factor: BigDecimal,
        offset: BigDecimal = BigDecimal.ZERO
    ) {
        val ref = UnitRef(symbol, name, dim, factor, offset)
        unitsMap[symbol.lowercase()] = ref
        unitsMap[symbol] = ref
    }

    fun find(symbol: String): UnitRef? = unitsMap[symbol] ?: unitsMap[symbol.lowercase()]
    fun getAll(): Collection<UnitRef> = unitsMap.values.distinct()
}
