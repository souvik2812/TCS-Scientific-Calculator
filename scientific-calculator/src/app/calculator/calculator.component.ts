import { Component, OnInit, ViewEncapsulation } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

@Component({
    selector: 'app-calculator',
    standalone: true,
    imports: [CommonModule, FormsModule],
    templateUrl: './calculator.component.html',
    styleUrls: ['./calculator.component.css'],
    encapsulation: ViewEncapsulation.None
})
export class CalculatorComponent implements OnInit {
    // Constants
    readonly strNaN = "NaN";
    readonly strInf = "Infinity";
    readonly strMathError = "Math Error";
    readonly strEmpty = "0";
    readonly maxLength = 30; // Increased from 8 to 30 based on HTML maxlength

    // State Variables
    displayValue: string = "0";
    historyValue: string = "";

    opCode: number = 0;
    stackVal: number = 0;
    memVal: number = 0;
    boolClear: boolean = true;
    newOpCode: number = 0;
    modeSelected: string = "deg"; // 'deg' or 'rad'

    stackArray: any[] = [];
    opCodeArray: any[] = [];
    openArray: any[] = []; // For parenthesis

    stackVal1: number = 1;
    stackVal2: number = 0;

    trigDisplay: string = "";
    displayString: string = "";

    // Memory
    memory: number = 0;
    isMemoryShow: boolean = false;

    constructor() { }

    ngOnInit(): void {
        this.displayValue = this.strEmpty;
    }

    // Helper: Set Cursor Position (Simulated logic or just ignored as inputs are readonly)
    // Since inputs are readonly, we don't strictly need cursor manipulation for this port unless we want to support editing.
    // The original had readonly inputs, and click listeners.

    private hasErrorState(): boolean {
        return (
            this.displayValue.indexOf("Infinity") > -1 ||
            this.displayValue.indexOf(this.strMathError) > -1 ||
            this.displayValue.indexOf(this.strNaN) > -1
        );
    }

    private formatPrecision(retVal: any, trigFlag: number): string {
        if (retVal === this.strMathError || retVal === this.strNaN) return this.strMathError;
        if (retVal === this.strInf || retVal === "-" + this.strInf) return retVal;
        if (typeof retVal !== 'number') return String(retVal);
        if (Number.isNaN(retVal)) return this.strMathError;
        if (!Number.isFinite(retVal)) return retVal > 0 ? this.strInf : "-" + this.strInf;
        if (retVal === 0) return "0";

        const absVal = Math.abs(retVal);
        if ((absVal < 0.00000001 || absVal > 100000000) && trigFlag !== 1) {
            return retVal.toString();
        }
        if (absVal > 1e15) {
            return retVal.toString();
        }

        if ((retVal.toFixed(8) as any) % 1 !== 0) {
            let i = 1;
            while (i < 10) {
                const ri = parseFloat(retVal.toFixed(i));
                const ri8 = parseFloat(retVal.toFixed(Math.min(15, i + 8)));
                if (ri !== 0 && ri8 !== 0 && Math.abs(ri / ri8 - 1) < 1e-12) {
                    return ri.toString();
                }
                i++;
            }
            return retVal.toString();
        }
        const r0 = parseFloat(retVal.toFixed(0));
        return r0 === 0 ? "0" : r0.toString();
    }

    // --- Numeric Entry ---
    onNumericClick(val: string) {
        if (this.hasErrorState()) return;

        if (this.boolClear) {
            this.displayValue = "";
            this.boolClear = false;
        }

        const str = this.displayValue;
        if (str.length > this.maxLength) return;

        if (val === '.' && str.indexOf('.') >= 0 && this.historyValue !== "") {
            this.displayValue = "0.";
            this.historyValue = "";
            return;
        } else if (val === '.' && str.indexOf('.') >= 0) {
            return;
        }

        this.displayCheck();

        if (str !== this.strEmpty || str.length > 1 || val === '.') {
            this.displayValue = str + val;
            this.stackVal1 = 1;
        } else {
            this.displayValue = val;
            this.stackVal1 = 1;
        }
    }

