package com.scientific.calculator

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.cos
import kotlin.math.cosh
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.roundToLong
import kotlin.math.sin
import kotlin.math.sinh
import kotlin.math.sqrt
import kotlin.math.tan
import kotlin.math.tanh

/**
 * Calculation and state engine ported from F:\newfolder\ScientificCalculator (oscZenoedited.js).
 * Supports operator precedence, parentheses, unary/binary scientific functions,
 * exact degree/radian trig, Lanczos gamma factorial, scientific notation (Exp), and memory.
 */
class CalculatorEngine {

    companion object {
        const val STR_NAN = "NaN"
        const val STR_INF = "Infinity"
        const val STR_MATH_ERROR = "Math Error"
        const val STR_EMPTY = "0"
        const val MAX_LENGTH = 30
    }

    private val opCodeArray = mutableListOf<Int>()
    private val stackArray = mutableListOf<Any>() // Double or "{"
    private val openArray = mutableListOf<String>()

    private var opCode = 0
    private var stackVal = 0.0
    private var boolClear = true
    private var newOpCode = 0
    private var displayString = ""
    private var trigDisplay = ""
    private var stackVal1 = 1
    private var stackVal2 = 0
    private var memory = 0.0
    private var trig = 0

    var display: String = STR_EMPTY
        private set

    var history: String = ""
        private set

    var mode: String = "deg" // "deg" or "rad"
        private set

    var hasMemory: Boolean = false
        private set

    fun setMode(newMode: String) {
        mode = if (newMode == "rad") "rad" else "deg"
    }

    private fun hasErrorState(): Boolean =
        display.contains(STR_INF) ||
            display.contains(STR_MATH_ERROR) ||
            display.contains(STR_NAN)

    private fun parseDoubleSafe(s: String): Double {
        if (s.isBlank()) return 0.0
        return s.toDoubleOrNull() ?: Double.NaN
    }

    private fun formatDouble(v: Double): String {
        if (v.isNaN()) return STR_MATH_ERROR
        if (v == Double.POSITIVE_INFINITY) return STR_INF
        if (v == Double.NEGATIVE_INFINITY) return "-$STR_INF"
        if (v == 0.0) return "0"

        val bd = BigDecimal.valueOf(v).round(MathContext(15, RoundingMode.HALF_UP)).stripTrailingZeros()
        val a = abs(v)
        return if (a >= 1e15 || (a > 0.0 && a < 1e-6)) {
            val formatted = String.format(Locale.US, "%.15g", v)
            trimExponentNumber(formatted)
        } else {
            val plain = bd.toPlainString()
            if (plain == "-0") "0" else plain
        }
    }

    private fun trimExponentNumber(s: String): String {
        val eIdx = s.indexOf('e')
        if (eIdx < 0) return s.trimEnd('0').trimEnd('.').ifEmpty { "0" }
        val mantissa = s.substring(0, eIdx).let {
            if (it.contains('.')) it.trimEnd('0').trimEnd('.') else it
        }
        val expPart = s.substring(eIdx) // e.g. e+05 or e-08
        val sign = expPart[1]
        val digits = expPart.substring(2).trimStart('0').ifEmpty { "0" }
        return "${mantissa}e$sign$digits"
    }

    private fun formatPrecision(retVal: Double, trigFlag: Int): String {
        if (retVal.isNaN()) return STR_MATH_ERROR
        if (retVal == Double.POSITIVE_INFINITY) return STR_INF
        if (retVal == Double.NEGATIVE_INFINITY) return "-$STR_INF"
        if (retVal == 0.0) return "0"

        val a = abs(retVal)
        if ((a < 1e-8 || a > 1e8) && trigFlag != 1) {
            return formatDouble(retVal)
        }
        if (a > 1e15) {
            return formatDouble(retVal)
        }

        val bdVal = BigDecimal.valueOf(retVal)
        val rounded8 = bdVal.setScale(8, RoundingMode.HALF_UP)
        val frac8 = rounded8.remainder(BigDecimal.ONE).abs()
        if (frac8.compareTo(BigDecimal("1e-12")) > 0) {
            for (i in 1 until 10) {
                val ri = bdVal.setScale(i, RoundingMode.HALF_UP).toDouble()
                val ri8 = bdVal.setScale(minOf(15, i + 8), RoundingMode.HALF_UP).toDouble()
                if (ri != 0.0 && ri8 != 0.0 && abs((ri / ri8) - 1.0) < 1e-12) {
                    val out = BigDecimal.valueOf(ri).setScale(i, RoundingMode.HALF_UP).toPlainString()
                    return if (out == "-0") "0" else out
                }
            }
            return formatDouble(retVal)
        }

        val r0 = bdVal.setScale(0, RoundingMode.HALF_UP).toDouble()
        if (r0 == 0.0) return "0"
        return BigDecimal.valueOf(r0).setScale(0, RoundingMode.HALF_UP).toPlainString()
    }

