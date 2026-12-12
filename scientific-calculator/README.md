<!-- NAV_START -->
> **Navigation:** [🏠 Code (`main`)](https://github.com/souvik-dey-28/tcs-scientific-calculator-angular/tree/main) | [📥 `downloads` Branch](https://github.com/souvik-dey-28/tcs-scientific-calculator-angular/tree/downloads) | [📦 Release Assets](https://github.com/souvik-dey-28/tcs-scientific-calculator-angular/releases/tag/v1.0.1) | [🌐 Live App](https://souvik-dey-28.github.io/tcs-scientific-calculator-angular/) | [📖 `DOWNLOAD.md`](https://github.com/souvik-dey-28/tcs-scientific-calculator-angular/blob/main/DOWNLOAD.md) | [🚀 Unified Hub](https://github.com/souvik-dey-28/TCS-Scientific-Calculator)
>
> **Direct Platform Downloads:** [⬇️ Angular Production Build (.ZIP, 110 KB)](https://github.com/souvik-dey-28/tcs-scientific-calculator-angular/releases/download/v1.0.1/tcs-scientific-calculator-angular-web-1.0.1.zip) · [🌐 Open Live Online](https://souvik-dey-28.github.io/tcs-scientific-calculator-angular/)
<!-- NAV_END -->

# Scientific Calculator (Angular)

An Angular 21 web application port of the original TCS iON Scientific Calculator (`../ScientificCalculator`).

## Download & Prerequisites
- **Node.js (>= 24.0.0 LTS recommended)**: https://nodejs.org/
- **Angular CLI** (installed automatically via `npm install`): https://angular.dev/

Verify installation:
```bash
node -v
npm -v
```

## How to Run & Build
1. Install dependencies:
   ```bash
   npm install
   ```
2. Start development server:
   ```bash
   npm start
   ```
   Open `http://localhost:4200/` in your browser.
3. Build production bundle (outputs to `dist/scientific-calculator/`):
   ```bash
   npm run build
   ```
   The static files in `dist/scientific-calculator/browser/` can be deployed to any static web host (GitHub Pages, Netlify, Vercel, Nginx, Apache).

## Folder Structure
```text
scientific-calculator/
├── src/
│   ├── app/
│   │   ├── calculator/
│   │   │   ├── calculator.component.html   # TCS calculator keypad & Help view markup
│   │   │   ├── calculator.component.css    # TCS layout, colors, and sprite rules
│   │   │   └── calculator.component.ts     # Angular port of oscZenoedited.js engine
│   │   ├── app.component.*                 # Root shell component
│   │   └── app.config.ts                   # Angular app configuration
│   ├── assets/images/Sprite.png            # Header button sprite sheet
│   ├── index.html                          # Entry HTML page
│   ├── main.ts                             # Angular bootstrap entry
│   └── styles.css                          # Global styles
├── dist/                                   # Built production output
├── public/favicon.ico                      # App favicon
├── angular.json                            # Angular CLI workspace config
├── package.json                            # Scripts and dependencies (Angular 21)
├── tsconfig*.json                          # TypeScript configuration
├── README.md                               # Markdown guide
└── DOWNLOAD_AND_GUIDE.txt                  # Plain-text download, structure & improvement guide
```

## Future Improvements
1. Extract calculation logic out of `calculator.component.ts` into a dedicated injectable `CalculatorEngineService` with unit tests (`*.spec.ts`).
2. Add PWA (`@angular/pwa`) support so users can install it directly from Chrome/Edge as an offline desktop web app.
3. Add keyboard shortcut binding toggle, calculation history drawer, and copy-to-clipboard button.
4. Clean up stale `*.log` files (`build*.log`, `error.log`) in the root directory.





## Platform Downloads & Release Assets

- **This Platform's Release Page**: [https://github.com/souvik-dey-28/tcs-scientific-calculator-angular/releases/tag/v1.0.1](https://github.com/souvik-dey-28/tcs-scientific-calculator-angular/releases/tag/v1.0.1)
- **`downloads` Branch**: [https://github.com/souvik-dey-28/tcs-scientific-calculator-angular/tree/downloads](https://github.com/souvik-dey-28/tcs-scientific-calculator-angular/tree/downloads)
- **All-Platforms Hub Releases**: [https://github.com/souvik-dey-28/TCS-Scientific-Calculator/releases](https://github.com/souvik-dey-28/TCS-Scientific-Calculator/releases)

| Download | File / Hosting | Link |
| :--- | :--- | :--- |
| Live Online App | GitHub Pages | [Open Live App](https://souvik-dey-28.github.io/tcs-scientific-calculator-angular/) |
| Angular Production Build (.ZIP, 110 KB) | `tcs-scientific-calculator-angular-web-1.0.1.zip` | [Download from Release](https://github.com/souvik-dey-28/tcs-scientific-calculator-angular/releases/download/v1.0.1/tcs-scientific-calculator-angular-web-1.0.1.zip) · [From `downloads` branch](https://github.com/souvik-dey-28/tcs-scientific-calculator-angular/raw/downloads/packages/tcs-scientific-calculator-angular-web-1.0.1.zip) |