    // --- Constants ---
    onConstClick(constName: string) {
        if (this.hasErrorState()) return;

        let retVal: number | string = this.strEmpty;

        switch (constName) {
            case 'Pi': retVal = Math.PI; break;
            case 'E': retVal = Math.E; break;
            // Derived from original JS
            case 'PiDiv2': retVal = Math.PI / 2; break;
            case 'PiDiv3': retVal = Math.PI / 3; break;
            case 'PiDiv4': retVal = Math.PI / 4; break;
            case 'PiDiv6': retVal = Math.PI / 6; break;
            case 'InvE': retVal = 1 / Math.E; break;
            case 'Sqrt2': retVal = Math.SQRT2; break;
            case 'Sqrt3': retVal = Math.sqrt(3); break;
            case 'CubeRoot2': retVal = Math.pow(2, 1 / 3); break;
            case 'Ln10': retVal = Math.LN10; break;
            case 'LgE': retVal = Math.LOG10E; break;
            case 'Sigma': retVal = 0.69; break;
            case 'Sigma3': retVal = 0.007; break;
            case 'Sigma6': retVal = 3.4 * Math.pow(10, -6); break;
            default: break;
        }

        this.displayCheck();
        this.stackVal1 = 1;
        this.boolClear = true;

        if (retVal !== this.strEmpty) {
            this.displayValue = retVal.toString();
        } else {
            this.displayValue = "0"; // Fallback
        }
    }

    // --- Binary Operations ---
    onBinaryOpClick(op: string) {
        if (this.hasErrorState()) return;

        // Helper to setup op
        const setupOp = (code: number, text: string) => {
            this.stackCheck(text);
            this.newOpCode = code;
            if (this.opCode === 1 || this.opCode === 2) {
                // Logic from JS keyPad_btnMult/Div cases handling precedence?
                // The original JS has specific checks per button.
            }
        };

        switch (op) {
            case '+':
                this.stackCheck("+");
                this.newOpCode = 1;
                if (this.opCode == 10 && this.stackArray.length > 0 && this.stackArray[this.stackArray.length - 1] == "{")
                    this.opcodeChange();
                this.operation();
                this.stackVal1 = 0;
                break;
            case '-':
                this.stackCheck("-");
                this.newOpCode = 2;
                if (this.opCode == 10 && this.stackArray.length > 0 && this.stackArray[this.stackArray.length - 1] == "{")
                    this.opcodeChange();
                this.operation();
                this.stackVal1 = 0;
                break;
            case '*':
                this.stackCheck("*");
                this.newOpCode = 3;
                if (this.opCode == 1 || this.opCode == 2) {
                    this.opcodeChange();
                }
                if (this.opCode == 10) {
                    if (this.opCodeArray[this.opCodeArray.length - 1] < 3 || (this.stackArray.length > 0 && this.stackArray[this.stackArray.length - 1] == "{")) {
                        this.opcodeChange();
                    } else {
                        this.operation();
                    }
                }
                this.stackVal1 = 0;
                break;
            case '/':
                this.stackCheck("/");
                this.newOpCode = 4;
                if (this.opCode < 4 && this.opCode) {
                    this.opcodeChange();
                }
                if (this.opCode == 10) {
                    if (this.opCodeArray[this.opCodeArray.length - 1] < 4 || this.stackVal1 == 5 || (this.stackArray.length > 0 && this.stackArray[this.stackArray.length - 1] == "{")) {
                        this.opcodeChange();
                    } else {
                        this.operation();
                    }
                }
                this.stackVal1 = 0;
                break;
            case '%':
                this.stackCheck("%");
                this.newOpCode = 11;
                if (this.opCode < 6 && this.opCode) {
                    this.opcodeChange();
                }
                if (this.opCode == 10) {
                    if (this.opCodeArray[this.opCodeArray.length - 1] < 6 || (this.stackArray.length > 0 && this.stackArray[this.stackArray.length - 1] == "{")) {
                        this.opcodeChange();
                    } else {
                        this.operation();
                    }
                }
                this.stackVal1 = 0;
                break;
            case 'Exp': // e+0
                this.stackCheck("e+0");
                this.newOpCode = 9;
                if (this.opCode < 6 && this.opCode) {
                    this.opcodeChange();
                }
                if (this.opCode == 10) {
                    if (this.opCodeArray[this.opCodeArray.length - 1] < 6 || (this.stackArray.length > 0 && this.stackArray[this.stackArray.length - 1] == "{")) {
                        this.opcodeChange();
                    } else {
                        this.operation();
                    }
                }
                this.stackVal1 = 1;
                this.stackVal2 = 7;
                break;
            case 'x^y':
                this.stackCheck("^");
                this.newOpCode = 6;
                if (this.opCode < 6 && this.opCode) { this.opcodeChange(); }
                if (this.opCode == 10) {
                    if (this.opCodeArray[this.opCodeArray.length - 1] < 6 || (this.stackArray.length > 0 && this.stackArray[this.stackArray.length - 1] == "{")) {
                        this.opcodeChange();
                    } else {
                        this.operation();
                    }
                }
                this.stackVal1 = 0;
                break;
            case 'mod':
                this.stackCheck("mod");
                this.newOpCode = 5;
                if (this.opCode == 1 || this.opCode == 2) { this.opcodeChange(); }
                if (this.opCode == 10) {
                    const topOp = this.opCodeArray[this.opCodeArray.length - 1];
                    if (topOp == 1 || topOp == 2 || (this.stackArray.length > 0 && this.stackArray[this.stackArray.length - 1] == "{")) {
                        this.opcodeChange();
                    } else {
                        this.operation();
                    }
                }
                this.stackVal1 = 0;
                break;
            case 'yroot':
                this.stackCheck("yroot");
                this.newOpCode = 7;
                if (this.opCode < 6 && this.opCode) { this.opcodeChange(); }
                if (this.opCode == 10) {
                    if (this.opCodeArray[this.opCodeArray.length - 1] < 6 || (this.stackArray.length > 0 && this.stackArray[this.stackArray.length - 1] == "{")) {
                        this.opcodeChange();
                    } else {
                        this.operation();
                    }
                }
                this.stackVal1 = 0;
                break;
            case 'logBase':
                this.stackCheck("logxBasey");
                this.newOpCode = 8;
                if (this.opCode == 1 || this.opCode == 2) { this.opcodeChange(); }
                if (this.opCode == 10) {
                    if (this.opCodeArray[this.opCodeArray.length - 1] < 3 || (this.stackArray.length > 0 && this.stackArray[this.stackArray.length - 1] == "{")) {
                        this.opcodeChange();
                    } else {
                        this.operation();
                    }
                }
                this.stackVal1 = 0;
                break;
        }

        if (this.opCode) {
            this.oscBinaryOperation();
        } else {
            this.stackVal = parseFloat(this.displayValue);
            this.boolClear = true;
        }
        this.opCode = this.newOpCode;
        this.historyValue = this.displayString; // Update display string logic is tricky in original
    }

