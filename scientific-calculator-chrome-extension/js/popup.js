(function () {
  'use strict';

  const engine = new window.CalculatorEngine();
  const inBox = document.getElementById('keyPad_UserInput');
  const inBox1 = document.getElementById('keyPad_UserInput1');
  const memBadge = document.getElementById('memory');
  const helpBtn = document.getElementById('keyPad_Help');
  const helpBackBtn = document.getElementById('keyPad_Helpback');
  const minMaxBtn = document.getElementById('calc_min');
  const closeBtn = document.getElementById('closeButton');
  const mainContentArea = document.getElementById('mainContentArea');
  const keyPad = document.getElementById('keyPad');
  const headerSpan = document.querySelector('#helptopDiv span');
  const textContainer = document.querySelector('.text_container');
  const leftSec = document.querySelector('.left_sec');
  const helpContent = document.getElementById('helpContent');

  function syncUI() {
    inBox.value = engine.display;
    inBox1.value = engine.history;
    if (engine.hasMemory) {
      memBadge.classList.add('memoryshow');
      memBadge.classList.remove('memoryhide');
    } else {
      memBadge.classList.remove('memoryshow');
      memBadge.classList.add('memoryhide');
    }
  }

  document.querySelectorAll('#keyPad a.keyPad_btnNumeric').forEach((btn) => {
    btn.addEventListener('click', (e) => {
      e.preventDefault();
      engine.pressDigit(btn.textContent.trim());
      syncUI();
    });
  });

  document.querySelectorAll('#keyPad a.keyPad_btnConst').forEach((btn) => {
    btn.addEventListener('click', (e) => {
      e.preventDefault();
      engine.pressConstant(btn.id);
      syncUI();
    });
  });

  document.querySelectorAll('#keyPad a.keyPad_btnBinaryOp').forEach((btn) => {
    btn.addEventListener('click', (e) => {
      e.preventDefault();
      engine.pressBinaryOp(btn.id);
      syncUI();
    });
  });

  document.querySelectorAll('#keyPad a.keyPad_btnUnaryOp').forEach((btn) => {
    btn.addEventListener('click', (e) => {
      e.preventDefault();
      engine.pressUnaryOp(btn.id);
      syncUI();
    });
  });

  document.querySelectorAll('#keyPad a.keyPad_btnMemoryOp').forEach((btn) => {
    btn.addEventListener('click', (e) => {
      e.preventDefault();
      engine.pressMemory(btn.id);
      syncUI();
    });
  });

  document.querySelectorAll('#keyPad a.keyPad_btnCommand').forEach((btn) => {
    btn.addEventListener('click', (e) => {
      e.preventDefault();
      engine.pressCommand(btn.id);
      syncUI();
    });
  });

  document.querySelectorAll('input[name="degree_or_radian"]').forEach((radio) => {
    radio.addEventListener('change', () => {
      if (radio.checked) {
        engine.setMode(radio.value);
      }
    });
  });

  helpBtn.addEventListener('click', () => {
    helpBtn.style.display = 'none';
    helpBackBtn.style.display = 'block';
    textContainer.style.display = 'none';
    leftSec.style.display = 'none';
    inBox1.style.display = 'none';
    helpContent.style.display = 'block';
  });

  helpBackBtn.addEventListener('click', () => {
    helpBackBtn.style.display = 'none';
    helpBtn.style.display = 'block';
    textContainer.style.display = 'block';
    leftSec.style.display = 'block';
    inBox1.style.display = 'block';
    helpContent.style.display = 'none';
  });

  minMaxBtn.addEventListener('click', () => {
    window.close();
  });

  closeBtn.addEventListener('click', () => {
    window.close();
  });

  syncUI();
})();
