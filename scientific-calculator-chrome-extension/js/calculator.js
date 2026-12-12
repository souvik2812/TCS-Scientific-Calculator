(function (root, factory) {
  if (typeof module === 'object' && module.exports) {
    module.exports = factory();
  } else {
    root.CalculatorEngine = factory();
  }
})(typeof self !== 'undefined' ? self : this, function () {
  'use strict';

  const STR_NAN = 'NaN';
  const STR_INF = 'Infinity';
  const STR_MATH_ERROR = 'Math Error';
  const STR_EMPTY = '0';
  const MAX_LENGTH = 30;

  class CalculatorEngine {
    constructor() {
      this.display = STR_EMPTY;
      this.history = '';
      this.mode = 'deg';
      this.hasMemory = false;

      this.opCodeArray = [];
      this.stackArray = [];
      this.openArray = [];
      this.opCode = 0;
      this.stackVal = 0;
      this.boolClear = true;
      this.newOpCode = 0;
      this.displayString = '';
      this.trigDisplay = '';
      this.stackVal1 = 1;
      this.stackVal2 = 0;
      this.memory = 0;
      this.trig = 0;
    }

    setMode(mode) {
      this.mode = mode === 'rad' ? 'rad' : 'deg';
    }

    _hasError() {
      return (
        this.display.indexOf(STR_INF) > -1 ||
        this.display.indexOf(STR_MATH_ERROR) > -1 ||
        this.display.indexOf(STR_NAN) > -1
      );
    }

    _formatPrecision(retVal, trigFlag) {
      if (typeof retVal === 'string') return retVal;
      if (Number.isNaN(retVal)) return STR_MATH_ERROR;
      if (!Number.isFinite(retVal)) return retVal > 0 ? STR_INF : '-' + STR_INF;
      if (retVal === 0) return '0';

      const absVal = Math.abs(retVal);
      if ((absVal < 1e-8 || absVal > 1e8) && trigFlag !== 1) {
        return String(retVal);
      }
      if (absVal > 1e15) {
        return String(retVal);
      }

      if (Number(retVal.toFixed(8)) % 1 !== 0) {
        for (let i = 1; i < 10; i++) {
          const ri = Number(retVal.toFixed(i));
          const ri8 = Number(retVal.toFixed(Math.min(15, i + 8)));
          if (ri !== 0 && ri8 !== 0 && Math.abs(ri / ri8 - 1) < 1e-12) {
            return retVal.toFixed(i);
          }
        }
        return String(retVal);
      }

      const r0 = retVal.toFixed(0);
      return r0 === '-0' ? '0' : r0;
    }

    pressDigit(val) {
      if (this._hasError()) return;
      if (this.boolClear) {
        this.display = STR_EMPTY;
        this.boolClear = false;
      }
      const str = this.display;
      if (str.length > MAX_LENGTH) return;

      if (val === '.' && str.indexOf('.') >= 0 && this.history !== '') {
        this.display = '0.';
        this.history = '';
        return;
      }
      if (val === '.' && str.indexOf('.') >= 0) return;

      this._displayCheck();
      if (str !== STR_EMPTY || str.length > 1 || val === '.') {
        this.display = str + val;
      } else {
        this.display = val;
      }
      this.stackVal1 = 1;
    }

    pressConstant(constId) {
      if (this._hasError()) return;
      let retVal = 0;
      if (constId === 'keyPad_btnPi') retVal = Math.PI;
      else if (constId === 'keyPad_btnE') retVal = Math.E;
      else return;

      this._displayCheck();
      this.stackVal1 = 1;
      this.boolClear = true;
      this.display = String(retVal);
    }

    pressBinaryOp(opId) {
      if (this._hasError()) return;

      switch (opId) {
        case 'keyPad_btnPlus':
          this._stackCheck('+');
          this.newOpCode = 1;
          if (this.opCode === 10 && this.stackArray.length > 0 && this.stackArray[this.stackArray.length - 1] === '{') {
            this._opcodeChange();
          }
          this._operation();
          this.stackVal1 = 0;
          break;
        case 'keyPad_btnMinus':
          this._stackCheck('-');
          this.newOpCode = 2;
          if (this.opCode === 10 && this.stackArray.length > 0 && this.stackArray[this.stackArray.length - 1] === '{') {
            this._opcodeChange();
          }
          this._operation();
          this.stackVal1 = 0;
          break;
        case 'keyPad_btnMult':
          this._stackCheck('*');
          this.newOpCode = 3;
          if (this.opCode === 1 || this.opCode === 2) this._opcodeChange();
          if (this.opCode === 10) {
            if (
              (this.opCodeArray.length > 0 && this.opCodeArray[this.opCodeArray.length - 1] < 3) ||
              (this.stackArray.length > 0 && this.stackArray[this.stackArray.length - 1] === '{')
            ) {
              this._opcodeChange();
            } else {
              this._operation();
            }
          }
          this.stackVal1 = 0;
          break;
        case 'keyPad_btnDiv':
          this._stackCheck('/');
          this.newOpCode = 4;
          if (this.opCode < 4 && this.opCode) this._opcodeChange();
          if (this.opCode === 10) {
            if (
              (this.opCodeArray.length > 0 && this.opCodeArray[this.opCodeArray.length - 1] < 4) ||
              this.stackVal1 === 5 ||
              (this.stackArray.length > 0 && this.stackArray[this.stackArray.length - 1] === '{')
            ) {
              this._opcodeChange();
            } else {
              this._operation();
            }
          }
          this.stackVal1 = 0;
          break;
        case 'keyPad_%':
          this._stackCheck('%');
          this.newOpCode = 11;
          if (this.opCode < 6 && this.opCode) this._opcodeChange();
          if (this.opCode === 10) {
            if (
              (this.opCodeArray.length > 0 && this.opCodeArray[this.opCodeArray.length - 1] < 6) ||
              (this.stackArray.length > 0 && this.stackArray[this.stackArray.length - 1] === '{')
            ) {
              this._opcodeChange();
            } else {
              this._operation();
            }
          }
          this.stackVal1 = 0;
          break;
        case 'keyPad_EXP':
          this._stackCheck('e+0');
          this.newOpCode = 9;
          if (this.opCode < 6 && this.opCode) this._opcodeChange();
          if (this.opCode === 10) {
            if (
              (this.opCodeArray.length > 0 && this.opCodeArray[this.opCodeArray.length - 1] < 6) ||
              (this.stackArray.length > 0 && this.stackArray[this.stackArray.length - 1] === '{')
            ) {
              this._opcodeChange();
            } else {
              this._operation();
            }
          }
          this.stackVal1 = 1;
          this.stackVal2 = 7;
          break;
        case 'keyPad_btnYpowX':
          this._stackCheck('^');
          this.newOpCode = 6;
          if (this.opCode < 6 && this.opCode) this._opcodeChange();
          if (this.opCode === 10) {
            if (
              (this.opCodeArray.length > 0 && this.opCodeArray[this.opCodeArray.length - 1] < 6) ||
              (this.stackArray.length > 0 && this.stackArray[this.stackArray.length - 1] === '{')
            ) {
              this._opcodeChange();
            } else {
              this._operation();
            }
          }
          this.stackVal1 = 0;
          break;
        case 'keyPad_btnMod':
          this._stackCheck('mod');
          this.newOpCode = 5;
          if (this.opCode === 1 || this.opCode === 2) this._opcodeChange();
          if (this.opCode === 10) {
            if (
              (this.opCodeArray.length > 0 && (this.opCodeArray[this.opCodeArray.length - 1] === 1 || this.opCodeArray[this.opCodeArray.length - 1] === 2)) ||
              (this.stackArray.length > 0 && this.stackArray[this.stackArray.length - 1] === '{')
            ) {
              this._opcodeChange();
            } else {
              this._operation();
            }
          }
          this.stackVal1 = 0;
          break;
        case 'keyPad_btnYrootX':
          this._stackCheck('yroot');
          this.newOpCode = 7;
          if (this.opCode < 6 && this.opCode) this._opcodeChange();
          if (this.opCode === 10) {
            if (
              (this.opCodeArray.length > 0 && this.opCodeArray[this.opCodeArray.length - 1] < 6) ||
              (this.stackArray.length > 0 && this.stackArray[this.stackArray.length - 1] === '{')
            ) {
              this._opcodeChange();
            } else {
              this._operation();
            }
          }
          this.stackVal1 = 0;
          break;
        case 'keyPad_btnYlogX':
          this._stackCheck('logxBasey');
          this.newOpCode = 8;
          if (this.opCode === 1 || this.opCode === 2) this._opcodeChange();
          if (this.opCode === 10) {
            if (
              (this.opCodeArray.length > 0 && this.opCodeArray[this.opCodeArray.length - 1] < 3) ||
              (this.stackArray.length > 0 && this.stackArray[this.stackArray.length - 1] === '{')
            ) {
              this._opcodeChange();
            } else {
              this._operation();
            }
          }
          this.stackVal1 = 0;
          break;
        case 'keyPad_btnOpen':
          this.displayString = this.history + '(';
          this.newOpCode = 0;
          this.display = STR_EMPTY;
          if (this.opCode !== 0) this._opcodeChange();
          this.openArray.push('{');
          this.stackArray.push('{');
          this.stackVal1 = 1;
          break;
        case 'keyPad_btnClose':
          if (this.stackVal2 === 6) {
            this.stackVal = parseFloat(this.display);
            this.displayString = this.history + this.display + ')';
          } else if (this.newOpCode !== 10) {
            if (this.stackVal1 !== 3) {
              if (this.history.indexOf('e+0') > -1 && this.display.indexOf('-') > -1) {
                this.history = this.history.replace('e+0', 'e');
              } else if (this.history.indexOf('e+0') > -1) {
                this.history = this.history.replace('e+0', 'e+');
              }
              this.displayString = this.history + this.display + ')';
            } else {
              this.displayString = this.history + ')';
            }
          } else {
            this.displayString = this.history + ')';
          }

          if (this.openArray.length > 0) {
            this.openArray.pop();
            this.newOpCode = 10;
            while (this.opCodeArray.length > 0 || this.openArray.length > 0) {
              if (this.stackArray[this.stackArray.length - 1] === '{') {
                this.stackArray.pop();
                break;
              }
              this._oscBinaryOperation();
              this.stackVal = this.stackArray[this.stackArray.length - 1];
              if (this.stackVal === '{') {
                this.stackArray.pop();
                this.opCode = 0;
                break;
              }
              this.stackArray.pop();
              this.opCode = this.opCodeArray.length > 0 ? this.opCodeArray.pop() : 0;
              if (this.opCodeArray.length === 0 && this.stackArray.length > 0 && this.stackArray[this.stackArray.length - 1] !== '{') {
                this.stackVal = this.stackArray[this.stackArray.length - 1];
              }
            }
          } else {
            return;
          }
          this.stackVal2 = 1;
          this.stackVal1 = 5;
          break;
        default:
          return;
      }

      if (this.opCode) {
        this._oscBinaryOperation();
      } else {
        this.stackVal = parseFloat(this.display);
        this.boolClear = true;
      }
      this.opCode = this.newOpCode;
      this.history = this.displayString;
    }

    pressUnaryOp(opId) {
      if (this._hasError()) return;
      const x = parseFloat(this.display);
      let retVal = STR_MATH_ERROR;

      switch (opId) {
        case 'keyPad_btnInverseSign':
          retVal = -x;
          this.trig = 1;
          this.stackVal2 = 3;
          break;
        case 'keyPad_btnInverse':
          retVal = 1 / x;
          this._displayTrignometric('reciproc', x);
          break;
        case 'keyPad_btnSquare':
          retVal = x * x;
          this._displayTrignometric('sqr', x);
          break;
        case 'keyPad_btnSquareRoot':
          retVal = x < 0 ? STR_MATH_ERROR : Math.sqrt(x);
          this._displayTrignometric('sqrt', x);
          break;
        case 'keyPad_btnCube':
          retVal = x * x * x;
          this._displayTrignometric('cube', x);
          break;
        case 'keyPad_btnCubeRoot':
          retVal = this._nthRoot(x, 3);
          this._displayTrignometric('cuberoot', x);
          break;
        case 'keyPad_btnLn':
          retVal = x < 0 ? STR_MATH_ERROR : Math.log(x);
          this._displayTrignometric('ln', x);
          break;
        case 'keyPad_btnLg':
          retVal = x < 0 ? STR_MATH_ERROR : Math.log(x) / Math.LN10;
          this._displayTrignometric('log', x);
          break;
        case 'keyPad_btnLogBase2':
          retVal = x < 0 ? STR_MATH_ERROR : Math.log(x) / Math.log(2);
          this._displayTrignometric('logXbase2', x);
          break;
        case 'keyPad_btnExp':
          retVal = Math.exp(x);
          this._displayTrignometric('powe', x);
          break;
        case 'keyPad_btn10X':
          retVal = Math.pow(10, x);
          if (retVal % 10 !== 0 && (Math.abs(retVal) < 1e-8 || Math.abs(retVal) > 1e8) && x % 1 === 0) {
            retVal = Number(retVal.toPrecision(7));
          }
          this._displayTrignometric('powten', x);
          break;
        case 'keyPad_btnFact':
          retVal = this._factorial(x);
          this._displayTrignometric('fact', x);
          break;
        case 'keyPad_btnAbs':
          retVal = Math.abs(x);
          this._displayTrignometric('abs', x);
          break;
        case 'keyPad_btnSin':
          retVal = this._sinCalc(this.mode, x);
          this._modeText('sin', x);
          this.trig = 1;
          break;
        case 'keyPad_btnCosin':
          retVal = this._cosCalc(this.mode, x);
          this._modeText('cos', x);
          this.trig = 1;
          break;
        case 'keyPad_btnTg':
          retVal = this._tanCalc(this.mode, x);
          this._modeText('tan', x);
          this.trig = 1;
          break;
        case 'keyPad_btnAsin':
          retVal = this._sinInvCalc(this.mode, x);
          this._modeText('asin', x);
          this.trig = 1;
          break;
        case 'keyPad_btnAcos':
          retVal = this._cosInvCalc(this.mode, x);
          this._modeText('acos', x);
          this.trig = 1;
          break;
        case 'keyPad_btnAtan':
          retVal = this._tanInvCalc(this.mode, x);
          this._modeText('atan', x);
          this.trig = 1;
          break;
        case 'keyPad_btnSinH':
          retVal = (Math.pow(Math.E, x) - Math.pow(Math.E, -x)) / 2;
          this._modeText('sinh', x);
          break;
        case 'keyPad_btnCosinH':
          retVal = (Math.pow(Math.E, x) + Math.pow(Math.E, -x)) / 2;
          this._modeText('cosh', x);
          break;
        case 'keyPad_btnTgH':
          retVal =
            (Math.pow(Math.E, x) - Math.pow(Math.E, -x)) /
            (Math.pow(Math.E, x) + Math.pow(Math.E, -x));
          this._modeText('tanh', x);
          break;
        case 'keyPad_btnAsinH':
          retVal = Math.log(x + Math.sqrt(x * x + 1));
          this._modeText('sinh⁻¹', x);
          break;
        case 'keyPad_btnAcosH':
          retVal = x < 1 ? STR_MATH_ERROR : Math.log(x + Math.sqrt(x + 1) * Math.sqrt(x - 1));
          this._modeText('cosh⁻¹', x);
          break;
        case 'keyPad_btnAtanH':
          retVal = Math.abs(x) > 1 ? STR_MATH_ERROR : 0.5 * (Math.log(1 + x) - Math.log(1 - x));
          this._modeText('tanh⁻¹', x);
          break;
        default:
          return;
      }

      if (this.stackVal2 === 1 && typeof retVal === 'number' && !Number.isNaN(retVal)) {
        this.stackVal = retVal;
      }
      if (this.stackVal2 !== 3) this.stackVal2 = 2;
      this.stackVal1 = 3;
      this.boolClear = true;

      this.display = this._formatPrecision(retVal, this.trig);
      this.trig = 0;
      this.history = this.displayString;
    }

    pressMemory(memId) {
      if (this._hasError()) return;
      const x = this.display === '' ? 0 : parseFloat(this.display);
      switch (memId) {
        case 'keyPad_MS':
          this.memory = x;
          this.hasMemory = true;
          break;
        case 'keyPad_M+':
          this.memory = x + this.memory;
          this.hasMemory = true;
          break;
        case 'keyPad_M-':
          this.memory = this.memory - x;
          this.hasMemory = true;
          break;
        case 'keyPad_MR':
          this.display = String(this.memory);
          this.stackVal1 = 1;
          break;
        case 'keyPad_MC':
          this.memory = 0;
          this.hasMemory = false;
          break;
      }
      this.boolClear = true;
    }

    pressCommand(cmdId) {
      let strInput = this.display;
      switch (cmdId) {
        case 'keyPad_btnEnter':
          if (this._hasError()) return;
          while (this.opCode || this.opCodeArray.length > 0) {
            if (this.stackArray[this.stackArray.length - 1] === '{') {
              this.stackArray.pop();
            }
            this._oscBinaryOperation();
            this.stackVal = this.stackArray.length > 0 ? this.stackArray.pop() : 0;
            this.opCode = this.opCodeArray.length > 0 ? this.opCodeArray.pop() : 0;
          }
          this.opCode = 0;
          this.displayString = '';
          this.trigDisplay = '';
          this.stackVal = 0;
          this.openArray = [];
          if (this.stackVal1 !== 2) {
            if (this.stackVal1 === 3 || this.stackVal2 === 1) {
              if (this.stackVal2 !== 3) strInput = '';
            }
            if (this.newOpCode === 9) {
              if (strInput.indexOf('-') > -1) {
                this.history = this.history.substring(0, this.history.lastIndexOf('+'));
              } else {
                this.history = this.history.replace('e+0', 'e+');
              }
            }
            this.history = this.history + strInput;
          }
          this.stackVal1 = 2;
          this.newOpCode = 0;
          this.stackVal2 = 0;
          this.stackArray = [];
          this.opCodeArray = [];
          break;

        case 'keyPad_btnBack':
          if (this.stackVal1 === 1 || this.stackVal2 === 3) {
            if (this._hasError()) return;
            if (strInput.length > 1) {
              const nxt = strInput.substring(0, strInput.length - 1);
              this.display = nxt === '-' ? '0' : nxt;
            } else {
              this.display = '0';
            }
          }
          break;

        case 'keyPad_btnAllClr':
          this.display = STR_EMPTY;
          this.displayString = '';
          this.trigDisplay = '';
          this.stackArray = [];
          this.opCodeArray = [];
          this.openArray = [];
          this.history = '';
          this.stackVal = 0;
          this.stackVal1 = 1;
          this.stackVal2 = 0;
          this.newOpCode = 0;
          this.opCode = 0;
          this.boolClear = true;
          break;
      }
    }

    _stackCheck(text) {
      if (this.stackVal1 === 2) this.history = '';
      if (this.stackVal1 === 0) {
        this.opCode = 0;
        let x = 1;
        if (this.newOpCode === 5) x = 3;
        else if (this.newOpCode === 7) x = 5;
        else if (this.newOpCode === 8) x = 9;
        if (this.history.indexOf('e+') === -1) {
          this.history = this.history.substring(0, this.history.length - x);
        }
        this.stackVal2 = 2;
      }
      if (this.stackVal1 === 5 || this.stackVal2 === 2) {
        this.stackVal2 = 0;
        this.displayString = this.history + text;
      } else {
        if (this.history.indexOf('e+0') > -1 && this.display.indexOf('-') > -1) {
          this.history = this.history.replace('e+0', 'e');
        } else if (this.history.indexOf('e+0') > -1) {
          this.history = this.history.replace('e+0', 'e+');
        }
        this.displayString = this.history + this.display + text;
      }
    }

    _operation() {
      while (this.opCodeArray.length > 0 && this.opCode) {
        if (this.opCode === 10) {
          this.opCode = this.opCodeArray[this.opCodeArray.length - 1];
          this.stackVal = this.stackArray[this.stackArray.length - 1];
          if (this.newOpCode === 1 || this.newOpCode === 2 || this.newOpCode <= this.opCode) {
            this.opCodeArray.pop();
            this.stackArray.pop();
          } else {
            this.opCode = 0;
            break;
          }
        } else if (this.stackArray[this.stackArray.length - 1] === '{') {
          break;
        } else {
          this._oscBinaryOperation();
          this.stackVal = this.stackArray[this.stackArray.length - 1];
          if (this.stackVal === '{') {
            this.opCode = 0;
            break;
          }
          this.opCode = this.opCodeArray[this.opCodeArray.length - 1];
          if (this.newOpCode === 1 || this.newOpCode === 2 || this.newOpCode <= this.opCode) {
            this.opCodeArray.pop();
            this.stackArray.pop();
          } else {
            this.opCode = 0;
            break;
          }
          if (this.opCodeArray.length === 0 && this.stackArray.length > 0 && this.stackArray[this.stackArray.length - 1] !== '{') {
            this.stackVal = this.stackArray[this.stackArray.length - 1];
          }
        }
      }
    }

    _opcodeChange() {
      if (this.opCode !== 10 && this.opCode !== 0) {
        this.opCodeArray.push(this.opCode);
        this.stackArray.push(this.stackVal);
      }
      if (this.opCode === 0) {
        this.stackArray.push(this.stackVal);
      }
      this.opCode = 0;
    }

    _displayCheck() {
      switch (this.stackVal1) {
        case 2:
          this.history = '';
          break;
        case 3:
          this.history = this.history.substring(0, this.history.length - this.trigDisplay.length);
          this.stackVal2 = 4;
          break;
        case 5: {
          let str = '';
          for (let i = this.openArray.length; i >= 0; i--) {
            str = str + this.displayString.substring(0, this.displayString.indexOf('(') + 1);
            this.displayString = this.displayString.replace(str, '');
          }
          this.displayString = str.substring(0, str.lastIndexOf('('));
          this.history = this.displayString;
          this.stackVal2 = 6;
          break;
        }
      }
    }

    _oscBinaryOperation() {
      const x2 = parseFloat(this.display);
      switch (this.opCode) {
        case 9: this.stackVal = parseFloat(this.stackVal) * Math.pow(10, x2); break;
        case 1: this.stackVal += x2; break;
        case 2: this.stackVal -= x2; break;
        case 3: this.stackVal *= x2; break;
        case 4: this.stackVal /= x2; break;
        case 6: {
          const pc = this.stackVal;
          this.stackVal = Math.pow(this.stackVal, x2);
          if (pc === 10 && this.stackVal % 10 !== 0 && (Math.abs(this.stackVal) < 1e-8 || Math.abs(this.stackVal) > 1e8) && x2 % 1 === 0) {
            this.stackVal = Number(this.stackVal.toPrecision(7));
          }
          break;
        }
        case 5: this.stackVal = this.stackVal % x2; break;
        case 7: this.stackVal = this._nthRoot(this.stackVal, x2); break;
        case 8: this.stackVal = Math.log(this.stackVal) / Math.log(x2); break;
        case 11: this.stackVal = (this.stackVal / 100) * x2; break;
        case 0: this.stackVal = x2; break;
      }
      this.display = this._formatPrecision(this.stackVal, 0);
      this.boolClear = true;
      this.trig = 0;
    }

    _modeText(text, x) {
      const m = this.mode === 'deg' ? 'd' : 'r';
      this._displayTrignometric(text + m, x);
    }

    _displayTrignometric(text, x) {
      if (this.stackVal2 === 1) {
        let str = '';
        for (let i = this.openArray.length; i >= 0; i--) {
          str = str + this.displayString.substring(0, this.displayString.lastIndexOf('(') + 1);
          this.displayString = this.displayString.replace(str, '');
        }
        this.displayString = str.substring(0, str.lastIndexOf('('));
        this.trigDisplay = text + '(' + x + ')';
      }
      if (this.stackVal2 === 2 || this.stackVal1 === 3) {
        if (this.stackVal2 === 3) {
          this.trigDisplay = text + '(' + x + ')';
          this.stackVal2 = 2;
        } else {
          this.displayString = this.displayString.replace(this.trigDisplay, '');
          this.trigDisplay = text + '(' + this.trigDisplay + ')';
        }
      } else {
        if (this.stackVal2 === 4) this.displayString = '';
        this.trigDisplay = text + '(' + x + ')';
      }
      this.displayString = this.displayString + this.trigDisplay;
    }

    _nthRoot(x, n) {
      const negate = n % 2 === 1 && x < 0;
      if (negate) x = -x;
      if (x < 0) return NaN;
      const possible = Math.pow(x, 1 / n);
      return negate ? -possible : possible;
    }

    _toRad(mode, val) {
      return mode === 'deg' ? val * (Math.PI / 180) : val;
    }

    _fromRad(mode, val) {
      return mode === 'deg' ? (180 / Math.PI) * val : val;
    }

    _sinCalc(mode, val) {
      const ipVal = this._toRad(mode, val);
      if (Number((Number(ipVal.toFixed(8)) % Math.PI).toFixed(8)) === 0) return 0;
      return Math.sin(ipVal);
    }

    _cosCalc(mode, val) {
      const ipVal = this._toRad(mode, val);
      const rIp = Number(ipVal.toFixed(8));
      const rHp = Number((Math.PI / 2).toFixed(8));
      if (rIp % rHp === 0) {
        if (Number((rIp / rHp).toFixed(8)) % 2 === 0) return Math.cos(ipVal);
        return 0;
      }
      return Math.cos(ipVal);
    }

    _tanCalc(mode, val) {
      if (mode === 'deg' && Math.abs(Math.abs(val) % 180 - 90) < 1e-12) return STR_MATH_ERROR;
      const ipVal = this._toRad(mode, val);
      if (ipVal % (Math.PI / 2) === 0) {
        if ((ipVal / (Math.PI / 2)) % 2 === 0) return 0;
        return STR_MATH_ERROR;
      }
      return Math.tan(ipVal);
    }

    _sinInvCalc(mode, val) {
      const ipVal = Math.asin(val);
      return Number.isNaN(ipVal) ? STR_MATH_ERROR : this._fromRad(mode, ipVal);
    }

    _cosInvCalc(mode, val) {
      const ipVal = Math.acos(val);
      return Number.isNaN(ipVal) ? STR_MATH_ERROR : this._fromRad(mode, ipVal);
    }

    _tanInvCalc(mode, val) {
      const ipVal = Math.atan(val);
      return Number.isNaN(ipVal) ? STR_MATH_ERROR : this._fromRad(mode, ipVal);
    }

    _factorial(n) {
      if (n > 170) return STR_INF;
      if (n === 1 || n === 0) return 1;
      if (n < 0) return STR_MATH_ERROR;
      if (n % 1 !== 0) return this._gamma(n + 1);
      let res = 1;
      for (let i = 2; i <= n; i++) res *= i;
      return res;
    }

    _gamma(n) {
      const g = 7;
      const p = [
        0.99999999999980993,
        676.5203681218851,
        -1259.1392167224028,
        771.32342877765313,
        -176.61502916214059,
        12.507343278686905,
        -0.13857109526572012,
        9.9843695780195716e-6,
        1.5056327351493116e-7,
      ];
      if (n < 0.5) {
        return Math.PI / Math.sin(n * Math.PI) / this._gamma(1 - n);
      }
      n--;
      let x = p[0];
      for (let i = 1; i < g + 2; i++) x += p[i] / (n + i);
      const t = n + g + 0.5;
      return Math.sqrt(2 * Math.PI) * Math.pow(t, n + 0.5) * Math.exp(-t) * x;
    }
  }

  return CalculatorEngine;
});
