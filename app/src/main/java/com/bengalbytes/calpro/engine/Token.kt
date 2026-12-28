package com.bengalbytes.calpro.engine

import java.math.BigDecimal

sealed interface Token {
    data class NumberToken(val value: BigDecimal, val raw: String) : Token
    data class Identifier(val name: String) : Token
    data class Operator(val symbol: String) : Token
    data class Keyword(val name: String) : Token
    object Comma : Token
    object EOF : Token
}
