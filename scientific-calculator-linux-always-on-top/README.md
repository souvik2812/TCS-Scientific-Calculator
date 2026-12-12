<!-- NAV_START -->
> **Navigation:** [🏠 Code (`main`)](https://github.com/souvik-dey-28/scientific-calculator-linux-always-on-top/tree/main) | [📥 `downloads` Branch](https://github.com/souvik-dey-28/scientific-calculator-linux-always-on-top/tree/downloads) | [📦 Release Assets](https://github.com/souvik-dey-28/scientific-calculator-linux-always-on-top/releases/tag/v1.0.1) | [🌐 All-Platforms Download Center](https://souvik-dey-28.github.io/TCS-Scientific-Calculator/) | [📖 `DOWNLOAD.md`](https://github.com/souvik-dey-28/scientific-calculator-linux-always-on-top/blob/main/DOWNLOAD.md) | [🚀 Unified Hub](https://github.com/souvik-dey-28/TCS-Scientific-Calculator)
>
> **Direct Platform Downloads:** [⬇️ Ubuntu / Kali Always-on-Top (.DEB, 47 KB)](https://github.com/souvik-dey-28/scientific-calculator-linux-always-on-top/releases/download/v1.0.1/tcs-scientific-calculator-always-on-top_1.0.1_all.deb) · [⬇️ Linux Source Tarball (.TAR.GZ, 50 KB)](https://github.com/souvik-dey-28/scientific-calculator-linux-always-on-top/releases/download/v1.0.1/tcs-scientific-calculator-always-on-top-1.0.1-linux.tar.gz)
<!-- NAV_END -->

# Scientific Calculator — Always on Top (Ubuntu & Kali Linux)

A dedicated **Always on Top** copy of the Ubuntu / Kali Linux Python 3 + Tkinter TCS iON Scientific Calculator (`../scientific-calculator-linux`), featuring a header **● On Top / ○ Pin** toggle (`-topmost`, enabled by default).

## Download & Prerequisites (Ubuntu / Kali)
Install Python 3, Tkinter, and Pillow from `apt`:
```bash
sudo apt update
sudo apt install -y python3 python3-tk python3-pil python3-pil.imagetk
```
- **Python Official Downloads**: https://www.python.org/downloads/

## How to Run, Install & Package (`.deb`)
```bash
cd scientific-calculator-linux-always-on-top
chmod +x run.sh install.sh build_deb.sh

# 1. Run directly (starts pinned Always on Top)
./run.sh

# 2. Install side-by-side to user app menu (~/.local/share/applications)
./install.sh

# 3. Build a .deb package for Ubuntu / Kali
./build_deb.sh
sudo apt install ./dist/tcs-scientific-calculator-always-on-top_1.0.1_all.deb

# 4. Run unit tests
python3 -m unittest test_engine.py -v
```

## Folder Structure
```text
scientific-calculator-linux-always-on-top/
├── app.py                                       # Tkinter GUI with -topmost Pin toggle
├── calculator_engine.py                         # Pure Python port of oscZenoedited.js
├── test_engine.py                               # Unit tests (unittest)
├── run.sh                                       # Launcher script
├── install.sh                                   # Side-by-side ~/.local installer
├── build_deb.sh                                 # Builds .deb package (v1.0.1)
├── scientific-calculator-always-on-top.desktop  # Freedesktop .desktop entry
├── assets/
│   ├── Sprite.png                               # TCS header icon sprite sheet
│   └── app-icon.png                             # 128x128 launcher icon
├── README.md                                    # Markdown guide
└── DOWNLOAD_AND_GUIDE.txt                       # Plain-text download, structure & improvement guide
```

## Future Improvements
1. **Wayland Topmost Compatibility**: Support compositor hints / GTK4 layer-shell or XWayland guidance for strict Wayland desktops (e.g., GNOME Wayland) where `-topmost` may behave differently than X11.
2. **Persist Pin & Window Coordinates**: Save pin state and window `(x, y)` position to `~/.config/tcs-scientific-calculator-aot/config.json`.
3. **Window Opacity Control & Prebuilt `.deb` Releases**: Add transparency slider and GitHub Actions `.deb`/`.AppImage` release downloads.





## Platform Downloads & Release Assets

- **This Platform's Release Page**: [https://github.com/souvik-dey-28/scientific-calculator-linux-always-on-top/releases/tag/v1.0.1](https://github.com/souvik-dey-28/scientific-calculator-linux-always-on-top/releases/tag/v1.0.1)
- **`downloads` Branch**: [https://github.com/souvik-dey-28/scientific-calculator-linux-always-on-top/tree/downloads](https://github.com/souvik-dey-28/scientific-calculator-linux-always-on-top/tree/downloads)
- **All-Platforms Hub Releases**: [https://github.com/souvik-dey-28/TCS-Scientific-Calculator/releases](https://github.com/souvik-dey-28/TCS-Scientific-Calculator/releases)

| Download | File / Hosting | Link |
| :--- | :--- | :--- |
| Ubuntu / Kali Always-on-Top (.DEB, 47 KB) | `tcs-scientific-calculator-always-on-top_1.0.1_all.deb` | [Download from Release](https://github.com/souvik-dey-28/scientific-calculator-linux-always-on-top/releases/download/v1.0.1/tcs-scientific-calculator-always-on-top_1.0.1_all.deb) · [From `downloads` branch](https://github.com/souvik-dey-28/scientific-calculator-linux-always-on-top/raw/downloads/packages/tcs-scientific-calculator-always-on-top_1.0.1_all.deb) |
| Linux Source Tarball (.TAR.GZ, 50 KB) | `tcs-scientific-calculator-always-on-top-1.0.1-linux.tar.gz` | [Download from Release](https://github.com/souvik-dey-28/scientific-calculator-linux-always-on-top/releases/download/v1.0.1/tcs-scientific-calculator-always-on-top-1.0.1-linux.tar.gz) · [From `downloads` branch](https://github.com/souvik-dey-28/scientific-calculator-linux-always-on-top/raw/downloads/packages/tcs-scientific-calculator-always-on-top-1.0.1-linux.tar.gz) |
