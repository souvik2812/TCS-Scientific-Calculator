using System;
using System.Collections.Generic;
using System.Globalization;

namespace ScientificCalculator.Engine;

/// <summary>
/// Calculation and state engine faithful to the TCS iON Scientific Calculator (oscZenoedited.js).
/// </summary>
public class CalculatorEngine
{
    public const string StrNaN = "NaN";
    public const string StrInf = "Infinity";
    public const string StrMathError = "Math Error";
    public const string StrEmpty = "0";
    public const int MaxLength = 30;

    private readonly List<int> _opCodeArray = new();
    private readonly List<object> _stackArray = new(); // double or "{"
    private readonly List<string> _openArray = new();

    private int _opCode;
    private double _stackVal;
    private bool _boolClear = true;
    private int _newOpCode;
    private string _displayString = "";
    private string _trigDisplay = "";
    private int _stackVal1 = 1;
    private int _stackVal2;
    private double _memory;
    private int _trig;

    public string Display { get; private set; } = StrEmpty;
    public string History { get; private set; } = "";
    public string Mode { get; private set; } = "deg"; // "deg" or "rad"
    public bool HasMemory { get; private set; }

    public void SetMode(string mode)
    {
        Mode = mode == "rad" ? "rad" : "deg";
    }

    private bool HasErrorState() =>
        Display.Contains(StrInf, StringComparison.Ordinal) ||
        Display.Contains(StrMathError, StringComparison.Ordinal) ||
        Display.Contains(StrNaN, StringComparison.Ordinal);

    private static double ParseDouble(string s)
    {
        if (string.IsNullOrWhiteSpace(s)) return 0;
        return double.TryParse(s, NumberStyles.Float, CultureInfo.InvariantCulture, out double v) ? v : double.NaN;
    }

    private static string FormatDouble(double v)
    {
        if (double.IsNaN(v)) return StrMathError;
        if (double.IsPositiveInfinity(v)) return StrInf;
        if (double.IsNegativeInfinity(v)) return "-" + StrInf;
        if (v == 0) return "0"; // normalizes -0
        return v.ToString("G15", CultureInfo.InvariantCulture);
    }

    private static string FormatPrecision(double retVal, int trigFlag)
    {
        if (double.IsNaN(retVal)) return StrMathError;
        if (double.IsPositiveInfinity(retVal)) return StrInf;
        if (double.IsNegativeInfinity(retVal)) return "-" + StrInf;
        if (retVal == 0) return "0";

        double abs = Math.Abs(retVal);
        if ((abs < 0.00000001 || abs > 100000000) && trigFlag != 1)
        {
            return FormatDouble(retVal);
        }

        // Handle values outside decimal/fixed range gracefully
        if (abs > 1e15)
        {
            return FormatDouble(retVal);
        }

        double rounded8 = Math.Round(retVal, 8, MidpointRounding.AwayFromZero);
        if (Math.Abs(rounded8 % 1.0) > 1e-12)
        {
            for (int i = 1; i < 10; i++)
            {
                double ri = Math.Round(retVal, i, MidpointRounding.AwayFromZero);
                double ri8 = Math.Round(retVal, Math.Min(15, i + 8), MidpointRounding.AwayFromZero);
                if (ri != 0 && ri8 != 0 && Math.Abs((ri / ri8) - 1.0) < 1e-12)
                {
                    return ri.ToString("F" + i, CultureInfo.InvariantCulture);
                }
            }
            return FormatDouble(retVal);
        }

        double r0 = Math.Round(retVal, 0, MidpointRounding.AwayFromZero);
        return r0 == 0 ? "0" : r0.ToString("F0", CultureInfo.InvariantCulture);
    }

    public void PressDigit(string val)
    {
        if (HasErrorState()) return;

        if (_boolClear)
        {
            Display = StrEmpty;
            _boolClear = false;
        }

        string str = Display;
        if (str.Length > MaxLength) return;

        if (val == "." && str.Contains('.') && !string.IsNullOrEmpty(History))
        {
            Display = "0.";
            History = "";
            return;
        }
        if (val == "." && str.Contains('.'))
        {
            return;
        }

        DisplayCheck();
        if (str != StrEmpty || str.Length > 1 || val == ".")
        {
            Display = str + val;
            _stackVal1 = 1;
        }
        else
        {
            Display = val;
            _stackVal1 = 1;
        }
    }

