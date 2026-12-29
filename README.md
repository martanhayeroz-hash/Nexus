# Nexus 0.0.1

A simple Android device-information app with Persian/English labels and a manual light/dark theme switch.

## Build APK automatically with GitHub
1. Create a GitHub repository named `Nexus`.
2. Upload the **contents** of this folder (not the ZIP file itself).
3. Open the repository's **Actions** tab.
4. Select **Build Nexus APK** and press **Run workflow** (or wait for the push build).
5. Open the completed workflow run, scroll to **Artifacts**, and download `Nexus-debug-apk`.
6. Extract the downloaded artifact ZIP; install `app-debug.apk` on your Android device.

Minimum Android version: Android 8.0 (API 26). The app uses only information exposed by Android APIs; unavailable hardware details are not invented.
