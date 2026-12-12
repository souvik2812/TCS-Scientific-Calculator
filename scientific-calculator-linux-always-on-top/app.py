"""TCS iON Scientific Calculator - Ubuntu / Kali Linux Desktop App (Python 3 + Tkinter)."""

from __future__ import annotations

import os
import tkinter as tk
from tkinter import font as tkfont

from calculator_engine import CalculatorEngine

try:
    from PIL import Image, ImageTk  # type: ignore

    HAS_PIL = True
except ImportError:
    HAS_PIL = False


HELP_SECTIONS = [
    ("title", "Calculator Instructions"),
    (
        "body",
        "Allows you to perform basic and complex mathematical operations such as modulus, "
        "square root, cube root, trigonometric, exponential, logarithmic, hyperbolic functions, etc.\n"
        "You can operate the calculator using the buttons provided on screen with your mouse.",
    ),
    ("green_head", "Do's:"),
    ("bullet", "• Be sure to press [C] when beginning a new calculation."),
    ("bullet", "• Simplify an equation using parenthesis and other mathematical operators."),
    ("bullet", "• Use the predefined operations such as π (Pi), log, Exp to save time during calculation."),
    ("bullet", "• Use memory function for calculating cumulative totals."),
    (
        "bold",
        "[M+]: Will add displayed value to memory.\n"
        "[MR]: Will recall the value stored in memory.\n"
        "[M-]: Subtracts the displayed value from memory.",
    ),
    ("bullet", "• Be sure select the angle unit (Deg or Rad) before beginning any calculation."),
    ("bold", "Note: By default angle unit is set as Degree"),
    ("red_head", "Dont's:"),
    ("bullet", "• Perform multiple operations together."),
    ("bullet", "• Leave parenthesis unbalanced."),
    ("bullet", "• Change the angle unit (Deg or Rad) while performing a calculation."),
    ("head", "Limitations:"),
    ("bullet", "• Keyboard operation is disabled."),
    ("bullet", "• The output for a Factorial calculation is precise up to 14 digits."),
    ("bullet", "• The output for Logarithmic and Hyperbolic calculations is precise up to 5 digits."),
    ("bullet", "• Modulus (mod) operation performed on decimal numbers with 15 digits would not be precise."),
    (
        "bold",
        "Use mod operation only if the number comprises of less than 15 digits i.e. "
        "mod operation provides best results for smaller numbers.",
    ),
    ("bullet", "• The range of value supported by the calculator is 10(-323) to 10(308)."),
]


