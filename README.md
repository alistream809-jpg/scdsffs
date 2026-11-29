# iOS 26 Animations

An iOS 26–inspired animation customization app for Android (built for Samsung Galaxy A15, One UI).
Kotlin · Jetpack Compose (Material 3) · MVVM · DataStore · Coroutines. No root, no custom launcher.

## What is real, and what is not

**A. Works inside this app**
- 10 opening and 7 closing styles, each with its own saved configuration (duration, speed, start/end scale, opacity, blur, spring stiffness/damping, easing, delay).
- The app's own screen transitions use the active profile's styles. The previews use the same engine.
- Blur engine with presets, fade/start/end/speed, reset, real-time preview.
- Gesture previews (swipe, back, home) with velocity, sensitivity and spring settings.
- Profiles: create, rename, duplicate, delete, reset, export/import (JSON). Full-config export/import.
- Performance mode and animation quality cap blur radius; Battery Saver disables blur and the overlay.
- Languages: English (default), Türkçe, Azərbaycanca. Light/dark/system theme.

**B. Affects other apps (genuine, non-root mechanisms)**
- **Global animation speed**: writes Android's window/transition/animator scale (same as Developer options). Requires a one-time grant from a PC:
  `adb shell pm grant com.ios26.animations android.permission.WRITE_SECURE_SETTINGS`
  The app asks for confirmation before applying and can restore 1x.
- **Transition blur**: an optional AccessibilityService listens only to "window state changed" events (`canRetrieveWindowContent=false`) and draws a short window-blur pulse (Android 12+, `FLAG_BLUR_BEHIND`) over app switches. It never reads screen content. Enabled by the user only. No SYSTEM_ALERT_WINDOW needed.

**C. Not possible without root / OEM access (not offered)**
- Replacing One UI's per-app launch/close animations, the Samsung launcher's animations, or system navigation gestures.

## Build
GitHub Actions (`.github/workflows/build-apk.yml`): push to `main`, pull request, or run manually → artifact **ios26-animations-debug-apk**.
The workflow generates the Gradle wrapper and runs `./gradlew assembleDebug`. Pushing a tag like `v1.0.0` also attaches the APK to a GitHub Release.

Local: open in Android Studio (JDK 17) or run `gradle wrapper --gradle-version 8.9` then `./gradlew assembleDebug`.
APK: `app/build/outputs/apk/debug/app-debug.apk` (debug-signed, installable).

minSdk 26, target/compile SDK 35. Blur features need Android 12+ (A15 ships with Android 14).
