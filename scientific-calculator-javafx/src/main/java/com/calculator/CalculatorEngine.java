package com.calculator;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * Calculation and state engine faithful to the TCS iON Scientific Calculator (oscZenoedited.js).
 */
public class CalculatorEngine {

    public static final String STR_NAN = "NaN";
    public static final String STR_INF = "Infinity";
    public static final String STR_MATH_ERROR = "Math Error";
    public static final String STR_EMPTY = "0";
    public static final int MAX_LENGTH = 30;

    private final List<Integer> opCodeArray = new ArrayList<>();
    private final List<Object> stackArray = new ArrayList<>();
    private final List<String> openArray = new ArrayList<>();

    private int opCode = 0;
    private double stackVal = 0.0;
    private boolean boolClear = true;
    private int newOpCode = 0;
    private String displayString = "";
    private String trigDisplay = "";
    private int stackVal1 = 1;
    private int stackVal2 = 0;
    private double memory = 0.0;
    private int trig = 0;

    private String display = STR_EMPTY;
    private String history = "";
    private String mode = "deg";
    private boolean hasMemory = false;

    public String getDisplay() {
        return display;
    }

    public String getHistory() {
        return history;
    }

    public String getMode() {
        return mode;
    }

    public boolean hasMemory() {
        return hasMemory;
    }

    public void setMode(String newMode) {
        this.mode = "rad".equals(newMode) ? "rad" : "deg";
    }

    private boolean hasErrorState() {
        return display.contains(STR_INF) || display.contains(STR_MATH_ERROR) || display.contains(STR_NAN);
    }

    private static double parseDoubleSafe(String s) {
        if (s == null || s.trim().isEmpty()) {
            return 0.0;
        }
        try {
            return Double.parseDouble(s.trim());
        } catch (NumberFormatException e) {
            return Double.NaN;
        }
    }

    private static String formatDouble(double v) {
        if (Double.isNaN(v)) return STR_MATH_ERROR;
        if (v == Double.POSITIVE_INFINITY) return STR_INF;
        if (v == Double.NEGATIVE_INFINITY) return "-" + STR_INF;
        if (v == 0.0) return "0";
        double abs = Math.abs(v);
        if (abs >= 1e15 || abs < 1e-6) {
            return Double.toString(v);
        }
        BigDecimal bd = BigDecimal.valueOf(v).stripTrailingZeros();
        String plain = bd.toPlainString();
        return "-0".equals(plain) ? "0" : plain;
    }

    private static String formatPrecision(double retVal, int trigFlag) {
        if (Double.isNaN(retVal)) return STR_MATH_ERROR;
        if (retVal == Double.POSITIVE_INFINITY) return STR_INF;
        if (retVal == Double.NEGATIVE_INFINITY) return "-" + STR_INF;
        if (retVal == 0.0) return "0";

        double abs = Math.abs(retVal);
        if ((abs < 1e-8 || abs > 1e8) && trigFlag != 1) {
            return formatDouble(retVal);
        }
        if (abs > 1e15) {
            return formatDouble(retVal);
        }

        BigDecimal bd = BigDecimal.valueOf(retVal);
        double frac8 = bd.setScale(8, RoundingMode.HALF_UP).remainder(BigDecimal.ONE).abs().doubleValue();
        if (frac8 > 1e-12) {
            for (int i = 1; i < 10; i++) {
                double ri = bd.setScale(i, RoundingMode.HALF_UP).doubleValue();
                double ri8 = bd.setScale(Math.min(15, i + 8), RoundingMode.HALF_UP).doubleValue();
                if (ri != 0.0 && ri8 != 0.0 && Math.abs((ri / ri8) - 1.0) < 1e-12) {
                    String out = BigDecimal.valueOf(ri).setScale(i, RoundingMode.HALF_UP).toPlainString();
                    return "-0".equals(out) ? "0" : out;
                }
            }
            return formatDouble(retVal);
        }

        long r0 = Math.round(retVal);
        return r0 == 0 ? "0" : Long.toString(r0);
    }

