# Android Phone Cleanup Project

Goal: diagnose and clean up the user's slow Android phone (debloat, free storage, tune performance) over ADB from this Windows PC.

## How we work (read first)
- **Input is speech-to-text.** Prompts are dictated, so expect transcription errors, filler words, repetition and run-on sentences. Read for intent, not literal wording. Silently correct obvious mis-transcriptions (for example "MUI" means MIUI). Ask only when the ambiguity actually changes the action.
- **Conversational, discuss-then-decide.** The user talks things through first and then tells me what to do. During discussion, analyze, propose and explain, but **do not make changes to the phone until the user explicitly says to go ahead.**
- **Audience:** the user is a software architect (MCA). Explain at a systems or architecture level and skip beginner hand-holding.

## Device (as of 2026-12-14)
Redmi 13 5G (`2406ERN9CI`, `breeze_in`), **HyperOS 3.0 on Android 16**, Snapdragon 4 Gen 2, ~6 GB RAM, 128 GB storage, locked bootloader, not rooted, single user (no work profile).
Full audit: [reports/2026-12-14-initial-audit.md](reports/2026-12-14-initial-audit.md)

## Tooling
- ADB: `C:\Users\Animesh\AppData\Local\Android\Sdk\platform-tools\adb.exe` (not on PATH). Device serial `3dd9e966`, USB debugging authorized.
- Snapshots of raw state go to `snapshots/YYYY-MM-DD/`; human-readable findings go to `reports/`.

## Safety rules
- Removing system apps: `adb shell pm uninstall -k --user 0 <pkg>` only (reversible with `adb shell cmd package install-existing <pkg>`). Never anything that needs root or modifies `/system`.
- Log every package removed, disabled or changed in [CHANGELOG.md](CHANGELOG.md), with date and restore command.
- Never remove/disable: work/auth apps (Intune Company Portal, MS Authenticator, Okta, RSA SecurID, Duo, Teams, Outlook; on 2026-12-18 Company Portal, Authenticator, Teams, Outlook were made battery-unrestricted + Autostart on, with approval), GMS/GSF/Play Store, `com.miui.home`, `com.android.systemui`, `com.miui.securitycenter`, `com.lbe.security.miui`, `com.xiaomi.xmsf`, `com.miui.powerkeeper`, Qualcomm/`vendor.*`, telephony/IMS/carrier packages, `com.android.updater` on MIUI (removing it bootlooped the Redmi 9A on 2026-12-18).
- Back up user data (for example sound recordings) to the PC before deleting it.

## Session continuity
At the end of each working session, append a short entry to [SESSION_LOG.md](SESSION_LOG.md) covering what was discussed, what was decided, what was done, and open items. Read it at the start of a new session.

## Gotchas
- Xiaomi blocks `settings put global|secure` over ADB (`WRITE_SECURE_SETTINGS` denied) unless Developer options → **"USB debugging (Security settings)"** is ON (needs a SIM and a Mi account sign-in).
- Git Bash rewrites bare `/data`-style arguments into Windows paths. Quote the whole remote command: `adb shell "df /data"`.
- Without a Mi account HyperOS also blocks: `adb install` (`INSTALL_FAILED_USER_RESTRICTED`, "Install via USB"), `pm grant` of runtime permissions, and `input` injection. Workarounds: `adb push` the APK to `/sdcard/Download/` and the user installs it from File Manager; the user grants runtime permissions in the app. These DO work over ADB: `appops set <pkg> SYSTEM_ALERT_WINDOW allow`, `cmd appops set <pkg> 10008 allow` (MIUI Autostart), `dumpsys deviceidle whitelist +<pkg>` (battery unrestricted), `pm uninstall` of user apps, `exec-out screencap -p`.
- Wi-Fi calling mode and preferred network type can't be read or set over ADB (siminfo is phone-UID only); the user changes them in Settings → SIM cards & mobile networks → Jio.
- Xiaomi blocks ADB uninstall of some preloads with `Failure [-1000]` (logcat: `PKMSImpl: MIUILOG- can't uninstall pkg`). Fall back to `pm disable-user --user 0 <pkg>` (restore: `pm enable <pkg>`).

- The Redmi 13 has **no barometer**: altitude comes only from GPS. Xiaomi Compass shows lat/lon but no altitude on this phone.

