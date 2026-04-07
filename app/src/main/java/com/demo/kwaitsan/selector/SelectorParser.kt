package com.demo.kwaitsan.selector

class SelectorParser(private val source: String) {
    private var pos = 0

    fun parse(): SelectorExpression {
        skipWhitespace()
        val expr = parseExpression()
        return expr
    }

    private fun parseExpression(): SelectorExpression {
        var left = parseAttribute()
        while (pos < source.length) {
            skipWhitespace()
            if (pos >= source.length) break

            val combinator = when {
                pos < source.length && source[pos] == '>' -> {
                    pos++
                    SelectorExpression.CombinatorType.CHILD
                }
                pos < source.length && source[pos] == '<' -> {
                    pos++
                    SelectorExpression.CombinatorType.PARENT
                }
                pos < source.length && source[pos] == '-' -> {
                    pos++
                    SelectorExpression.CombinatorType.BROTHER
                }
                pos < source.length && source[pos] == '+' -> {
                    pos++
                    SelectorExpression.CombinatorType.BEFORE_BROTHER
                }
                else -> null
            }

            if (combinator != null) {
                skipWhitespace()
                val right = parseAttribute()
                left = SelectorExpression.Combinator(left, combinator, right)
            } else {
                break
            }
        }
        return left
    }

    private fun parseAttribute(): SelectorExpression {
        skipWhitespace()
        if (pos >= source.length) return SelectorExpression.Attribute("", "=", "")

        if (source[pos] == '[') {
            pos++
            skipWhitespace()
            val key = parseKey()
            skipWhitespace()
            val operator = parseOperator()
            skipWhitespace()
            val value = parseValue()
            skipWhitespace()
            if (pos < source.length && source[pos] == ']') pos++
            return SelectorExpression.Attribute(key, operator, value)
        }

        val key = parseKey()
        return SelectorExpression.Attribute(key, "=", "")
    }

    private fun parseKey(): String {
        val start = pos
        while (pos < source.length && source[pos] !in charArrayOf('[', ']', '>', '<', '-', '+', '=', ' ', '\t', '\n')) {
            pos++
        }
        return source.substring(start, pos)
    }

    private fun parseOperator(): String {
        if (pos >= source.length) return "="
        return when {
            pos + 1 < source.length && source.substring(pos, pos + 2) in listOf("^=", "$=", "*=", "!=") -> {
                val op = source.substring(pos, pos + 2)
                pos += 2
                op
            }
            source[pos] == '=' -> {
                pos++
                "="
            }
            else -> "="
        }
    }

    private fun parseValue(): String {
        if (pos >= source.length) return ""
        if (source[pos] == '"') {
            pos++
            val start = pos
            while (pos < source.length && source[pos] != '"') {
                if (source[pos] == '\\') pos++
                pos++
            }
            val value = source.substring(start, pos)
            if (pos < source.length && source[pos] == '"') pos++
            return value.replace("\\\"", "\"").replace("\\\\", "\\")
        }
        val start = pos
        while (pos < source.length && source[pos] !in charArrayOf('[', ']', '>', '<', '-', '+', ' ', '\t', '\n')) {
            pos++
        }
        return source.substring(start, pos)
    }

    private fun skipWhitespace() {
        while (pos < source.length && source[pos] in charArrayOf(' ', '\t', '\n', '\r')) {
            pos++
        }
    }
}

fun parseSelector(source: String): SelectorExpression {
    return SelectorParser(source).parse()
}