    public void PressConstant(string constName)
    {
        if (HasErrorState()) return;

        double retVal = constName switch
        {
            "pi" => Math.PI,
            "e" => Math.E,
            _ => 0
        };

        DisplayCheck();
        _stackVal1 = 1;
        _boolClear = true;
        Display = FormatDouble(retVal);
    }

    public void PressBinaryOp(string opId)
    {
        if (HasErrorState()) return;

        switch (opId)
        {
            case "plus":
                StackCheck("+");
                _newOpCode = 1;
                if (_opCode == 10 && _stackArray.Count > 0 && Equals(_stackArray[^1], "{"))
                    OpcodeChange();
                Operation();
                _stackVal1 = 0;
                break;

            case "minus":
                StackCheck("-");
                _newOpCode = 2;
                if (_opCode == 10 && _stackArray.Count > 0 && Equals(_stackArray[^1], "{"))
                    OpcodeChange();
                Operation();
                _stackVal1 = 0;
                break;

            case "mult":
                StackCheck("*");
                _newOpCode = 3;
                if (_opCode == 1 || _opCode == 2)
                    OpcodeChange();
                if (_opCode == 10)
                {
                    if ((_opCodeArray.Count > 0 && _opCodeArray[^1] < 3) || (_stackArray.Count > 0 && Equals(_stackArray[^1], "{")))
                        OpcodeChange();
                    else
                        Operation();
                }
                _stackVal1 = 0;
                break;

            case "div":
                StackCheck("/");
                _newOpCode = 4;
                if (_opCode < 4 && _opCode != 0)
                    OpcodeChange();
                if (_opCode == 10)
                {
                    if ((_opCodeArray.Count > 0 && _opCodeArray[^1] < 4) || _stackVal1 == 5 || (_stackArray.Count > 0 && Equals(_stackArray[^1], "{")))
                        OpcodeChange();
                    else
                        Operation();
                }
                _stackVal1 = 0;
                break;

            case "percent":
                StackCheck("%");
                _newOpCode = 11;
                if (_opCode < 6 && _opCode != 0)
                    OpcodeChange();
                if (_opCode == 10)
                {
                    if ((_opCodeArray.Count > 0 && _opCodeArray[^1] < 6) || (_stackArray.Count > 0 && Equals(_stackArray[^1], "{")))
                        OpcodeChange();
                    else
                        Operation();
                }
                _stackVal1 = 0;
                break;

            case "exp":
                StackCheck("e+0");
                _newOpCode = 9;
                if (_opCode < 6 && _opCode != 0)
                    OpcodeChange();
                if (_opCode == 10)
                {
                    if ((_opCodeArray.Count > 0 && _opCodeArray[^1] < 6) || (_stackArray.Count > 0 && Equals(_stackArray[^1], "{")))
                        OpcodeChange();
                    else
                        Operation();
                }
                _stackVal1 = 1;
                _stackVal2 = 7;
                break;

            case "ypowx":
                StackCheck("^");
                _newOpCode = 6;
                if (_opCode < 6 && _opCode != 0)
                    OpcodeChange();
                if (_opCode == 10)
                {
                    if ((_opCodeArray.Count > 0 && _opCodeArray[^1] < 6) || (_stackArray.Count > 0 && Equals(_stackArray[^1], "{")))
                        OpcodeChange();
                    else
                        Operation();
                }
                _stackVal1 = 0;
                break;

            case "mod":
                StackCheck("mod");
                _newOpCode = 5;
                if (_opCode == 1 || _opCode == 2)
                    OpcodeChange();
                if (_opCode == 10)
                {
                    if ((_opCodeArray.Count > 0 && (_opCodeArray[^1] == 1 || _opCodeArray[^1] == 2)) || (_stackArray.Count > 0 && Equals(_stackArray[^1], "{")))
                        OpcodeChange();
                    else
                        Operation();
                }
                _stackVal1 = 0;
                break;

            case "yrootx":
                StackCheck("yroot");
                _newOpCode = 7;
                if (_opCode < 6 && _opCode != 0)
                    OpcodeChange();
                if (_opCode == 10)
                {
                    if ((_opCodeArray.Count > 0 && _opCodeArray[^1] < 6) || (_stackArray.Count > 0 && Equals(_stackArray[^1], "{")))
                        OpcodeChange();
                    else
                        Operation();
                }
                _stackVal1 = 0;
                break;

            case "ylogx":
                StackCheck("logxBasey");
                _newOpCode = 8;
                if (_opCode == 1 || _opCode == 2)
                    OpcodeChange();
                if (_opCode == 10)
                {
                    if ((_opCodeArray.Count > 0 && _opCodeArray[^1] < 3) || (_stackArray.Count > 0 && Equals(_stackArray[^1], "{")))
                        OpcodeChange();
                    else
                        Operation();
                }
                _stackVal1 = 0;
                break;

            case "open":
                _displayString = History + "(";
                _newOpCode = 0;
                Display = StrEmpty;
                if (_opCode != 0)
                    OpcodeChange();
                _openArray.Add("{");
                _stackArray.Add("{");
                _stackVal1 = 1;
                break;

            case "close":
                if (_stackVal2 == 6)
                {
                    _stackVal = ParseDouble(Display);
                    _displayString = History + Display + ")";
                }
                else if (_newOpCode != 10)
                {
                    if (_stackVal1 != 3)
                    {
                        if (History.Contains("e+0") && Display.Contains('-'))
                            History = History.Replace("e+0", "e");
                        else if (History.Contains("e+0"))
                            History = History.Replace("e+0", "e+");
                        _displayString = History + Display + ")";
                    }
                    else
                    {
                        _displayString = History + ")";
                    }
                }
                else
                {
                    _displayString = History + ")";
                }

                if (_openArray.Count > 0)
                {
                    _openArray.RemoveAt(_openArray.Count - 1);
                    _newOpCode = 10;
                    while (_opCodeArray.Count > 0 || _openArray.Count > 0)
                    {
                        if (_stackArray.Count > 0 && Equals(_stackArray[^1], "{"))
                        {
                            _stackArray.RemoveAt(_stackArray.Count - 1);
                            break;
                        }
                        OscBinaryOperation();
                        if (_stackArray.Count == 0) break;
                        object top = _stackArray[^1];
                        if (Equals(top, "{"))
                        {
                            _stackArray.RemoveAt(_stackArray.Count - 1);
                            _opCode = 0;
                            break;
                        }
                        _stackVal = Convert.ToDouble(top, CultureInfo.InvariantCulture);
                        _stackArray.RemoveAt(_stackArray.Count - 1);
                        if (_opCodeArray.Count > 0)
                        {
                            _opCode = _opCodeArray[^1];
                            _opCodeArray.RemoveAt(_opCodeArray.Count - 1);
                        }
                        else
                        {
                            _opCode = 0;
                        }
                        if (_opCodeArray.Count == 0 && _stackArray.Count > 0 && !Equals(_stackArray[^1], "{"))
                        {
                            _stackVal = Convert.ToDouble(_stackArray[^1], CultureInfo.InvariantCulture);
                        }
                    }
                }
                else
                {
                    return;
                }
                _stackVal2 = 1;
                _stackVal1 = 5;
                break;

            default:
                return;
        }

        if (_opCode != 0)
        {
            OscBinaryOperation();
        }
        else
        {
            _stackVal = ParseDouble(Display);
            _boolClear = true;
        }
        _opCode = _newOpCode;
        History = _displayString;
    }