    onParenthesis(type: string) {
        if (this.hasErrorState()) return;
        if (type === 'open') {
            this.displayString = this.historyValue + "(";
            this.newOpCode = 0;
            this.displayValue = "0";
            if (this.opCode != 0) {
                this.opcodeChange();
            }
            this.openArray.push("{");
            this.stackArray.push("{");
            this.stackVal1 = 1;
            this.historyValue = this.displayString;
        } else {
            // Close
            if (this.stackVal2 == 6) {
                this.stackVal = parseFloat(this.displayValue);
                this.displayString = this.historyValue + this.displayValue + ")";
            } else if (this.newOpCode != 10) {
                if (this.stackVal1 != 3) {
                    if ((this.historyValue.indexOf("e+0") > -1) && this.displayValue.indexOf("-") > -1)
                        this.historyValue = this.historyValue.replace("e+0", "e");
                    else if ((this.historyValue.indexOf("e+0") > -1))
                        this.historyValue = this.historyValue.replace("e+0", "e+");
                    this.displayString = this.historyValue + this.displayValue + ")";
                } else {
                    this.displayString = this.historyValue + ")";
                }
            } else {
                this.displayString = this.historyValue + ")";
            }

            if (this.openArray[0]) {
                this.openArray.pop();
                this.newOpCode = 10;
                while (this.opCodeArray[0] || this.openArray[0]) {
                    if (this.stackArray[this.stackArray.length - 1] == "{") {
                        this.stackArray.pop();
                        break;
                    } else {
                        this.oscBinaryOperation();
                        this.stackVal = this.stackArray[this.stackArray.length - 1];
                        if (this.stackVal as any == "{") {
                            this.stackArray.pop();
                            this.opCode = 0;
                            break;
                        }
                        this.stackArray.pop();
                        this.opCode = this.opCodeArray[this.opCodeArray.length - 1];
                        this.opCodeArray.pop();
                        if (!this.opCodeArray[0] && this.stackArray.length > 0 && this.stackArray[this.stackArray.length - 1] != "{") {
                            this.stackVal = this.stackArray[this.stackArray.length - 1];
                        }
                    }
                }
            } else {
                return;
            }
            this.stackVal2 = 1;
            this.stackVal1 = 5;
        }
        if (this.opCode) {
            this.oscBinaryOperation();
        } else {
            this.stackVal = parseFloat(this.displayValue);
            this.boolClear = true;
        }
        this.opCode = this.newOpCode;
        this.historyValue = this.displayString;
    }

