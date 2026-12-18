# Redmi TV: initial audit (read-only), 2026-12-19

Raw data: `snapshots/redmi-tv/2026-12-19/`. No changes were made to the TV.

## Identity
| Item | Value |
|---|---|
| Model code / codename | `MiTV-AXFR0` / `rango` (Xiaomi, brand Redmi). Most likely the **Redmi Smart TV 32 (Android TV)**; confirm from the back sticker. |
| Panel | **32", 1366×768 (HD Ready)**, CSOT. The UI renders at 1280×720 @ 60 Hz, no HDR. |
| SoC | Amlogic platform `t5d`, 4 cores, **32-bit userspace only** (armeabi-v7a, zygote32) |
| RAM | **1 GB** (1,012,412 kB) + 494 MB zram swap. `ro.config.low_ram=true` (Android Go-style low-RAM mode) |
| Storage | 8 GB eMMC; `/data` is 4.0 GB, of which 2.2 GB (56%) is free |
| OS | **Android TV 11** (SDK 30), build `RTT0.210630.002.1986`, built 2024-07-17. Kernel 5.4.233 (Xiaomi "mitvos") |
| Security patch | **2024-05-05** (about 2.5 years old) |
| Boot | Verified boot green, `user` build, locked, `ro.oem_unlock_supported=0`: no bootloader unlock and no root |
| Network | Wi-Fi **ATH 5 GHz (5785 MHz), RSSI −42 dBm, 780 Mbps**: excellent. IP 192.168.29.93, randomized MAC `de:d0:1f:b5:b4:c5` |
| Account | One Google account signed in; no device admin or MDM |
| Locale | System `en-IN`; product default `en-US`; Cast reports country "US" |
| Home | **Google TV launcher** (`com.google.android.tvlauncher`) is HOME. Xiaomi PatchWall (`com.mitv.tvhome.atv` 4.4.20s) is installed and running too |
| ADB | Network ADB on 5555 enabled by the user on 2026-12-19, and this PC is authorized |

