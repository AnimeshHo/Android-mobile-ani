# Altitude

Personal Android app that shows the height above mean sea level from GPS, for the Sikkim trip. The Redmi 13 has no barometer, so GPS is the only height source.

- One screen: height in metres (big), feet, vertical accuracy, live/lost GPS status with satellites used/seen, latitude/longitude.
- Shows the working: GPS ellipsoid height `h`, geoid offset `N`, and `H = h − N`.
- **Satellites** section (v1.1): per-system summary (GPS 🇺🇸, GLONASS 🇷🇺, Galileo 🇪🇺, BeiDou 🇨🇳, QZSS 🇯🇵, NavIC 🇮🇳, plus SBAS if present) with used/heard/in-view counts, and a list of every satellite: ID (G12, E07, C23…), signal strength (dB-Hz), height above horizon, direction, and whether it is in the fix. Data from `GnssStatus`; dual-band entries are merged per satellite.
- "Open this spot in Google Maps" button: sends the current fix to Maps as a labelled pin through a `geo:` intent (no Maps SDK or API key).
- Permissions: location only. **No internet permission**, no third-party libraries, no background service: GPS runs only while the screen is open.

## How the height is calculated
A GPS fix is a 3-D solution, so the receiver reports height `h` above the **WGS84 ellipsoid**. Sea level follows the **geoid**, which differs from the ellipsoid by `N` (about −56 m around Kolkata). Height above sea level is `H = h − N`.

Android 14+ includes a geoid model on the device (`android.location.altitude.AltitudeConverter`). Recent Android versions already attach `mslAltitudeMeters` to GPS fixes. If a fix lacks it, the app calls `addMslAltitudeToLocation()` on a worker thread (the call reads geoid tiles from disk). All of this works offline.

If the conversion is unavailable, the app shows `h` and says so.

## Accuracy
GPS height error is about 1.5–2× the horizontal error: roughly ±5–15 m under open sky and ±10–30 m in deep valleys, where terrain hides part of the sky. Mobile data only speeds up the first fix (assistance data that stays valid for a few days). The fix itself needs no network.

## Build
```
set JAVA_HOME=C:\Program Files\Android\Android Studio\jbr
gradlew assembleRelease
```
Gradle 8.14 · AGP 8.13.1 · Kotlin 2.2.20 · compileSdk/targetSdk 36 · minSdk 34 (Android 14, needed for AltitudeConverter).
Release signing uses `keystore/altitude.jks` + `keystore.properties` (both git-ignored; backup in `D:\PhoneBackups\app-signing-keys\altitude\`). **Keep them**: updates must be signed with the same key.

## Install on the Redmi (HyperOS)
`adb install` is blocked without a Mi account, so:
1. `adb push app-release.apk /sdcard/Download/Altitude.apk`. In Git Bash, set `MSYS_NO_PATHCONV=1`, or the `/sdcard` path is rewritten.
2. Install from File Manager.
3. Open the app and allow location: **Precise**, "While using the app".

Uninstall: `adb shell pm uninstall com.animeshho.altitude`.