    fun pressDigit(valStr: String) {
        if (hasErrorState()) return

        if (boolClear) {
            display = STR_EMPTY
            boolClear = false
        }

        val str = display
        if (str.length > MAX_LENGTH) return

        if (valStr == "." && str.contains('.') && history.isNotEmpty()) {
            display = "0."
            history = ""
            return
        }
        if (valStr == "." && str.contains('.')) {
            return
        }

        displayCheck()
        if (str != STR_EMPTY || str.length > 1 || valStr == ".") {
            display = str + valStr
            stackVal1 = 1
        } else {
            display = valStr
            stackVal1 = 1
        }
    }

    fun pressConstant(constName: String) {
        if (hasErrorState()) return

        val retVal = when (constName) {
            "pi" -> Math.PI
            "e" -> Math.E
            else -> 0.0
        }

        displayCheck()
        stackVal1 = 1
        boolClear = true
        display = formatDouble(retVal)
    }

    fun pressBinaryOp(opId: String) {
        if (hasErrorState()) return

        when (opId) {
            "plus" -> {
                stackCheck("+")
                newOpCode = 1
                if (opCode == 10 && stackArray.isNotEmpty() && stackArray.last() == "{") {
                    opcodeChange()
                }
                operation()
                stackVal1 = 0
            }
            "minus" -> {
                stackCheck("-")
                newOpCode = 2
                if (opCode == 10 && stackArray.isNotEmpty() && stackArray.last() == "{") {
                    opcodeChange()
                }
                operation()
                stackVal1 = 0
            }
            "mult" -> {
                stackCheck("*")
                newOpCode = 3
                if (opCode == 1 || opCode == 2) {
                    opcodeChange()
                }
                if (opCode == 10) {
                    if ((opCodeArray.isNotEmpty() && opCodeArray.last() < 3) ||
                        (stackArray.isNotEmpty() && stackArray.last() == "{")
                    ) {
                        opcodeChange()
                    } else {
                        operation()
                    }
                }
                stackVal1 = 0
            }
            "div" -> {
                stackCheck("/")
                newOpCode = 4
                if (opCode < 4 && opCode != 0) {
                    opcodeChange()
                }
                if (opCode == 10) {
                    if ((opCodeArray.isNotEmpty() && opCodeArray.last() < 4) ||
                        stackVal1 == 5 ||
                        (stackArray.isNotEmpty() && stackArray.last() == "{")
                    ) {
                        opcodeChange()
                    } else {
                        operation()
                    }
                }
                stackVal1 = 0
            }
            "percent" -> {
                stackCheck("%")
                newOpCode = 11
                if (opCode < 6 && opCode != 0) {
                    opcodeChange()
                }
                if (opCode == 10) {
                    if ((opCodeArray.isNotEmpty() && opCodeArray.last() < 6) ||
                        (stackArray.isNotEmpty() && stackArray.last() == "{")
                    ) {
                        opcodeChange()
                    } else {
                        operation()
                    }
                }
                stackVal1 = 0
            }
            "exp" -> {
                stackCheck("e+0")
                newOpCode = 9
                if (opCode < 6 && opCode != 0) {
                    opcodeChange()
                }
                if (opCode == 10) {
                    if ((opCodeArray.isNotEmpty() && opCodeArray.last() < 6) ||
                        (stackArray.isNotEmpty() && stackArray.last() == "{")
                    ) {
                        opcodeChange()
                    } else {
                        operation()
                    }
                }
                stackVal1 = 1
                stackVal2 = 7
            }
            "ypowx" -> {
                stackCheck("^")
                newOpCode = 6
                if (opCode < 6 && opCode != 0) {
                    opcodeChange()
                }
                if (opCode == 10) {
                    if ((opCodeArray.isNotEmpty() && opCodeArray.last() < 6) ||
                        (stackArray.isNotEmpty() && stackArray.last() == "{")
                    ) {
                        opcodeChange()
                    } else {
                        operation()
                    }
                }
                stackVal1 = 0
            }
            "mod" -> {
                stackCheck("mod")
                newOpCode = 5
                if (opCode == 1 || opCode == 2) {
                    opcodeChange()
                }
                if (opCode == 10) {
                    if ((opCodeArray.isNotEmpty() && (opCodeArray.last() == 1 || opCodeArray.last() == 2)) ||
                        (stackArray.isNotEmpty() && stackArray.last() == "{")
                    ) {
                        opcodeChange()
                    } else {
                        operation()
                    }
                }
                stackVal1 = 0
            }
            "yrootx" -> {
                stackCheck("yroot")
                newOpCode = 7
                if (opCode < 6 && opCode != 0) {
                    opcodeChange()
                }
                if (opCode == 10) {
                    if ((opCodeArray.isNotEmpty() && opCodeArray.last() < 6) ||
                        (stackArray.isNotEmpty() && stackArray.last() == "{")
                    ) {
                        opcodeChange()
                    } else {
                        operation()
                    }
                }
                stackVal1 = 0
            }
            "ylogx" -> {
                stackCheck("logxBasey")
                newOpCode = 8
                if (opCode == 1 || opCode == 2) {
                    opcodeChange()
                }
                if (opCode == 10) {
                    if ((opCodeArray.isNotEmpty() && opCodeArray.last() < 3) ||
                        (stackArray.isNotEmpty() && stackArray.last() == "{")
                    ) {
                        opcodeChange()
                    } else {
                        operation()
                    }
                }
                stackVal1 = 0
            }
            "open" -> {
                displayString = "$history("
                newOpCode = 0
                display = STR_EMPTY
                if (opCode != 0) {
                    opcodeChange()
                }
                openArray.add("{")
                stackArray.add("{")
                stackVal1 = 1
            }
            "close" -> {
                displayString = when {
                    stackVal2 == 6 -> {
                        stackVal = parseDoubleSafe(display)
                        "$history$display)"
                    }
                    newOpCode != 10 -> {
                        if (stackVal1 != 3) {
                            if (history.contains("e+0") && display.contains('-')) {
                                history = history.replace("e+0", "e")
                            } else if (history.contains("e+0")) {
                                history = history.replace("e+0", "e+")
                            }
                            "$history$display)"
                        } else {
                            "$history)"
                        }
                    }
                    else -> "$history)"
                }

                if (openArray.isNotEmpty()) {
                    openArray.removeAt(openArray.lastIndex)
                    newOpCode = 10
                    while (opCodeArray.isNotEmpty() || openArray.isNotEmpty()) {
                        if (stackArray.isNotEmpty() && stackArray.last() == "{") {
                            stackArray.removeAt(stackArray.lastIndex)
                            break
                        }
                        oscBinaryOperation()
                        if (stackArray.isEmpty()) break
                        val top = stackArray.last()
                        if (top == "{") {
                            stackArray.removeAt(stackArray.lastIndex)
                            opCode = 0
                            break
                        }
                        stackVal = (top as Number).toDouble()
                        stackArray.removeAt(stackArray.lastIndex)
                        opCode = if (opCodeArray.isNotEmpty()) {
                            opCodeArray.removeAt(opCodeArray.lastIndex)
                        } else {
                            0
                        }
                        if (opCodeArray.isEmpty() && stackArray.isNotEmpty() && stackArray.last() != "{") {
                            stackVal = (stackArray.last() as Number).toDouble()
                        }
                    }
                } else {
                    return
                }
                stackVal2 = 1
                stackVal1 = 5
            }
            else -> return
        }

        if (opCode != 0) {
            oscBinaryOperation()
        } else {
            stackVal = parseDoubleSafe(display)
            boolClear = true
        }
        opCode = newOpCode
        history = displayString
    }

