# Task 1 — Android Calculator (Kotlin + Compose)

This folder contains a functional Android calculator app implemented with **clean architecture** (domain/data/presentation) using **Kotlin + Jetpack Compose**, plus **app icon** and **splash screen** support.

## What’s inside

- `app/` — Android application module
  - `src/main/java/.../domain` — pure calculator logic (no Android dependencies)
  - `src/main/java/.../presentation` — ViewModel + Compose UI
  - `src/main/res` — themes + splash + vector launcher icon

## Requirements

- **Android Studio** (recommended: latest stable)
- **Android SDK** installed via Android Studio
- JDK 17 (Android Studio bundles one; if you run from terminal, ensure Gradle uses JDK 17)

## How to run (recommended)

1. Open **Android Studio**.
2. Select **Open** and choose this folder: `C:\MOBILE\calculator`
3. Wait for Gradle sync.
4. Select a device:
   - Android Emulator, or
   - a physical device with USB debugging enabled
5. Press **Run** (green triangle).

## Production build (APK)

In Android Studio:

- **Build** → **Generate App Bundle / APK** → **APK** → **Release**

If you want to build from terminal, make sure Gradle runs on **JDK 17**, then:

```bash
.\gradlew.bat :app:assembleRelease
```

## If Gradle sync fails (fallback: “generate then copy”)

If your environment can’t sync this project as-is, do this:

1. In Android Studio: **New Project** → **Empty Activity (Jetpack Compose)**.
2. Use:
   - **Name**: `Task1Calculator`
   - **Package**: `com.example.task1calculator`
   - **Minimum SDK**: 24 (or higher)
3. After the project is created, close Android Studio.
4. Copy these folders/files from `C:\MOBILE\calculator\app\src\main\` into your generated project’s `app\src\main\` (replace when asked):
   - `AndroidManifest.xml`
   - `java\com\example\task1calculator\...`
   - `res\...`
5. Re-open Android Studio and press **Run**.

## Notes for acceptance criteria

- **Base calculator logic implemented**: `domain/CalculatorEngine.kt`
- **Responsive UI**: uses Compose layout that scales to different sizes
- **Error handling**: division by zero and invalid states handled gracefully
- **Splash screen**: `res/values/themes.xml` + `res/drawable/splash_background.xml`
- **App icon**: vector launcher icon in `res/mipmap-anydpi-v26/`
- **Platform API usage (Step 2)**: haptics on tap + long-press delete to clear
- **Fetching (Step 3)**:
  - Theme is persisted locally (DataStore) and will **sync to Firebase Firestore when Firebase is configured**
  - Push notifications supported via **Firebase Cloud Messaging** when Firebase is configured
- **Pass Key (Step 4)**: 4-digit passcode stored via `EncryptedSharedPreferences` + biometric unlock/reset

## Firebase setup (for Step 3)

This project is wired for Firebase, but it will only actually sync / receive pushes after you add Firebase config:

- Add `google-services.json` to `app/` (same level as `app/build.gradle.kts`)
- Ensure your Firebase project has **Firestore** enabled and **FCM** enabled