    public void PressUnaryOp(string opId)
    {
        if (HasErrorState()) return;

        double x = ParseDouble(Display);
        string? errorStr = null;
        double retVal = 0;

        switch (opId)
        {
            case "sign":
                retVal = -x;
                _trig = 1;
                _stackVal2 = 3;
                break;
            case "inv":
                if (x == 0) { errorStr = StrInf; }
                else { retVal = 1.0 / x; }
                DisplayTrigonometric("reciproc", x);
                break;
            case "square":
                retVal = x * x;
                DisplayTrigonometric("sqr", x);
                break;
            case "sqrt":
                if (x < 0) errorStr = StrMathError;
                else retVal = Math.Sqrt(x);
                DisplayTrigonometric("sqrt", x);
                break;
            case "cube":
                retVal = x * x * x;
                DisplayTrigonometric("cube", x);
                break;
            case "cuberoot":
                retVal = NthRoot(x, 3);
                DisplayTrigonometric("cuberoot", x);
                break;
            case "ln":
                if (x <= 0) errorStr = x == 0 ? "-" + StrInf : StrMathError;
                else retVal = Math.Log(x);
                DisplayTrigonometric("ln", x);
                break;
            case "log":
                if (x <= 0) errorStr = x == 0 ? "-" + StrInf : StrMathError;
                else retVal = Math.Log10(x);
                DisplayTrigonometric("log", x);
                break;
            case "log2":
                if (x <= 0) errorStr = x == 0 ? "-" + StrInf : StrMathError;
                else retVal = Math.Log2(x);
                DisplayTrigonometric("logXbase2", x);
                break;
            case "exp":
                retVal = Math.Exp(x);
                DisplayTrigonometric("powe", x);
                break;
            case "10x":
                retVal = Math.Pow(10, x);
                DisplayTrigonometric("powten", x);
                break;
            case "fact":
                (double fVal, string? fErr) = Factorial(x);
                retVal = fVal;
                errorStr = fErr;
                DisplayTrigonometric("fact", x);
                break;
            case "abs":
                retVal = Math.Abs(x);
                DisplayTrigonometric("abs", x);
                break;
            case "sin":
                (retVal, errorStr) = SinCalc(Mode, x);
                ModeText("sin", x);
                _trig = 1;
                break;
            case "cos":
                (retVal, errorStr) = CosCalc(Mode, x);
                ModeText("cos", x);
                _trig = 1;
                break;
            case "tan":
                (retVal, errorStr) = TanCalc(Mode, x);
                ModeText("tan", x);
                _trig = 1;
                break;
            case "asin":
                (retVal, errorStr) = SinInvCalc(Mode, x);
                ModeText("asin", x);
                _trig = 1;
                break;
            case "acos":
                (retVal, errorStr) = CosInvCalc(Mode, x);
                ModeText("acos", x);
                _trig = 1;
                break;
            case "atan":
                (retVal, errorStr) = TanInvCalc(Mode, x);
                ModeText("atan", x);
                _trig = 1;
                break;
            case "sinh":
                retVal = Math.Sinh(x);
                ModeText("sinh", x);
                break;
            case "cosh":
                retVal = Math.Cosh(x);
                ModeText("cosh", x);
                break;
            case "tanh":
                retVal = Math.Tanh(x);
                ModeText("tanh", x);
                break;
            case "asinh":
                retVal = Math.Log(x + Math.Sqrt(x * x + 1));
                ModeText("sinh⁻¹", x);
                break;
            case "acosh":
                if (x < 1) errorStr = StrMathError;
                else retVal = Math.Log(x + Math.Sqrt(x + 1) * Math.Sqrt(x - 1));
                ModeText("cosh⁻¹", x);
                break;
            case "atanh":
                if (x == 1) errorStr = StrInf;
                else if (x == -1) errorStr = "-" + StrInf;
                else if (x < -1 || x > 1) errorStr = StrMathError;
                else retVal = 0.5 * (Math.Log(1 + x) - Math.Log(1 - x));
                ModeText("tanh⁻¹", x);
                break;
            default:
                return;
        }

        if (_stackVal2 == 1 && errorStr == null)
        {
            _stackVal = retVal;
        }
        if (_stackVal2 != 3)
        {
            _stackVal2 = 2;
        }
        _stackVal1 = 3;
        _boolClear = true;

        if (errorStr != null)
        {
            Display = errorStr;
        }
        else
        {
            Display = FormatPrecision(retVal, _trig);
        }

        _trig = 0;
        History = _displayString;
    }