    fun pressUnaryOp(opId: String) {
        if (hasErrorState()) return

        val x = parseDoubleSafe(display)
        var errorStr: String? = null
        var retVal = 0.0

        when (opId) {
            "sign" -> {
                retVal = -x
                trig = 1
                stackVal2 = 3
            }
            "inv" -> {
                if (x == 0.0) errorStr = STR_INF else retVal = 1.0 / x
                displayTrigonometric("reciproc", x)
            }
            "square" -> {
                retVal = x * x
                displayTrigonometric("sqr", x)
            }
            "sqrt" -> {
                if (x < 0.0) errorStr = STR_MATH_ERROR else retVal = sqrt(x)
                displayTrigonometric("sqrt", x)
            }
            "cube" -> {
                retVal = x * x * x
                displayTrigonometric("cube", x)
            }
            "cuberoot" -> {
                retVal = nthRoot(x, 3.0)
                displayTrigonometric("cuberoot", x)
            }
            "ln" -> {
                if (x <= 0.0) errorStr = if (x == 0.0) "-$STR_INF" else STR_MATH_ERROR
                else retVal = ln(x)
                displayTrigonometric("ln", x)
            }
            "log" -> {
                if (x <= 0.0) errorStr = if (x == 0.0) "-$STR_INF" else STR_MATH_ERROR
                else retVal = log10(x)
                displayTrigonometric("log", x)
            }
            "log2" -> {
                if (x <= 0.0) errorStr = if (x == 0.0) "-$STR_INF" else STR_MATH_ERROR
                else retVal = ln(x) / ln(2.0)
                displayTrigonometric("logXbase2", x)
            }
            "exp" -> {
                retVal = exp(x)
                displayTrigonometric("powe", x)
            }
            "10x" -> {
                retVal = 10.0.pow(x)
                displayTrigonometric("powten", x)
            }
            "fact" -> {
                val (fVal, fErr) = factorial(x)
                retVal = fVal
                errorStr = fErr
                displayTrigonometric("fact", x)
            }
            "abs" -> {
                retVal = abs(x)
                displayTrigonometric("abs", x)
            }
            "sin" -> {
                val (v, err) = sinCalc(mode, x)
                retVal = v
                errorStr = err
                modeText("sin", x)
                trig = 1
            }
            "cos" -> {
                val (v, err) = cosCalc(mode, x)
                retVal = v
                errorStr = err
                modeText("cos", x)
                trig = 1
            }
            "tan" -> {
                val (v, err) = tanCalc(mode, x)
                retVal = v
                errorStr = err
                modeText("tan", x)
                trig = 1
            }
            "asin" -> {
                val (v, err) = sinInvCalc(mode, x)
                retVal = v
                errorStr = err
                modeText("asin", x)
                trig = 1
            }
            "acos" -> {
                val (v, err) = cosInvCalc(mode, x)
                retVal = v
                errorStr = err
                modeText("acos", x)
                trig = 1
            }
            "atan" -> {
                val (v, err) = tanInvCalc(mode, x)
                retVal = v
                errorStr = err
                modeText("atan", x)
                trig = 1
            }
            "sinh" -> {
                retVal = sinh(x)
                modeText("sinh", x)
            }
            "cosh" -> {
                retVal = cosh(x)
                modeText("cosh", x)
            }
            "tanh" -> {
                retVal = tanh(x)
                modeText("tanh", x)
            }
            "asinh" -> {
                retVal = ln(x + sqrt(x * x + 1.0))
                modeText("sinh⁻¹", x)
            }
            "acosh" -> {
                if (x < 1.0) errorStr = STR_MATH_ERROR
                else retVal = ln(x + sqrt(x + 1.0) * sqrt(x - 1.0))
                modeText("cosh⁻¹", x)
            }
            "atanh" -> {
                if (x <= -1.0 || x >= 1.0) {
                    errorStr = if (abs(x) == 1.0) {
                        if (x < 0.0) "-$STR_INF" else STR_INF
                    } else {
                        STR_MATH_ERROR
                    }
                } else {
                    retVal = 0.5 * (ln(1.0 + x) - ln(1.0 - x))
                }
                modeText("tanh⁻¹", x)
            }
            else -> return
        }

        if (stackVal2 == 1 && errorStr == null) {
            stackVal = retVal
        }
        if (stackVal2 != 3) {
            stackVal2 = 2
        }
        stackVal1 = 3
        boolClear = true

        display = errorStr ?: formatPrecision(retVal, trig)
        trig = 0
        history = displayString
    }

