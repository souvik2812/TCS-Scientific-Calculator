<!-- NAV_START -->
> **Navigation:** [🏠 Code (`main`)](https://github.com/souvik-dey-28/scientific-calculator-android/tree/main) | [📥 `downloads` Branch](https://github.com/souvik-dey-28/scientific-calculator-android/tree/downloads) | [📦 Release Assets](https://github.com/souvik-dey-28/scientific-calculator-android/releases/tag/v1.0.1) | [🌐 All-Platforms Download Center](https://souvik-dey-28.github.io/TCS-Scientific-Calculator/) | [📖 `DOWNLOAD.md`](https://github.com/souvik-dey-28/scientific-calculator-android/blob/main/DOWNLOAD.md) | [🚀 Unified Hub](https://github.com/souvik-dey-28/TCS-Scientific-Calculator)
>
> **Direct Platform Downloads:** [⬇️ Android App Installer (.APK, 5.47 MB)](https://github.com/souvik-dey-28/scientific-calculator-android/releases/download/v1.0.1/TCS-Scientific-Calculator-v1.0.1-android.apk)
<!-- NAV_END -->

# Scientific Calculator — Android Studio Project (`onlineassetment`)

Android (Kotlin, `minSdk 21` / `targetSdk 34` / `compileSdk 35`) port of the TCS iON Scientific Calculator, with a ready-to-install debug `.apk`.

## Download & Install Guide
- **Built Android APK (Ready to Install on Android Phone / Emulator)**:
  - File: `Scientific-Caculator\app\build\outputs\apk\debug\app-debug.apk` (~5.47 MB)
  - Install via USB/ADB:
    ```bash
    adb install Scientific-Caculator\app\build\outputs\apk\debug\app-debug.apk
    ```
  - Or copy `app-debug.apk` to an Android device and tap it to install (enable "Install unknown apps" if prompted).

### Official Tools (If Building from Source)
- **Android Studio & Android SDK**: https://developer.android.com/studio
- **Java JDK 17+**: https://adoptium.net/

### Build from Command Line (Gradle)
```powershell
cd Scientific-Caculator
.\gradlew.bat assembleDebug
```

## Folder Structure
```text
onlineassetment/
├── Scientific-Caculator/
│   ├── build.gradle / settings.gradle / gradlew.bat
│   ├── app/
│   │   ├── build.gradle                                      # Android SDK 35, minSdk 21, targetSdk 34
│   │   ├── build/outputs/apk/debug/app-debug.apk             # Ready-to-install Android APK
│   │   └── src/main/
│   │       ├── AndroidManifest.xml
│   │       ├── java/com/scientific/calculator/
│   │       │   ├── MainActivity.kt                           # Android UI activity
│   │       │   └── CalculatorEngine.kt                       # Kotlin math engine
│   │       ├── res/                                          # XML layouts, drawables, values
│   │       └── assets/                                       # Original Calculator.html/CSS/JS copy
│   └── scientific-calculator-javafx/                         # Nested JavaFX reference copy
├── README.md                                                 # Markdown guide
└── DOWNLOAD_AND_GUIDE.txt                                    # Plain-text download, structure & improvement guide
```

## Future Improvements
1. **Signed Release APK / AAB**: Configure `signingConfigs` in `app/build.gradle` and run `assembleRelease` / `bundleRelease` for Google Play or direct release distribution.
2. **Tablet & Landscape Layout**: Add `layout-land/activity_main.xml` so buttons scale cleanly on tablets and rotated phones.
3. **Remove Duplicate Nested Folder**: Clean up or consolidate the nested `Scientific-Caculator/scientific-calculator-javafx/` directory if no longer needed.
4. **Unit & UI Tests**: Expand `app/src/test` and Espresso tests for all scientific functions.





## Platform Downloads & Release Assets

- **This Platform's Release Page**: [https://github.com/souvik-dey-28/scientific-calculator-android/releases/tag/v1.0.1](https://github.com/souvik-dey-28/scientific-calculator-android/releases/tag/v1.0.1)
- **`downloads` Branch**: [https://github.com/souvik-dey-28/scientific-calculator-android/tree/downloads](https://github.com/souvik-dey-28/scientific-calculator-android/tree/downloads)
- **All-Platforms Hub Releases**: [https://github.com/souvik-dey-28/TCS-Scientific-Calculator/releases](https://github.com/souvik-dey-28/TCS-Scientific-Calculator/releases)

| Download | File / Hosting | Link |
| :--- | :--- | :--- |
| Android App Installer (.APK, 5.47 MB) | `TCS-Scientific-Calculator-v1.0.1-android.apk` | [Download from Release](https://github.com/souvik-dey-28/scientific-calculator-android/releases/download/v1.0.1/TCS-Scientific-Calculator-v1.0.1-android.apk) · [From `downloads` branch](https://github.com/souvik-dey-28/scientific-calculator-android/raw/downloads/packages/TCS-Scientific-Calculator-v1.0.1-android.apk) |
