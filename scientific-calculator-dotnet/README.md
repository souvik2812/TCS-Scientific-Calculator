<!-- NAV_START -->
> **Navigation:** [🏠 Code (`main`)](https://github.com/souvik-dey-28/scientific-calculator-dotnet/tree/main) | [📥 `downloads` Branch](https://github.com/souvik-dey-28/scientific-calculator-dotnet/tree/downloads) | [📦 Release Assets](https://github.com/souvik-dey-28/TCS-Scientific-Calculator/releases/tag/v1.0.1) | [🌐 Live App](https://souvik-dey-28.github.io/tcs-scientific-calculator-desktop/) | [📖 `DOWNLOAD.md`](https://github.com/souvik-dey-28/scientific-calculator-dotnet/blob/main/DOWNLOAD.md) | [🚀 Unified Hub](https://github.com/souvik-dey-28/TCS-Scientific-Calculator)
>
> **Direct Platform Downloads:** [⬇️ Flagship Windows Setup (.EXE, 49.25 MB)](https://github.com/souvik-dey-28/TCS-Scientific-Calculator/releases/download/v1.0.1/TCS-Scientific-Calculator-Setup-1.0.1-win-x64.exe) · [⬇️ Flagship Windows MSI (.MSI, 48.46 MB)](https://github.com/souvik-dey-28/TCS-Scientific-Calculator/releases/download/v1.0.1/TCS-Scientific-Calculator-1.0.1-win-x64.msi) · [🌐 Open Live Online](https://souvik-dey-28.github.io/tcs-scientific-calculator-desktop/)
<!-- NAV_END -->

# Scientific Calculator (.NET 10 WPF — Windows PC)

A Windows desktop (.NET 10 WPF) port of the original TCS iON Scientific Calculator (`../ScientificCalculator`), packaged with a Setup `.exe`, Windows Installer `.msi`, and Portable `.exe`.

## Download & Install Guide
All ready-to-use Windows x64 binaries are already built in [`dist/`](./dist) (no separate .NET runtime download required):

1. **Setup Installer (`.exe`) — Recommended for most users**
   - File: `dist\ScientificCalculator-Setup-1.0.1-win-x64.exe`
   - Installs per-user, creates Start Menu & Desktop shortcuts, and registers clean Control Panel / Settings uninstall.
2. **Windows Installer (`.msi`)**
   - File: `dist\ScientificCalculator-1.0.1-win-x64.msi`
   - Installs to `%LocalAppData%\Programs\TCS Scientific Calculator` (no admin UAC prompt required; uninstalls via Control Panel).
3. **Portable Single-File (`.exe`)**
   - File: `dist\ScientificCalculator-Portable-1.0.1-win-x64.exe`
   - Double-click to run directly with zero installation.
4. **Local Download Page**
   - Open `dist\download.html` in any browser (or serve `dist\` on a static web server / GitHub Releases) for one-click downloads.

### Official Tools (If Rebuilding from Source)
- **.NET 10 SDK**: https://dotnet.microsoft.com/download
- **WiX Toolset v5**: `dotnet tool install --global wix` (https://wixtoolset.org/)

## Build, Test & Package Commands
```powershell
# Run engine unit tests (14 checks)
dotnet run --project Tests\EngineTests.csproj

# Run from source
dotnet run --project ScientificCalculator.csproj

# Rebuild Portable .exe, .msi, and Setup .exe into dist\
.\build-release.ps1
```

## Folder Structure
```text
scientific-calculator-dotnet/
├── ScientificCalculator.csproj     # .NET 10 WPF project config (embeds app.ico & Sprite.png)
├── App.xaml / App.xaml.cs          # WPF app startup & unhandled exception dialog
├── MainWindow.xaml / .cs           # Frameless draggable TCS UI, Help view, Deg/Rad, Memory
├── build-release.ps1               # End-to-end test, publish, MSI & Burn Setup builder
├── Assets/
│   ├── Sprite.png                  # TCS header button sprite sheet
│   └── app.ico                     # Multi-size Windows application icon
├── Engine/
│   └── CalculatorEngine.cs         # C# port of oscZenoedited.js math & precedence stack
├── installer/
│   ├── Package.wxs                 # WiX v5 MSI installer manifest
│   └── Bundle.wxs                  # WiX v5 Burn Setup (.exe) bootstrapper manifest
├── Tests/
│   ├── EngineTests.csproj          # Zero-dependency console test project
│   └── Program.cs                  # Automated math/memory/trig test cases
├── dist/
│   ├── download.html               # Browser download page for EXE / MSI
│   ├── ScientificCalculator-Setup-1.0.1-win-x64.exe
│   ├── ScientificCalculator-1.0.1-win-x64.msi
│   ├── ScientificCalculator-Portable-1.0.1-win-x64.exe
│   └── publish-win-x64/            # Published single-file build folder
├── README.md                       # Markdown guide
└── DOWNLOAD_AND_GUIDE.txt          # Plain-text download, structure & improvement guide
```

## Future Improvements
1. **Code Signing**: Sign `.exe` and `.msi` binaries with an Authenticode certificate to eliminate Windows SmartScreen warnings when downloaded from the web.
2. **Keyboard Input Toggle**: Add an optional toggle for physical keyboard number/operator entry while keeping TCS mouse-only mode as default.
3. **Calculation History & Clipboard**: Add a copy-result button (`Ctrl+C`) and scrollable calculation tape.
4. **ARM64 & GitHub Releases CI**: Add `win-arm64` target in `build-release.ps1` and a GitHub Actions workflow for public online downloads.





## Platform Downloads & Release Assets

- **This Platform's Release Page**: [https://github.com/souvik-dey-28/TCS-Scientific-Calculator/releases/tag/v1.0.1](https://github.com/souvik-dey-28/TCS-Scientific-Calculator/releases/tag/v1.0.1)
- **`downloads` Branch**: [https://github.com/souvik-dey-28/scientific-calculator-dotnet/tree/downloads](https://github.com/souvik-dey-28/scientific-calculator-dotnet/tree/downloads)
- **All-Platforms Hub Releases**: [https://github.com/souvik-dey-28/TCS-Scientific-Calculator/releases](https://github.com/souvik-dey-28/TCS-Scientific-Calculator/releases)

| Download | File / Hosting | Link |
| :--- | :--- | :--- |
| Live Online App | GitHub Pages | [Open Live App](https://souvik-dey-28.github.io/tcs-scientific-calculator-desktop/) |
| Flagship Windows Setup (.EXE, 49.25 MB) | `TCS-Scientific-Calculator-Setup-1.0.1-win-x64.exe` | [Download from Release](https://github.com/souvik-dey-28/TCS-Scientific-Calculator/releases/download/v1.0.1/TCS-Scientific-Calculator-Setup-1.0.1-win-x64.exe) |
| Flagship Windows MSI (.MSI, 48.46 MB) | `TCS-Scientific-Calculator-1.0.1-win-x64.msi` | [Download from Release](https://github.com/souvik-dey-28/TCS-Scientific-Calculator/releases/download/v1.0.1/TCS-Scientific-Calculator-1.0.1-win-x64.msi) |