    fun pressMemory(memOp: String) {
        if (hasErrorState()) return

        val x = if (display.isEmpty()) 0.0 else parseDoubleSafe(display)
        when (memOp) {
            "MS" -> {
                memory = x
                hasMemory = true
            }
            "M+" -> {
                memory += x
                hasMemory = true
            }
            "M-" -> {
                memory -= x
                hasMemory = true
            }
            "MR" -> {
                display = formatDouble(memory)
                stackVal1 = 1
            }
            "MC" -> {
                memory = 0.0
                hasMemory = false
            }
        }
        boolClear = true
    }

    fun pressCommand(cmd: String) {
        var strInput = display
        when (cmd) {
            "enter" -> {
                if (hasErrorState()) return
                while (opCode != 0 || opCodeArray.isNotEmpty()) {
                    if (stackArray.isNotEmpty() && stackArray.last() == "{") {
                        stackArray.removeAt(stackArray.lastIndex)
                    }
                    oscBinaryOperation()
                    stackVal = if (stackArray.isNotEmpty()) {
                        val top = stackArray.removeAt(stackArray.lastIndex)
                        if (top == "{") 0.0 else (top as Number).toDouble()
                    } else {
                        0.0
                    }
                    opCode = if (opCodeArray.isNotEmpty()) {
                        opCodeArray.removeAt(opCodeArray.lastIndex)
                    } else {
                        0
                    }
                }
                opCode = 0
                displayString = ""
                trigDisplay = ""
                stackVal = 0.0
                openArray.clear()
                if (stackVal1 != 2) {
                    if (stackVal1 == 3 || stackVal2 == 1) {
                        if (stackVal2 != 3) strInput = ""
                    }
                    if (newOpCode == 9) {
                        if (strInput.contains('-')) {
                            val idx = history.lastIndexOf('+')
                            if (idx >= 0) history = history.substring(0, idx)
                        } else {
                            history = history.replace("e+0", "e+")
                        }
                    }
                    history += strInput
                }
                stackVal1 = 2
                newOpCode = 0
                stackVal2 = 0
                stackArray.clear()
                opCodeArray.clear()
            }
            "back" -> {
                if (stackVal1 == 1 || stackVal2 == 3) {
                    if (hasErrorState()) return
                    if (strInput.length > 1) {
                        val next = strInput.dropLast(1)
                        display = if (next == "-") "0" else next
                    } else {
                        display = "0"
                    }
                }
            }
            "allclr" -> {
                display = STR_EMPTY
                displayString = ""
                trigDisplay = ""
                stackArray.clear()
                opCodeArray.clear()
                openArray.clear()
                history = ""
                stackVal = 0.0
                stackVal1 = 1
                stackVal2 = 0
                newOpCode = 0
                opCode = 0
                boolClear = true
            }
        }
    }

