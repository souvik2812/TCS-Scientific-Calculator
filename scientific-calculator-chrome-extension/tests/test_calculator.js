const assert = require('assert');
const CalculatorEngine = require('../js/calculator.js');

const calc = new CalculatorEngine();

// 1. Precedence: 2 + 3 * 4 = 14
calc.pressDigit('2');
calc.pressBinaryOp('keyPad_btnPlus');
calc.pressDigit('3');
calc.pressBinaryOp('keyPad_btnMult');
calc.pressDigit('4');
calc.pressCommand('keyPad_btnEnter');
assert.strictEqual(calc.display, '14');
calc.pressCommand('keyPad_btnAllClr');

// 2. Parentheses: (2 + 3) * 4 = 20
calc.pressBinaryOp('keyPad_btnOpen');
calc.pressDigit('2');
calc.pressBinaryOp('keyPad_btnPlus');
calc.pressDigit('3');
calc.pressBinaryOp('keyPad_btnClose');
calc.pressBinaryOp('keyPad_btnMult');
calc.pressDigit('4');
calc.pressCommand('keyPad_btnEnter');
assert.strictEqual(calc.display, '20');
calc.pressCommand('keyPad_btnAllClr');

// 3. Trig Deg: sin(30)=0.5, cos(60)=0.5, tan(45)=1
calc.setMode('deg');
calc.pressDigit('3');
calc.pressDigit('0');
calc.pressUnaryOp('keyPad_btnSin');
assert.strictEqual(calc.display, '0.5');
calc.pressCommand('keyPad_btnAllClr');

calc.pressDigit('6');
calc.pressDigit('0');
calc.pressUnaryOp('keyPad_btnCosin');
assert.strictEqual(calc.display, '0.5');
calc.pressCommand('keyPad_btnAllClr');

calc.pressDigit('4');
calc.pressDigit('5');
calc.pressUnaryOp('keyPad_btnTg');
assert.strictEqual(calc.display, '1');
calc.pressCommand('keyPad_btnAllClr');

// 4. Factorial & Log
calc.pressDigit('5');
calc.pressUnaryOp('keyPad_btnFact');
assert.strictEqual(calc.display, '120');
calc.pressCommand('keyPad_btnAllClr');

calc.pressDigit('1');
calc.pressDigit('0');
calc.pressDigit('0');
calc.pressUnaryOp('keyPad_btnLg');
assert.strictEqual(calc.display, '2');
calc.pressCommand('keyPad_btnAllClr');

// 5. Memory
calc.pressDigit('1');
calc.pressDigit('0');
calc.pressMemory('keyPad_MS');
assert.strictEqual(calc.hasMemory, true);
calc.pressDigit('5');
calc.pressMemory('keyPad_M+');
calc.pressDigit('3');
calc.pressMemory('keyPad_M-');
calc.pressCommand('keyPad_btnAllClr');
calc.pressMemory('keyPad_MR');
assert.strictEqual(calc.display, '12');
calc.pressMemory('keyPad_MC');
assert.strictEqual(calc.hasMemory, false);

console.log('Chrome Extension CalculatorEngine tests passed!');