    // --- Unary Operations ---
    onUnaryOpClick(op: string) {
        if (this.hasErrorState()) return;

        let x = parseFloat(this.displayValue);
        let retVal: any = this.strNaN;
        let trig = 0;

        switch (op) {
            case '+/-': retVal = -x; trig = 1; this.stackVal2 = 3; break;
            case '1/x': retVal = 1 / x; this.displayTrignometric("reciproc", x); break;
            case 'x^2': retVal = x * x; this.displayTrignometric("sqr", x); break;
            case 'sqrt': retVal = x < 0 ? this.strMathError : Math.sqrt(x); this.displayTrignometric("sqrt", x); break;
            case 'x^3': retVal = x * x * x; this.displayTrignometric("cube", x); break;
            case 'cuberoot': retVal = this.nthroot(x, 3); this.displayTrignometric("cuberoot", x); break;
            case 'ln': retVal = x < 0 ? this.strMathError : Math.log(x); this.displayTrignometric("ln", x); break;
            case 'log': retVal = x < 0 ? this.strMathError : Math.log(x) / Math.LN10; this.displayTrignometric("log", x); break;
            case 'e^x': retVal = Math.exp(x); this.displayTrignometric("powe", x); break;
            case 'sin': retVal = this.sinCalc(this.modeSelected, x); this.modeText("sin", x); trig = 1; break;
            case 'cos': retVal = this.cosCalc(this.modeSelected, x); this.modeText("cos", x); trig = 1; break;
            case 'tan': retVal = this.tanCalc(this.modeSelected, x); this.modeText("tan", x); trig = 1; break;
            // Added by Harsh (from JS)
            case 'n!': retVal = this.factorial(x); this.displayTrignometric("fact", x); break;
            case '10^x':
                retVal = Math.pow(10, x);
                if (retVal % 10 != 0 && (Math.abs(retVal) < 0.00000001 || Math.abs(retVal) > 100000000) && (x % 1 == 0))
                    retVal = Number(retVal.toPrecision(7));
                this.displayTrignometric("powten", x);
                break;
            case 'sinh': retVal = (Math.pow(Math.E, x) - Math.pow(Math.E, -x)) / 2; this.modeText("sinh", x); break;
            case 'cosh': retVal = (Math.pow(Math.E, x) + Math.pow(Math.E, -x)) / 2; this.modeText("cosh", x); break;
            case 'tanh':
                retVal = (Math.pow(Math.E, x) - Math.pow(Math.E, -x));
                retVal /= (Math.pow(Math.E, x) + Math.pow(Math.E, -x));
                this.modeText("tanh", x);
                break;
            case 'asin': retVal = this.sinInvCalc(this.modeSelected, x); this.modeText("asin", x); trig = 1; break;
            case 'acos': retVal = this.cosInvCalc(this.modeSelected, x); this.modeText("acos", x); trig = 1; break;
            case 'atan': retVal = this.tanInvCalc(this.modeSelected, x); this.modeText("atan", x); trig = 1; break;
            case 'asinh': retVal = this.inverseSineH(x); this.modeText("sinh-1", x); break;
            case 'acosh': retVal = x < 1 ? this.strMathError : Math.log(x + Math.sqrt(x + 1) * Math.sqrt(x - 1)); this.modeText("cosh-1", x); break;
            case 'atanh': retVal = Math.abs(x) > 1 ? this.strMathError : 0.5 * (Math.log(1 + x) - Math.log(1 - x)); this.modeText("tanh-1", x); break;
            case 'log2x': retVal = x < 0 ? this.strMathError : Math.log(x) / Math.log(2); this.displayTrignometric("logXbase2", x); break;
            case '|x|': retVal = Math.abs(x); this.displayTrignometric("abs", x); break;
            default: break;
        }

        if (this.stackVal2 == 1 && typeof retVal === 'number' && !Number.isNaN(retVal)) { this.stackVal = retVal; }
        if (this.stackVal2 != 3) { this.stackVal2 = 2; }
        this.stackVal1 = 3;
        this.boolClear = true;

        this.displayValue = this.formatPrecision(retVal, trig);

        // Update history
        this.historyValue = this.displayString;
    }

