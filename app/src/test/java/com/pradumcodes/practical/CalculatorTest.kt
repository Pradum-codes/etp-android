package com.pradumcodes.practical

import com.pradumcodes.practical.apps.u6.Calculator
import junit.framework.TestCase.assertEquals
import org.junit.Test

class CalculatorTest {

    @Test
    fun addition_isCorrect() {
        val calculator = Calculator()

        val result = calculator.add(3,2)

        assertEquals(5, result)
    }

    @Test
    fun subtraction_isCorrect() {
        val calculator = Calculator()

        val result = calculator.sub(10, 4)

        assertEquals(6, result)
    }
}