    public void pressDigit(String val) {
        if (hasErrorState()) return;

        if (boolClear) {
            display = STR_EMPTY;
            boolClear = false;
        }

        String str = display;
        if (str.length() > MAX_LENGTH) return;

        if (".".equals(val) && str.contains(".") && !history.isEmpty()) {
            display = "0.";
            history = "";
            return;
        }
        if (".".equals(val) && str.contains(".")) {
            return;
        }

        displayCheck();
        if (!STR_EMPTY.equals(str) || str.length() > 1 || ".".equals(val)) {
            display = str + val;
        } else {
            display = val;
        }
        stackVal1 = 1;
    }

    public void pressConstant(String constName) {
        if (hasErrorState()) return;

        double retVal;
        if ("pi".equals(constName)) {
            retVal = Math.PI;
        } else if ("e".equals(constName)) {
            retVal = Math.E;
        } else {
            return;
        }

        displayCheck();
        stackVal1 = 1;
        boolClear = true;
        display = formatDouble(retVal);
    }

    public void pressBinaryOp(String opId) {
        if (hasErrorState()) return;

        switch (opId) {
            case "plus":
                stackCheck("+");
                newOpCode = 1;
                if (opCode == 10 && !stackArray.isEmpty() && "{".equals(stackArray.get(stackArray.size() - 1))) {
                    opcodeChange();
                }
                operation();
                stackVal1 = 0;
                break;

            case "minus":
                stackCheck("-");
                newOpCode = 2;
                if (opCode == 10 && !stackArray.isEmpty() && "{".equals(stackArray.get(stackArray.size() - 1))) {
                    opcodeChange();
                }
                operation();
                stackVal1 = 0;
                break;

            case "mult":
                stackCheck("*");
                newOpCode = 3;
                if (opCode == 1 || opCode == 2) {
                    opcodeChange();
                }
                if (opCode == 10) {
                    if ((!opCodeArray.isEmpty() && opCodeArray.get(opCodeArray.size() - 1) < 3)
                            || (!stackArray.isEmpty() && "{".equals(stackArray.get(stackArray.size() - 1)))) {
                        opcodeChange();
                    } else {
                        operation();
                    }
                }
                stackVal1 = 0;
                break;

            case "div":
                stackCheck("/");
                newOpCode = 4;
                if (opCode < 4 && opCode != 0) {
                    opcodeChange();
                }
                if (opCode == 10) {
                    if ((!opCodeArray.isEmpty() && opCodeArray.get(opCodeArray.size() - 1) < 4)
                            || stackVal1 == 5
                            || (!stackArray.isEmpty() && "{".equals(stackArray.get(stackArray.size() - 1)))) {
                        opcodeChange();
                    } else {
                        operation();
                    }
                }
                stackVal1 = 0;
                break;

            case "percent":
                stackCheck("%");
                newOpCode = 11;
                if (opCode < 6 && opCode != 0) {
                    opcodeChange();
                }
                if (opCode == 10) {
                    if ((!opCodeArray.isEmpty() && opCodeArray.get(opCodeArray.size() - 1) < 6)
                            || (!stackArray.isEmpty() && "{".equals(stackArray.get(stackArray.size() - 1)))) {
                        opcodeChange();
                    } else {
                        operation();
                    }
                }
                stackVal1 = 0;
                break;

            case "exp":
                stackCheck("e+0");
                newOpCode = 9;
                if (opCode < 6 && opCode != 0) {
                    opcodeChange();
                }
                if (opCode == 10) {
                    if ((!opCodeArray.isEmpty() && opCodeArray.get(opCodeArray.size() - 1) < 6)
                            || (!stackArray.isEmpty() && "{".equals(stackArray.get(stackArray.size() - 1)))) {
                        opcodeChange();
                    } else {
                        operation();
                    }
                }
                stackVal1 = 1;
                stackVal2 = 7;
                break;

            case "ypowx":
                stackCheck("^");
                newOpCode = 6;
                if (opCode < 6 && opCode != 0) {
                    opcodeChange();
                }
                if (opCode == 10) {
                    if ((!opCodeArray.isEmpty() && opCodeArray.get(opCodeArray.size() - 1) < 6)
                            || (!stackArray.isEmpty() && "{".equals(stackArray.get(stackArray.size() - 1)))) {
                        opcodeChange();
                    } else {
                        operation();
                    }
                }
                stackVal1 = 0;
                break;

            case "mod":
                stackCheck("mod");
                newOpCode = 5;
                if (opCode == 1 || opCode == 2) {
                    opcodeChange();
                }
                if (opCode == 10) {
                    if ((!opCodeArray.isEmpty() && (opCodeArray.get(opCodeArray.size() - 1) == 1 || opCodeArray.get(opCodeArray.size() - 1) == 2))
                            || (!stackArray.isEmpty() && "{".equals(stackArray.get(stackArray.size() - 1)))) {
                        opcodeChange();
                    } else {
                        operation();
                    }
                }
                stackVal1 = 0;
                break;

            case "yrootx":
                stackCheck("yroot");
                newOpCode = 7;
                if (opCode < 6 && opCode != 0) {
                    opcodeChange();
                }
                if (opCode == 10) {
                    if ((!opCodeArray.isEmpty() && opCodeArray.get(opCodeArray.size() - 1) < 6)
                            || (!stackArray.isEmpty() && "{".equals(stackArray.get(stackArray.size() - 1)))) {
                        opcodeChange();
                    } else {
                        operation();
                    }
                }
                stackVal1 = 0;
                break;

            case "ylogx":
                stackCheck("logxBasey");
                newOpCode = 8;
                if (opCode == 1 || opCode == 2) {
                    opcodeChange();
                }
                if (opCode == 10) {
                    if ((!opCodeArray.isEmpty() && opCodeArray.get(opCodeArray.size() - 1) < 3)
                            || (!stackArray.isEmpty() && "{".equals(stackArray.get(stackArray.size() - 1)))) {
                        opcodeChange();
                    } else {
                        operation();
                    }
                }
                stackVal1 = 0;
                break;

            case "open":
                displayString = history + "(";
                newOpCode = 0;
                display = STR_EMPTY;
                if (opCode != 0) {
                    opcodeChange();
                }
                openArray.add("{");
                stackArray.add("{");
                stackVal1 = 1;
                break;

            case "close":
                if (stackVal2 == 6) {
                    stackVal = parseDoubleSafe(display);
                    displayString = history + display + ")";
                } else if (newOpCode != 10) {
                    if (stackVal1 != 3) {
                        if (history.contains("e+0") && display.contains("-")) {
                            history = history.replace("e+0", "e");
                        } else if (history.contains("e+0")) {
                            history = history.replace("e+0", "e+");
                        }
                        displayString = history + display + ")";
                    } else {
                        displayString = history + ")";
                    }
                } else {
                    displayString = history + ")";
                }

                if (!openArray.isEmpty()) {
                    openArray.remove(openArray.size() - 1);
                    newOpCode = 10;
                    while (!opCodeArray.isEmpty() || !openArray.isEmpty()) {
                        if (!stackArray.isEmpty() && "{".equals(stackArray.get(stackArray.size() - 1))) {
                            stackArray.remove(stackArray.size() - 1);
                            break;
                        }
                        oscBinaryOperation();
                        if (stackArray.isEmpty()) break;
                        Object top = stackArray.get(stackArray.size() - 1);
                        if ("{".equals(top)) {
                            stackArray.remove(stackArray.size() - 1);
                            opCode = 0;
                            break;
                        }
                        stackVal = ((Number) top).doubleValue();
                        stackArray.remove(stackArray.size() - 1);
                        opCode = opCodeArray.isEmpty() ? 0 : opCodeArray.remove(opCodeArray.size() - 1);
                        if (opCodeArray.isEmpty() && !stackArray.isEmpty() && !"{".equals(stackArray.get(stackArray.size() - 1))) {
                            stackVal = ((Number) stackArray.get(stackArray.size() - 1)).doubleValue();
                        }
                    }
                } else {
                    return;
                }
                stackVal2 = 1;
                stackVal1 = 5;
                break;

            default:
                return;
        }

        if (opCode != 0) {
            oscBinaryOperation();
        } else {
            stackVal = parseDoubleSafe(display);
            boolClear = true;
        }
        opCode = newOpCode;
        history = displayString;
    }

