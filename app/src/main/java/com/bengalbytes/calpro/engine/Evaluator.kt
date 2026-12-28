package com.bengalbytes.calpro.engine

import java.math.BigDecimal
import java.math.BigInteger
import java.math.MathContext
import java.math.RoundingMode
import kotlin.math.*

class Evaluator(
    private val variables: MutableMap<String, CalValue> = mutableMapOf(),
    private val safetyBudget: SafetyBudget = SafetyBudget()
) {
    private val mc = MathContext.DECIMAL128

    init {
        // Standard mathematical constants
        variables["pi"] = CalValue.Number(BigDecimal(Math.PI.toString()))
        variables["e"] = CalValue.Number(BigDecimal(Math.E.toString()))
    }

    fun evaluate(node: ExpressionNode): CalValue {
        safetyBudget.enterRecursion()
        try {
            safetyBudget.tickStep()
            return when (node) {
                is ExpressionNode.NumberNode -> {
                    CalValue.Number(node.value, rationalFor(node.raw))
                }

                is ExpressionNode.QuantityNode -> {
                    val numVal = evaluate(node.valueNode)
                    when (numVal) {
                        is CalValue.Number -> CalValue.Quantity(numVal.value, node.unit)
                        is CalValue.Quantity -> {
                            val converted = numVal.unit.convertTo(node.unit, numVal.value, mc)
                            CalValue.Quantity(converted, node.unit)
                        }
                        else -> throw CalError.ParseError("Invalid quantity value")
                    }
                }

                is ExpressionNode.IdentifierNode -> {
                    variables[node.name] ?: variables[node.name.lowercase()]
                    ?: throw CalError.UnknownSymbol(node.name)
                }

                is ExpressionNode.AssignmentNode -> {
                    val valRes = evaluate(node.expression)
                    variables[node.varName] = valRes
                    valRes
                }

                is ExpressionNode.ConvertUnitNode -> {
                    val sourceVal = evaluate(node.expression)
                    if (sourceVal !is CalValue.Quantity) {
                        throw CalError.InvalidConversion(sourceVal.formatDisplay(), node.targetUnit.symbol)
                    }
                    if (sourceVal.unit.dimension != node.targetUnit.dimension) {
                        throw CalError.DimensionMismatch(
                            sourceVal.unit.symbol,
                            node.targetUnit.symbol,
                            sourceVal.unit.dimension.name,
                            node.targetUnit.dimension.name
                        )
                    }
                    val converted = sourceVal.unit.convertTo(node.targetUnit, sourceVal.value, mc)
                    CalValue.Quantity(converted, node.targetUnit)
                }

                is ExpressionNode.UnaryOperationNode -> evaluateUnary(node)
                is ExpressionNode.BinaryOperationNode -> evaluateBinary(node)
                is ExpressionNode.FunctionCallNode -> evaluateFunction(node)
            }
        } finally {
            safetyBudget.exitRecursion()
        }
    }

    /** Exact rational for a decimal literal, e.g. "0.375" -> 3/8, ".5" -> 1/2. */
    private fun rationalFor(raw: String): Rational? {
        return try {
            val cleaned = raw.replace(",", "")
            val parts = cleaned.split(".")
            if (parts.size == 1) {
                Rational.create(BigInteger(parts[0]), BigInteger.ONE)
            } else {
                val intPartStr = parts[0].ifEmpty { "0" }
                val fracPartStr = parts[1]
                if (fracPartStr.isEmpty()) {
                    Rational.create(BigInteger(intPartStr), BigInteger.ONE)
                } else {
                    val intPart = BigInteger(intPartStr)
                    val fracPart = BigInteger(fracPartStr)
                    val den = BigInteger.TEN.pow(fracPartStr.length)
                    val num = intPart * den + (if (intPart < BigInteger.ZERO) -fracPart else fracPart)
                    Rational.create(num, den)
                }
            }
        } catch (e: Exception) {
            null
        }
    }

    private fun evaluateUnary(node: ExpressionNode.UnaryOperationNode): CalValue {
        val valRes = evaluate(node.operand)
        if (node.isPostfix && node.op == "!") {
            if (valRes !is CalValue.Number) throw CalError.ParseError("Factorial requires number")
            if (valRes.value.compareTo(BigDecimal.ZERO) < 0) {
                throw CalError.ParseError("Factorial requires non-negative integer")
            }
            val n = try {
                valRes.value.toLong()
            } catch (e: Exception) {
                throw CalError.SafetyLimitExceeded("Factorial argument too large")
            }
            if (valRes.value.compareTo(BigDecimal(n)) != 0) {
                throw CalError.ParseError("Factorial requires non-negative integer")
            }
            if (n > 1000) {
                throw CalError.SafetyLimitExceeded("Factorial argument $n exceeds maximum of 1000")
            }
            var fact = BigInteger.ONE
            for (i in 2..n) fact = fact.multiply(BigInteger.valueOf(i))
            val resDec = BigDecimal(fact)
            val rat = Rational.create(fact, BigInteger.ONE)
            return CalValue.Number(resDec, rat)
        }

        if (node.isPostfix && node.op == "%") {
            return when (valRes) {
                is CalValue.Number -> CalValue.Number(
                    valRes.value.divide(BigDecimal("100"), mc).stripTrailingZeros()
                )
                else -> throw CalError.ParseError("Percent requires a number")
            }
        }

        return when (node.op) {
            "-" -> when (valRes) {
                is CalValue.Number -> CalValue.Number(-valRes.value, valRes.fraction?.multiply(Rational.fromLong(-1)))
                is CalValue.Quantity -> CalValue.Quantity(-valRes.value, valRes.unit)
                is CalValue.Money -> CalValue.Money(-valRes.amount, valRes.currency, valRes.rateDate)
                else -> throw CalError.ParseError("Cannot negate ${valRes::class.simpleName}")
            }
            "+" -> valRes
            else -> throw CalError.ParseError("Unknown unary operator ${node.op}")
        }
    }

    private fun evaluateBinary(node: ExpressionNode.BinaryOperationNode): CalValue {
        // Calculator-style "percent of" for addition and subtraction:
        // 200 + 10% -> 220, 200 - 10% -> 180 (what phone calculators do).
        val percentRight = node.right as? ExpressionNode.UnaryOperationNode
        val leftIsPercent = (node.left as? ExpressionNode.UnaryOperationNode)
            ?.let { it.isPostfix && it.op == "%" } == true
        if (!leftIsPercent && (node.op == "+" || node.op == "-") &&
            percentRight != null && percentRight.isPostfix && percentRight.op == "%"
        ) {
            val base = evaluate(node.left)
            val pct = evaluate(percentRight.operand)
            if (base is CalValue.Number && pct is CalValue.Number) {
                val delta = base.value.multiply(pct.value).divide(BigDecimal("100"), mc)
                val result = if (node.op == "+") base.value.add(delta) else base.value.subtract(delta)
                return CalValue.Number(result.stripTrailingZeros())
            }
        }

        val left = evaluate(node.left)
        val right = evaluate(node.right)

        if (left is CalValue.Number && right is CalValue.Number) {
            val lVal = left.value
            val rVal = right.value

            return when (node.op) {
                "+" -> {
                    val rat = if (left.fraction != null && right.fraction != null) left.fraction.add(right.fraction) else null
                    CalValue.Number(lVal + rVal, rat)
                }
                "-" -> {
                    val rat = if (left.fraction != null && right.fraction != null) left.fraction.subtract(right.fraction) else null
                    CalValue.Number(lVal - rVal, rat)
                }
                "*", "×" -> {
                    val rat = if (left.fraction != null && right.fraction != null) left.fraction.multiply(right.fraction) else null
                    CalValue.Number((lVal * rVal).stripTrailingZeros(), rat)
                }
                "/", "÷" -> {
                    if (rVal.compareTo(BigDecimal.ZERO) == 0) throw CalError.DivisionByZero()
                    val rat = if (left.fraction != null && right.fraction != null) left.fraction.divide(right.fraction) else null
                    val divRes = try {
                        lVal.divide(rVal, mc)
                    } catch (e: ArithmeticException) {
                        lVal.divide(rVal, 20, RoundingMode.HALF_UP)
                    }
                    CalValue.Number(divRes.stripTrailingZeros(), rat)
                }
                "%" -> {
                    if (rVal.compareTo(BigDecimal.ZERO) == 0) throw CalError.DivisionByZero()
                    CalValue.Number(lVal.remainder(rVal, mc))
                }
                "of" -> {
                    // "15% of 200" — the % already divided by 100, so "of" multiplies.
                    CalValue.Number((lVal * rVal).stripTrailingZeros())
                }
                "^" -> {
                    CalValue.Number(power(lVal, rVal).stripTrailingZeros())
                }
                else -> throw CalError.ParseError("Unknown binary operator ${node.op}")
            }
        }

        // Quantities handling with Dimension Check
        if (left is CalValue.Quantity && right is CalValue.Quantity) {
            if (left.unit.dimension != right.unit.dimension) {
                throw CalError.DimensionMismatch(
                    left.unit.symbol, right.unit.symbol,
                    left.unit.dimension.name, right.unit.dimension.name
                )
            }
            val convertedRight = right.unit.convertTo(left.unit, right.value, mc)
            return when (node.op) {
                "+" -> CalValue.Quantity(left.value + convertedRight, left.unit)
                "-" -> CalValue.Quantity(left.value - convertedRight, left.unit)
                "/", "÷" -> {
                    if (convertedRight.compareTo(BigDecimal.ZERO) == 0) throw CalError.DivisionByZero()
                    CalValue.Number(left.value.divide(convertedRight, mc))
                }
                else -> throw CalError.ParseError("Operator ${node.op} not supported between quantities")
            }
        }

        // Quantity + Number or Quantity * Number
        if (left is CalValue.Quantity && right is CalValue.Number) {
            return when (node.op) {
                "*", "×" -> CalValue.Quantity(left.value * right.value, left.unit)
                "/", "÷" -> {
                    if (right.value.compareTo(BigDecimal.ZERO) == 0) throw CalError.DivisionByZero()
                    CalValue.Quantity(left.value.divide(right.value, mc), left.unit)
                }
                else -> throw CalError.ParseError("Cannot perform ${node.op} on Quantity and Number")
            }
        }

        if (left is CalValue.Number && right is CalValue.Quantity) {
            return when (node.op) {
                "*", "×" -> CalValue.Quantity(left.value * right.value, right.unit)
                else -> throw CalError.ParseError("Cannot perform ${node.op} on Number and Quantity")
            }
        }

        // Money arithmetic
        if (left is CalValue.Money && right is CalValue.Money) {
            if (left.currency != right.currency) {
                throw CalError.ParseError("Currency mismatch ${left.currency} and ${right.currency}. Use Travel Price tool.")
            }
            return when (node.op) {
                "+" -> CalValue.Money(left.amount + right.amount, left.currency, left.rateDate)
                "-" -> CalValue.Money(left.amount - right.amount, left.currency, left.rateDate)
                else -> throw CalError.ParseError("Operator ${node.op} not supported between money values")
            }
        }

        if (left is CalValue.Money && right is CalValue.Number) {
            return when (node.op) {
                "*", "×" -> CalValue.Money(left.amount * right.value, left.currency, left.rateDate)
                "/", "÷" -> {
                    if (right.value.compareTo(BigDecimal.ZERO) == 0) throw CalError.DivisionByZero()
                    CalValue.Money(left.amount.divide(right.value, mc), left.currency, left.rateDate)
                }
                else -> throw CalError.ParseError("Invalid operation ${node.op} on Money")
            }
        }

        throw CalError.ParseError("Incompatible types for operator ${node.op}")
    }

    /** Integer exponents stay exact via BigDecimal; fractional ones use Double math. */
    private fun power(base: BigDecimal, exponent: BigDecimal): BigDecimal {
        val isInteger = exponent.stripTrailingZeros().scale() <= 0
        if (isInteger) {
            val expLong = try {
                exponent.toLong()
            } catch (e: Exception) {
                throw CalError.SafetyLimitExceeded("Exponent too large")
            }
            safetyBudget.checkExponent(expLong)
            return base.pow(expLong.toInt(), mc)
        }
        if (base.compareTo(BigDecimal.ZERO) < 0) {
            throw CalError.ParseError("Fractional power of a negative number is not real")
        }
        if (base.compareTo(BigDecimal.ZERO) == 0 && exponent.compareTo(BigDecimal.ZERO) < 0) {
            throw CalError.DivisionByZero()
        }
        val result = base.toDouble().pow(exponent.toDouble())
        if (result.isNaN() || result.isInfinite()) {
            throw CalError.ParseError("Power result is not a finite number")
        }
        return BigDecimal(result.toString(), mc)
    }

    private fun evaluateFunction(node: ExpressionNode.FunctionCallNode): CalValue {
        val name = node.name.lowercase()
        // Variadic helpers first (they accept any count >= 1).
        if (name == "min" || name == "max") {
            if (node.arguments.isEmpty()) {
                throw CalError.ParseError("Function '$name' needs at least one argument")
            }
            val values = node.arguments.map { arg ->
                val v = evaluate(arg)
                if (v !is CalValue.Number) {
                    throw CalError.ParseError("Function '$name' requires numeric arguments")
                }
                v.value
            }
            val picked = if (name == "min") values.minOrNull()!! else values.maxOrNull()!!
            return CalValue.Number(picked.stripTrailingZeros())
        }

        if (name == "pow") {
            if (node.arguments.size != 2) {
                throw CalError.ParseError("Function 'pow' needs exactly 2 arguments")
            }
            val base = numericArg(node.arguments[0], name)
            val exp = numericArg(node.arguments[1], name)
            return CalValue.Number(power(base, exp).stripTrailingZeros())
        }

        if (node.arguments.size != 1) {
            throw CalError.ParseError("Function '${node.name}' needs exactly one argument")
        }
        val argVal = evaluate(node.arguments[0])
        if (argVal !is CalValue.Number) {
            throw CalError.ParseError("Function '${node.name}' requires a numeric argument")
        }
        val v = argVal.value.toDouble()
        val resDouble = when (name) {
            "sin" -> sin(v)
            "cos" -> cos(v)
            "tan" -> tan(v)
            "asin" -> {
                if (v < -1.0 || v > 1.0) throw CalError.ParseError("asin requires a value between -1 and 1")
                asin(v)
            }
            "acos" -> {
                if (v < -1.0 || v > 1.0) throw CalError.ParseError("acos requires a value between -1 and 1")
                acos(v)
            }
            "atan" -> atan(v)
            "sqrt" -> {
                if (v < 0) throw CalError.ParseError("sqrt requires non-negative value")
                sqrt(v)
            }
            "cbrt" -> cbrt(v)
            "ln" -> {
                if (v <= 0) throw CalError.ParseError("ln requires positive value")
                ln(v)
            }
            "log" -> {
                if (v <= 0) throw CalError.ParseError("log requires positive value")
                log10(v)
            }
            "log2" -> {
                if (v <= 0) throw CalError.ParseError("log2 requires positive value")
                log2(v)
            }
            "exp" -> exp(v)
            "abs" -> abs(v)
            "floor" -> floor(v)
            "ceil" -> ceil(v)
            "round" -> round(v)
            "deg" -> v * 180.0 / PI
            "rad" -> v * PI / 180.0
            else -> throw CalError.UnknownSymbol(node.name)
        }
        if (resDouble.isNaN() || resDouble.isInfinite()) {
            throw CalError.ParseError("Function '${node.name}' did not produce a finite number")
        }
        val resDec = BigDecimal(resDouble.toString(), mc)
        return CalValue.Number(resDec.stripTrailingZeros())
    }

    private fun numericArg(node: ExpressionNode, functionName: String): BigDecimal {
        val v = evaluate(node)
        if (v !is CalValue.Number) {
            throw CalError.ParseError("Function '$functionName' requires numeric arguments")
        }
        return v.value
    }
}
