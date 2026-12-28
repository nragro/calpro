package com.bengalbytes.calpro.engine

import java.math.BigDecimal

sealed interface ExpressionNode {
    data class NumberNode(val value: BigDecimal, val raw: String) : ExpressionNode
    data class IdentifierNode(val name: String) : ExpressionNode
    data class QuantityNode(val valueNode: ExpressionNode, val unit: UnitRef) : ExpressionNode
    data class BinaryOperationNode(val left: ExpressionNode, val op: String, val right: ExpressionNode) : ExpressionNode
    data class UnaryOperationNode(val op: String, val operand: ExpressionNode, val isPostfix: Boolean = false) : ExpressionNode
    data class FunctionCallNode(val name: String, val arguments: List<ExpressionNode>) : ExpressionNode
    data class AssignmentNode(val varName: String, val expression: ExpressionNode) : ExpressionNode
    data class ConvertUnitNode(val expression: ExpressionNode, val targetUnit: UnitRef) : ExpressionNode
}