    public void PressMemory(string memOp)
    {
        if (HasErrorState()) return;

        double x = string.IsNullOrEmpty(Display) ? 0 : ParseDouble(Display);
        switch (memOp)
        {
            case "MS":
                _memory = x;
                HasMemory = true;
                break;
            case "M+":
                _memory += x;
                HasMemory = true;
                break;
            case "M-":
                _memory -= x;
                HasMemory = true;
                break;
            case "MR":
                Display = FormatDouble(_memory);
                _stackVal1 = 1;
                break;
            case "MC":
                _memory = 0;
                HasMemory = false;
                break;
        }
        _boolClear = true;
    }

    public void PressCommand(string cmd)
    {
        string strInput = Display;
        switch (cmd)
        {
            case "enter":
                if (HasErrorState()) return;
                while (_opCode != 0 || _opCodeArray.Count > 0)
                {
                    if (_stackArray.Count > 0 && Equals(_stackArray[^1], "{"))
                    {
                        _stackArray.RemoveAt(_stackArray.Count - 1);
                    }
                    OscBinaryOperation();
                    if (_stackArray.Count > 0)
                    {
                        object top = _stackArray[^1];
                        _stackVal = Equals(top, "{") ? 0 : Convert.ToDouble(top, CultureInfo.InvariantCulture);
                        _stackArray.RemoveAt(_stackArray.Count - 1);
                    }
                    else
                    {
                        _stackVal = 0;
                    }

                    if (_opCodeArray.Count > 0)
                    {
                        _opCode = _opCodeArray[^1];
                        _opCodeArray.RemoveAt(_opCodeArray.Count - 1);
                    }
                    else
                    {
                        _opCode = 0;
                    }
                }
                _opCode = 0;
                _displayString = "";
                _trigDisplay = "";
                _stackVal = 0;
                _openArray.Clear();
                if (_stackVal1 != 2)
                {
                    if (_stackVal1 == 3 || _stackVal2 == 1)
                    {
                        if (_stackVal2 != 3) strInput = "";
                    }
                    if (_newOpCode == 9)
                    {
                        if (strInput.Contains('-'))
                        {
                            int idx = History.LastIndexOf('+');
                            if (idx >= 0) History = History[..idx];
                        }
                        else
                        {
                            History = History.Replace("e+0", "e+");
                        }
                    }
                    History += strInput;
                }
                _stackVal1 = 2;
                _newOpCode = 0;
                _stackVal2 = 0;
                _stackArray.Clear();
                _opCodeArray.Clear();
                break;

            case "back":
                if (_stackVal1 == 1 || _stackVal2 == 3)
                {
                    if (HasErrorState()) return;
                    if (strInput.Length > 1)
                    {
                        string next = strInput[..^1];
                        Display = next == "-" ? "0" : next;
                    }
                    else
                    {
                        Display = "0";
                    }
                }
                break;

            case "allclr":
                Display = StrEmpty;
                _displayString = "";
                _trigDisplay = "";
                _stackArray.Clear();
                _opCodeArray.Clear();
                _openArray.Clear();
                History = "";
                _stackVal = 0;
                _stackVal1 = 1;
                _stackVal2 = 0;
                _newOpCode = 0;
                _opCode = 0;
                _boolClear = true;
                break;
        }
    }