    public void pressUnaryOp(String opId) {
        if (hasErrorState()) return;

        double x = parseDoubleSafe(display);
        String errorStr = null;
        double retVal = 0.0;

        switch (opId) {
            case "sign":
                retVal = -x;
                trig = 1;
                stackVal2 = 3;
                break;
            case "inv":
                if (x == 0.0) errorStr = STR_INF;
                else retVal = 1.0 / x;
                displayTrigonometric("reciproc", x);
                break;
            case "square":
                retVal = x * x;
                displayTrigonometric("sqr", x);
                break;
            case "sqrt":
                if (x < 0.0) errorStr = STR_MATH_ERROR;
                else retVal = Math.sqrt(x);
                displayTrigonometric("sqrt", x);
                break;
            case "cube":
                retVal = x * x * x;
                displayTrigonometric("cube", x);
                break;
            case "cuberoot":
                retVal = nthRoot(x, 3.0);
                displayTrigonometric("cuberoot", x);
                break;
            case "ln":
                if (x < 0.0) errorStr = STR_MATH_ERROR;
                else if (x == 0.0) errorStr = "-" + STR_INF;
                else retVal = Math.log(x);
                displayTrigonometric("ln", x);
                break;
            case "log":
                if (x < 0.0) errorStr = STR_MATH_ERROR;
                else if (x == 0.0) errorStr = "-" + STR_INF;
                else retVal = Math.log10(x);
                displayTrigonometric("log", x);
                break;
            case "log2":
                if (x < 0.0) errorStr = STR_MATH_ERROR;
                else if (x == 0.0) errorStr = "-" + STR_INF;
                else retVal = Math.log(x) / Math.log(2.0);
                displayTrigonometric("logXbase2", x);
                break;
            case "exp":
                retVal = Math.exp(x);
                displayTrigonometric("powe", x);
                break;
            case "10x":
                retVal = Math.pow(10.0, x);
                displayTrigonometric("powten", x);
                break;
            case "fact":
                if (x > 170.0) errorStr = STR_INF;
                else if (x < 0.0) errorStr = STR_MATH_ERROR;
                else retVal = factorial(x);
                displayTrigonometric("fact", x);
                break;
            case "abs":
                retVal = Math.abs(x);
                displayTrigonometric("abs", x);
                break;
            case "sin":
                retVal = sinCalc(mode, x);
                modeText("sin", x);
                trig = 1;
                break;
            case "cos":
                retVal = cosCalc(mode, x);
                modeText("cos", x);
                trig = 1;
                break;
            case "tan":
                if ("deg".equals(mode) && Math.abs(Math.abs(x) % 180.0 - 90.0) < 1e-12) {
                    errorStr = STR_MATH_ERROR;
                } else {
                    double ip = changeXBasedOnMode(mode, x);
                    double hp = Math.PI / 2.0;
                    if (Math.abs(ip % hp) < 1e-12 && Math.abs((ip / hp) % 2.0) >= 1e-12) {
                        errorStr = STR_MATH_ERROR;
                    } else if (Math.abs(ip % hp) < 1e-12) {
                        retVal = 0.0;
                    } else {
                        retVal = Math.tan(ip);
                    }
                }
                modeText("tan", x);
                trig = 1;
                break;
            case "asin":
                if (x < -1.0 || x > 1.0) errorStr = STR_MATH_ERROR;
                else retVal = changeValOfInvBasedOnMode(mode, Math.asin(x));
                modeText("asin", x);
                trig = 1;
                break;
            case "acos":
                if (x < -1.0 || x > 1.0) errorStr = STR_MATH_ERROR;
                else retVal = changeValOfInvBasedOnMode(mode, Math.acos(x));
                modeText("acos", x);
                trig = 1;
                break;
            case "atan":
                retVal = changeValOfInvBasedOnMode(mode, Math.atan(x));
                modeText("atan", x);
                trig = 1;
                break;
            case "sinh":
                retVal = Math.sinh(x);
                modeText("sinh", x);
                break;
            case "cosh":
                retVal = Math.cosh(x);
                modeText("cosh", x);
                break;
            case "tanh":
                retVal = Math.tanh(x);
                modeText("tanh", x);
                break;
            case "asinh":
                retVal = Math.log(x + Math.sqrt(x * x + 1.0));
                modeText("sinh⁻¹", x);
                break;
            case "acosh":
                if (x < 1.0) errorStr = STR_MATH_ERROR;
                else retVal = Math.log(x + Math.sqrt(x + 1.0) * Math.sqrt(x - 1.0));
                modeText("cosh⁻¹", x);
                break;
            case "atanh":
                if (x == 1.0) errorStr = STR_INF;
                else if (x == -1.0) errorStr = "-" + STR_INF;
                else if (x < -1.0 || x > 1.0) errorStr = STR_MATH_ERROR;
                else retVal = 0.5 * (Math.log(1.0 + x) - Math.log(1.0 - x));
                modeText("tanh⁻¹", x);
                break;
            default:
                return;
        }

        if (stackVal2 == 1 && errorStr == null) {
            stackVal = retVal;
        }
        if (stackVal2 != 3) {
            stackVal2 = 2;
        }
        stackVal1 = 3;
        boolClear = true;

        display = errorStr != null ? errorStr : formatPrecision(retVal, trig);
        trig = 0;
        history = displayString;
    }

