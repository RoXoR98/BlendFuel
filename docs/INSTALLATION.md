# Installation Guide

## Option 1: Install the Prebuilt APK (Android 8.0+)

1. Download `BlendFuel-v2.0.apk` from the private `downloads` branch of `RoXoR98/BlendFuel` (sign in to GitHub as `RoXoR98`).
2. Tap the downloaded APK on your Android device.
3. If prompted, enable **Install unknown apps** for your browser or file manager.
4. Confirm installation.

> **Status:** Debug-signed (`CN=Android Debug`). Not signed with a production release keystore. Physical device installation is **NOT VERIFIED** from this build host.

## Option 2: Build from Source

### Prerequisites
- JDK 17 or 21
- Android SDK with `platforms;android-35` and `build-tools;35.0.0`
- Gradle 8.8+

### Build
```bash
bash scripts/build.sh
```
The compiled debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.
