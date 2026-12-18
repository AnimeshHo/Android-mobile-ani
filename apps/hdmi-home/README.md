# HDMI Home

A home screen for an Android TV that is used only as an HDMI display. Every boot, and every press of Home, goes straight to an HDMI input through the system Live TV app (`com.android.tv`, passthrough URI). The Google TV launcher is not needed.

- **Port choice:** the last port opened if it has a signal; otherwise the lowest-numbered HDMI port with a signal; otherwise the last port opened (HDMI 1 at first). The remote's Input button still switches ports as usual.
- **Home ×2 (within 1.5 s):** opens TV Settings. Back from Settings returns to HDMI.
- No permissions, no internet, no libraries. Kotlin, minSdk 30.

Built for the Redmi TV `MiTV-AXFR0` (Android TV 11, Amlogic). Part of the Android-mobile-ani repo: see the root `CHANGELOG.md` ("Redmi TV") and `CLAUDE.md`.

## Build and install
```
set JAVA_HOME=C:\Program Files\Android\Android Studio\jbr
gradlew assembleRelease
adb connect 192.168.29.93:5555
adb -s 192.168.29.93:5555 install -r app\build\outputs\apk\release\app-release.apk
adb -s 192.168.29.93:5555 shell cmd role add-role-holder --user 0 android.app.role.HOME com.animeshho.hdmihome 0
```
On Android 11 the HOME role decides the default; `set-home-activity` alone is not enough while the Google TV launcher (system, priority 2) is installed.
Keep `keystore/` and `keystore.properties` (git-ignored): updates must be signed with the same key.

## Undo
The Google TV launcher was removed for user 0, so restore it **before** uninstalling this app:
```
adb -s 192.168.29.93:5555 shell cmd package install-existing com.google.android.tvlauncher
adb -s 192.168.29.93:5555 shell cmd role add-role-holder --user 0 android.app.role.HOME com.google.android.tvlauncher 0
adb -s 192.168.29.93:5555 uninstall com.animeshho.hdmihome
```