    public void pressMemory(String memOp) {
        if (hasErrorState()) return;
        double x = display.isEmpty() ? 0.0 : parseDoubleSafe(display);
        switch (memOp) {
            case "MS":
                memory = x;
                hasMemory = true;
                break;
            case "M+":
                memory += x;
                hasMemory = true;
                break;
            case "M-":
                memory -= x;
                hasMemory = true;
                break;
            case "MR":
                display = formatDouble(memory);
                stackVal1 = 1;
                break;
            case "MC":
                memory = 0.0;
                hasMemory = false;
                break;
        }
        boolClear = true;
    }

    public void pressCommand(String cmd) {
        String strInput = display;
        switch (cmd) {
            case "enter":
                if (hasErrorState()) return;
                while (opCode != 0 || !opCodeArray.isEmpty()) {
                    if (!stackArray.isEmpty() && "{".equals(stackArray.get(stackArray.size() - 1))) {
                        stackArray.remove(stackArray.size() - 1);
                    }
                    oscBinaryOperation();
                    if (!stackArray.isEmpty()) {
                        Object top = stackArray.remove(stackArray.size() - 1);
                        stackVal = "{".equals(top) ? 0.0 : ((Number) top).doubleValue();
                    } else {
                        stackVal = 0.0;
                    }
                    opCode = opCodeArray.isEmpty() ? 0 : opCodeArray.remove(opCodeArray.size() - 1);
                }
                opCode = 0;
                displayString = "";
                trigDisplay = "";
                stackVal = 0.0;
                openArray.clear();
                if (stackVal1 != 2) {
                    if (stackVal1 == 3 || stackVal2 == 1) {
                        if (stackVal2 != 3) strInput = "";
                    }
                    if (newOpCode == 9) {
                        if (strInput.contains("-")) {
                            int idx = history.lastIndexOf('+');
                            if (idx >= 0) history = history.substring(0, idx);
                        } else {
                            history = history.replace("e+0", "e+");
                        }
                    }
                    history += strInput;
                }
                stackVal1 = 2;
                newOpCode = 0;
                stackVal2 = 0;
                stackArray.clear();
                opCodeArray.clear();
                break;

            case "back":
                if (stackVal1 == 1 || stackVal2 == 3) {
                    if (hasErrorState()) return;
                    if (strInput.length() > 1) {
                        String next = strInput.substring(0, strInput.length() - 1);
                        display = "-".equals(next) ? "0" : next;
                    } else {
                        display = "0";
                    }
                }
                break;

            case "allclr":
                display = STR_EMPTY;
                displayString = "";
                trigDisplay = "";
                stackArray.clear();
                opCodeArray.clear();
                openArray.clear();
                history = "";
                stackVal = 0.0;
                stackVal1 = 1;
                stackVal2 = 0;
                newOpCode = 0;
                opCode = 0;
                boolClear = true;
                break;
        }
    }

