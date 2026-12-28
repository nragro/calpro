package com.bengalbytes.calpro.engine

sealed class CalError : Exception() {
    data class DimensionMismatch(
        val unitA: String,
        val unitB: String,
        val dimA: String,
        val dimB: String
    ) : CalError() {
        override val message: String
            get() = "Can't add/combine $unitA ($dimA) and $unitB ($dimB). Did you mean to convert with 'in'?"
    }

    data class InvalidConversion(val fromUnit: String, val toUnit: String) : CalError() {
        override val message: String
            get() = "Cannot convert $fromUnit to $toUnit. Unit dimensions do not match."
    }

    data class SafetyLimitExceeded(val reason: String) : CalError() {
        override val message: String
            get() = "Calculation too large: $reason."
    }

    data class ParseError(val details: String) : CalError() {
        override val message: String
            get() = "Syntax error: $details."
    }

    data class DivisionByZero(val valName: String = "") : CalError() {
        override val message: String
            get() = "Cannot divide by zero."
    }

    data class UnknownSymbol(val name: String) : CalError() {
        override val message: String
            get() = "Unknown unit or variable '$name'."
    }
}
