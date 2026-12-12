import math
import unittest

from calculator_engine import CalculatorEngine


class TestCalculatorEngine(unittest.TestCase):
    def setUp(self) -> None:
        self.calc = CalculatorEngine()

    def test_precedence(self) -> None:
        for d in "2":
            self.calc.press_digit(d)
        self.calc.press_binary_op("plus")
        self.calc.press_digit("3")
        self.calc.press_binary_op("mult")
        self.calc.press_digit("4")
        self.calc.press_command("enter")
        self.assertEqual(self.calc.display, "14")

    def test_parentheses(self) -> None:
        self.calc.press_binary_op("open")
        self.calc.press_digit("2")
        self.calc.press_binary_op("plus")
        self.calc.press_digit("3")
        self.calc.press_binary_op("close")
        self.calc.press_binary_op("mult")
        self.calc.press_digit("4")
        self.calc.press_command("enter")
        self.assertEqual(self.calc.display, "20")

    def test_trig_deg(self) -> None:
        self.calc.set_mode("deg")
        self.calc.press_digit("3")
        self.calc.press_digit("0")
        self.calc.press_unary_op("sin")
        self.assertEqual(self.calc.display, "0.5")

        self.calc.press_command("allclr")
        self.calc.press_digit("6")
        self.calc.press_digit("0")
        self.calc.press_unary_op("cos")
        self.assertEqual(self.calc.display, "0.5")

        self.calc.press_command("allclr")
        self.calc.press_digit("4")
        self.calc.press_digit("5")
        self.calc.press_unary_op("tan")
        self.assertEqual(self.calc.display, "1")

    def test_factorial_and_logs(self) -> None:
        self.calc.press_digit("5")
        self.calc.press_unary_op("fact")
        self.assertEqual(self.calc.display, "120")

        self.calc.press_command("allclr")
        for c in "100":
            self.calc.press_digit(c)
        self.calc.press_unary_op("log")
        self.assertEqual(self.calc.display, "2")

        self.calc.press_command("allclr")
        self.calc.press_digit("8")
        self.calc.press_unary_op("log2")
        self.assertEqual(self.calc.display, "3")

    def test_memory_and_roots(self) -> None:
        self.calc.press_digit("1")
        self.calc.press_digit("0")
        self.calc.press_memory("MS")
        self.assertTrue(self.calc.has_memory)
        self.calc.press_digit("5")
        self.calc.press_memory("M+")
        self.calc.press_digit("3")
        self.calc.press_memory("M-")
        self.calc.press_command("allclr")
        self.calc.press_memory("MR")
        self.assertEqual(self.calc.display, "12")
        self.calc.press_memory("MC")
        self.assertFalse(self.calc.has_memory)

        self.calc.press_command("allclr")
        self.calc.press_digit("2")
        self.calc.press_digit("7")
        self.calc.press_unary_op("cuberoot")
        self.assertEqual(self.calc.display, "3")

        self.calc.press_command("allclr")
        self.calc.press_digit("1")
        self.calc.press_unary_op("sinh")
        self.assertAlmostEqual(float(self.calc.display), math.sinh(1), places=6)

        self.calc.press_command("allclr")
        for c in "1000":
            self.calc.press_digit(c)
        self.calc.press_binary_op("ypowx")
        for c in "1000":
            self.calc.press_digit(c)
        self.calc.press_command("enter")
        self.assertEqual(self.calc.display, "Infinity")


if __name__ == "__main__":
    unittest.main()
