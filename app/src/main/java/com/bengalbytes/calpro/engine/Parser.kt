package com.bengalbytes.calpro.engine

class Parser(private val tokens: List<Token>) {
    private var pos = 0

    private fun peek(): Token = if (pos < tokens.size) tokens[pos] else Token.EOF
    private fun advance(): Token = if (pos < tokens.size) tokens[pos++] else Token.EOF

    fun parse(): ExpressionNode {
        val expr = parseExpression(0)
        val current = peek()
        if (current is Token.Operator && current.symbol == "=" && expr is ExpressionNode.IdentifierNode) {
            advance()
            val right = parseExpression(0)
            return ExpressionNode.AssignmentNode(expr.name, right)
        }
        return expr
    }

    private fun parseExpression(minPrecedence: Int): ExpressionNode {
        var left = parsePrefix()

        while (true) {
            val token = peek()
            if (token is Token.Keyword && token.name == "in") {
                if (minPrecedence > 1) break
                advance() // consume 'in' keyword
                val nextToken = peek()
                val unitName = when (nextToken) {
                    is Token.Identifier -> nextToken.name
                    is Token.Keyword -> nextToken.name
                    else -> null
                }
                if (unitName != null) {
                    val unitRef = UnitsRegistry.find(unitName)
                        ?: throw CalError.UnknownSymbol(unitName)
                    advance()
                    left = ExpressionNode.ConvertUnitNode(left, unitRef)
                    continue
                } else {
                    throw CalError.ParseError("Expected unit after 'in'")
                }
            }

            // Postfix factorial
            if (token is Token.Operator && token.symbol == "!") {
                if (minPrecedence > 7) break
                advance()
                left = ExpressionNode.UnaryOperationNode("!", left, isPostfix = true)
                continue
            }

            // Binary operators
            val prec = getBinaryPrecedence(token)
            if (prec <= minPrecedence) {
                if (canBeImplicitMultiplication(left, token) && minPrecedence < 5) {
                    val right = parseExpression(5)
                    left = ExpressionNode.BinaryOperationNode(left, "*", right)
                    continue
                }
                break
            }

            advance() // Consume binary operator token
            val opSymbol = when (token) {
                is Token.Operator -> token.symbol
                is Token.Keyword -> token.name
                else -> "*"
            }

            val nextMinPrec = if (opSymbol == "^") prec else prec + 1
            val right = parseExpression(nextMinPrec)
            left = ExpressionNode.BinaryOperationNode(left, opSymbol, right)
        }

        return left
    }

    private fun canBeImplicitMultiplication(left: ExpressionNode, nextToken: Token): Boolean {
        if (left is ExpressionNode.QuantityNode) return false
        return when (nextToken) {
            is Token.NumberToken -> true
            is Token.Identifier -> true
            is Token.Operator -> nextToken.symbol == "("
            else -> false
        }
    }

    private fun parsePrefix(): ExpressionNode {
        return when (val token = advance()) {
            is Token.NumberToken -> {
                val numNode = ExpressionNode.NumberNode(token.value, token.raw)
                val next = peek()
                val unitName = when (next) {
                    is Token.Identifier -> next.name
                    is Token.Keyword -> next.name
                    else -> null
                }
                if (unitName != null) {
                    val unit = UnitsRegistry.find(unitName)
                    if (unit != null) {
                        advance() // consume unit token
                        ExpressionNode.QuantityNode(numNode, unit)
                    } else {
                        numNode
                    }
                } else {
                    numNode
                }
            }
            is Token.Identifier -> {
                val next = peek()
                if (next is Token.Operator && next.symbol == "(") {
                    advance() // consume '('
                    val arg = parseExpression(0)
                    val close = advance()
                    if (close !is Token.Operator || close.symbol != ")") {
                        throw CalError.ParseError("Expected ')' after function argument")
                    }
                    ExpressionNode.FunctionCallNode(token.name, arg)
                } else {
                    val unit = UnitsRegistry.find(token.name)
                    if (unit != null) {
                        ExpressionNode.QuantityNode(ExpressionNode.NumberNode(java.math.BigDecimal.ONE, "1"), unit)
                    } else {
                        ExpressionNode.IdentifierNode(token.name)
                    }
                }
            }
            is Token.Keyword -> {
                val unit = UnitsRegistry.find(token.name)
                if (unit != null) {
                    ExpressionNode.QuantityNode(ExpressionNode.NumberNode(java.math.BigDecimal.ONE, "1"), unit)
                } else {
                    ExpressionNode.IdentifierNode(token.name)
                }
            }
            is Token.Operator -> {
                when (token.symbol) {
                    "-", "+" -> {
                        val operand = parseExpression(6)
                        ExpressionNode.UnaryOperationNode(token.symbol, operand)
                    }
                    "(" -> {
                        val expr = parseExpression(0)
                        val closing = advance()
                        if (closing !is Token.Operator || closing.symbol != ")") {
                            throw CalError.ParseError("Expected ')'")
                        }
                        expr
                    }
                    else -> throw CalError.ParseError("Unexpected operator '${token.symbol}'")
                }
            }
            else -> throw CalError.ParseError("Unexpected token $token")
        }
    }

    private fun getBinaryPrecedence(token: Token): Int {
        return when (token) {
            is Token.Operator -> when (token.symbol) {
                "+", "-" -> 2
                "*", "×", "/", "÷", "%" -> 4
                "^" -> 6
                else -> 0
            }
            is Token.Keyword -> when (token.name) {
                "of" -> 4
                else -> 0
            }
            else -> 0
        }
    }
}
