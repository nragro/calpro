package com.bengalbytes.calpro.engine

object CalEngine {
    private val globalVariables = mutableMapOf<String, CalValue>()

    /**
     * Evaluate [input]. When [commitVariables] is true (the default) assignments
     * and the "_" last-answer are stored. Live previews pass false so typing
     * "x = 5" does not save x before the user presses "=".
     */
    fun evaluate(
        input: String,
        variables: Map<String, CalValue> = emptyMap(),
        commitVariables: Boolean = true
    ): Result<CalValue> {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) return Result.success(CalValue.Number(java.math.BigDecimal.ZERO))
        return try {
            val scope = synchronized(globalVariables) { globalVariables.toMutableMap() }
            scope.putAll(variables)

            val lexer = Lexer(trimmed)
            val tokens = lexer.tokenize()
            val parser = Parser(tokens)
            val ast = parser.parse()
            val evaluator = Evaluator(scope)
            val result = evaluator.evaluate(ast)

            if (commitVariables) {
                synchronized(globalVariables) {
                    if (ast is ExpressionNode.AssignmentNode) {
                        globalVariables[ast.varName] = result
                    }
                    globalVariables["_"] = result
                }
            }

            Result.success(result)
        } catch (e: CalError) {
            Result.failure(e)
        } catch (e: Exception) {
            Result.failure(CalError.ParseError(e.message ?: "Invalid expression"))
        }
    }

    /**
     * Evaluate and format, committing variables (used by "="). Kept behaviourally
     * identical to the original engine so assignments survive between calls.
     */
    fun evaluateOrNull(input: String): String? {
        val res = evaluate(input)
        return if (res.isSuccess) res.getOrNull()?.formatDisplay() else null
    }

    /**
     * Live-preview evaluation: formats the result without storing variables or
     * touching "_", so unfinished expressions never pollute the session.
     */
    fun previewOrNull(input: String): String? {
        val res = evaluate(input, commitVariables = false)
        return if (res.isSuccess) res.getOrNull()?.formatDisplay() else null
    }

    fun clearVariables() {
        synchronized(globalVariables) {
            globalVariables.clear()
        }
    }
}