    private fun stackCheck(text: String) {
        if (stackVal1 == 2) {
            history = ""
        }
        if (stackVal1 == 0) {
            opCode = 0
            val x = when (newOpCode) {
                5 -> 3
                7 -> 5
                8 -> 9
                else -> 1
            }
            if (!history.contains("e+") && history.length >= x) {
                history = history.substring(0, history.length - x)
            }
            stackVal2 = 2
        }
        if (stackVal1 == 5 || stackVal2 == 2) {
            stackVal2 = 0
            displayString = history + text
        } else {
            if (history.contains("e+0") && display.contains('-')) {
                history = history.replace("e+0", "e")
            } else if (history.contains("e+0")) {
                history = history.replace("e+0", "e+")
            }
            displayString = history + display + text
        }
    }

    private fun operation() {
        while (opCodeArray.isNotEmpty() && opCode != 0) {
            if (opCode == 10) {
                opCode = opCodeArray.last()
                stackVal = (stackArray.last() as Number).toDouble()
                if (newOpCode == 1 || newOpCode == 2 || newOpCode <= opCode) {
                    opCodeArray.removeAt(opCodeArray.lastIndex)
                    stackArray.removeAt(stackArray.lastIndex)
                } else {
                    opCode = 0
                    break
                }
            } else if (stackArray.isNotEmpty() && stackArray.last() == "{") {
                break
            } else {
                oscBinaryOperation()
                if (stackArray.isEmpty()) break
                val top = stackArray.last()
                if (top == "{") {
                    opCode = 0
                    break
                }
                stackVal = (top as Number).toDouble()
                opCode = opCodeArray.last()
                if (newOpCode == 1 || newOpCode == 2 || newOpCode <= opCode) {
                    opCodeArray.removeAt(opCodeArray.lastIndex)
                    stackArray.removeAt(stackArray.lastIndex)
                } else {
                    opCode = 0
                    break
                }
                if (opCodeArray.isEmpty() && stackArray.isNotEmpty() && stackArray.last() != "{") {
                    stackVal = (stackArray.last() as Number).toDouble()
                }
            }
        }
    }