    private void StackCheck(string text)
    {
        if (_stackVal1 == 2)
        {
            History = "";
        }
        if (_stackVal1 == 0)
        {
            _opCode = 0;
            int x = _newOpCode switch
            {
                5 => 3,
                7 => 5,
                8 => 9,
                _ => 1
            };
            if (!History.Contains("e+") && History.Length >= x)
            {
                History = History[..^x];
            }
            _stackVal2 = 2;
        }
        if (_stackVal1 == 5 || _stackVal2 == 2)
        {
            _stackVal2 = 0;
            _displayString = History + text;
        }
        else
        {
            if (History.Contains("e+0") && Display.Contains('-'))
                History = History.Replace("e+0", "e");
            else if (History.Contains("e+0"))
                History = History.Replace("e+0", "e+");
            _displayString = History + Display + text;
        }
    }

    private void Operation()
    {
        while (_opCodeArray.Count > 0 && _opCode != 0)
        {
            if (_opCode == 10)
            {
                _opCode = _opCodeArray[^1];
                _stackVal = Convert.ToDouble(_stackArray[^1], CultureInfo.InvariantCulture);
                if (_newOpCode == 1 || _newOpCode == 2 || _newOpCode <= _opCode)
                {
                    _opCodeArray.RemoveAt(_opCodeArray.Count - 1);
                    _stackArray.RemoveAt(_stackArray.Count - 1);
                }
                else
                {
                    _opCode = 0;
                    break;
                }
            }
            else if (_stackArray.Count > 0 && Equals(_stackArray[^1], "{"))
            {
                break;
            }
            else
            {
                OscBinaryOperation();
                if (_stackArray.Count == 0) break;
                object top = _stackArray[^1];
                if (Equals(top, "{"))
                {
                    _opCode = 0;
                    break;
                }
                _stackVal = Convert.ToDouble(top, CultureInfo.InvariantCulture);
                _opCode = _opCodeArray[^1];
                if (_newOpCode == 1 || _newOpCode == 2 || _newOpCode <= _opCode)
                {
                    _opCodeArray.RemoveAt(_opCodeArray.Count - 1);
                    _stackArray.RemoveAt(_stackArray.Count - 1);
                }
                else
                {
                    _opCode = 0;
                    break;
                }
                if (_opCodeArray.Count == 0 && _stackArray.Count > 0 && !Equals(_stackArray[^1], "{"))
                {
                    _stackVal = Convert.ToDouble(_stackArray[^1], CultureInfo.InvariantCulture);
                }
            }
        }
    }