    private void stackCheck(String text) {
        if (stackVal1 == 2) {
            history = "";
        }
        if (stackVal1 == 0) {
            opCode = 0;
            int x = 1;
            if (newOpCode == 5) x = 3;
            else if (newOpCode == 7) x = 5;
            else if (newOpCode == 8) x = 9;
            if (!history.contains("e+") && history.length() >= x) {
                history = history.substring(0, history.length() - x);
            }
            stackVal2 = 2;
        }
        if (stackVal1 == 5 || stackVal2 == 2) {
            stackVal2 = 0;
            displayString = history + text;
        } else {
            if (history.contains("e+0") && display.contains("-")) {
                history = history.replace("e+0", "e");
            } else if (history.contains("e+0")) {
                history = history.replace("e+0", "e+");
            }
            displayString = history + display + text;
        }
    }

    private void operation() {
        while (!opCodeArray.isEmpty() && opCode != 0) {
            if (opCode == 10) {
                opCode = opCodeArray.get(opCodeArray.size() - 1);
                stackVal = ((Number) stackArray.get(stackArray.size() - 1)).doubleValue();
                if (newOpCode == 1 || newOpCode == 2 || newOpCode <= opCode) {
                    opCodeArray.remove(opCodeArray.size() - 1);
                    stackArray.remove(stackArray.size() - 1);
                } else {
                    opCode = 0;
                    break;
                }
            } else if (!stackArray.isEmpty() && "{".equals(stackArray.get(stackArray.size() - 1))) {
                break;
            } else {
                oscBinaryOperation();
                if (stackArray.isEmpty()) break;
                Object top = stackArray.get(stackArray.size() - 1);
                if ("{".equals(top)) {
                    opCode = 0;
                    break;
                }
                stackVal = ((Number) top).doubleValue();
                opCode = opCodeArray.get(opCodeArray.size() - 1);
                if (newOpCode == 1 || newOpCode == 2 || newOpCode <= opCode) {
                    opCodeArray.remove(opCodeArray.size() - 1);
                    stackArray.remove(stackArray.size() - 1);
                } else {
                    opCode = 0;
                    break;
                }
                if (opCodeArray.isEmpty() && !stackArray.isEmpty() && !"{".equals(stackArray.get(stackArray.size() - 1))) {
                    stackVal = ((Number) stackArray.get(stackArray.size() - 1)).doubleValue();
                }
            }
        }
    }

