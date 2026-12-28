package com.bengalbytes.calpro.engine

import java.math.BigDecimal

class Lexer(private val input: String) {
    private var index = 0

    fun tokenize(): List<Token> {
        val tokens = mutableListOf<Token>()
        while (index < input.length) {
            val ch = input[index]
            when {
                ch.isWhitespace() -> index++
                ch.isDigit() || (ch == '.' && hasDigitAfter()) -> {
                    tokens.add(readNumber())
                }
                ch.isLetter() || ch == '_' -> {
                    val ident = readIdentifier()
                    when (ident.lowercase()) {
                        "in" -> tokens.add(Token.Keyword("in"))
                        "of" -> tokens.add(Token.Keyword("of"))
                        else -> tokens.add(Token.Identifier(ident))
                    }
                }
                ch in listOf('+', '-', '*', '×', '/', '÷', '%', '^', '!', '=', '(', ')') -> {
                    tokens.add(Token.Operator(ch.toString()))
                    index++
                }
                else -> {
                    index++ // Skip unknown character gracefully
                }
            }
        }
        tokens.add(Token.EOF)
        return tokens
    }

    private fun hasDigitAfter(): Boolean {
        return index + 1 < input.length && input[index + 1].isDigit()
    }

    private fun readNumber(): Token {
        val start = index
        var hasDecimal = false
        while (index < input.length) {
            val c = input[index]
            if (c.isDigit()) {
                index++
            } else if (c == '.' && !hasDecimal) {
                hasDecimal = true
                index++
            } else {
                break
            }
        }
        val raw = input.substring(start, index)
        val value = BigDecimal(raw)
        return Token.NumberToken(value, raw)
    }

    private fun readIdentifier(): String {
        val start = index
        while (index < input.length) {
            val c = input[index]
            if (c.isLetterOrDigit() || c == '_') {
                index++
            } else {
                break
            }
        }
        return input.substring(start, index)
    }
}