    private void OpcodeChange()
    {
        if (_opCode != 10 && _opCode != 0)
        {
            _opCodeArray.Add(_opCode);
            _stackArray.Add(_stackVal);
        }
        if (_opCode == 0)
        {
            _stackArray.Add(_stackVal);
        }
        _opCode = 0;
    }

    private void DisplayCheck()
    {
        switch (_stackVal1)
        {
            case 2:
                History = "";
                break;
            case 3:
                if (History.Length >= _trigDisplay.Length)
                    History = History[..^_trigDisplay.Length];
                _stackVal2 = 4;
                break;
            case 5:
                string s = "";
                string d = _displayString;
                for (int i = _openArray.Count; i >= 0; i--)
                {
                    int idx = d.IndexOf('(');
                    string part = idx >= 0 ? d[..(idx + 1)] : d;
                    s += part;
                    if (!string.IsNullOrEmpty(s))
                    {
                        int pos = d.IndexOf(s, StringComparison.Ordinal);
                        if (pos >= 0) d = d.Remove(pos, s.Length);
                    }
                }
                int lastOpen = s.LastIndexOf('(');
                _displayString = lastOpen >= 0 ? s[..lastOpen] : s;
                History = _displayString;
                _stackVal2 = 6;
                break;
        }
    }

    private void OscBinaryOperation()
    {
        double x2 = ParseDouble(Display);
        switch (_opCode)
        {
            case 9: _stackVal *= Math.Pow(10, x2); break;
            case 1: _stackVal += x2; break;
            case 2: _stackVal -= x2; break;
            case 3: _stackVal *= x2; break;
            case 4: _stackVal /= x2; break;
            case 6: _stackVal = Math.Pow(_stackVal, x2); break;
            case 5: _stackVal %= x2; break;
            case 7: _stackVal = NthRoot(_stackVal, x2); break;
            case 8: _stackVal = Math.Log(_stackVal) / Math.Log(x2); break;
            case 11: _stackVal = _stackVal / 100.0 * x2; break;
            case 0: _stackVal = x2; break;
        }
        Display = FormatPrecision(_stackVal, 0);
        _boolClear = true;
        _trig = 0;
    }

    private void ModeText(string text, double x)
    {
        string mode = Mode == "deg" ? "d" : "r";
        DisplayTrigonometric(text + mode, x);
    }

    private void DisplayTrigonometric(string text, double x)
    {
        string xStr = FormatDouble(x);
        if (_stackVal2 == 1)
        {
            string s = "";
            string d = _displayString;
            for (int i = _openArray.Count; i >= 0; i--)
            {
                int idx = d.LastIndexOf('(');
                string part = idx >= 0 ? d[..(idx + 1)] : d;
                s += part;
                if (!string.IsNullOrEmpty(s))
                {
                    int pos = d.IndexOf(s, StringComparison.Ordinal);
                    if (pos >= 0) d = d.Remove(pos, s.Length);
                }
            }
            int lastOpen = s.LastIndexOf('(');
            _displayString = lastOpen >= 0 ? s[..lastOpen] : s;
            _trigDisplay = $"{text}({xStr})";
        }
        if (_stackVal2 == 2 || _stackVal1 == 3)
        {
            if (_stackVal2 == 3)
            {
                _trigDisplay = $"{text}({xStr})";
                _stackVal2 = 2;
            }
            else
            {
                if (!string.IsNullOrEmpty(_trigDisplay))
                {
                    int idx = _displayString.IndexOf(_trigDisplay, StringComparison.Ordinal);
                    if (idx >= 0) _displayString = _displayString.Remove(idx, _trigDisplay.Length);
                }
                _trigDisplay = $"{text}({_trigDisplay})";
            }
        }
        else
        {
            if (_stackVal2 == 4) _displayString = "";
            _trigDisplay = $"{text}({xStr})";
        }
        _displayString += _trigDisplay;
    }

