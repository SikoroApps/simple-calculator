package com.sikoro.simplecalculator

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

/**
 * Small recursive-descent calculator. Grammar:
 * expression -> term (('+' | '-') term)*
 * term       -> unary (('*' | '/') unary)*
 * unary      -> ('+' | '-') unary | postfix
 * postfix    -> primary ('%')*
 * primary    -> NUMBER | '(' expression ')'
 */
object CalculatorEngine {
    private val context = MathContext(16, RoundingMode.HALF_UP)

    fun evaluate(source: String): String {
        val parser = Parser(source)
        val value = parser.parse()
        return value.stripTrailingZeros().toPlainString().let {
            if (it == "-0") "0" else it
        }
    }

    private class Parser(private val input: String) {
        private var position = 0

        fun parse(): BigDecimal {
            val result = expression()
            skipSpaces()
            require(position == input.length) { "Unexpected input" }
            return result
        }

        private fun expression(): BigDecimal {
            var value = term()
            while (true) {
                skipSpaces()
                value = when {
                    consume('+') -> value.add(term(), context)
                    (consume('-') || consume('−')) -> value.subtract(term(), context)
                    else -> return value
                }
            }
        }

        private fun term(): BigDecimal {
            var value = unary()
            while (true) {
                skipSpaces()
                value = when {
                    consume('*') || consume('×') -> value.multiply(unary(), context)
                    consume('/') || consume('÷') -> {
                        val divisor = unary()
                        require(divisor.compareTo(BigDecimal.ZERO) != 0) { "Cannot divide by zero" }
                        value.divide(divisor, context)
                    }
                    else -> return value
                }
            }
        }

        private fun unary(): BigDecimal {
            skipSpaces()
            return when {
                consume('+') -> unary()
                consume('-') -> unary().negate(context)
                else -> postfix()
            }
        }

        private fun postfix(): BigDecimal {
            var value = primary()
            while (true) {
                skipSpaces()
                if (consume('%')) {
                    value = value.divide(BigDecimal("100"), context)
                } else return value
            }
        }

        private fun primary(): BigDecimal {
            skipSpaces()
            if (consume('(')) {
                val value = expression()
                skipSpaces()
                require(consume(')')) { "Missing closing parenthesis" }
                return value
            }

            val start = position
            var dots = 0
            while (position < input.length) {
                val char = input[position]
                if (char.isDigit()) {
                    position++
                } else if (char == '.') {
                    dots++
                    require(dots <= 1) { "Invalid number" }
                    position++
                } else break
            }
            require(position > start) { "Number expected" }
            val token = input.substring(start, position)
            require(token != ".") { "Invalid number" }
            return token.toBigDecimal()
        }

        private fun consume(char: Char): Boolean {
            if (position < input.length && input[position] == char) {
                position++
                return true
            }
            return false
        }

        private fun skipSpaces() {
            while (position < input.length && input[position].isWhitespace()) position++
        }
    }
}