    private void opcodeChange() {
        if (opCode != 10 && opCode != 0) {
            opCodeArray.add(opCode);
            stackArray.add(stackVal);
        }
        if (opCode == 0) {
            stackArray.add(stackVal);
        }
        opCode = 0;
    }

    private void displayCheck() {
        switch (stackVal1) {
            case 2:
                history = "";
                break;
            case 3:
                if (history.length() >= trigDisplay.length()) {
                    history = history.substring(0, history.length() - trigDisplay.length());
                }
                stackVal2 = 4;
                break;
            case 5:
                StringBuilder s = new StringBuilder();
                String d = displayString;
                for (int i = openArray.size(); i >= 0; i--) {
                    int idx = d.indexOf('(');
                    String part = idx >= 0 ? d.substring(0, idx + 1) : d;
                    s.append(part);
                    String sStr = s.toString();
                    if (!sStr.isEmpty()) {
                        int pos = d.indexOf(sStr);
                        if (pos >= 0) {
                            d = d.substring(0, pos) + d.substring(pos + sStr.length());
                        }
                    }
                }
                String sStr = s.toString();
                int lastOpen = sStr.lastIndexOf('(');
                displayString = lastOpen >= 0 ? sStr.substring(0, lastOpen) : sStr;
                history = displayString;
                stackVal2 = 6;
                break;
        }
    }

    private void oscBinaryOperation() {
        double x2 = parseDoubleSafe(display);
        switch (opCode) {
            case 9: stackVal *= Math.pow(10.0, x2); break;
            case 1: stackVal += x2; break;
            case 2: stackVal -= x2; break;
            case 3: stackVal *= x2; break;
            case 4: stackVal /= x2; break;
            case 6: stackVal = Math.pow(stackVal, x2); break;
            case 5: stackVal %= x2; break;
            case 7: stackVal = nthRoot(stackVal, x2); break;
            case 8:
                if (stackVal <= 0.0 || x2 <= 0.0 || x2 == 1.0) stackVal = Double.NaN;
                else stackVal = Math.log(stackVal) / Math.log(x2);
                break;
            case 11: stackVal = (stackVal / 100.0) * x2; break;
            case 0: stackVal = x2; break;
        }
        display = formatPrecision(stackVal, 0);
        boolClear = true;
        trig = 0;
    }

    private void modeText(String text, double x) {
        String suffix = "deg".equals(mode) ? "d" : "r";
        displayTrigonometric(text + suffix, x);
    }