## Network services (from the LAN)
Open TCP ports: 6466/6467 (Android TV Remote v2), 8008/8009/8443 (Google Cast), 5555 (ADB, now on), and 6091, 9000, 34865, 37925 (Xiaomi or vendor services that don't answer HTTP). DIAL: Netflix and ChromeCast registered. HDMI-CEC is **off**.

## Memory: the bottleneck
About 2 minutes after boot:
- MemAvailable **236 MB** of 1 GB. Swap already **50% used** (253 of 494 MB), and `kswapd0` at ~60% CPU, so the system is reclaiming memory constantly.
- CPU 12% idle; system_server ~100%. Play Store and GMS were updating in the background (normal right after boot, but heavy on this hardware).

Largest processes (PSS): Google TV launcher 87 MB, system 68 MB, GMS 54 + 46 MB, Play Store 43 + 32 MB, **PatchWall 27 MB (not the active launcher)**, **Xiaomi analytics `com.miui.tv.analytics` 26 MB**, Assistant/katniss 23 MB, Cast 21 MB, Google TV (videos) 16 MB, Xiaomi update service 15 MB, smartshare 11 MB, milink 10 MB.

## Apps
111 packages, of which only 3 are user-installed: **Hotstar, SonyLIV** (both installed 2026-02-26) and Xiaomi handbook. The system and Play apps include Netflix, Prime Video, YouTube, YouTube Music, Google TV (videos), Play Games, TalkBack, Backdrop (screensaver), Gboard, TTS, PatchWall, Mi Music, Mi gallery, media explorer, video player, smartshare and milink (casting), Mi analytics and statistics, and the Xiaomi update service.

Usage (the usage-stats window is short because the TV clock jumps at boot): Live TV / inputs (`com.android.tv`) dominates. Netflix and Prime Video have recent use. Hotstar and SonyLIV show none in the retained window.

Play-updated apps were last updated around Aug 2026, so the TV is probably on rarely or offline.

## Storage
Apps 1.27 GB, app data 0.46 GB, cache 0.14 GB, no media. Biggest: Google TTS 210 MB, GMS 202 MB, Netflix 130 MB, Play Store 115 MB, Cast 114 MB, WebView 97 MB, Hotstar 90 MB, PatchWall 85 MB. Storage is not the problem.

## Settings of note
- Animations: window and transition 1.0×.
- Screensaver: Backdrop (ambient, network-fetched photos) is enabled. The sleep timeout is "never" (−1).
- HDMI-CEC is off.
- Wi-Fi scanning (always-on) is off.

## Reboot during the session
The TV rebooted at 00:49 IST, during the session but before the audit started. The previous boot had lasted about 10½ minutes. The shutdown was orderly ("Restarting system with command ''"); it was not a crash, kernel panic or watchdog reboot. At **00:48:56** the Xiaomi update service (`com.xiaomi.mitv.updateservice`) installed a new version of itself (2.0.4 → 2.22.34), about 30 seconds earlier. That was most likely the trigger: a silent self-update followed by an automatic reboot. Boot-reason history shows only plain `reboot` entries.

**Lesson carried over from the Redmi 9A:** never remove `com.xiaomi.mitv.updateservice` without testing. It is Xiaomi's privileged installer: it installed PatchWall and `com.xm.webcontent`. Removing an updater on MIUI bootlooped the 9A.

## Candidate actions (for discussion; nothing done)
1. **Animations 0.5×** (all three scales). Cheap, and makes the UI feel faster.
2. **Remove Xiaomi telemetry:** `com.miui.tv.analytics` (26 MB resident) and `com.xiaomi.statistic`.
3. **PatchWall** (`com.mitv.tvhome.atv`, 27 MB resident although Google TV is the launcher). Candidate if the user never uses PatchWall, but check first whether Live TV / input switching depends on it.
4. **Unused apps,** if the household confirms: Hotstar, SonyLIV, YouTube Music, Google TV (videos), Play Games, Mi Music, handbook, TalkBack (only if no one needs accessibility).
5. **Screensaver:** Backdrop → off or a simple clock, and set a sleep timeout so the TV doesn't run idle indefinitely.
6. **Keep:** GMS/GSF/Play Store, Google TV launcher, Cast (mediashell), Assistant (katniss) if voice search is used, Gboard, Live TV and droidlogic inputs, `xiaomi.tvservice`/`mitv.service`, the update service, Bluetooth (the remote).
7. Hardware reality: with 1 GB RAM and a 32-bit SoC, even after cleanup this stays a slow smart platform. If streaming apps remain sluggish, an external stick (e.g. Google TV Streamer, Fire TV Stick 4K, Mi TV Stick 4K) on HDMI is the structural fix; the TV then acts as a display.

## Update 2026-12-19 ~01:20: use case and first changes
- Use: the TV is a **pure display for the Jio STB** (JMSD200A, 192.168.29.59, Ethernet, on **HDMI 1**, outputs 1920×1080p60). All OTT runs on the STB. The TV is switched off at the wall daily, so every power-on is a cold boot (boot_count 588).
- There is no "power on to input" option in Settings → Device Preferences → Power.
- An intent proves boot-to-HDMI is possible: `am start -a android.intent.action.VIEW -d content://android.media.tv/passthrough/com.droidlogic.tvinput%2F.services.Hdmi1InputService%2FHW5` opens HDMI 1 in Live TV in 0.3–0.9 s.
- Removed 20 packages (user approved; listed in the CHANGELOG "Redmi TV" section). 111 → 91 packages. A reboot test passed: boot-complete about 36 s after the reboot command, no crashes, and no removed package came back (the update service did not reinstall PatchWall).
- Two transient crashes (droidlogic tvinput session timeout, Live TV pause) happened only while packages were being uninstalled with HDMI on screen; Google TV (videos) had registered a TV input. Clean retests showed no crashes.

| ~2 min after boot | Before | After debloat |
|---|---|---|
| MemAvailable | 236 MB | 248 MB |
| Swap used | 253 MB | 165 MB |
| CPU idle | 12% | 43% |
| kswapd CPU | ~60% | ~15% |

The biggest consumer is now the **Google TV launcher** (105 MB PSS, ~100% CPU at boot), followed by GMS (~160 MB across 3 processes) and the Play Store (51 MB). An HDMI home app would keep the launcher from starting at all.

## Update 2026-12-19 ~01:33: HDMI Home installed, Google TV launcher removed
- Own app HDMI Home (`com.animeshho.hdmihome`, `apps/hdmi-home`) installed by `adb install` and given the HOME role (`cmd role add-role-holder`; `set-home-activity` alone was not enough while tvlauncher, priority 2, was present). Google TV launcher removed for user 0.
- Verified: Home → HDMI 1 (only port with a signal; HDMI 2 empty); Home ×2 → TV Settings; Back from Settings → HDMI; remote Settings key (KEYCODE_SETTINGS) → Settings; Input key handled by Live TV. Reboot: HDMI 1 opens automatically ~28 s after kernel start (boot animation ends at 25 s); no crashes.
- About 2 min after boot: CPU idle **82%** (12% at audit, 43% after the app removals); no kswapd churn; MemAvailable ~210 MB, swap used ~168 MB. Remaining big users: GMS (~118 MB in 3 processes), Play Store (~73 MB, active at boot), Live TV with the HDMI session (32 MB), Xiaomi update service (18 MB).
- Still optional: take the TV off Wi-Fi (would stop Play/GMS/Xiaomi updates at boot); CEC for one-remote volume; picture settings on HDMI 1 (STB already outputs 1080p60).
