package com.bengalbytes.calpro.engine

object CalEngine {
    private val globalVariables = mutableMapOf<String, CalValue>()

    fun evaluate(input: String, variables: Map<String, CalValue> = emptyMap()): Result<CalValue> {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) return Result.success(CalValue.Number(java.math.BigDecimal.ZERO))
        return try {
            val scope = globalVariables.toMutableMap()
            scope.putAll(variables)

            val lexer = Lexer(trimmed)
            val tokens = lexer.tokenize()
            val parser = Parser(tokens)
            val ast = parser.parse()
            val evaluator = Evaluator(scope)
            val result = evaluator.evaluate(ast)

            // Save variables if assignment or update last result '_'
            if (ast is ExpressionNode.AssignmentNode) {
                globalVariables[ast.varName] = result
            }
            globalVariables["_"] = result

            Result.success(result)
        } catch (e: CalError) {
            Result.failure(e)
        } catch (e: Exception) {
            Result.failure(CalError.ParseError(e.message ?: "Invalid expression"))
        }
    }

    fun evaluateOrNull(input: String): String? {
        val res = evaluate(input)
        return if (res.isSuccess) {
            res.getOrNull()?.formatDisplay()
        } else {
            null
        }
    }

    fun clearVariables() {
        globalVariables.clear()
    }
}
