package com.demo.kwaitsan.selector

sealed class SelectorExpression {
    data class Attribute(
        val key: String,
        val operator: String,
        val value: String
    ) : SelectorExpression()

    data class Combinator(
        val left: SelectorExpression,
        val type: CombinatorType,
        val right: SelectorExpression
    ) : SelectorExpression()

    enum class CombinatorType {
        DESCENDANT,    // space
        CHILD,         // >
        PARENT,        // <
        BROTHER,       // -
        BEFORE_BROTHER // +
    }

    val fastQueryList: List<FastQuery>
        get() = collectFastQuery(this)

    val isMatchRoot: Boolean
        get() = this is Attribute && key == "matchRoot" && value == "true"

    private fun collectFastQuery(expr: SelectorExpression): List<FastQuery> {
        return when (expr) {
            is Attribute -> {
                when (expr.key) {
                    "id" -> listOf(FastQuery.Id(expr.value))
                    "vid" -> listOf(FastQuery.Vid(expr.value))
                    "text" -> listOf(FastQuery.Text(expr.value))
                    else -> emptyList()
                }
            }
            is Combinator -> collectFastQuery(expr.right)
        }
    }
}

sealed class FastQuery {
    data class Id(val value: String) : FastQuery()
    data class Vid(val value: String) : FastQuery()
    data class Text(val value: String) : FastQuery()
}
