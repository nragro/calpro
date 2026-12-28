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
                    val rational = try {
                        val parts = node.raw.split(".")
                        if (parts.size == 1) {
                            Rational.fromLong(node.raw.toLong())
                        } else {
                            val intPart = BigInteger(parts[0])
                            val fracPart = BigInteger(parts[1])
                            val den = BigInteger.TEN.pow(parts[1].length)
                            val num = intPart * den + (if (intPart < BigInteger.ZERO) -fracPart else fracPart)
                            Rational.create(num, den)
                        }
                    } catch (e: Exception) {
                        null
                    }
                    CalValue.Number(node.value, rational)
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

    private fun evaluateUnary(node: ExpressionNode.UnaryOperationNode): CalValue {
        val valRes = evaluate(node.operand)
        if (node.isPostfix && node.op == "!") {
            if (valRes !is CalValue.Number) throw CalError.ParseError("Factorial requires number")
            val n = valRes.value.toLong()
            if (n < 0 || valRes.value != BigDecimal(n)) {
                throw CalError.ParseError("Factorial requires non-negative integer")
            }
            var fact = BigInteger.ONE
            for (i in 2..n) fact = fact.multiply(BigInteger.valueOf(i))
            val resDec = BigDecimal(fact)
            val rat = Rational.create(fact, BigInteger.ONE)
            return CalValue.Number(resDec, rat)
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
                    if (rVal == BigDecimal.ZERO) throw CalError.DivisionByZero()
                    val rat = if (left.fraction != null && right.fraction != null) left.fraction.divide(right.fraction) else null
                    val divRes = try {
                        lVal.divide(rVal, mc)
                    } catch (e: ArithmeticException) {
                        lVal.divide(rVal, 20, RoundingMode.HALF_UP)
                    }
                    CalValue.Number(divRes.stripTrailingZeros(), rat)
                }
                "%" -> {
                    if (rVal == BigDecimal.ZERO) throw CalError.DivisionByZero()
                    CalValue.Number(lVal.remainder(rVal, mc))
                }
                "of" -> {
                    // "15% of 200" => 0.15 * 200
                    val perc = lVal.divide(BigDecimal("100"), mc)
                    CalValue.Number((perc * rVal).stripTrailingZeros())
                }
                "^" -> {
                    val exp = rVal.toLong()
                    safetyBudget.checkExponent(exp)
                    val powRes = lVal.pow(exp.toInt(), mc)
                    CalValue.Number(powRes.stripTrailingZeros())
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
                    if (convertedRight == BigDecimal.ZERO) throw CalError.DivisionByZero()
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
                    if (right.value == BigDecimal.ZERO) throw CalError.DivisionByZero()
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
                    if (right.value == BigDecimal.ZERO) throw CalError.DivisionByZero()
                    CalValue.Money(left.amount.divide(right.value, mc), left.currency, left.rateDate)
                }
                else -> throw CalError.ParseError("Invalid operation ${node.op} on Money")
            }
        }

        throw CalError.ParseError("Incompatible types for operator ${node.op}")
    }

    private fun evaluateFunction(node: ExpressionNode.FunctionCallNode): CalValue {
        val argVal = evaluate(node.argument)
        if (argVal !is CalValue.Number) {
            throw CalError.ParseError("Function '${node.name}' requires a numeric argument")
        }
        val v = argVal.value.toDouble()
        val resDouble = when (node.name.lowercase()) {
            "sin" -> sin(v)
            "cos" -> cos(v)
            "tan" -> tan(v)
            "sqrt" -> {
                if (v < 0) throw CalError.ParseError("sqrt requires non-negative value")
                sqrt(v)
            }
            "ln" -> {
                if (v <= 0) throw CalError.ParseError("ln requires positive value")
                ln(v)
            }
            "log" -> {
                if (v <= 0) throw CalError.ParseError("log requires positive value")
                log10(v)
            }
            "abs" -> abs(v)
            else -> throw CalError.UnknownSymbol(node.name)
        }
        val resDec = BigDecimal(resDouble.toString(), mc)
        return CalValue.Number(resDec.stripTrailingZeros())
    }
}