    // --- Command Keys (C, Backspace, Enter, Memory) ---
    onCommandClick(cmd: string) {
        if (this.hasErrorState()) {
            if (cmd === 'C' || cmd === 'AC') { } else return;
        }

        let strInput = this.displayValue;

        switch (cmd) {
            case 'Enter':
                while (this.opCode || this.opCodeArray[0]) {
                    if (this.stackArray[this.stackArray.length - 1] == "{") {
                        this.stackArray.pop();
                    }
                    this.oscBinaryOperation();
                    this.stackVal = this.stackArray[this.stackArray.length - 1];
                    this.opCode = this.opCodeArray[this.opCodeArray.length - 1];
                    this.stackArray.pop();
                    this.opCodeArray.pop();
                }
                this.opCode = 0;
                this.displayString = "";
                this.trigDisplay = "";
                this.stackVal = 0; // strEmpty?
                this.openArray = [];

                if (this.stackVal1 != 2) {
                    if (this.stackVal1 == 3 || this.stackVal2 == 1) {
                        if (this.stackVal2 != 3) strInput = "";
                    }
                    if (this.newOpCode == 9) {
                        if (strInput.indexOf("-") > -1) {
                            this.historyValue = this.historyValue.substring(0, this.historyValue.lastIndexOf("+"));
                        } else {
                            this.historyValue = this.historyValue.replace("e+0", "e+");
                        }
                    }
                    this.historyValue = this.historyValue + strInput;
                }
                this.stackVal1 = 2;
                this.newOpCode = 0;
                this.stackVal2 = 0;
                this.stackArray = [];
                this.opCodeArray = [];
                break;

            case 'C':
                if (strInput == this.strEmpty) { this.opCode = 0; this.boolClear = false; }
                else { this.displayValue = this.strEmpty; }
                break;

            case 'Back':
                if (this.stackVal1 == 1 || this.stackVal2 == 3) {
                    if (strInput.length > 1) {
                        if (this.displayValue.indexOf("Infinity") > -1 || this.displayValue.indexOf(this.strMathError) > -1) return;
                        this.displayValue = strInput.substring(0, strInput.length - 1);
                        if (this.displayValue == "-") this.displayValue = "0";
                    } else {
                        this.displayValue = "0";
                    }
                }
                break;

            case 'AC': // All Clear
                this.displayValue = this.strEmpty;
                this.displayString = "";
                this.historyValue = "";
                this.trigDisplay = "";
                this.stackArray = [];
                this.opCodeArray = [];
                this.openArray = [];
                this.stackVal = 0;
                this.stackVal1 = 1;
                this.stackVal2 = 0;
                this.newOpCode = 0;
                this.opCode = 0;
                this.boolClear = true;
                break;
        }
    }

    onMemoryClick(op: string) {
        if (this.hasErrorState()) return;
        let x = parseFloat(this.displayValue);
        if (this.displayValue === "") x = 0;

        switch (op) {
            case 'MS':
                this.memory = x;
                this.isMemoryShow = true;
                break;
            case 'M+':
                this.memory = x + this.memory;
                this.isMemoryShow = true;
                break;
            case 'M-':
                this.memory = this.memory - x;
                this.isMemoryShow = true;
                break;
            case 'MR':
                this.displayValue = this.memory.toString();
                this.stackVal1 = 1;
                break;
            case 'MC':
                this.memory = 0;
                this.isMemoryShow = false;
                break;
        }
        this.boolClear = true;
    }

