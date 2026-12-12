using System;
using System.Globalization;
using ScientificCalculator.Engine;

int passed = 0;
int failed = 0;

void AssertEqual(string expected, string actual, string label)
{
    if (expected == actual)
    {
        passed++;
    }
    else
    {
        failed++;
        Console.Error.WriteLine($"FAIL [{label}]: expected '{expected}', got '{actual}'");
    }
}

void AssertApprox(double expected, string actualStr, double tol, string label)
{
    if (double.TryParse(actualStr, NumberStyles.Float, CultureInfo.InvariantCulture, out double actual) &&
        Math.Abs(expected - actual) <= tol)
    {
        passed++;
    }
    else
    {
        failed++;
        Console.Error.WriteLine($"FAIL [{label}]: expected ~{expected}, got '{actualStr}'");
    }
}

var calc = new CalculatorEngine();

// 1. Precedence: 2 + 3 * 4 = 14
calc.PressDigit("2");
calc.PressBinaryOp("plus");
calc.PressDigit("3");
calc.PressBinaryOp("mult");
calc.PressDigit("4");
calc.PressCommand("enter");
AssertEqual("14", calc.Display, "2 + 3 * 4");
calc.PressCommand("allclr");

// 2. Parentheses: (2 + 3) * 4 = 20
calc.PressBinaryOp("open");
calc.PressDigit("2");
calc.PressBinaryOp("plus");
calc.PressDigit("3");
calc.PressBinaryOp("close");
calc.PressBinaryOp("mult");
calc.PressDigit("4");
calc.PressCommand("enter");
AssertEqual("20", calc.Display, "(2 + 3) * 4");
calc.PressCommand("allclr");

// 3. Trig Deg: sin(30) = 0.5, cos(60) = 0.5, tan(45) = 1
calc.SetMode("deg");
calc.PressDigit("3");
calc.PressDigit("0");
calc.PressUnaryOp("sin");
AssertEqual("0.5", calc.Display, "sin(30 deg)");
calc.PressCommand("allclr");

calc.PressDigit("6");
calc.PressDigit("0");
calc.PressUnaryOp("cos");
AssertEqual("0.5", calc.Display, "cos(60 deg)");
calc.PressCommand("allclr");

calc.PressDigit("4");
calc.PressDigit("5");
calc.PressUnaryOp("tan");
AssertEqual("1", calc.Display, "tan(45 deg)");
calc.PressCommand("allclr");

// 4. Factorial: 5! = 120
calc.PressDigit("5");
calc.PressUnaryOp("fact");
AssertEqual("120", calc.Display, "5!");
calc.PressCommand("allclr");

// 5. Log & Exp: log(100) = 2, log2(8) = 3, 2^10 = 1024
calc.PressDigit("1");
calc.PressDigit("0");
calc.PressDigit("0");
calc.PressUnaryOp("log");
AssertEqual("2", calc.Display, "log10(100)");
calc.PressCommand("allclr");

calc.PressDigit("8");
calc.PressUnaryOp("log2");
AssertEqual("3", calc.Display, "log2(8)");
calc.PressCommand("allclr");

calc.PressDigit("2");
calc.PressBinaryOp("ypowx");
calc.PressDigit("1");
calc.PressDigit("0");
calc.PressCommand("enter");
AssertEqual("1024", calc.Display, "2^10");
calc.PressCommand("allclr");

// 6. Memory: MS, M+, M-, MR, MC
calc.PressDigit("1");
calc.PressDigit("0");
calc.PressMemory("MS");
AssertEqual("True", calc.HasMemory.ToString(), "HasMemory after MS");
calc.PressDigit("5");
calc.PressMemory("M+");
calc.PressDigit("3");
calc.PressMemory("M-");
calc.PressCommand("allclr");
calc.PressMemory("MR");
AssertEqual("12", calc.Display, "Memory MR after 10+5-3");
calc.PressMemory("MC");
AssertEqual("False", calc.HasMemory.ToString(), "HasMemory after MC");
calc.PressCommand("allclr");

// 7. Hyperbolic & root
calc.PressDigit("2");
calc.PressDigit("7");
calc.PressUnaryOp("cuberoot");
AssertEqual("3", calc.Display, "cuberoot(27)");
calc.PressCommand("allclr");

calc.PressDigit("1");
calc.PressUnaryOp("sinh");
AssertApprox(Math.Sinh(1), calc.Display, 1e-6, "sinh(1)");
calc.PressCommand("allclr");

calc.PressDigit("1");
calc.PressUnaryOp("sign");
calc.PressUnaryOp("atanh");
AssertEqual("-Infinity", calc.Display, "atanh(-1)");
calc.PressCommand("allclr");

Console.WriteLine($"EngineTests: {passed} passed, {failed} failed.");
return failed == 0 ? 0 : 1;
