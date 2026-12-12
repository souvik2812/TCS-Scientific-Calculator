package com.scientific.calculator

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.RadioGroup
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    // ── Views ──────────────────────────────────────────────────────────────
    private lateinit var display: TextView
    private lateinit var displayHistory: TextView
    private lateinit var memoryIndicator: TextView
    private lateinit var rgDegRad: RadioGroup
    private lateinit var helpView: ScrollView
    private lateinit var calculatorView: View
    private lateinit var btnHelp: Button

    // ── Calculation Engine (ScientificCalculator / oscZenoedited.js) ────────
    private val engine = CalculatorEngine()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Bind views
        display         = findViewById(R.id.tv_result)
        displayHistory  = findViewById(R.id.tv_formula)
        memoryIndicator = findViewById(R.id.tv_memory)
        rgDegRad        = findViewById(R.id.rg_deg_rad)
        helpView        = findViewById(R.id.helpView)
        calculatorView  = findViewById(R.id.calculatorView)
        btnHelp         = findViewById(R.id.btn_help)

        // ── Window Controls ─────────────────────────────────────────────────
        findViewById<Button>(R.id.btn_close).setOnClickListener {
            finishAndRemoveTask()
            android.os.Process.killProcess(android.os.Process.myPid())
        }
        findViewById<Button>(R.id.btn_minimize).setOnClickListener {
            moveTaskToBack(true)
        }

        // ── Help toggle ─────────────────────────────────────────────────────
        btnHelp.setOnClickListener {
            if (helpView.visibility == View.VISIBLE) {
                helpView.visibility = View.GONE
                calculatorView.visibility = View.VISIBLE
                btnHelp.text = "Help"
            } else {
                helpView.visibility = View.VISIBLE
                calculatorView.visibility = View.GONE
                btnHelp.text = "Back"
            }
        }

        // ── Angle Mode (Deg / Rad) ──────────────────────────────────────────
        engine.setMode(if (rgDegRad.checkedRadioButtonId == R.id.rb_rad) "rad" else "deg")
        rgDegRad.setOnCheckedChangeListener { _, checkedId ->
            engine.setMode(if (checkedId == R.id.rb_rad) "rad" else "deg")
        }

        // ── Digits ──────────────────────────────────────────────────────────
        val digitIds = listOf(
            R.id.btn_0, R.id.btn_1, R.id.btn_2, R.id.btn_3, R.id.btn_4,
            R.id.btn_5, R.id.btn_6, R.id.btn_7, R.id.btn_8, R.id.btn_9,
            R.id.btn_dot
        )
        digitIds.forEach { id ->
            findViewById<Button>(id).setOnClickListener {
                engine.pressDigit((it as Button).text.toString())
                syncUi()
            }
        }

        // ── Binary Operators & Parentheses ──────────────────────────────────
        val binaryOpIds = mapOf(
            R.id.btn_plus        to "plus",
            R.id.btn_minus       to "minus",
            R.id.btn_mult        to "mult",
            R.id.btn_div         to "div",
            R.id.btn_xy          to "ypowx",
            R.id.btn_yrootx      to "yrootx",
            R.id.btn_logyx       to "ylogx",
            R.id.btn_mod         to "mod",
            R.id.btn_percent     to "percent",
            R.id.btn_exp         to "exp",
            R.id.btn_open_paren  to "open",
            R.id.btn_close_paren to "close"
        )
        binaryOpIds.forEach { (id, op) ->
            findViewById<Button>(id).setOnClickListener {
                engine.pressBinaryOp(op)
                syncUi()
            }
        }

        // ── Scientific (Unary) ──────────────────────────────────────────────
        val unaryOpIds = mapOf(
            R.id.btn_sin        to "sin",
            R.id.btn_cos        to "cos",
            R.id.btn_tan        to "tan",
            R.id.btn_asin       to "asin",
            R.id.btn_acos       to "acos",
            R.id.btn_atan       to "atan",
            R.id.btn_sinh       to "sinh",
            R.id.btn_cosh       to "cosh",
            R.id.btn_tanh       to "tanh",
            R.id.btn_asinh      to "asinh",
            R.id.btn_acosh      to "acosh",
            R.id.btn_atanh      to "atanh",
            R.id.btn_log        to "log",
            R.id.btn_ln         to "ln",
            R.id.btn_log2x      to "log2",
            R.id.btn_sqrt       to "sqrt",
            R.id.btn_cuberoot   to "cuberoot",
            R.id.btn_x2         to "square",
            R.id.btn_x3         to "cube",
            R.id.btn_ex         to "exp",
            R.id.btn_10x        to "10x",
            R.id.btn_abs        to "abs",
            R.id.btn_fact       to "fact",
            R.id.btn_plus_minus to "sign",
            R.id.btn_inverse    to "inv"
        )
        unaryOpIds.forEach { (id, op) ->
            findViewById<Button>(id).setOnClickListener {
                engine.pressUnaryOp(op)
                syncUi()
            }
        }

        // ── Constants ───────────────────────────────────────────────────────
        findViewById<Button>(R.id.btn_pi).setOnClickListener {
            engine.pressConstant("pi")
            syncUi()
        }
        findViewById<Button>(R.id.btn_e).setOnClickListener {
            engine.pressConstant("e")
            syncUi()
        }

        // ── Memory ──────────────────────────────────────────────────────────
        listOf(R.id.btn_mc, R.id.btn_mr, R.id.btn_ms, R.id.btn_mplus, R.id.btn_mminus).forEach { id ->
            findViewById<Button>(id).setOnClickListener {
                engine.pressMemory((it as Button).text.toString())
                syncUi()
            }
        }

        // ── Commands ────────────────────────────────────────────────────────
        findViewById<Button>(R.id.btn_enter).setOnClickListener {
            engine.pressCommand("enter")
            syncUi()
        }
        findViewById<Button>(R.id.btn_backspace).setOnClickListener {
            engine.pressCommand("back")
            syncUi()
        }
        findViewById<Button>(R.id.btn_clear).setOnClickListener {
            engine.pressCommand("allclr")
            syncUi()
        }

        syncUi()
    }

    private fun syncUi() {
        display.text = engine.display
        displayHistory.text = engine.history
        memoryIndicator.visibility = if (engine.hasMemory) View.VISIBLE else View.GONE
    }
}
