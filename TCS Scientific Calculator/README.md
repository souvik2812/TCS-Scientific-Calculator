<!-- NAV_START -->
> **Navigation:** [🏠 Code (`main`)](https://github.com/souvik-dey-28/tcs-scientific-calculator-desktop/tree/main) | [📥 `downloads` Branch](https://github.com/souvik-dey-28/tcs-scientific-calculator-desktop/tree/downloads) | [📦 Release Assets](https://github.com/souvik-dey-28/tcs-scientific-calculator-desktop/releases/tag/v1.0.1) | [🌐 Live App](https://souvik-dey-28.github.io/tcs-scientific-calculator-desktop/) | [📖 `DOWNLOAD.md`](https://github.com/souvik-dey-28/tcs-scientific-calculator-desktop/blob/main/DOWNLOAD.md) | [🚀 Unified Hub](https://github.com/souvik-dey-28/TCS-Scientific-Calculator)
>
> **Direct Platform Downloads:** [⬇️ Windows Setup Wizard (.EXE, 49.25 MB)](https://github.com/souvik-dey-28/tcs-scientific-calculator-desktop/releases/download/v1.0.1/TCS-Scientific-Calculator-Setup-1.0.1-win-x64.exe) · [⬇️ Windows MSI Installer (.MSI, 48.46 MB)](https://github.com/souvik-dey-28/tcs-scientific-calculator-desktop/releases/download/v1.0.1/TCS-Scientific-Calculator-1.0.1-win-x64.msi) · [⬇️ Windows Portable Always-on-Top (.EXE, 133.29 MB)](https://github.com/souvik-dey-28/tcs-scientific-calculator-desktop/releases/download/v1.0.1/TCS-Scientific-Calculator-Portable-1.0.1-win-x64.exe) · [⬇️ Local Download Page (.HTML)](https://github.com/souvik-dey-28/tcs-scientific-calculator-desktop/releases/download/v1.0.1/download.html) · [🌐 Open Live Online](https://souvik-dey-28.github.io/tcs-scientific-calculator-desktop/)
<!-- NAV_END -->

# TCS Scientific Calculator (Windows PC — .NET 10 WPF)

Unified Windows PC edition named **TCS Scientific Calculator**, with a clean 3-file `dist\` release (`Setup .EXE`, `Installer .MSI`, and `Portable .EXE`).

## Download & Install Guide
Open [`dist/download.html`](./dist/download.html) in any browser — it has **3 download files**:
1. **Setup (`.EXE`)**: `dist\TCS-Scientific-Calculator-Setup-1.0.1-win-x64.exe`
   - Opens the installer wizard with checkboxes for **Create Desktop shortcut** (ON by default), **Create Start Menu shortcut** (ON by default), and **Enable Always on Top mode** (OFF by default; no extra Pin/On Top button in UI).
2. **Installer (`.MSI`)**: `dist\TCS-Scientific-Calculator-1.0.1-win-x64.msi`
   - Direct Windows Installer wizard with the same shortcut & Always-on-Top checkboxes and clean Control Panel uninstall.
3. **Portable (`.EXE`)**: `dist\TCS-Scientific-Calculator-Portable-1.0.1-win-x64.exe`
   - Single-file executable with **Always on Top** enabled by default (clean TCS UI, no extra Pin/On Top button).

### Official Tools (If Rebuilding from Source)
- **.NET 10 SDK**: https://dotnet.microsoft.com/download
- **WiX Toolset v5**: `dotnet tool install --global wix` and `wix extension add -g WixToolset.UI.wixext/5.0.2`

## Build, Test & Package Commands
```powershell
dotnet run --project Tests\EngineTests.csproj
dotnet run --project TCSScientificCalculator.csproj
.\build-release.ps1
```

## Folder Structure
```text
TCS Scientific Calculator/
├── TCSScientificCalculator.csproj  # .NET 10 WPF project (Product="TCS Scientific Calculator")
├── App.xaml / App.xaml.cs          # App startup & unhandled exception dialog
├── MainWindow.xaml / .cs           # TCS UI + optional Always on Top / Pin control
├── build-release.ps1               # Builds the 3 clean dist\ binaries (Setup, MSI, Portable)
├── Assets/
│   ├── Sprite.png                  # TCS header icon sprite sheet
│   └── app.ico                     # Application icon
├── Engine/
│   └── CalculatorEngine.cs         # C# port of oscZenoedited.js math engine
├── installer/
│   ├── Package.wxs                 # WiX v5 MSI installer (shortcut & AlwaysOnTop conditions)
│   ├── OptionsUI.wxs               # Custom WiX setup wizard with 3 checkboxes
│   ├── Bundle.wxs                  # WiX v5 Burn Setup.exe wrapper
│   └── License.rtf                 # Installer info text
├── Tests/
│   ├── EngineTests.csproj          # Unit test runner
│   └── Program.cs                  # 15 engine math tests
├── dist/
│   ├── download.html               # 3-button download page
│   ├── TCS-Scientific-Calculator-Setup-1.0.1-win-x64.exe
│   ├── TCS-Scientific-Calculator-1.0.1-win-x64.msi
│   └── TCS-Scientific-Calculator-Portable-1.0.1-win-x64.exe
├── README.md                       # Markdown guide
└── DOWNLOAD_AND_GUIDE.txt          # Plain-text download, structure & improvement guide
```

## Future Improvements
1. Sign `.exe` and `.msi` packages with an Authenticode certificate for SmartScreen-free web downloads.
2. Add optional keyboard input toggle and calculation history drawer.
3. Host `dist/` via GitHub Releases with automated GitHub Actions builds.





## Platform Downloads & Release Assets

- **This Platform's Release Page**: [https://github.com/souvik-dey-28/tcs-scientific-calculator-desktop/releases/tag/v1.0.1](https://github.com/souvik-dey-28/tcs-scientific-calculator-desktop/releases/tag/v1.0.1)
- **`downloads` Branch**: [https://github.com/souvik-dey-28/tcs-scientific-calculator-desktop/tree/downloads](https://github.com/souvik-dey-28/tcs-scientific-calculator-desktop/tree/downloads)
- **All-Platforms Hub Releases**: [https://github.com/souvik-dey-28/TCS-Scientific-Calculator/releases](https://github.com/souvik-dey-28/TCS-Scientific-Calculator/releases)

| Download | File / Hosting | Link |
| :--- | :--- | :--- |
| Live Online App | GitHub Pages | [Open Live App](https://souvik-dey-28.github.io/tcs-scientific-calculator-desktop/) |
| Windows Setup Wizard (.EXE, 49.25 MB) | `TCS-Scientific-Calculator-Setup-1.0.1-win-x64.exe` | [Download from Release](https://github.com/souvik-dey-28/tcs-scientific-calculator-desktop/releases/download/v1.0.1/TCS-Scientific-Calculator-Setup-1.0.1-win-x64.exe) |
| Windows MSI Installer (.MSI, 48.46 MB) | `TCS-Scientific-Calculator-1.0.1-win-x64.msi` | [Download from Release](https://github.com/souvik-dey-28/tcs-scientific-calculator-desktop/releases/download/v1.0.1/TCS-Scientific-Calculator-1.0.1-win-x64.msi) |
| Windows Portable Always-on-Top (.EXE, 133.29 MB) | `TCS-Scientific-Calculator-Portable-1.0.1-win-x64.exe` | [Download from Release](https://github.com/souvik-dey-28/tcs-scientific-calculator-desktop/releases/download/v1.0.1/TCS-Scientific-Calculator-Portable-1.0.1-win-x64.exe) |
| Local Download Page (.HTML) | `download.html` | [Download from Release](https://github.com/souvik-dey-28/tcs-scientific-calculator-desktop/releases/download/v1.0.1/download.html) |
