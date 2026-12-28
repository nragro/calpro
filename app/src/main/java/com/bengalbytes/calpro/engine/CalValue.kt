package com.bengalbytes.calpro.engine

import java.math.BigDecimal
import java.math.BigInteger
import java.math.MathContext
import java.math.RoundingMode
import java.time.LocalDate
import java.time.format.DateTimeFormatter

sealed interface CalValue {
    data class Number(val value: BigDecimal, val fraction: Rational? = null) : CalValue {
        override fun formatDisplay(): String {
            return value.stripTrailingZeros().toPlainString()
        }

        fun formatAsFraction(): String {
            return if (fraction != null && fraction.denominator != BigInteger.ONE) {
                "${fraction.numerator}/${fraction.denominator}"
            } else {
                formatDisplay()
            }
        }
    }

    data class Quantity(val value: BigDecimal, val unit: UnitRef) : CalValue {
        override fun formatDisplay(): String {
            val numStr = value.stripTrailingZeros().toPlainString()
            return "$numStr ${unit.symbol}"
        }
    }

    data class Money(
        val amount: BigDecimal,
        val currency: String = "USD",
        val rateDate: String? = null
    ) : CalValue {
        override fun formatDisplay(): String {
            val numStr = amount.setScale(2, RoundingMode.HALF_UP).toPlainString()
            return "$currency $numStr"
        }
    }

    data class DateValue(val date: LocalDate) : CalValue {
        override fun formatDisplay(): String {
            return date.format(DateTimeFormatter.ofPattern("d MMM yyyy"))
        }
    }

    fun formatDisplay(): String
}

data class Rational(val numerator: BigInteger, val denominator: BigInteger) {
    init {
        require(denominator != BigInteger.ZERO) { "Denominator cannot be zero" }
    }

    fun add(other: Rational): Rational {
        val num = numerator * other.denominator + other.numerator * denominator
        val den = denominator * other.denominator
        return create(num, den)
    }

    fun subtract(other: Rational): Rational {
        val num = numerator * other.denominator - other.numerator * denominator
        val den = denominator * other.denominator
        return create(num, den)
    }

    fun multiply(other: Rational): Rational {
        return create(numerator * other.numerator, denominator * other.numerator)
    }

    fun divide(other: Rational): Rational {
        return create(numerator * other.denominator, denominator * other.numerator)
    }

    fun toBigDecimal(mc: MathContext = MathContext.DECIMAL128): BigDecimal {
        return BigDecimal(numerator).divide(BigDecimal(denominator), mc)
    }

    companion object {
        fun create(num: BigInteger, den: BigInteger): Rational {
            val gcd = num.gcd(den)
            var n = num / gcd
            var d = den / gcd
            if (d < BigInteger.ZERO) {
                n = -n
                d = -d
            }
            return Rational(n, d)
        }

        fun fromLong(value: Long): Rational = Rational(BigInteger.valueOf(value), BigInteger.ONE)
    }
}