    private static double NthRoot(double x, double n)
    {
        bool negate = Math.Abs(n % 2 - 1) < 1e-12 && x < 0;
        if (negate) x = -x;
        double possible = Math.Pow(x, 1.0 / n);
        return negate ? -possible : possible;
    }

    private static double ChangeXBasedOnMode(string mode, double inputValue) =>
        mode == "deg" ? inputValue * (Math.PI / 180.0) : inputValue;

    private static double ChangeValOfInvBasedOnMode(string mode, double ipVal) =>
        mode == "deg" ? (180.0 / Math.PI) * ipVal : ipVal;

    private static (double, string?) SinCalc(string mode, double inputVal)
    {
        double ipVal = ChangeXBasedOnMode(mode, inputVal);
        if (Math.Abs(Math.Round(ipVal, 8) % Math.PI) < 1e-8) return (0, null);
        return (Math.Sin(ipVal), null);
    }

    private static (double, string?) CosCalc(string mode, double inputVal)
    {
        double ipVal = ChangeXBasedOnMode(mode, inputVal);
        double rIp = Math.Round(ipVal, 8);
        double rHalfPi = Math.Round(Math.PI / 2.0, 8);
        if (Math.Abs(rIp % rHalfPi) < 1e-8)
        {
            double ratio = Math.Round(rIp / rHalfPi, 8);
            if (Math.Abs(ratio % 2.0) < 1e-8) return (Math.Cos(ipVal), null);
            return (0, null);
        }
        return (Math.Cos(ipVal), null);
    }

    private static (double, string?) TanCalc(string mode, double inputVal)
    {
        double ipVal = ChangeXBasedOnMode(mode, inputVal);
        double halfPi = Math.PI / 2.0;
        if (Math.Abs(ipVal % halfPi) < 1e-12)
        {
            if (Math.Abs((ipVal / halfPi) % 2.0) < 1e-12) return (0, null);
            return (0, StrMathError);
        }
        if (mode == "deg" && Math.Abs(Math.Abs(inputVal) % 180.0 - 90.0) < 1e-12)
            return (0, StrMathError);
        return (Math.Tan(ipVal), null);
    }

    private static (double, string?) SinInvCalc(string mode, double inputVal)
    {
        if (inputVal < -1 || inputVal > 1) return (0, StrMathError);
        return (ChangeValOfInvBasedOnMode(mode, Math.Asin(inputVal)), null);
    }

    private static (double, string?) CosInvCalc(string mode, double inputVal)
    {
        if (inputVal < -1 || inputVal > 1) return (0, StrMathError);
        return (ChangeValOfInvBasedOnMode(mode, Math.Acos(inputVal)), null);
    }

    private static (double, string?) TanInvCalc(string mode, double inputVal) =>
        (ChangeValOfInvBasedOnMode(mode, Math.Atan(inputVal)), null);

    private static (double, string?) Factorial(double n)
    {
        if (n > 170) return (0, StrInf);
        if (n == 1 || n == 0) return (1, null);
        if (n < 0) return (0, StrMathError);
        if (Math.Abs(n % 1.0) > 1e-12) return (Gamma(n + 1), null);

        double res = 1;
        for (int i = 2; i <= (int)Math.Round(n); i++) res *= i;
        return (res, null);
    }

    private static double Gamma(double n)
    {
        const int g = 7;
        double[] p =
        {
            0.99999999999980993, 676.5203681218851, -1259.1392167224028,
            771.32342877765313, -176.61502916214059, 12.507343278686905,
            -0.13857109526572012, 9.9843695780195716e-6, 1.5056327351493116e-7
        };
        if (n < 0.5)
        {
            return Math.PI / Math.Sin(n * Math.PI) / Gamma(1 - n);
        }
        n -= 1;
        double x = p[0];
        for (int i = 1; i < g + 2; i++)
        {
            x += p[i] / (n + i);
        }
        double t = n + g + 0.5;
        return Math.Sqrt(2 * Math.PI) * Math.Pow(t, n + 0.5) * Math.Exp(-t) * x;
    }
}
