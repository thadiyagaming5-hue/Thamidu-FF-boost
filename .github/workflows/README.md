# THAMIDU FF BOOSTER

A lightweight Android device-status dashboard and Free Fire launcher with an RGB gaming theme.

## Features
- Launches Free Fire or Free Fire MAX if installed (uses the official installed app).
- Displays Android-reported available/total RAM.
- Displays available/total internal storage.
- Displays battery percentage and battery temperature when reported by the device.
- Shows whether Wi-Fi/mobile data is connected (not a ping/latency test).
- Shortcuts to Android app-management and battery settings.
- No root, no game-file modification, no ads, no account access, and no network transmission.

## Important limitations
Android does not let a normal third-party app force-stop other apps, guarantee extra FPS, overclock the CPU/GPU, alter Free Fire graphics files, or guarantee lower ping. This app does not claim to do those things. Use the phone's built-in game/performance mode when available and keep the device cool with normal safe use.

## Build an APK
1. Install Android Studio (current stable) and its Android SDK Platform 35 / Build Tools.
2. Open this folder in Android Studio.
3. Allow Gradle sync to finish.
4. Select **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
5. Android Studio creates the debug APK under `app/build/outputs/apk/debug/`.

The project uses Android Gradle Plugin 8.7.3 and Java. `minSdk` is 23 (Android 6.0+), `targetSdk` is 35.
