# Mobile App Permission Analyzer

A native Android security auditing application built with **Kotlin** and **MVVM** that evaluates installed applications and standalone APK files based on requested permissions, assigning clear security risk tiers and grades from **A+** to **F**.

> Awarded **Best Graduation Project** at the College of Information Technology, University of Babylon (2026).

---

## Download & Install (Android)

Download the latest signed APK directly from the Releases page:

**[Download Latest APK (GitHub Releases)](https://github.com/muntezr/mobile-app-permission-analyzer/releases/latest)**

### Installation Steps
1. Open the link above on your Android phone.
2. Download `app-release.apk` from the **Assets** section.
3. Tap the downloaded file to install.

### Note for Users
Because this application is installed directly via GitHub (outside Google Play Store):
- Android will prompt you once to enable **Install unknown apps** for your browser or file manager.
- **Google Play Protect** may display a standard notice indicating the app is from an outside source; select **More details → Install anyway** to continue installation.
- Keep downloading updates from this repository's official **Releases** tab to preserve update compatibility.

---

## Key Features
- **Installed Apps Audit:** Scans apps installed on the device via Android's `PackageManager` API.
- **External APK Inspection:** Analyzes standalone APK files prior to installation.
- **Permission Classification & Risk Engine:** Categorizes permissions and computes security risk tiers with **A+ to F** letter grades.
- **App & Signature Metadata:** Displays structured app, APK, and signature details.
- **Clean Architecture:** Separates UI, state, and analysis logic using MVVM, `LiveData`, and Kotlin Coroutines.

---

## Tech Stack
- **Language:** Kotlin (100%)
- **Architecture:** MVVM (Model–View–ViewModel)
- **Concurrency & State:** Kotlin Coroutines, `LiveData`
- **Core Android API:** `PackageManager`

---

## High-Level Project Structure
```text
app/src/main/java/com/example/permissionanalyzer/
├── MainActivity.kt          # Main entry point
├── adapter/                 # RecyclerView adapters for apps and APK permissions
├── apk/                     # Standalone APK parsing and analysis results
├── model/                   # Data models (AppInfo, ApkInfo, SignatureInfo)
├── risk/                    # Permission classifier, risk analyzer, and evaluator
└── ui/                      # Feature UI fragments (e.g., APK analysis screen)
```

---

## Build from Source
1. Clone this repository:
   ```bash
   git clone [https://github.com/muntezr/mobile-app-permission-analyzer.git](https://github.com/muntezr/mobile-app-permission-analyzer.git)
   ```
2. Open the project folder in **Android Studio** and allow Gradle to sync.
3. Build and run on an Android emulator or physical device.

---

## Author
**Muntadher Al-Sultani**
- GitHub: [@muntezr](https://github.com/muntezr)
