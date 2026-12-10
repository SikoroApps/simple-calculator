package com.sikoro.simplecalculator

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class CalculatorEngineTest {
    @Test fun additionAndSubtraction() {
        assertEquals("5", CalculatorEngine.evaluate("2+3"))
        assertEquals("6", CalculatorEngine.evaluate("10-4"))
    }

    @Test fun multiplicationAndDivision() {
        assertEquals("42", CalculatorEngine.evaluate("6*7"))
        assertEquals("4", CalculatorEngine.evaluate("20/5"))
    }

    @Test fun operatorPrecedence() {
        assertEquals("14", CalculatorEngine.evaluate("2+3*4"))
        assertEquals("20", CalculatorEngine.evaluate("(2+3)*4"))
    }

    @Test fun decimalsAndUnarySigns() {
        assertEquals("3.75", CalculatorEngine.evaluate("1.5+2.25"))
        assertEquals("-6", CalculatorEngine.evaluate("-2*3"))
    }

    @Test fun percentageIsPostfix() {
        assertEquals("0.25", CalculatorEngine.evaluate("25%"))
        assertEquals("50", CalculatorEngine.evaluate("200*25%"))
    }

    @Test fun divisionByZeroIsRejected() {
        assertThrows(IllegalArgumentException::class.java) {
            CalculatorEngine.evaluate("9/0")
        }
    }

    @Test fun malformedInputIsRejected() {
        assertThrows(IllegalArgumentException::class.java) {
            CalculatorEngine.evaluate("2+")
        }
    }
}