## Related locations (Redmi)
- Own app **Altitude** (`com.animeshho.altitude`, added 2026-12-19 for the Sikkim trip): source `apps/altitude` (see its README). It shows GPS height above sea level via `AltitudeConverter` (H = h − N). Keep `apps/altitude/keystore/` + `keystore.properties` (backup: `D:\PhoneBackups\app-signing-keys\altitude\`).
- Call-recording backup (2026-12-18, 4,373 mp3, MD5-verified): `D:\PhoneBackups\Redmi13\call_rec_2026-12-18\`. On the phone: `/sdcard/MIUI/sound_recorder/call_rec/`, names `Name(0091XXXXXXXXXX)_YYYYMMDDhhmmss.mp3`. `.backup/call_rec` is the recorder's own mirror; the user chose to keep it. The Sound Recorder debug log regrows and is safe to empty.
- Own app **Signal Bar** (`com.animeshho.signalbar`): source `apps/signal-bar` (see its README). It shows the real signal as a status-bar overlay icon. Keep `apps/signal-bar/keystore/` + `keystore.properties`: updates must use the same key. Build with `JAVA_HOME=C:\Program Files\Android\Android Studio\jbr`, `gradlew assembleRelease`.
- Network findings: [reports/2026-12-18-redmi-network-and-work-apps.md](reports/2026-12-18-redmi-network-and-work-apps.md). Home Wi-Fi: SSIDs "ATH" (5 GHz) and "ATHBroadband" (2.4 GHz, separate AP) on the same LAN; single Jio SIM, weak 5G SA indoors.

## Second device: vivo Y28s 5G (added 2026-12-14)
Owner: user's mother-in-law (be conservative). vivo Y28s 5G (`V2351`), **Funtouch OS 15 on Android 15**, Dimensity 6300, **4 GB RAM**, 105 GB storage, locked, not rooted, no MDM. ADB serial `10BEA71KCX003TN` (Redmi is `3dd9e966`).
- With more than one phone attached, **always pass `-s <serial>`** to adb.
- Its records are kept separately: `snapshots/vivo-y28s/`, `reports/*vivo-y28s*`, and a "vivo Y28s" section in CHANGELOG.md.
- Audit: [reports/2026-12-14-vivo-y28s-initial-audit.md](reports/2026-12-14-vivo-y28s-initial-audit.md)
- Developer options on Funtouch: About phone → tap Software version ×7; toggle is under System management → Developer options.
- vivo gotcha: some preloads (`com.vivo.appstore`, `com.vivo.website`) return `DELETE_FAILED_USER_RESTRICTED` on uninstall and "no root permission" on disable-user. Only mitigation: revoke notifications / restrict background.
- Notification muting pattern (Android 13+): `pm revoke --user 0 <pkg> android.permission.POST_NOTIFICATIONS` + `pm set-permission-flags --user 0 <pkg> android.permission.POST_NOTIFICATIONS user-set user-fixed`.

## Third device: Redmi 9A (added 2026-12-18)
Owner: the user's **mother** (non-technical; be conservative, keep anything she uses). Redmi 9A (`M2006C3LI`, `dandelion_in`), **MIUI 12.0.26 on Android 10**, Helio G25 (MT6762G), **2 GB RAM**, 32 GB storage + 60 GB microSD, 32-bit userspace, locked, not rooted, no Mi account, security patch 2023-02. ADB serial `4DOVM7AY4DYTQCNJ`.
- Always pass `-s 4DOVM7AY4DYTQCNJ`. Records: `snapshots/redmi-9a/`, `reports/*redmi-9a*`, and a "Redmi 9A" section in CHANGELOG.md.
- Audit: [reports/2026-12-18-redmi-9a-initial-audit.md](reports/2026-12-18-redmi-9a-initial-audit.md)
- Her main apps: Phone/Contacts, **ZEE5** (`com.graymatrix.did`), WhatsApp, YouTube, Chrome, Camera, MIUI Gallery, Google Photos, Clock, Notes. Do not remove these.
- Bottleneck is RAM (2 GB). On MediaTek the load average is inflated by D-state kernel threads, so read CPU idle instead.
- **MIUI bootloop trap (2026-12-18, Redmi 9A):** MIUI's `SecurityManagerService.enforceAppSignature` throws "connot find system app : com.android.updater" in system_server if the updater is uninstalled for user 0. That gives a boot-animation loop, then RescueParty sends the phone to recovery. adbd still comes up during the loop. Fix without wiping: run a tight **on-device** loop (`adb shell 'while …; do cmd package install-existing --user 0 com.android.updater; done'`). A loop from the PC is too slow, because `cmd package` NPEs until the MIUI security service is up. Never choose "Wipe data" in recovery.

## Fourth device: Redmi TV (added 2026-12-19)
Redmi Smart TV 32 (most likely; `MiTV-AXFR0`, codename `rango`), **Android TV 11**, Amlogic `t5d`, **1 GB RAM** (low_ram), 8 GB eMMC (4 GB /data), 32" 1366×768, 32-bit userspace, locked (no OEM unlock), patch 2024-05. Google TV launcher is HOME; PatchWall installed.
- ADB over Wi-Fi: `adb connect 192.168.29.93:5555`, then always `-s 192.168.29.93:5555`. The TV has a randomized MAC, so its IP can change; rediscover via Cast port 8008 (`/setup/eureka_info`).
- Records: `snapshots/redmi-tv/`, `reports/*redmi-tv*`, and a "Redmi TV" section in CHANGELOG.md.
- Audit: [reports/2026-12-19-redmi-tv-initial-audit.md](reports/2026-12-19-redmi-tv-initial-audit.md)
- Use: **pure display for the Jio STB** (JMSD200A, 192.168.29.59, Ethernet) on **HDMI 1**. All OTT runs on the STB; the user switches the TV off at the wall daily, so every power-on is a cold boot.
- Own app **HDMI Home** (`com.animeshho.hdmihome`, source `apps/hdmi-home`, see its README) is the HOME role. Boot or Home → the HDMI port with a signal (else the last used, else HDMI 1); **Home ×2 → TV Settings**; the remote's Settings key also works. The Google TV launcher is removed for user 0: restore it BEFORE uninstalling HDMI Home. Keep `apps/hdmi-home/keystore/` + `keystore.properties`. `adb install` works on this TV.
- Never remove: `com.android.tv` (Live TV shows HDMI and handles the Input key), `com.droidlogic.tvinput`, `com.android.tv.settings`, Xiaomi system-UID services.
- Never remove `com.xiaomi.mitv.updateservice` (Xiaomi's privileged installer; see the Redmi 9A updater bootloop). It self-updates and can reboot the TV silently (seen 2026-12-19 00:49).