    private fun opcodeChange() {
        if (opCode != 10 && opCode != 0) {
            opCodeArray.add(opCode)
            stackArray.add(stackVal)
        }
        if (opCode == 0) {
            stackArray.add(stackVal)
        }
        opCode = 0
    }

    private fun displayCheck() {
        when (stackVal1) {
            2 -> history = ""
            3 -> {
                if (history.length >= trigDisplay.length) {
                    history = history.substring(0, history.length - trigDisplay.length)
                }
                stackVal2 = 4
            }
            5 -> {
                var s = ""
                var d = displayString
                for (i in openArray.size downTo 0) {
                    val idx = d.indexOf('(')
                    val part = if (idx >= 0) d.substring(0, idx + 1) else d
                    s += part
                    if (s.isNotEmpty()) {
                        val pos = d.indexOf(s)
                        if (pos >= 0) d = d.removeRange(pos, pos + s.length)
                    }
                }
                val lastOpen = s.lastIndexOf('(')
                displayString = if (lastOpen >= 0) s.substring(0, lastOpen) else s
                history = displayString
                stackVal2 = 6
            }
        }
    }

    private fun oscBinaryOperation() {
        val x2 = parseDoubleSafe(display)
        when (opCode) {
            9 -> stackVal *= 10.0.pow(x2)
            1 -> stackVal += x2
            2 -> stackVal -= x2
            3 -> stackVal *= x2
            4 -> stackVal /= x2
            6 -> stackVal = stackVal.pow(x2)
            5 -> stackVal %= x2
            7 -> stackVal = nthRoot(stackVal, x2)
            8 -> {
                stackVal = if (stackVal <= 0.0 || x2 <= 0.0 || x2 == 1.0) {
                    Double.NaN
                } else {
                    ln(stackVal) / ln(x2)
                }
            }
            11 -> stackVal = (stackVal / 100.0) * x2
            0 -> stackVal = x2
        }
        display = formatPrecision(stackVal, 0)
        boolClear = true
        trig = 0
    }

    private fun modeText(text: String, x: Double) {
        val suffix = if (mode == "deg") "d" else "r"
        displayTrigonometric(text + suffix, x)
    }

    private fun displayTrigonometric(text: String, x: Double) {
        val xStr = formatDouble(x)
        if (stackVal2 == 1) {
            var s = ""
            var d = displayString
            for (i in openArray.size downTo 0) {
                val idx = d.lastIndexOf('(')
                val part = if (idx >= 0) d.substring(0, idx + 1) else d
                s += part
                if (s.isNotEmpty()) {
                    val pos = d.indexOf(s)
                    if (pos >= 0) d = d.removeRange(pos, pos + s.length)
                }
            }
            val lastOpen = s.lastIndexOf('(')
            displayString = if (lastOpen >= 0) s.substring(0, lastOpen) else s
            trigDisplay = "$text($xStr)"
        }
        if (stackVal2 == 2 || stackVal1 == 3) {
            if (stackVal2 == 3) {
                trigDisplay = "$text($xStr)"
                stackVal2 = 2
            } else {
                if (trigDisplay.isNotEmpty()) {
                    val idx = displayString.indexOf(trigDisplay)
                    if (idx >= 0) {
                        displayString = displayString.removeRange(idx, idx + trigDisplay.length)
                    }
                }
                trigDisplay = "$text($trigDisplay)"
            }
        } else {
            if (stackVal2 == 4) displayString = ""
            trigDisplay = "$text($xStr)"
        }
        displayString += trigDisplay
    }

