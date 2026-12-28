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
                // Degree symbol is decorative in "90°" — skip it so "90°" reads as 90.
                ch == '°' -> index++
                ch.isDigit() || (ch == '.' && hasDigitAfter()) -> {
                    tokens.add(readNumber())
                }
                ch == 'π' -> {
                    tokens.add(Token.Identifier("pi"))
                    index++
                }
                ch == '√' -> {
                    tokens.add(Token.Identifier("sqrt"))
                    index++
                }
                ch.isLetter() || ch == '_' -> {
                    val ident = readIdentifier()
                    when (ident.lowercase()) {
                        "in" -> tokens.add(Token.Keyword("in"))
                        "of" -> tokens.add(Token.Keyword("of"))
                        "mod" -> tokens.add(Token.Operator("%"))
                        else -> tokens.add(Token.Identifier(ident))
                    }
                }
                ch == ',' -> {
                    tokens.add(Token.Comma)
                    index++
                }
                // Normalise typographic minus / multiplication signs to ASCII.
                ch == '−' || ch == '–' || ch == '—' -> {
                    tokens.add(Token.Operator("-"))
                    index++
                }
                ch in listOf('+', '-', '*', '×', '/', '÷', '%', '^', '!', '=', '(', ')') -> {
                    tokens.add(Token.Operator(ch.toString()))
                    index++
                }
                else -> {
                    throw CalError.ParseError("Unexpected character '$ch'")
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
            } else if (c == ',' && isThousandSeparator()) {
                // "1,000" — skip the grouping comma and keep reading digits.
                index++
            } else {
                break
            }
        }
        // Scientific notation: 1.5e3, 2E-4. Only consume 'e'/'E' when it is
        // really an exponent (followed by digits, or sign + digits) so that
        // "2e" still reads as 2 * e.
        if (index < input.length && (input[index] == 'e' || input[index] == 'E') && isExponentAhead()) {
            index++ // consume e/E
            if (index < input.length && (input[index] == '+' || input[index] == '-')) {
                index++
            }
            while (index < input.length && input[index].isDigit()) {
                index++
            }
        }
        val raw = input.substring(start, index)
        val cleaned = raw.replace(",", "")
        val value = try {
            BigDecimal(cleaned)
        } catch (e: NumberFormatException) {
            throw CalError.ParseError("Invalid number '$raw'")
        }
        return Token.NumberToken(value, cleaned)
    }

    /** True when the comma at [index] groups thousands, e.g. "1,000" but not "min(1, 2)". */
    private fun isThousandSeparator(): Boolean {
        // Need exactly three digits after the comma and a non-digit (or end) after them.
        if (index + 3 >= input.length) return false
        val d1 = input[index + 1]
        val d2 = input[index + 2]
        val d3 = input[index + 3]
        if (!d1.isDigit() || !d2.isDigit() || !d3.isDigit()) return false
        val after = index + 4
        return after >= input.length || !input[after].isDigit()
    }

    private fun isExponentAhead(): Boolean {
        var j = index + 1
        if (j < input.length && (input[j] == '+' || input[j] == '-')) j++
        return j < input.length && input[j].isDigit()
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