    private void displayTrigonometric(String text, double x) {
        String xStr = formatDouble(x);
        if (stackVal2 == 1) {
            StringBuilder s = new StringBuilder();
            String d = displayString;
            for (int i = openArray.size(); i >= 0; i--) {
                int idx = d.lastIndexOf('(');
                String part = idx >= 0 ? d.substring(0, idx + 1) : d;
                s.append(part);
                String sStr = s.toString();
                if (!sStr.isEmpty()) {
                    int pos = d.indexOf(sStr);
                    if (pos >= 0) {
                        d = d.substring(0, pos) + d.substring(pos + sStr.length());
                    }
                }
            }
            String sStr = s.toString();
            int lastOpen = sStr.lastIndexOf('(');
            displayString = lastOpen >= 0 ? sStr.substring(0, lastOpen) : sStr;
            trigDisplay = text + "(" + xStr + ")";
        }
        if (stackVal2 == 2 || stackVal1 == 3) {
            if (stackVal2 == 3) {
                trigDisplay = text + "(" + xStr + ")";
                stackVal2 = 2;
            } else {
                if (!trigDisplay.isEmpty()) {
                    int idx = displayString.indexOf(trigDisplay);
                    if (idx >= 0) {
                        displayString = displayString.substring(0, idx) + displayString.substring(idx + trigDisplay.length());
                    }
                }
                trigDisplay = text + "(" + trigDisplay + ")";
            }
        } else {
            if (stackVal2 == 4) displayString = "";
            trigDisplay = text + "(" + xStr + ")";
        }
        displayString += trigDisplay;
    }

    private static double nthRoot(double x, double n) {
        if (n == 0.0) return Double.NaN;
        boolean negate = Math.abs(n % 2.0 - 1.0) < 1e-12 && x < 0.0;
        if (negate) x = -x;
        double possible = Math.pow(x, 1.0 / n);
        return negate ? -possible : possible;
    }

    private static double changeXBasedOnMode(String modeVal, double inputValue) {
        return "deg".equals(modeVal) ? inputValue * (Math.PI / 180.0) : inputValue;
    }

    private static double changeValOfInvBasedOnMode(String modeVal, double ipVal) {
        return "deg".equals(modeVal) ? (180.0 / Math.PI) * ipVal : ipVal;
    }

    private static double round8(double v) {
        return BigDecimal.valueOf(v).setScale(8, RoundingMode.HALF_UP).doubleValue();
    }

    private static double sinCalc(String modeVal, double inputVal) {
        double ipVal = changeXBasedOnMode(modeVal, inputVal);
        if (Math.abs(round8(ipVal) % Math.PI) < 1e-8) return 0.0;
        return Math.sin(ipVal);
    }

    private static double cosCalc(String modeVal, double inputVal) {
        double ipVal = changeXBasedOnMode(modeVal, inputVal);
        double rIp = round8(ipVal);
        double rHalfPi = round8(Math.PI / 2.0);
        if (Math.abs(rIp % rHalfPi) < 1e-8) {
            double ratio = round8(rIp / rHalfPi);
            if (Math.abs(ratio % 2.0) < 1e-8) return Math.cos(ipVal);
            return 0.0;
        }
        return Math.cos(ipVal);
    }

    private static double factorial(double n) {
        if (n == 1.0 || n == 0.0) return 1.0;
        if (Math.abs(n % 1.0) > 1e-12) return gamma(n + 1.0);
        double res = 1.0;
        long limit = Math.round(n);
        for (long i = 2; i <= limit; i++) {
            res *= i;
        }
        return res;
    }

    private static double gamma(double n) {
        final int g = 7;
        final double[] p = {
            0.99999999999980993, 676.5203681218851, -1259.1392167224028,
            771.32342877765313, -176.61502916214059, 12.507343278686905,
            -0.13857109526572012, 9.9843695780195716e-6, 1.5056327351493116e-7
        };
        if (n < 0.5) {
            return Math.PI / Math.sin(n * Math.PI) / gamma(1.0 - n);
        }
        n -= 1.0;
        double x = p[0];
        for (int i = 1; i < g + 2; i++) {
            x += p[i] / (n + i);
        }
        double t = n + g + 0.5;
        return Math.sqrt(2.0 * Math.PI) * Math.pow(t, n + 0.5) * Math.exp(-t) * x;
    }
}