class ScientificCalculatorApp:
    def __init__(self, root: tk.Tk) -> None:
        self.root = root
        self.engine = CalculatorEngine()
        self._was_minimized = False
        self.is_help_visible = False
        self.always_on_top = True
        self._drag_x = 0
        self._drag_y = 0

        self.root.title("Scientific Calculator (Always on Top)")
        self.root.overrideredirect(True)
        self.root.configure(bg="#dadada")
        self.root.resizable(False, False)

        # Keep references so Tk PhotoImage objects are not garbage collected
        self._images: dict[str, object] = {}
        self._load_sprites()
        if "app_icon" in self._images:
            self.root.iconphoto(True, self._images["app_icon"])  # type: ignore[arg-type]
        self.root.bind("<Map>", self._on_map)
        self._build_ui()
        self._center_window(463, 352)
        self._apply_topmost()
        self._sync_display()

    def _center_window(self, w: int, h: int) -> None:
        sw = self.root.winfo_screenwidth()
        sh = self.root.winfo_screenheight()
        x = max(0, (sw - w) // 2)
        y = max(0, (sh - h) // 2)
        self.root.geometry(f"{w}x{h}+{x}+{y}")

    def _load_sprites(self) -> None:
        base_dir = os.path.dirname(os.path.abspath(__file__))
        icon_path = os.path.join(base_dir, "assets", "app-icon.png")
        if os.path.exists(icon_path):
            if HAS_PIL:
                self._images["app_icon"] = ImageTk.PhotoImage(Image.open(icon_path).convert("RGBA"))
            else:
                self._images["app_icon"] = tk.PhotoImage(file=icon_path)

        sprite_path = os.path.join(base_dir, "assets", "Sprite.png")
        if HAS_PIL and os.path.exists(sprite_path):
            sheet = Image.open(sprite_path).convert("RGBA")
            crops = {
                "help_normal": (22, 8, 76, 33),
                "help_hover": (82, 8, 136, 33),
                "back_normal": (22, 43, 76, 68),
                "back_hover": (82, 43, 136, 68),
                "close": (204, 13, 220, 29),
            }
            for key, box in crops.items():
                self._images[key] = ImageTk.PhotoImage(sheet.crop(box))

    def _build_ui(self) -> None:
        # Outer frame simulating border + thick bottom border (#999)
        self.outer = tk.Frame(self.root, bg="#999999", bd=0)
        self.outer.pack(fill="both", expand=True)

        self.container = tk.Frame(
            self.outer,
            bg="#dadada",
            highlightbackground="#aaaaaa",
            highlightthickness=1,
            width=463,
        )
        self.container.pack(fill="both", expand=True, padx=0, pady=(0, 6))

        # Header Bar
        self.header = tk.Frame(self.container, bg="#4286f3", height=38)
        self.header.pack(fill="x")
        self.header.pack_propagate(False)

        self.header_title = tk.Label(
            self.header,
            text="Scientific Calculator",
            bg="#4286f3",
            fg="#ffffff",
            font=("Arial", 13),
            anchor="w",
        )
        self.header_title.place(x=10, y=8)

        # Header Buttons
        self.pin_border = tk.Frame(self.header, bg="#27ae60", bd=0)
        self.pin_border.place(x=259, y=7, width=62, height=24)
        self.pin_btn = tk.Label(
            self.pin_border,
            text="● On Top",
            bg="#2ecc71",
            fg="#ffffff",
            font=("Arial", 8, "bold"),
            cursor="hand2",
            anchor="center",
        )
        self.pin_btn.place(x=1, y=1, width=60, height=21)
        self.pin_btn.bind("<Button-1>", lambda _e: self._toggle_topmost())

        if "help_normal" in self._images:
            self.help_btn = tk.Label(
                self.header,
                image=self._images["help_normal"],
                bg="#4286f3",
                bd=0,
                cursor="hand2",
            )
            self.help_btn.bind("<Enter>", lambda _e: self._set_help_hover(True))
            self.help_btn.bind("<Leave>", lambda _e: self._set_help_hover(False))
        else:
            self.help_btn = tk.Label(
                self.header,
                text="Help",
                bg="#f1f1f1",
                fg="#000000",
                font=("Arial", 9, "bold"),
                width=6,
                relief="raised",
                bd=1,
                cursor="hand2",
            )
        self.help_btn.place(x=330, y=7, width=54, height=25)
        self.help_btn.bind("<Button-1>", lambda _e: self._toggle_help())

        self.minmax_btn = tk.Label(
            self.header,
            text="—",
            bg="#4286f3",
            fg="#ffffff",
            font=("Arial", 13, "bold"),
            cursor="hand2",
        )
        self.minmax_btn.place(x=400, y=7, width=24, height=24)
        self.minmax_btn.bind("<Button-1>", lambda _e: self._toggle_minimize())

        if "close" in self._images:
            self.close_btn = tk.Label(
                self.header,
                image=self._images["close"],
                bg="#4286f3",
                bd=0,
                cursor="hand2",
            )
        else:
            self.close_btn = tk.Label(
                self.header,
                text="✕",
                bg="#4286f3",
                fg="#ffffff",
                font=("Arial", 11, "bold"),
                cursor="hand2",
            )
        self.close_btn.place(x=435, y=12, width=16, height=16)
        self.close_btn.bind("<Button-1>", lambda _e: self.root.destroy())

        # Draggable header
        for widget in (self.header, self.header_title):
            widget.bind("<ButtonPress-1>", self._start_drag)
            widget.bind("<B1-Motion>", self._on_drag)

        # Main Content Area
        self.main_area = tk.Frame(self.container, bg="#dadada", padx=10, pady=10)
        self.main_area.pack(fill="both", expand=True)

        # Calculator View
        self.calc_view = tk.Frame(self.main_area, bg="#dadada")
        self.calc_view.pack(fill="both", expand=True)

        # Displays
        self.history_var = tk.StringVar(value="")
        self.display_var = tk.StringVar(value="0")

        self.history_entry = tk.Entry(
            self.calc_view,
            textvariable=self.history_var,
            font=("Arial", 14),
            justify="right",
            state="readonly",
            readonlybackground="#ffffff",
            fg="#222222",
            relief="solid",
            bd=1,
            highlightthickness=0,
        )
        self.history_entry.place(x=0, y=0, width=435, height=30)

        self.display_frame = tk.Frame(
            self.calc_view,
            bg="#ffffff",
            highlightbackground="#aaaaaa",
            highlightthickness=1,
        )
        self.display_frame.place(x=0, y=37, width=435, height=30)

        self.display_entry = tk.Entry(
            self.display_frame,
            textvariable=self.display_var,
            font=("Arial", 14),
            justify="right",
            state="readonly",
            readonlybackground="#ffffff",
            fg="#111111",
            relief="flat",
            bd=0,
            highlightthickness=0,
        )
        self.display_entry.place(x=20, y=1, width=409, height=26)

        self.mem_label = tk.Label(
            self.display_frame,
            text="M",
            bg="#ffffff",
            fg="#222222",
            font=("Arial", 9, "bold"),
        )

        # Keypad area (6 rows x 11 columns: col step 40px, button width 35px, height 25px, row step 30px)
        self.keypad_top = 74
        self._build_keypad()

        # Help View (hidden initially)
        self.help_view = tk.Frame(self.main_area, bg="#dadada")
        self._build_help_view()

    def _btn(
        self,
        col: int,
        row: int,
        text: str,
        cmd,
        colspan: int = 1,
        rowspan: int = 1,
        bg: str = "#f1f1f1",
        fg: str = "#444444",
        hover_bg: str = "#eaeaea",
        border_color: str = "#aaaaaa",
        font_size: int = 9,
    ) -> tk.Label:
        x = col * 40
        y = self.keypad_top + row * 30
        w = colspan * 35 + (colspan - 1) * 5
        h = rowspan * 25 + (rowspan - 1) * 5

        holder = tk.Frame(self.calc_view, bg=border_color, bd=0)
        holder.place(x=x, y=y, width=w, height=h)

        lbl = tk.Label(
            holder,
            text=text,
            bg=bg,
            fg=fg,
            font=("Arial", font_size, "bold"),
            cursor="hand2",
            anchor="center",
        )
        lbl.place(x=1, y=1, width=w - 2, height=h - 4)
        lbl.bind("<Enter>", lambda _e: lbl.configure(bg=hover_bg))
        lbl.bind("<Leave>", lambda _e: lbl.configure(bg=bg))
        lbl.bind("<ButtonPress-1>", lambda _e: lbl.place(x=1, y=2, width=w - 2, height=h - 3))

        def _release(_e) -> None:
            lbl.place(x=1, y=1, width=w - 2, height=h - 4)
            cmd()
            self._sync_display()

        lbl.bind("<ButtonRelease-1>", _release)
        return lbl

    def _build_keypad(self) -> None:
        # Row 0
        self._btn(0, 0, "mod", lambda: self.engine.press_binary_op("mod"))

        self.mode_var = tk.StringVar(value="deg")
        mode_frame = tk.Frame(self.calc_view, bg="#dadada")
        mode_frame.place(x=40, y=self.keypad_top + 1, width=90, height=24)

        rb_deg = tk.Radiobutton(
            mode_frame,
            text="Deg",
            variable=self.mode_var,
            value="deg",
            command=lambda: self.engine.set_mode("deg"),
            bg="#dadada",
            activebackground="#dadada",
            font=("Arial", 8),
            padx=0,
        )
        rb_deg.pack(side="left")
        rb_rad = tk.Radiobutton(
            mode_frame,
            text="Rad",
            variable=self.mode_var,
            value="rad",
            command=lambda: self.engine.set_mode("rad"),
            bg="#dadada",
            activebackground="#dadada",
            font=("Arial", 8),
            padx=0,
        )
        rb_rad.pack(side="left")

        for idx, mem in enumerate(("MC", "MR", "MS", "M+", "M-")):
            self._btn(6 + idx, 0, mem, lambda m=mem: self.engine.press_memory(m))

        # Row 1
        self._btn(0, 1, "sinh", lambda: self.engine.press_unary_op("sinh"), font_size=8)
        self._btn(1, 1, "cosh", lambda: self.engine.press_unary_op("cosh"), font_size=8)
        self._btn(2, 1, "tanh", lambda: self.engine.press_unary_op("tanh"), font_size=8)
        self._btn(3, 1, "Exp", lambda: self.engine.press_binary_op("exp"))
        self._btn(4, 1, "(", lambda: self.engine.press_binary_op("open"))
        self._btn(5, 1, ")", lambda: self.engine.press_binary_op("close"))
        self._btn(
            6, 1, "←", lambda: self.engine.press_command("back"),
            colspan=2, bg="#e74c3c", fg="#ffffff", hover_bg="#d94334", border_color="#c0392b", font_size=13
        )
        self._btn(
            8, 1, "C", lambda: self.engine.press_command("allclr"),
            bg="#e74c3c", fg="#ffffff", hover_bg="#d94334", border_color="#c0392b"
        )
        self._btn(
            9, 1, "+/-", lambda: self.engine.press_unary_op("sign"),
            bg="#e74c3c", fg="#ffffff", hover_bg="#d94334", border_color="#c0392b"
        )
        self._btn(10, 1, "√", lambda: self.engine.press_unary_op("sqrt"), font_size=11)

        # Row 2
        self._btn(0, 2, "sinh⁻¹", lambda: self.engine.press_unary_op("asinh"), font_size=8)
        self._btn(1, 2, "cosh⁻¹", lambda: self.engine.press_unary_op("acosh"), font_size=8)
        self._btn(2, 2, "tanh⁻¹", lambda: self.engine.press_unary_op("atanh"), font_size=8)
        self._btn(3, 2, "log₂x", lambda: self.engine.press_unary_op("log2"), font_size=8)
        self._btn(4, 2, "ln", lambda: self.engine.press_unary_op("ln"))
        self._btn(5, 2, "log", lambda: self.engine.press_unary_op("log"))
        self._btn(6, 2, "7", lambda: self.engine.press_digit("7"))
        self._btn(7, 2, "8", lambda: self.engine.press_digit("8"))
        self._btn(8, 2, "9", lambda: self.engine.press_digit("9"))
        self._btn(9, 2, "/", lambda: self.engine.press_binary_op("div"))
        self._btn(10, 2, "%", lambda: self.engine.press_binary_op("percent"))

        # Row 3
        self._btn(0, 3, "π", lambda: self.engine.press_constant("pi"))
        self._btn(1, 3, "e", lambda: self.engine.press_constant("e"))
        self._btn(2, 3, "n!", lambda: self.engine.press_unary_op("fact"))
        self._btn(3, 3, "logᵧx", lambda: self.engine.press_binary_op("ylogx"), font_size=8)
        self._btn(4, 3, "eˣ", lambda: self.engine.press_unary_op("exp"))
        self._btn(5, 3, "10ˣ", lambda: self.engine.press_unary_op("10x"))
        self._btn(6, 3, "4", lambda: self.engine.press_digit("4"))
        self._btn(7, 3, "5", lambda: self.engine.press_digit("5"))
        self._btn(8, 3, "6", lambda: self.engine.press_digit("6"))
        self._btn(9, 3, "*", lambda: self.engine.press_binary_op("mult"), font_size=12)
        self._btn(10, 3, "1/x", lambda: self.engine.press_unary_op("inv"))

        # Row 4
        self._btn(0, 4, "sin", lambda: self.engine.press_unary_op("sin"), font_size=8)
        self._btn(1, 4, "cos", lambda: self.engine.press_unary_op("cos"), font_size=8)
        self._btn(2, 4, "tan", lambda: self.engine.press_unary_op("tan"), font_size=8)
        self._btn(3, 4, "xʸ", lambda: self.engine.press_binary_op("ypowx"))
        self._btn(4, 4, "x³", lambda: self.engine.press_unary_op("cube"))
        self._btn(5, 4, "x²", lambda: self.engine.press_unary_op("square"))
        self._btn(6, 4, "1", lambda: self.engine.press_digit("1"))
        self._btn(7, 4, "2", lambda: self.engine.press_digit("2"))
        self._btn(8, 4, "3", lambda: self.engine.press_digit("3"))
        self._btn(9, 4, "-", lambda: self.engine.press_binary_op("minus"), font_size=13)
        self._btn(
            10, 4, "=", lambda: self.engine.press_command("enter"),
            rowspan=2, bg="#2ecc71", fg="#ffffff", hover_bg="#27ae60", border_color="#27ae60", font_size=14
        )

        # Row 5
        self._btn(0, 5, "sin⁻¹", lambda: self.engine.press_unary_op("asin"), font_size=8)
        self._btn(1, 5, "cos⁻¹", lambda: self.engine.press_unary_op("acos"), font_size=8)
        self._btn(2, 5, "tan⁻¹", lambda: self.engine.press_unary_op("atan"), font_size=8)
        self._btn(3, 5, "ʸ√x", lambda: self.engine.press_binary_op("yrootx"), font_size=8)
        self._btn(4, 5, "∛", lambda: self.engine.press_unary_op("cuberoot"), font_size=11)
        self._btn(5, 5, "|x|", lambda: self.engine.press_unary_op("abs"))
        self._btn(6, 5, "0", lambda: self.engine.press_digit("0"), colspan=2)
        self._btn(8, 5, ".", lambda: self.engine.press_digit("."))
        self._btn(9, 5, "+", lambda: self.engine.press_binary_op("plus"))

    def _build_help_view(self) -> None:
        scrollbar = tk.Scrollbar(self.help_view)
        scrollbar.pack(side="right", fill="y")

        txt = tk.Text(
            self.help_view,
            wrap="word",
            bg="#dadada",
            fg="#111111",
            bd=0,
            highlightthickness=0,
            font=("Arial", 9),
            yscrollcommand=scrollbar.set,
            padx=6,
            pady=4,
            cursor="arrow",
        )
        txt.pack(side="left", fill="both", expand=True)
        scrollbar.config(command=txt.yview)

        txt.tag_configure("title", font=("Arial", 11, "bold"), justify="center", spacing3=6)
        txt.tag_configure("body", font=("Arial", 9), spacing3=8)
        txt.tag_configure("green_head", font=("Arial", 10, "bold"), foreground="green", underline=True, spacing1=4, spacing3=4)
        txt.tag_configure("red_head", font=("Arial", 10, "bold"), foreground="red", underline=True, spacing1=6, spacing3=4)
        txt.tag_configure("head", font=("Arial", 10, "bold"), underline=True, spacing1=6, spacing3=4)
        txt.tag_configure("bullet", font=("Arial", 9), lmargin1=10, lmargin2=18, spacing3=2)
        txt.tag_configure("bold", font=("Arial", 9, "bold"), lmargin1=22, lmargin2=22, spacing3=4)

        for tag, content in HELP_SECTIONS:
            txt.insert("end", content + "\n", tag)
        txt.configure(state="disabled")

    def _sync_display(self) -> None:
        self.display_var.set(self.engine.display)
        self.history_var.set(self.engine.history)
        if self.engine.has_memory:
            self.mem_label.place(x=5, y=4)
        else:
            self.mem_label.place_forget()

    def _set_help_hover(self, hovered: bool) -> None:
        if "help_normal" not in self._images:
            return
        key = ("back_hover" if hovered else "back_normal") if self.is_help_visible else (
            "help_hover" if hovered else "help_normal"
        )
        self.help_btn.configure(image=self._images[key])

    def _toggle_help(self) -> None:
        self.is_help_visible = not self.is_help_visible
        if self.is_help_visible:
            self.calc_view.pack_forget()
            self.help_view.pack(fill="both", expand=True)
            if "back_normal" in self._images:
                self.help_btn.configure(image=self._images["back_normal"])
            else:
                self.help_btn.configure(text="Back")
        else:
            self.help_view.pack_forget()
            self.calc_view.pack(fill="both", expand=True)
            if "help_normal" in self._images:
                self.help_btn.configure(image=self._images["help_normal"])
            else:
                self.help_btn.configure(text="Help")

    def _apply_topmost(self) -> None:
        try:
            self.root.attributes("-topmost", self.always_on_top)
            if self.always_on_top:
                self.root.lift()
        except tk.TclError:
            pass
        if self.always_on_top:
            self.pin_border.configure(bg="#27ae60")
            self.pin_btn.configure(bg="#2ecc71", fg="#ffffff", text="● On Top")
        else:
            self.pin_border.configure(bg="#2455ab")
            self.pin_btn.configure(bg="#2f6bd0", fg="#dbe8ff", text="○ Pin")

    def _toggle_topmost(self) -> None:
        self.always_on_top = not self.always_on_top
        self._apply_topmost()

    def _toggle_minimize(self) -> None:
        self._was_minimized = True
        self.root.overrideredirect(False)
        self.root.iconify()

    def _on_map(self, _event: tk.Event) -> None:
        if self._was_minimized and self.root.state() == "normal":
            self._was_minimized = False
            self.root.overrideredirect(True)
            self._apply_topmost()

    def _start_drag(self, event: tk.Event) -> None:
        self._drag_x = event.x
        self._drag_y = event.y

    def _on_drag(self, event: tk.Event) -> None:
        nx = self.root.winfo_x() + (event.x - self._drag_x)
        ny = self.root.winfo_y() + (event.y - self._drag_y)
        self.root.geometry(f"+{nx}+{ny}")


def main() -> None:
    root = tk.Tk()
    ScientificCalculatorApp(root)
    root.mainloop()


if __name__ == "__main__":
    main()