    onModeChange(mode: string) {
        this.modeSelected = mode;
    }

    // --- Internal Logic ---

    stackCheck(text: string) {
        if (this.stackVal1 == 2) {
            this.historyValue = "";
        }
        if (this.stackVal1 == 0) {
            this.opCode = 0;
            let x = 1;
            switch (this.newOpCode) {
                case 5: x = 3; break;
                case 7: x = 5; break;
                case 8: x = 9; break;
                default: break;
            }
            if (!(this.historyValue.indexOf("e+") > -1))
                this.historyValue = this.historyValue.substring(0, this.historyValue.length - x);
            this.stackVal2 = 2;
        }
        if (this.stackVal1 == 5 || this.stackVal2 == 2) {
            this.stackVal2 = 0;
            this.displayString = this.historyValue + text;
        } else {
            if ((this.historyValue.indexOf("e+0") > -1) && this.displayValue.indexOf("-") > -1)
                this.historyValue = this.historyValue.replace("e+0", "e");
            else if ((this.historyValue.indexOf("e+0") > -1))
                this.historyValue = this.historyValue.replace("e+0", "e+");
            this.displayString = this.historyValue + this.displayValue + text;
        }
        this.historyValue = this.displayString;
    }

    operation() {
        while (this.opCodeArray[0] && this.opCode) {
            if (this.opCode == 10) {
                this.opCode = this.opCodeArray[this.opCodeArray.length - 1];
                this.stackVal = this.stackArray[this.stackArray.length - 1];
                if (this.newOpCode == 1 || this.newOpCode == 2 || this.newOpCode <= this.opCode) {
                    this.opCodeArray.pop();
                    this.stackArray.pop();
                } else {
                    this.opCode = 0;
                    break;
                }
            } else if (this.stackArray[this.stackArray.length - 1] == "{") {
                break;
            } else {
                this.oscBinaryOperation();
                this.stackVal = this.stackArray[this.stackArray.length - 1];
                if (this.stackVal as any == "{") {
                    this.opCode = 0;
                    break;
                }
                this.opCode = this.opCodeArray[this.opCodeArray.length - 1];
                if (this.newOpCode == 1 || this.newOpCode == 2 || this.newOpCode <= this.opCode) {
                    this.opCodeArray.pop();
                    this.stackArray.pop();
                } else {
                    this.opCode = 0;
                    break;
                }
                if (!this.opCodeArray[0] && this.stackArray.length > 0 && this.stackArray[this.stackArray.length - 1] != "{") {
                    this.stackVal = this.stackArray[this.stackArray.length - 1];
                }
            }
        }
    }

    opcodeChange() {
        if (this.opCode != 10 && this.opCode != 0) {
            this.opCodeArray.push(this.opCode);
            this.stackArray.push(this.stackVal);
        }
        if (this.opCode == 0) {
            this.stackArray.push(this.stackVal);
        }
        this.opCode = 0;
    }

    oscBinaryOperation() {
        const x2 = parseFloat(this.displayValue);
        let retVal: any = 0;
        switch (this.opCode) {
            case 9: this.stackVal = parseFloat(this.stackVal as any) * Math.pow(10, x2); break;
            case 1: this.stackVal += x2; break;
            case 2: this.stackVal -= x2; break;
            case 3: this.stackVal *= x2; break;
            case 4: this.stackVal /= x2; break;
            case 6: // pow
                let precisioncheck = this.stackVal;
                this.stackVal = Math.pow(this.stackVal, x2);
                if (precisioncheck == 10 && this.stackVal % 10 != 0 && (Math.abs(this.stackVal) < 0.00000001 || Math.abs(this.stackVal) > 100000000) && x2 % 1 == 0)
                    this.stackVal = parseFloat(this.stackVal.toPrecision(7)); // Handle precision
                break;
            case 5: this.stackVal = this.stackVal % x2; break;
            case 7: this.stackVal = this.nthroot(this.stackVal, x2); break;
            case 8: this.stackVal = (this.stackVal <= 0 || x2 <= 0 || x2 === 1) ? NaN : Math.log(this.stackVal) / Math.log(x2); break;
            case 11: this.stackVal = this.stackVal / 100 * x2; break; // Percent
            case 0: this.stackVal = x2; break;
            default: break;
        }

        retVal = this.stackVal;
        this.displayValue = this.formatPrecision(retVal, 0);
        this.boolClear = true;
        this.trig = 0;
    }

