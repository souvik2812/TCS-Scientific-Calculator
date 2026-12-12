<!-- NAV_START -->
> **Navigation:** [🏠 Code (`main`)](https://github.com/souvik-dey-28/scientific-calculator-linux/tree/main) | [📥 `downloads` Branch](https://github.com/souvik-dey-28/scientific-calculator-linux/tree/downloads) | [📦 Release Assets](https://github.com/souvik-dey-28/scientific-calculator-linux/releases/tag/v1.0.1) | [🌐 All-Platforms Download Center](https://souvik-dey-28.github.io/TCS-Scientific-Calculator/) | [📖 `DOWNLOAD.md`](https://github.com/souvik-dey-28/scientific-calculator-linux/blob/main/DOWNLOAD.md) | [🚀 Unified Hub](https://github.com/souvik-dey-28/TCS-Scientific-Calculator)
>
> **Direct Platform Downloads:** [⬇️ Ubuntu / Kali Package (.DEB, 47 KB)](https://github.com/souvik-dey-28/scientific-calculator-linux/releases/download/v1.0.1/tcs-scientific-calculator_1.0.1_all.deb) · [⬇️ Linux Source Tarball (.TAR.GZ, 50 KB)](https://github.com/souvik-dey-28/scientific-calculator-linux/releases/download/v1.0.1/tcs-scientific-calculator-1.0.1-linux.tar.gz)
<!-- NAV_END -->

# Scientific Calculator (Ubuntu & Kali Linux)

A native Linux desktop port (Python 3 + Tkinter) of the original TCS iON Scientific Calculator (`../ScientificCalculator`), built for **Ubuntu**, **Kali Linux**, and other Debian-based distributions.

## Download & Prerequisites (Ubuntu / Kali)
Install Python 3, Tkinter, and Pillow from your Linux `apt` repositories:
```bash
sudo apt update
sudo apt install -y python3 python3-tk python3-pil python3-pil.imagetk
```
- **Python Official Downloads**: https://www.python.org/downloads/
*(Note: `python3-pil` and `python3-pil.imagetk` are optional—if omitted, the app falls back to clean text header controls.)*

## How to Run, Install & Package (`.deb`)
```bash
cd scientific-calculator-linux
chmod +x run.sh install.sh build_deb.sh

# 1. Run directly
./run.sh

# 2. Install into user app menu (~/.local/share/applications)
./install.sh

# 3. Build a Debian/Ubuntu/Kali .deb installer package
./build_deb.sh
sudo apt install ./dist/tcs-scientific-calculator_1.0.0_all.deb

# 4. Run unit tests
python3 -m unittest test_engine.py -v
```

## Folder Structure
```text
scientific-calculator-linux/
├── app.py                         # Tkinter GUI, Sprite.png header, Help view, minimize/drag
├── calculator_engine.py           # Pure Python port of oscZenoedited.js math engine
├── test_engine.py                 # Unit tests (unittest) for math, trig, logs & memory
├── run.sh                         # Launcher script (checks python3 & python3-tk)
├── install.sh                     # Installs app + desktop shortcut to ~/.local
├── build_deb.sh                   # Builds dist/tcs-scientific-calculator_1.0.0_all.deb
├── scientific-calculator.desktop  # Freedesktop .desktop menu entry
├── assets/
│   ├── Sprite.png                 # TCS header icon sprite sheet
│   └── app-icon.png               # 128x128 launcher icon
├── README.md                      # Markdown guide
└── DOWNLOAD_AND_GUIDE.txt         # Plain-text download, structure & improvement guide
```

## Future Improvements
1. **Wayland Native Titlebar/Focus Polish**: Detect `$XDG_SESSION_TYPE=wayland` and offer optional native window decorations if a Wayland compositor restricts `overrideredirect(True)`.
2. **Pre-built `.deb` & AppImage CI**: Build `.deb` and `.AppImage` artifacts automatically on GitHub Actions so Linux users can download a single installer without cloning.
3. **Keyboard Shortcut Option**: Add optional keybindings toggle and `Ctrl+C` clipboard copy.
4. **Calculation History & Dark Theme**: Add expandable expression tape and theme switcher.





## Platform Downloads & Release Assets

- **This Platform's Release Page**: [https://github.com/souvik-dey-28/scientific-calculator-linux/releases/tag/v1.0.1](https://github.com/souvik-dey-28/scientific-calculator-linux/releases/tag/v1.0.1)
- **`downloads` Branch**: [https://github.com/souvik-dey-28/scientific-calculator-linux/tree/downloads](https://github.com/souvik-dey-28/scientific-calculator-linux/tree/downloads)
- **All-Platforms Hub Releases**: [https://github.com/souvik-dey-28/TCS-Scientific-Calculator/releases](https://github.com/souvik-dey-28/TCS-Scientific-Calculator/releases)

| Download | File / Hosting | Link |
| :--- | :--- | :--- |
| Ubuntu / Kali Package (.DEB, 47 KB) | `tcs-scientific-calculator_1.0.1_all.deb` | [Download from Release](https://github.com/souvik-dey-28/scientific-calculator-linux/releases/download/v1.0.1/tcs-scientific-calculator_1.0.1_all.deb) · [From `downloads` branch](https://github.com/souvik-dey-28/scientific-calculator-linux/raw/downloads/packages/tcs-scientific-calculator_1.0.1_all.deb) |
| Linux Source Tarball (.TAR.GZ, 50 KB) | `tcs-scientific-calculator-1.0.1-linux.tar.gz` | [Download from Release](https://github.com/souvik-dey-28/scientific-calculator-linux/releases/download/v1.0.1/tcs-scientific-calculator-1.0.1-linux.tar.gz) · [From `downloads` branch](https://github.com/souvik-dey-28/scientific-calculator-linux/raw/downloads/packages/tcs-scientific-calculator-1.0.1-linux.tar.gz) |