    private fun nthRoot(x: Double, n: Double): Double {
        if (n == 0.0) return Double.NaN
        val negate = abs(n % 2.0 - 1.0) < 1e-12 && x < 0.0
        val base = if (negate) -x else x
        val possible = base.pow(1.0 / n)
        return if (negate) -possible else possible
    }

    private fun changeXBasedOnMode(modeVal: String, inputValue: Double): Double =
        if (modeVal == "deg") inputValue * (PI / 180.0) else inputValue

    private fun changeValOfInvBasedOnMode(modeVal: String, ipVal: Double): Double =
        if (modeVal == "deg") (180.0 / PI) * ipVal else ipVal

    private fun round8(v: Double): Double =
        BigDecimal.valueOf(v).setScale(8, RoundingMode.HALF_UP).toDouble()

    private fun sinCalc(modeVal: String, inputVal: Double): Pair<Double, String?> {
        val ipVal = changeXBasedOnMode(modeVal, inputVal)
        if (abs(round8(ipVal) % PI) < 1e-8) return 0.0 to null
        return sin(ipVal) to null
    }

    private fun cosCalc(modeVal: String, inputVal: Double): Pair<Double, String?> {
        val ipVal = changeXBasedOnMode(modeVal, inputVal)
        val rIp = round8(ipVal)
        val rHalfPi = round8(PI / 2.0)
        if (abs(rIp % rHalfPi) < 1e-8) {
            val ratio = round8(rIp / rHalfPi)
            if (abs(ratio % 2.0) < 1e-8) return cos(ipVal) to null
            return 0.0 to null
        }
        return cos(ipVal) to null
    }

    private fun tanCalc(modeVal: String, inputVal: Double): Pair<Double, String?> {
        val ipVal = changeXBasedOnMode(modeVal, inputVal)
        val halfPi = PI / 2.0
        if (abs(ipVal % halfPi) < 1e-12) {
            return if (abs((ipVal / halfPi) % 2.0) < 1e-12) 0.0 to null
            else 0.0 to STR_MATH_ERROR
        }
        if (modeVal == "deg" && abs(abs(inputVal) % 180.0 - 90.0) < 1e-12) {
            return 0.0 to STR_MATH_ERROR
        }
        return tan(ipVal) to null
    }

    private fun sinInvCalc(modeVal: String, inputVal: Double): Pair<Double, String?> {
        if (inputVal < -1.0 || inputVal > 1.0) return 0.0 to STR_MATH_ERROR
        return changeValOfInvBasedOnMode(modeVal, asin(inputVal)) to null
    }

    private fun cosInvCalc(modeVal: String, inputVal: Double): Pair<Double, String?> {
        if (inputVal < -1.0 || inputVal > 1.0) return 0.0 to STR_MATH_ERROR
        return changeValOfInvBasedOnMode(modeVal, acos(inputVal)) to null
    }

    private fun tanInvCalc(modeVal: String, inputVal: Double): Pair<Double, String?> =
        changeValOfInvBasedOnMode(modeVal, atan(inputVal)) to null

    private fun factorial(n: Double): Pair<Double, String?> {
        if (n > 170.0) return 0.0 to STR_INF
        if (n == 1.0 || n == 0.0) return 1.0 to null
        if (n < 0.0) return 0.0 to STR_MATH_ERROR
        if (abs(n % 1.0) > 1e-12) return gamma(n + 1.0) to null

        var res = 1.0
        val limit = n.roundToLong().toInt()
        for (i in 2..limit) {
            res *= i.toDouble()
        }
        return res to null
    }

    private fun gamma(nInput: Double): Double {
        val g = 7
        val p = doubleArrayOf(
            0.99999999999980993,
            676.5203681218851,
            -1259.1392167224028,
            771.32342877765313,
            -176.61502916214059,
            12.507343278686905,
            -0.13857109526572012,
            9.9843695780195716e-6,
            1.5056327351493116e-7
        )
        if (nInput < 0.5) {
            return PI / sin(nInput * PI) / gamma(1.0 - nInput)
        }
        val n = nInput - 1.0
        var x = p[0]
        for (i in 1 until g + 2) {
            x += p[i] / (n + i)
        }
        val t = n + g + 0.5
        return sqrt(2.0 * PI) * t.pow(n + 0.5) * exp(-t) * x
    }
}
