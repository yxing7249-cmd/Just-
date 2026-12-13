# Pixel 11 Pro Spoofer

An LSPosed/Xposed module for Android 9+ that changes selected Android build identity fields to a clearly synthetic Pixel 11 Pro-style profile.

> This is a software identity spoof only. It does not turn the device into Pixel hardware or grant Play Integrity/device certification. The fingerprint is synthetic and must not be treated as an official Google fingerprint.

## Target device
- Skyworth Android TV, Android 9
- Amlogic T963, `armeabi-v7a`
- LSPosed 2.2.1 (legacy Xposed API compatibility)

## Build
Open this repository in Android Studio, or run the GitHub Actions workflow **Build APK**. The workflow builds a debug APK and uploads it as an artifact.

## Install
1. Install the APK.
2. Enable the module in LSPosed.
3. Select the applications to which it should apply. To approximate global coverage, select all app processes and Android System Framework where supported.
4. Reboot.

LSPosed scope selection is controlled by the manager; the module cannot silently force itself into every process. Do not spoof system-critical processes if the TV becomes unstable.

## Restore
Disable the module in LSPosed and reboot.
