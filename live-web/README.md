<!-- NAV_START -->
> **Navigation:** [🏠 Code (`main`)](https://github.com/souvik-dey-28/tcs-scientific-calculator-web/tree/main) | [📥 `downloads` Branch](https://github.com/souvik-dey-28/tcs-scientific-calculator-web/tree/downloads) | [📦 Release Assets](https://github.com/souvik-dey-28/tcs-scientific-calculator-web/releases/tag/v1.0.1) | [🌐 Live App](https://souvik-dey-28.github.io/tcs-scientific-calculator-web/) | [📖 `DOWNLOAD.md`](https://github.com/souvik-dey-28/tcs-scientific-calculator-web/blob/main/DOWNLOAD.md) | [🚀 Unified Hub](https://github.com/souvik-dey-28/TCS-Scientific-Calculator)
>
> **Direct Platform Downloads:** [⬇️ Offline Web Bundle (.ZIP, 76 KB)](https://github.com/souvik-dey-28/tcs-scientific-calculator-web/releases/download/v1.0.1/tcs-scientific-calculator-web-1.0.1.zip) · [🌐 Open Live Online](https://souvik-dey-28.github.io/tcs-scientific-calculator-web/)
<!-- NAV_END -->

# TCS iON Scientific Calculator — Clean Live Copy & Static Site Downloader Guide

An exact, uncorrupted copy of the public client-side code downloaded directly from:
`https://www.tcsion.com/OnlineAssessment/ScientificCalculator/Calculator.html`

> **Important:** Unlike auto-formatted copies where `<!--` inside `<script>` became `< !--`, `Calculator.html` here keeps the exact original bytes (`12,614` bytes), so **Help (`?`), Back, Minimize (`_`), Maximize (`+`), and all math functions work properly**.
> *(Only the outer portal close button `×` calls `$('#loadCalc').hide()`, which targets an element on the parent TCS iON exam frame and has no target when opened standalone.)*

## Run Locally
- Open [Calculator.html](./Calculator.html) directly in Chrome, Edge, or Firefox, **or**
- Serve over HTTP in PowerShell / Python:
  ```powershell
  python -m http.server 8080
  ```
  Then open `http://localhost:8080/Calculator.html`.

## Folder Structure
```text
tcsion-scientific-calculator-live/
├── Calculator.html          # Exact live HTML page (Help, Minimize/Maximize, Keypad UI)
├── css/
│   └── calclayout.css       # Layout, button states, colors, and sprite rules
├── images/
│   └── Sprite.png           # Toolbar icons sprite sheet
├── js/
│   ├── jquery-1.8.0.min.js  # jQuery 1.8.0 library
│   ├── jquery-ui.min.js     # jQuery UI library
│   └── oscZenoedited.js     # Calculator math engine and button handlers
├── download-website.ps1     # Reusable PowerShell downloader for public static pages
├── README.md                # This guide
└── DOWNLOAD_AND_GUIDE.txt   # Plain-text step-by-step guide
```

## How to Download Public Frontend Website Code (For Any Static Page)

### Method 1 — Browser Built-in Save (Easiest)
1. Open the website in Chrome or Edge.
2. Press `Ctrl + S`, set **Save as type** to **`Webpage, Complete`**, and save.
3. This creates an `.html` file plus a `*_files` folder with its CSS, JS, and images.

### Method 2 — Browser DevTools (Best for Single-Page Apps / Clean Assets)
1. Open the site and press `F12` → **Network** tab (check **Disable cache**), then reload (`Ctrl + R`).
2. Inspect loaded **Doc**, **CSS**, **JS**, **Img**, and **Font** requests, or open **Sources** → **Page** tab to view the exact folder hierarchy (`css/`, `js/`, `images/`).
3. Right-click files to copy URLs or **Save as...**.

### Method 3 — Reusable PowerShell Script Included Here
Run the included [download-website.ps1](./download-website.ps1) on any public URL:
```powershell
.\download-website.ps1 -Url "https://example.com/page.html" -OutDir "F:\my-site-copy"
```
Add `-IncludeExternal` if the page loads styles/scripts from external CDNs you also want mirrored.
*(Note: Do NOT use IDE HTML auto-formatters blindly on legacy pages containing `<!--` inside `<script>` tags, or `< !--` will cause a JavaScript `SyntaxError`.)*

### Method 4 — Command-Line Tools (`curl.exe` / GNU `wget`)
- On Windows PowerShell, `wget` is only an alias for `Invoke-WebRequest` (not GNU `wget`). Use `curl.exe` for individual files:
  ```powershell
  curl.exe -L "https://www.tcsion.com/OnlineAssessment/ScientificCalculator/Calculator.html" -o Calculator.html
  ```
- On Linux / Ubuntu / Kali / WSL with **GNU `wget`** installed:
  ```bash
  wget --mirror --convert-links --adjust-extension --page-requisites --no-parent "https://example.com/folder/page.html"
  ```

## What This Can and Cannot Copy
- **Can copy**: Public client-side files sent to your browser — HTML, CSS, JavaScript, images, fonts, SVG, and static JSON.
- **Cannot copy**: Server-side backend source code (`.NET`, Java, PHP, Python, Node APIs), databases, private endpoints behind authentication/login, dynamically rendered API responses without a server, or sites gated by CAPTCHA / anti-bot rules. Always respect site Terms of Service and copyright.





## Platform Downloads & Release Assets

- **This Platform's Release Page**: [https://github.com/souvik-dey-28/tcs-scientific-calculator-web/releases/tag/v1.0.1](https://github.com/souvik-dey-28/tcs-scientific-calculator-web/releases/tag/v1.0.1)
- **`downloads` Branch**: [https://github.com/souvik-dey-28/tcs-scientific-calculator-web/tree/downloads](https://github.com/souvik-dey-28/tcs-scientific-calculator-web/tree/downloads)
- **All-Platforms Hub Releases**: [https://github.com/souvik-dey-28/TCS-Scientific-Calculator/releases](https://github.com/souvik-dey-28/TCS-Scientific-Calculator/releases)

| Download | File / Hosting | Link |
| :--- | :--- | :--- |
| Live Online App | GitHub Pages | [Open Live App](https://souvik-dey-28.github.io/tcs-scientific-calculator-web/) |
| Offline Web Bundle (.ZIP, 76 KB) | `tcs-scientific-calculator-web-1.0.1.zip` | [Download from Release](https://github.com/souvik-dey-28/tcs-scientific-calculator-web/releases/download/v1.0.1/tcs-scientific-calculator-web-1.0.1.zip) · [From `downloads` branch](https://github.com/souvik-dey-28/tcs-scientific-calculator-web/raw/downloads/packages/tcs-scientific-calculator-web-1.0.1.zip) |
