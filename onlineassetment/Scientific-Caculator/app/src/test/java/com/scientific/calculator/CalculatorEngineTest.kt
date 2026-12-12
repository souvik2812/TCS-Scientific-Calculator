package com.scientific.calculator

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CalculatorEngineTest {

    private fun enterNumber(engine: CalculatorEngine, num: String) {
        val isNeg = num.startsWith("-")
        val digits = if (isNeg) num.substring(1) else num
        for (ch in digits) {
            engine.pressDigit(ch.toString())
        }
        if (isNeg) {
            engine.pressUnaryOp("sign")
        }
    }

    @Test
    fun operatorPrecedenceAndParentheses() {
        val e = CalculatorEngine()
        enterNumber(e, "2")
        e.pressBinaryOp("plus")
        enterNumber(e, "3")
        e.pressBinaryOp("mult")
        enterNumber(e, "4")
        e.pressCommand("enter")
        assertEquals("14", e.display)

        e.pressCommand("allclr")
        e.pressBinaryOp("open")
        enterNumber(e, "2")
        e.pressBinaryOp("plus")
        enterNumber(e, "3")
        e.pressBinaryOp("close")
        e.pressBinaryOp("mult")
        enterNumber(e, "4")
        e.pressCommand("enter")
        assertEquals("20", e.display)
    }

    @Test
    fun nestedParentheses() {
        val e = CalculatorEngine()
        e.pressBinaryOp("open")
        e.pressBinaryOp("open")
        enterNumber(e, "2")
        e.pressBinaryOp("plus")
        enterNumber(e, "3")
        e.pressBinaryOp("close")
        e.pressBinaryOp("mult")
        e.pressBinaryOp("open")
        enterNumber(e, "4")
        e.pressBinaryOp("plus")
        enterNumber(e, "1")
        e.pressBinaryOp("close")
        e.pressBinaryOp("close")
        e.pressCommand("enter")
        assertEquals("25", e.display)
    }

    @Test
    fun decimalPrecisionCleanup() {
        val e = CalculatorEngine()
        enterNumber(e, "0.1")
        e.pressBinaryOp("plus")
        enterNumber(e, "0.2")
        e.pressCommand("enter")
        assertEquals("0.3", e.display)
    }

    @Test
    fun trigExactValuesDegAndRad() {
        val e = CalculatorEngine()
        enterNumber(e, "30")
        e.pressUnaryOp("sin")
        assertEquals("0.5", e.display)
        assertEquals("sind(30)", e.history)

        e.pressCommand("allclr")
        enterNumber(e, "90")
        e.pressUnaryOp("cos")
        assertEquals("0", e.display)

        e.pressCommand("allclr")
        enterNumber(e, "90")
        e.pressUnaryOp("tan")
        assertEquals("Math Error", e.display)

        e.pressCommand("allclr")
        enterNumber(e, "0.5")
        e.pressUnaryOp("asin")
        assertEquals("30", e.display)

        e.pressCommand("allclr")
        enterNumber(e, "2")
        e.pressUnaryOp("asin")
        assertEquals("Math Error", e.display)

        e.pressCommand("allclr")
        e.setMode("rad")
        e.pressConstant("pi")
        e.pressBinaryOp("div")
        enterNumber(e, "2")
        e.pressCommand("enter")
        e.pressUnaryOp("sin")
        assertEquals("1", e.display)
    }

    @Test
    fun factorialAndGamma() {
        val e = CalculatorEngine()
        enterNumber(e, "5")
        e.pressUnaryOp("fact")
        assertEquals("120", e.display)

        e.pressCommand("allclr")
        enterNumber(e, "0.5")
        e.pressUnaryOp("fact")
        assertEquals(0.886226925, e.display.toDouble(), 1e-6)

        e.pressCommand("allclr")
        enterNumber(e, "171")
        e.pressUnaryOp("fact")
        assertEquals("Infinity", e.display)

        e.pressCommand("allclr")
        enterNumber(e, "-1")
        e.pressUnaryOp("fact")
        assertEquals("Math Error", e.display)
    }

    @Test
    fun rootsPowersLogsModPercentAndExp() {
        val e = CalculatorEngine()
        enterNumber(e, "-8")
        e.pressBinaryOp("yrootx")
        enterNumber(e, "3")
        e.pressCommand("enter")
        assertEquals("-2", e.display)

        e.pressCommand("allclr")
        enterNumber(e, "-27")
        e.pressUnaryOp("cuberoot")
        assertEquals("-3", e.display)

        e.pressCommand("allclr")
        enterNumber(e, "5")
        e.pressBinaryOp("exp")
        enterNumber(e, "3")
        e.pressCommand("enter")
        assertEquals("5000", e.display)

        e.pressCommand("allclr")
        enterNumber(e, "5")
        e.pressBinaryOp("exp")
        enterNumber(e, "2")
        e.pressUnaryOp("sign")
        e.pressCommand("enter")
        assertEquals("0.05", e.display)

        e.pressCommand("allclr")
        enterNumber(e, "8")
        e.pressBinaryOp("ylogx")
        enterNumber(e, "2")
        e.pressCommand("enter")
        assertEquals("3", e.display)

        e.pressCommand("allclr")
        enterNumber(e, "10")
        e.pressBinaryOp("mod")
        enterNumber(e, "3")
        e.pressCommand("enter")
        assertEquals("1", e.display)

        e.pressCommand("allclr")
        enterNumber(e, "200")
        e.pressBinaryOp("percent")
        enterNumber(e, "15")
        e.pressCommand("enter")
        assertEquals("30", e.display)
    }

    @Test
    fun memoryOperations() {
        val e = CalculatorEngine()
        assertFalse(e.hasMemory)
        enterNumber(e, "10")
        e.pressMemory("MS")
        assertTrue(e.hasMemory)

        enterNumber(e, "5")
        e.pressMemory("M+")
        e.pressMemory("MR")
        assertEquals("15", e.display)

        enterNumber(e, "3")
        e.pressMemory("M-")
        e.pressMemory("MR")
        assertEquals("12", e.display)

        e.pressMemory("MC")
        assertFalse(e.hasMemory)
        e.pressMemory("MR")
        assertEquals("0", e.display)
    }

    @Test
    fun backspaceAndErrorLock() {
        val e = CalculatorEngine()
        enterNumber(e, "123")
        e.pressCommand("back")
        assertEquals("12", e.display)

        e.pressCommand("allclr")
        enterNumber(e, "1")
        e.pressBinaryOp("div")
        enterNumber(e, "0")
        e.pressCommand("enter")
        assertEquals("Infinity", e.display)

        // Digits ignored until C
        e.pressDigit("5")
        assertEquals("Infinity", e.display)

        e.pressCommand("allclr")
        assertEquals("0", e.display)
    }

    @Test
    fun extraScientificAndHyperbolicFunctions() {
        val e = CalculatorEngine()
        enterNumber(e, "100")
        e.pressUnaryOp("log")
        assertEquals("2", e.display)

        e.pressCommand("allclr")
        enterNumber(e, "8")
        e.pressUnaryOp("log2")
        assertEquals("3", e.display)

        e.pressCommand("allclr")
        enterNumber(e, "4")
        e.pressUnaryOp("inv")
        assertEquals("0.25", e.display)

        e.pressCommand("allclr")
        enterNumber(e, "-5")
        e.pressUnaryOp("abs")
        assertEquals("5", e.display)

        e.pressCommand("allclr")
        enterNumber(e, "0.5")
        e.pressUnaryOp("acosh")
        assertEquals("Math Error", e.display)

        e.pressCommand("allclr")
        enterNumber(e, "1")
        e.pressUnaryOp("atanh")
        assertEquals("Infinity", e.display)
    }
}
