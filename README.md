# CropGuard AI (Android)

Jetpack Compose app. Build and run from this directory.

## Build

```bash
./gradlew :app:assembleDebug
```

APK: `app/build/outputs/apk/debug/app-debug.apk`

## Unit tests

```bash
./gradlew :app:testDebugUnitTest
```

## Install on device or emulator

`installDebug` needs **at least one** target in `adb devices` (start an AVD or connect USB debugging).

```bash
export PATH="$HOME/Library/Android/sdk/platform-tools:$PATH"
adb devices
./gradlew :app:installDebug
adb shell am start -n com.cropguard.ai/com.cropguard.ai.presentation.MainActivity
```

If `adb` is not found, use the full path above or add `platform-tools` to your `PATH` in `~/.zshrc`.

## Flutter

Rules-only Flutter scaffold (no `pubspec.yaml` yet): `../CropGuardAI-Flutter/`.
