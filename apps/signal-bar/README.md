# Signal Bar

Personal Android app that shows the **real** mobile signal (as measured by the modem) instead of HyperOS's inflated bars.

- Colour strip along the top edge of the screen + a `4G −97` label beside the camera hole (touch-through overlay).
- Ongoing notification: radio type, dBm, quality, noise margin, whether calls go over Wi-Fi (VoWiFi), and the last reading of the other radio type (5G vs 4G).
- Quick Settings tile: shows the reading; tap opens the SIM "Preferred network type" screen.
- No internet permission, no third-party libraries.

## Ratings (RSRP)
| Colour | Rating | RSRP |
|---|---|---|
| green | Excellent | ≥ −85 dBm |
| light green | Good | −85 … −95 |
| amber | Fair | −95 … −105 |
| red | Poor | < −105 |

A noise margin (SNR/SINR) under 3 dB lowers the rating one step.

## Build
```
set JAVA_HOME=C:\Program Files\Android\Android Studio\jbr
gradlew assembleRelease
```
Gradle 8.14 · AGP 8.13.1 · Kotlin 2.2.20 · compileSdk/targetSdk 36 · minSdk 34.
Release signing uses `keystore/signalbar.jks` + `keystore.properties` (both git-ignored). **Keep them**: updates must be signed with the same key.

## Install on the Redmi (HyperOS)
`adb install` is blocked without a Mi account ("Install via USB"), so: `adb push app-release.apk /sdcard/Download/SignalBar.apk`, then install it from File Manager. Afterwards, over ADB:
```
pm grant com.animeshho.signalbar android.permission.POST_NOTIFICATIONS
appops set com.animeshho.signalbar SYSTEM_ALERT_WINDOW allow
cmd appops set com.animeshho.signalbar 10008 allow        # MIUI Autostart
dumpsys deviceidle whitelist +com.animeshho.signalbar     # unrestricted battery
```