    trig: number = 0;

    displayCheck() {
        switch (this.stackVal1) {
            case 2: this.historyValue = ""; break;
            case 3:
                this.historyValue = this.historyValue.substring(0, this.historyValue.length - this.trigDisplay.length);
                this.stackVal2 = 4;
                break;
            case 5:
                let string = "";
                for (let i = this.openArray.length; i >= 0; i--) {
                    string = string + this.displayString.substring(0, this.displayString.indexOf("(") + 1);
                    this.displayString = this.displayString.replace(string, "");
                }
                this.displayString = string.substring(0, string.lastIndexOf("("));
                this.historyValue = this.displayString;
                this.stackVal2 = 6;
                break;
            default: break;
        }
    }

    // --- Math Helpers ---

    modeText(text: string, x: number) {
        let mode = "d";
        if (this.modeSelected != "deg") { mode = "r"; }
        this.displayTrignometric(text + mode, x);
    }

    displayTrignometric(text: string, x: number) {
        if (this.stackVal2 == 1) {
            let string = "";
            for (let i = this.openArray.length; i >= 0; i--) {
                string = string + this.displayString.substring(0, this.displayString.lastIndexOf("(") + 1);
                this.displayString = this.displayString.replace(string, "");
            }
            this.displayString = string.substring(0, string.lastIndexOf("("));
            this.trigDisplay = text + "(" + x + ")";
        }
        if (this.stackVal2 == 2 || this.stackVal1 == 3) {
            if (this.stackVal2 == 3) {
                this.trigDisplay = text + "(" + x + ")";
                this.stackVal2 = 2;
            } else {
                this.displayString = this.displayString.replace(this.trigDisplay, "");
                this.trigDisplay = text + "(" + this.trigDisplay + ")";
            }
        } else {
            if (this.stackVal2 == 4) { this.displayString = ""; }
            this.trigDisplay = text + "(" + x + ")";
        }
        this.displayString = this.displayString + this.trigDisplay;
        this.historyValue = this.displayString;
    }

    nthroot(x: number, n: number) {
        try {
            if (n === 0) return NaN;
            const negate = n % 2 == 1 && x < 0;
            if (negate) x = -x;
            if (x < 0) return NaN;
            let possible = Math.pow(x, 1 / n);
            return (negate ? -possible : possible);
        } catch (e) {
            return NaN;
        }
    }

    changeXBasedOnMode(mode: string, inputValue: number) {
        if (mode == "deg") {
            return (inputValue * (Math.PI / 180));
        } else if (mode == "rad") {
            return inputValue;
        }
        return inputValue;
    }

    sinCalc(mode: string, inputVal: number) {
        const ipVal = this.changeXBasedOnMode(mode, inputVal);
        if (parseFloat((parseFloat(ipVal.toFixed(8)) % Math.PI).toFixed(8)) == 0) {
            return 0;
        } else {
            return Math.sin(ipVal);
        }
    }

    cosCalc(mode: string, inputVal: number) {
        const ipVal = this.changeXBasedOnMode(mode, inputVal);
        if (parseFloat(ipVal.toFixed(8)) % parseFloat((Math.PI / 2).toFixed(8)) == 0) {
            if (parseFloat((parseFloat(ipVal.toFixed(8)) / (Math.PI / 2)).toFixed(8)) % 2 == 0) {
                return Math.cos(ipVal);
            } else {
                return 0;
            }
        } else {
            return Math.cos(ipVal);
        }
    }

