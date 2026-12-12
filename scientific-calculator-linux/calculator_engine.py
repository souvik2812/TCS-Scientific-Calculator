"""Calculation and state engine faithful to the TCS iON Scientific Calculator (oscZenoedited.js)."""

from __future__ import annotations

import math


class CalculatorEngine:
    STR_NAN = "NaN"
    STR_INF = "Infinity"
    STR_MATH_ERROR = "Math Error"
    STR_EMPTY = "0"
    MAX_LENGTH = 30

    def __init__(self) -> None:
        self.display: str = self.STR_EMPTY
        self.history: str = ""
        self.mode: str = "deg"
        self.has_memory: bool = False

        self._op_code_array: list[int] = []
        self._stack_array: list[float | str] = []
        self._open_array: list[str] = []

        self._op_code: int = 0
        self._stack_val: float = 0.0
        self._bool_clear: bool = True
        self._new_op_code: int = 0
        self._display_string: str = ""
        self._trig_display: str = ""
        self._stack_val1: int = 1
        self._stack_val2: int = 0
        self._memory: float = 0.0
        self._trig: int = 0

    def set_mode(self, mode: str) -> None:
        self.mode = "rad" if mode == "rad" else "deg"

    def _has_error(self) -> bool:
        return (
            self.STR_INF in self.display
            or self.STR_MATH_ERROR in self.display
            or self.STR_NAN in self.display
        )

    @staticmethod
    def _parse_float(s: str) -> float:
        if not s or not s.strip():
            return 0.0
        try:
            return float(s)
        except ValueError:
            return float("nan")

    @classmethod
    def _format_float(cls, v: float) -> str:
        if math.isnan(v):
            return cls.STR_MATH_ERROR
        if math.isinf(v):
            return cls.STR_INF if v > 0 else f"-{cls.STR_INF}"
        if v == 0.0:
            return "0"
        return f"{v:.15g}"

    @classmethod
    def _format_precision(cls, ret_val: float, trig_flag: int) -> str:
        if math.isnan(ret_val):
            return cls.STR_MATH_ERROR
        if math.isinf(ret_val):
            return cls.STR_INF if ret_val > 0 else f"-{cls.STR_INF}"
        if ret_val == 0.0:
            return "0"

        abs_val = abs(ret_val)
        if (abs_val < 1e-8 or abs_val > 1e8) and trig_flag != 1:
            return cls._format_float(ret_val)
        if abs_val > 1e15:
            return cls._format_float(ret_val)

        if abs(round(ret_val, 8) % 1.0) > 1e-12:
            for i in range(1, 10):
                ri = round(ret_val, i)
                ri8 = round(ret_val, i + 8)
                if ri != 0 and ri8 != 0 and abs((ri / ri8) - 1.0) < 1e-12:
                    return f"{ri:.{i}f}"
            return cls._format_float(ret_val)

        r0 = round(ret_val)
        return "0" if r0 == 0 else str(r0)

    def press_digit(self, val: str) -> None:
        if self._has_error():
            return

        if self._bool_clear:
            self.display = self.STR_EMPTY
            self._bool_clear = False

        s = self.display
        if len(s) > self.MAX_LENGTH:
            return

        if val == "." and "." in s and self.history != "":
            self.display = "0."
            self.history = ""
            return
        if val == "." and "." in s:
            return

        self._display_check()
        if s != self.STR_EMPTY or len(s) > 1 or val == ".":
            self.display = s + val
            self._stack_val1 = 1
        else:
            self.display = val
            self._stack_val1 = 1

    def press_constant(self, const_name: str) -> None:
        if self._has_error():
            return

        ret_val = 0.0
        if const_name == "pi":
            ret_val = math.pi
        elif const_name == "e":
            ret_val = math.e

        self._display_check()
        self._stack_val1 = 1
        self._bool_clear = True
        self.display = self._format_float(ret_val)

    def press_binary_op(self, op_id: str) -> None:
        if self._has_error():
            return

        if op_id == "plus":
            self._stack_check("+")
            self._new_op_code = 1
            if self._op_code == 10 and self._stack_array and self._stack_array[-1] == "{":
                self._opcode_change()
            self._operation()
            self._stack_val1 = 0
        elif op_id == "minus":
            self._stack_check("-")
            self._new_op_code = 2
            if self._op_code == 10 and self._stack_array and self._stack_array[-1] == "{":
                self._opcode_change()
            self._operation()
            self._stack_val1 = 0
        elif op_id == "mult":
            self._stack_check("*")
            self._new_op_code = 3
            if self._op_code in (1, 2):
                self._opcode_change()
            if self._op_code == 10:
                if (self._op_code_array and self._op_code_array[-1] < 3) or (
                    self._stack_array and self._stack_array[-1] == "{"
                ):
                    self._opcode_change()
                else:
                    self._operation()
            self._stack_val1 = 0
        elif op_id == "div":
            self._stack_check("/")
            self._new_op_code = 4
            if 0 < self._op_code < 4:
                self._opcode_change()
            if self._op_code == 10:
                if (
                    (self._op_code_array and self._op_code_array[-1] < 4)
                    or self._stack_val1 == 5
                    or (self._stack_array and self._stack_array[-1] == "{")
                ):
                    self._opcode_change()
                else:
                    self._operation()
            self._stack_val1 = 0
        elif op_id == "percent":
            self._stack_check("%")
            self._new_op_code = 11
            if 0 < self._op_code < 6:
                self._opcode_change()
            if self._op_code == 10:
                if (self._op_code_array and self._op_code_array[-1] < 6) or (
                    self._stack_array and self._stack_array[-1] == "{"
                ):
                    self._opcode_change()
                else:
                    self._operation()
            self._stack_val1 = 0
        elif op_id == "exp":
            self._stack_check("e+0")
            self._new_op_code = 9
            if 0 < self._op_code < 6:
                self._opcode_change()
            if self._op_code == 10:
                if (self._op_code_array and self._op_code_array[-1] < 6) or (
                    self._stack_array and self._stack_array[-1] == "{"
                ):
                    self._opcode_change()
                else:
                    self._operation()
            self._stack_val1 = 1
            self._stack_val2 = 7
        elif op_id == "ypowx":
            self._stack_check("^")
            self._new_op_code = 6
            if 0 < self._op_code < 6:
                self._opcode_change()
            if self._op_code == 10:
                if (self._op_code_array and self._op_code_array[-1] < 6) or (
                    self._stack_array and self._stack_array[-1] == "{"
                ):
                    self._opcode_change()
                else:
                    self._operation()
            self._stack_val1 = 0
        elif op_id == "mod":
            self._stack_check("mod")
            self._new_op_code = 5
            if self._op_code in (1, 2):
                self._opcode_change()
            if self._op_code == 10:
                if (self._op_code_array and self._op_code_array[-1] in (1, 2)) or (
                    self._stack_array and self._stack_array[-1] == "{"
                ):
                    self._opcode_change()
                else:
                    self._operation()
            self._stack_val1 = 0
        elif op_id == "yrootx":
            self._stack_check("yroot")
            self._new_op_code = 7
            if 0 < self._op_code < 6:
                self._opcode_change()
            if self._op_code == 10:
                if (self._op_code_array and self._op_code_array[-1] < 6) or (
                    self._stack_array and self._stack_array[-1] == "{"
                ):
                    self._opcode_change()
                else:
                    self._operation()
            self._stack_val1 = 0
        elif op_id == "ylogx":
            self._stack_check("logxBasey")
            self._new_op_code = 8
            if self._op_code in (1, 2):
                self._opcode_change()
            if self._op_code == 10:
                if (self._op_code_array and self._op_code_array[-1] < 3) or (
                    self._stack_array and self._stack_array[-1] == "{"
                ):
                    self._opcode_change()
                else:
                    self._operation()
            self._stack_val1 = 0
        elif op_id == "open":
            self._display_string = self.history + "("
            self._new_op_code = 0
            self.display = self.STR_EMPTY
            if self._op_code != 0:
                self._opcode_change()
            self._open_array.append("{")
            self._stack_array.append("{")
            self._stack_val1 = 1
        elif op_id == "close":
            if self._stack_val2 == 6:
                self._stack_val = self._parse_float(self.display)
                self._display_string = self.history + self.display + ")"
            elif self._new_op_code != 10:
                if self._stack_val1 != 3:
                    if "e+0" in self.history and "-" in self.display:
                        self.history = self.history.replace("e+0", "e")
                    elif "e+0" in self.history:
                        self.history = self.history.replace("e+0", "e+")
                    self._display_string = self.history + self.display + ")"
                else:
                    self._display_string = self.history + ")"
            else:
                self._display_string = self.history + ")"

            if self._open_array:
                self._open_array.pop()
                self._new_op_code = 10
                while self._op_code_array or self._open_array:
                    if self._stack_array and self._stack_array[-1] == "{":
                        self._stack_array.pop()
                        break
                    self._osc_binary_operation()
                    if not self._stack_array:
                        break
                    top = self._stack_array[-1]
                    if top == "{":
                        self._stack_array.pop()
                        self._op_code = 0
                        break
                    self._stack_val = float(top)
                    self._stack_array.pop()
                    self._op_code = self._op_code_array.pop() if self._op_code_array else 0
                    if (
                        not self._op_code_array
                        and self._stack_array
                        and self._stack_array[-1] != "{"
                    ):
                        self._stack_val = float(self._stack_array[-1])
            else:
                return

            self._stack_val2 = 1
            self._stack_val1 = 5
        else:
            return

        if self._op_code != 0:
            self._osc_binary_operation()
        else:
            self._stack_val = self._parse_float(self.display)
            self._bool_clear = True
        self._op_code = self._new_op_code
        self.history = self._display_string

    def press_unary_op(self, op_id: str) -> None:
        if self._has_error():
            return

        x = self._parse_float(self.display)
        err: str | None = None
        ret_val: float = 0.0

        if op_id == "sign":
            ret_val = -x
            self._trig = 1
            self._stack_val2 = 3
        elif op_id == "inv":
            if x == 0:
                err = self.STR_INF
            else:
                ret_val = 1.0 / x
            self._display_trigonometric("reciproc", x)
        elif op_id == "square":
            ret_val = x * x
            self._display_trigonometric("sqr", x)
        elif op_id == "sqrt":
            if x < 0:
                err = self.STR_MATH_ERROR
            else:
                ret_val = math.sqrt(x)
            self._display_trigonometric("sqrt", x)
        elif op_id == "cube":
            ret_val = x * x * x
            self._display_trigonometric("cube", x)
        elif op_id == "cuberoot":
            ret_val = self._nth_root(x, 3)
            self._display_trigonometric("cuberoot", x)
        elif op_id == "ln":
            if x < 0:
                err = self.STR_MATH_ERROR
            elif x == 0:
                err = f"-{self.STR_INF}"
            else:
                ret_val = math.log(x)
            self._display_trigonometric("ln", x)
        elif op_id == "log":
            if x < 0:
                err = self.STR_MATH_ERROR
            elif x == 0:
                err = f"-{self.STR_INF}"
            else:
                ret_val = math.log10(x)
            self._display_trigonometric("log", x)
        elif op_id == "log2":
            if x < 0:
                err = self.STR_MATH_ERROR
            elif x == 0:
                err = f"-{self.STR_INF}"
            else:
                ret_val = math.log2(x)
            self._display_trigonometric("logXbase2", x)
        elif op_id == "exp":
            try:
                ret_val = math.exp(x)
            except OverflowError:
                err = self.STR_INF
            self._display_trigonometric("powe", x)
        elif op_id == "10x":
            try:
                ret_val = math.pow(10.0, x)
            except OverflowError:
                err = self.STR_INF
            self._display_trigonometric("powten", x)
        elif op_id == "fact":
            ret_val, err = self._factorial(x)
            self._display_trigonometric("fact", x)
        elif op_id == "abs":
            ret_val = abs(x)
            self._display_trigonometric("abs", x)
        elif op_id == "sin":
            ret_val, err = self._sin_calc(self.mode, x)
            self._mode_text("sin", x)
            self._trig = 1
        elif op_id == "cos":
            ret_val, err = self._cos_calc(self.mode, x)
            self._mode_text("cos", x)
            self._trig = 1
        elif op_id == "tan":
            ret_val, err = self._tan_calc(self.mode, x)
            self._mode_text("tan", x)
            self._trig = 1
        elif op_id == "asin":
            ret_val, err = self._sin_inv_calc(self.mode, x)
            self._mode_text("asin", x)
            self._trig = 1
        elif op_id == "acos":
            ret_val, err = self._cos_inv_calc(self.mode, x)
            self._mode_text("acos", x)
            self._trig = 1
        elif op_id == "atan":
            ret_val, err = self._tan_inv_calc(self.mode, x)
            self._mode_text("atan", x)
            self._trig = 1
        elif op_id == "sinh":
            try:
                ret_val = math.sinh(x)
            except OverflowError:
                err = self.STR_INF if x > 0 else f"-{self.STR_INF}"
            self._mode_text("sinh", x)
        elif op_id == "cosh":
            try:
                ret_val = math.cosh(x)
            except OverflowError:
                err = self.STR_INF
            self._mode_text("cosh", x)
        elif op_id == "tanh":
            ret_val = math.tanh(x)
            self._mode_text("tanh", x)
        elif op_id == "asinh":
            ret_val = math.asinh(x)
            self._mode_text("sinh⁻¹", x)
        elif op_id == "acosh":
            if x < 1:
                err = self.STR_MATH_ERROR
            else:
                ret_val = math.acosh(x)
            self._mode_text("cosh⁻¹", x)
        elif op_id == "atanh":
            if abs(x) == 1:
                err = self.STR_INF if x > 0 else f"-{self.STR_INF}"
            elif abs(x) > 1:
                err = self.STR_MATH_ERROR
            else:
                ret_val = math.atanh(x)
            self._mode_text("tanh⁻¹", x)
        else:
            return

        if self._stack_val2 == 1 and err is None:
            self._stack_val = ret_val
        if self._stack_val2 != 3:
            self._stack_val2 = 2
        self._stack_val1 = 3
        self._bool_clear = True

        self.display = err if err is not None else self._format_precision(ret_val, self._trig)
        self._trig = 0
        self.history = self._display_string

    def press_memory(self, mem_op: str) -> None:
        if self._has_error():
            return
        x = 0.0 if self.display == "" else self._parse_float(self.display)
        if mem_op == "MS":
            self._memory = x
            self.has_memory = True
        elif mem_op == "M+":
            self._memory += x
            self.has_memory = True
        elif mem_op == "M-":
            self._memory -= x
            self.has_memory = True
        elif mem_op == "MR":
            self.display = self._format_float(self._memory)
            self._stack_val1 = 1
        elif mem_op == "MC":
            self._memory = 0.0
            self.has_memory = False
        self._bool_clear = True

    def press_command(self, cmd: str) -> None:
        str_input = self.display
        if cmd == "enter":
            if self._has_error():
                return
            while self._op_code != 0 or self._op_code_array:
                if self._stack_array and self._stack_array[-1] == "{":
                    self._stack_array.pop()
                self._osc_binary_operation()
                if self._stack_array:
                    top = self._stack_array.pop()
                    self._stack_val = 0.0 if top == "{" else float(top)
                else:
                    self._stack_val = 0.0
                self._op_code = self._op_code_array.pop() if self._op_code_array else 0

            self._op_code = 0
            self._display_string = ""
            self._trig_display = ""
            self._stack_val = 0.0
            self._open_array.clear()
            if self._stack_val1 != 2:
                if self._stack_val1 == 3 or self._stack_val2 == 1:
                    if self._stack_val2 != 3:
                        str_input = ""
                if self._new_op_code == 9:
                    if "-" in str_input:
                        idx = self.history.rfind("+")
                        if idx >= 0:
                            self.history = self.history[:idx]
                    else:
                        self.history = self.history.replace("e+0", "e+")
                self.history += str_input
            self._stack_val1 = 2
            self._new_op_code = 0
            self._stack_val2 = 0
            self._stack_array.clear()
            self._op_code_array.clear()

        elif cmd == "back":
            if self._stack_val1 == 1 or self._stack_val2 == 3:
                if self._has_error():
                    return
                if len(str_input) > 1:
                    nxt = str_input[:-1]
                    self.display = "0" if nxt == "-" else nxt
                else:
                    self.display = "0"

        elif cmd == "allclr":
            self.display = self.STR_EMPTY
            self._display_string = ""
            self._trig_display = ""
            self._stack_array.clear()
            self._op_code_array.clear()
            self._open_array.clear()
            self.history = ""
            self._stack_val = 0.0
            self._stack_val1 = 1
            self._stack_val2 = 0
            self._new_op_code = 0
            self._op_code = 0
            self._bool_clear = True

    def _stack_check(self, text: str) -> None:
        if self._stack_val1 == 2:
            self.history = ""
        if self._stack_val1 == 0:
            self._op_code = 0
            x = {5: 3, 7: 5, 8: 9}.get(self._new_op_code, 1)
            if "e+" not in self.history and len(self.history) >= x:
                self.history = self.history[:-x]
            self._stack_val2 = 2

        if self._stack_val1 == 5 or self._stack_val2 == 2:
            self._stack_val2 = 0
            self._display_string = self.history + text
        else:
            if "e+0" in self.history and "-" in self.display:
                self.history = self.history.replace("e+0", "e")
            elif "e+0" in self.history:
                self.history = self.history.replace("e+0", "e+")
            self._display_string = self.history + self.display + text

    def _operation(self) -> None:
        while self._op_code_array and self._op_code != 0:
            if self._op_code == 10:
                self._op_code = self._op_code_array[-1]
                self._stack_val = float(self._stack_array[-1])
                if self._new_op_code in (1, 2) or self._new_op_code <= self._op_code:
                    self._op_code_array.pop()
                    self._stack_array.pop()
                else:
                    self._op_code = 0
                    break
            elif self._stack_array and self._stack_array[-1] == "{":
                break
            else:
                self._osc_binary_operation()
                if not self._stack_array:
                    break
                top = self._stack_array[-1]
                if top == "{":
                    self._op_code = 0
                    break
                self._stack_val = float(top)
                self._op_code = self._op_code_array[-1]
                if self._new_op_code in (1, 2) or self._new_op_code <= self._op_code:
                    self._op_code_array.pop()
                    self._stack_array.pop()
                else:
                    self._op_code = 0
                    break
                if (
                    not self._op_code_array
                    and self._stack_array
                    and self._stack_array[-1] != "{"
                ):
                    self._stack_val = float(self._stack_array[-1])

    def _opcode_change(self) -> None:
        if self._op_code not in (0, 10):
            self._op_code_array.append(self._op_code)
            self._stack_array.append(self._stack_val)
        if self._op_code == 0:
            self._stack_array.append(self._stack_val)
        self._op_code = 0

    def _display_check(self) -> None:
        if self._stack_val1 == 2:
            self.history = ""
        elif self._stack_val1 == 3:
            if len(self.history) >= len(self._trig_display):
                self.history = self.history[: len(self.history) - len(self._trig_display)]
            self._stack_val2 = 4
        elif self._stack_val1 == 5:
            s = ""
            d = self._display_string
            for _ in range(len(self._open_array), -1, -1):
                idx = d.find("(")
                part = d[: idx + 1] if idx >= 0 else d
                s += part
                if s:
                    d = d.replace(s, "", 1)
            last_open = s.rfind("(")
            self._display_string = s[:last_open] if last_open >= 0 else s
            self.history = self._display_string
            self._stack_val2 = 6

    def _osc_binary_operation(self) -> None:
        x2 = self._parse_float(self.display)
        try:
            if self._op_code == 9:
                self._stack_val *= math.pow(10.0, x2)
            elif self._op_code == 1:
                self._stack_val += x2
            elif self._op_code == 2:
                self._stack_val -= x2
            elif self._op_code == 3:
                self._stack_val *= x2
            elif self._op_code == 4:
                self._stack_val = float("inf") if x2 == 0 and self._stack_val > 0 else (
                    float("-inf") if x2 == 0 and self._stack_val < 0 else (
                        float("nan") if x2 == 0 else self._stack_val / x2
                    )
                )
            elif self._op_code == 6:
                self._stack_val = math.pow(self._stack_val, x2)
            elif self._op_code == 5:
                self._stack_val = float("nan") if x2 == 0 else self._stack_val % x2
            elif self._op_code == 7:
                self._stack_val = self._nth_root(self._stack_val, x2)
            elif self._op_code == 8:
                if self._stack_val <= 0 or x2 <= 0 or x2 == 1:
                    self._stack_val = float("nan")
                else:
                    self._stack_val = math.log(self._stack_val) / math.log(x2)
            elif self._op_code == 11:
                self._stack_val = self._stack_val / 100.0 * x2
            elif self._op_code == 0:
                self._stack_val = x2
        except OverflowError:
            self._stack_val = float("inf")
        except (ValueError, ZeroDivisionError):
            self._stack_val = float("nan")

        self.display = self._format_precision(self._stack_val, 0)
        self._bool_clear = True
        self._trig = 0

    def _mode_text(self, text: str, x: float) -> None:
        m = "d" if self.mode == "deg" else "r"
        self._display_trigonometric(text + m, x)

    def _display_trigonometric(self, text: str, x: float) -> None:
        x_str = self._format_float(x)
        if self._stack_val2 == 1:
            s = ""
            d = self._display_string
            for _ in range(len(self._open_array), -1, -1):
                idx = d.rfind("(")
                part = d[: idx + 1] if idx >= 0 else d
                s += part
                if s:
                    d = d.replace(s, "", 1)
            last_open = s.rfind("(")
            self._display_string = s[:last_open] if last_open >= 0 else s
            self._trig_display = f"{text}({x_str})"

        if self._stack_val2 == 2 or self._stack_val1 == 3:
            if self._stack_val2 == 3:
                self._trig_display = f"{text}({x_str})"
                self._stack_val2 = 2
            else:
                if self._trig_display:
                    self._display_string = self._display_string.replace(self._trig_display, "", 1)
                self._trig_display = f"{text}({self._trig_display})"
        else:
            if self._stack_val2 == 4:
                self._display_string = ""
            self._trig_display = f"{text}({x_str})"

        self._display_string += self._trig_display

    @staticmethod
    def _nth_root(x: float, n: float) -> float:
        if n == 0:
            return float("nan")
        negate = abs(n % 2 - 1) < 1e-12 and x < 0
        if negate:
            x = -x
        if x < 0:
            return float("nan")
        possible = math.pow(x, 1.0 / n)
        return -possible if negate else possible

    @staticmethod
    def _to_rad(mode: str, val: float) -> float:
        return val * (math.pi / 180.0) if mode == "deg" else val

    @staticmethod
    def _from_rad(mode: str, val: float) -> float:
        return (180.0 / math.pi) * val if mode == "deg" else val

    @classmethod
    def _sin_calc(cls, mode: str, val: float) -> tuple[float, str | None]:
        ip = cls._to_rad(mode, val)
        if abs(round(ip, 8) % math.pi) < 1e-8:
            return 0.0, None
        return math.sin(ip), None

    @classmethod
    def _cos_calc(cls, mode: str, val: float) -> tuple[float, str | None]:
        ip = cls._to_rad(mode, val)
        r_ip = round(ip, 8)
        r_hp = round(math.pi / 2.0, 8)
        if abs(r_ip % r_hp) < 1e-8:
            if abs(round(r_ip / r_hp, 8) % 2.0) < 1e-8:
                return math.cos(ip), None
            return 0.0, None
        return math.cos(ip), None

    @classmethod
    def _tan_calc(cls, mode: str, val: float) -> tuple[float, str | None]:
        if mode == "deg" and abs(abs(val) % 180.0 - 90.0) < 1e-12:
            return 0.0, cls.STR_MATH_ERROR
        ip = cls._to_rad(mode, val)
        half_pi = math.pi / 2.0
        if abs(ip % half_pi) < 1e-12:
            if abs((ip / half_pi) % 2.0) < 1e-12:
                return 0.0, None
            return 0.0, cls.STR_MATH_ERROR
        return math.tan(ip), None

    @classmethod
    def _sin_inv_calc(cls, mode: str, val: float) -> tuple[float, str | None]:
        if val < -1 or val > 1:
            return 0.0, cls.STR_MATH_ERROR
        return cls._from_rad(mode, math.asin(val)), None

    @classmethod
    def _cos_inv_calc(cls, mode: str, val: float) -> tuple[float, str | None]:
        if val < -1 or val > 1:
            return 0.0, cls.STR_MATH_ERROR
        return cls._from_rad(mode, math.acos(val)), None

    @classmethod
    def _tan_inv_calc(cls, mode: str, val: float) -> tuple[float, str | None]:
        return cls._from_rad(mode, math.atan(val)), None

    @classmethod
    def _factorial(cls, n: float) -> tuple[float, str | None]:
        if n > 170:
            return 0.0, cls.STR_INF
        if n in (0, 1):
            return 1.0, None
        if n < 0:
            return 0.0, cls.STR_MATH_ERROR
        if abs(n % 1.0) > 1e-12:
            return cls._gamma(n + 1.0), None
        res = 1.0
        for i in range(2, int(round(n)) + 1):
            res *= i
        return res, None

    @classmethod
    def _gamma(cls, n: float) -> float:
        g = 7
        p = [
            0.99999999999980993,
            676.5203681218851,
            -1259.1392167224028,
            771.32342877765313,
            -176.61502916214059,
            12.507343278686905,
            -0.13857109526572012,
            9.9843695780195716e-6,
            1.5056327351493116e-7,
        ]
        if n < 0.5:
            return math.pi / math.sin(n * math.pi) / cls._gamma(1.0 - n)
        n -= 1.0
        x = p[0]
        for i in range(1, g + 2):
            x += p[i] / (n + i)
        t = n + g + 0.5
        return math.sqrt(2.0 * math.pi) * math.pow(t, n + 0.5) * math.exp(-t) * x