    tanCalc(mode: string, inputVal: number) {
        if (mode == "deg" && Math.abs(Math.abs(inputVal) % 180 - 90) < 1e-12) {
            return this.strMathError;
        }
        const ipVal = this.changeXBasedOnMode(mode, inputVal);
        if (parseFloat(ipVal.toFixed(8)) % parseFloat((Math.PI / 2).toFixed(8)) == 0) {
            // Odd multiples of pi/2 are undefined
            if (parseFloat((parseFloat(ipVal.toFixed(8)) / (Math.PI / 2)).toFixed(8)) % 2 != 0)
                return this.strMathError;
            else return "0"; // Even multiples (pi) are 0
        }
        return Math.tan(ipVal);
    }

    sinInvCalc(mode: string, inputVal: number) {
        let opVal: any;
        let ipVal = Math.asin(inputVal);
        if (this.strNaN.indexOf(ipVal.toFixed(8)) > -1) {
            opVal = this.strMathError;
        } else {
            opVal = this.changeValOfInvBasedOnMode(mode, ipVal);
        }
        return opVal;
    }

    cosInvCalc(mode: string, inputVal: number) {
        let opVal: any;
        let ipVal = Math.acos(inputVal);
        if (this.strNaN.indexOf(ipVal.toFixed(8)) > -1) {
            opVal = this.strMathError;
        } else {
            opVal = this.changeValOfInvBasedOnMode(mode, ipVal);
        }
        return opVal;
    }

    tanInvCalc(mode: string, inputVal: number) {
        let opVal: any;
        let ipVal = Math.atan(inputVal);
        if (this.strNaN.indexOf(ipVal.toFixed(8)) > -1) {
            opVal = this.strMathError;
        } else {
            opVal = this.changeValOfInvBasedOnMode(mode, ipVal);
        }
        return opVal;
    }

    changeValOfInvBasedOnMode(mode: string, ipVal: number) {
        if (mode == 'deg') {
            return (180 / Math.PI) * ipVal;
        } else {
            return ipVal;
        }
    }

    inverseSineH(inputVal: number) {
        return Math.log(inputVal + Math.sqrt(inputVal * inputVal + 1));
    }

    factorial(n: number): any {
        if (n > 170) return this.strInf;
        if (n == 1 || n == 0) return 1;
        else if (n < 0) return this.strMathError;
        else if (n % 1 != 0) return this.gamma(n + 1);
        else return n * this.factorial(n - 1);
    }

    gamma(n: number): number {
        const g = 7;
        const p = [0.99999999999980993, 676.5203681218851, -1259.1392167224028, 771.32342877765313, -176.61502916214059, 12.507343278686905, -0.13857109526572012, 9.9843695780195716e-6, 1.5056327351493116e-7];
        if (n < 0.5) {
            return Math.PI / Math.sin(n * Math.PI) / this.gamma(1 - n);
        } else {
            n--;
            let x = p[0];
            for (let i = 1; i < g + 2; i++) {
                x += p[i] / (n + i);
            }
            const t = n + g + 0.5;
            return Math.sqrt(2 * Math.PI) * Math.pow(t, (n + 0.5)) * Math.exp(-t) * x;
        }
    }

    // --- UI Toggles ---
    // Help toggle logic
    isHelpVisible: boolean = false;
    isMainContentVisible: boolean = true;
    isReduceWidth: boolean = false;
    isClosed: boolean = false;

    toggleHelp() {
        if (this.isHelpVisible) {
            this.isHelpVisible = false;
            this.isMainContentVisible = true;
            // Show back button?
        } else {
            this.isHelpVisible = true;
            this.isMainContentVisible = false;
        }
    }

    onHelpBackClick() {
        this.isHelpVisible = false;
        this.isMainContentVisible = true;
    }

    onHelpClick() {
        this.isHelpVisible = true;
        this.isMainContentVisible = false;
    }

    onMinMaxClick() {
        this.isMainContentVisible = !this.isMainContentVisible;
        this.isReduceWidth = !this.isReduceWidth; // Logic for reducing width of container?

        // Original logic:
        // .calc_min click -> toggle mainContentArea, hide keyPad_Help/back, add reduceWidth, add reduceHeader.
        // .calc_max click -> toggle mainContentArea, show help buttons, remove reduceWidth.
        // Here we just toggle visibility property and let template handle classes.
    }

    closeCalculator() {
        this.isClosed = true;
    }
}
