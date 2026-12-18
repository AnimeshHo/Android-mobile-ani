# vivo Y28s 5G — initial audit (2026-12-14)

Raw data: [snapshots/vivo-y28s/2026-12-14/](../snapshots/vivo-y28s/2026-12-14/) · ADB serial `10BEA71KCX003TN`

## Device profile
| | |
|---|---|
| Model | vivo Y28s 5G — `V2351` / device `V2346` |
| OS | **Funtouch OS 15** on **Android 15** (SDK 35), patch 2026-10-01 |
| SoC | MediaTek Dimensity 6300 (MT6835), 8 cores |
| RAM | **~3.5 GiB usable (4 GB phone)** + 4 GB swap ("extended RAM") |
| Storage | 105 GB partition: 63 GB used / 41 GB free (61%) |
| Security | Bootloader locked, verified boot green, not rooted |
| Users | user 0 + user 999 "App clone" (vivo dual-apps) |
| Management | No Device Owner, no work/MDM apps |
| Animations | 1.0× |

## Why it feels slow
1. **RAM is the binding constraint.** 4 GB for Android 15 + Funtouch + GMS. Snapshot: MemAvailable 1.0 GB, 46 MB free, swap 1.5 GB in use. Every background app evicts something else → cold restarts, swap I/O, jank.
2. **29 days uptime, load average ~16** while CPU is ~80% idle → tasks waiting on I/O / memory reclaim, not on CPU. Classic memory-pressure signature.
3. **A "cleaner/booster" app (`com.cleanteam.oneboost`)** — these kill apps that the system immediately restarts, wasting CPU/battery, and are frequently adware. Not opened in the usage window.
4. **Preloaded bloat** that runs background services: Facebook system trio, vivo App Store / auto-install config, vivo game services, etc.
5. 1.0× animations (cosmetic, but cheap to fix).

Storage is fine (61%).

## Candidates (proposals — nothing removed yet)
Usage window is only ~30 days (stats reset ~2026-11-15), so "not used" = not opened in ~30 days.

### A. vivo / OEM bloat
- `com.facebook.appmanager`, `com.facebook.services`, `com.facebook.system` — FB preinstall/auto-update services (separate from FB Lite, which is used)
- `android.autoinstalls.config.vivo.devices` — auto-install ("PAI") config that pushes apps after setup
- `com.vivo.appstore` (V-Appstore — ad/promotion source), `com.vivo.game`, `com.vivo.Tips`, `com.vivo.website`, `com.vivo.browser`
- `com.yozo.vivo.office`, `com.vivo.unionpay` (China UnionPay), `com.vivo.feedback`, `com.bbk.iqoo.logsystem`, `com.vivo.desktopstickers`
- Maybe, if unused: `com.android.bbkmusic` (i Music), `com.android.VideoPlayer`, `com.vivo.videoeditor`, `com.vivo.FMRadio`, `com.vivo.easyshare`, `com.vivo.compass`

### B. Google preloads
- `com.google.android.apps.magazines` (Google News — never opened), `com.google.android.apps.fitness`, Docs/Sheets/Slides (never opened), `com.google.android.apps.tachyon` (Meet), maybe `com.google.android.apps.bard` (Gemini)

### C. User apps not opened in ~30 days
Prime Video, Hotstar, TV9 Bangla, `com.app.bluesun` (unidentified), `livestation.ssts.hms` (unidentified), OneBoost, FIFA Mobile, Words game, Find the Difference, Rapido, Where Is My Train, UTS, Adobe Scan, Instagram Lite, ChatGPT.
Keep-if-needed: mAadhaar, BHIM UPI, Truecaller (works without being opened — caller ID).

### D. Do not touch
GMS/GSF/Play Store, `com.android.systemui`, launcher (`com.android.launcher3`), `com.vivo.daemonService`, `com.vivo.pushservice`, `com.vivo.abe`, `com.vivo.pem`, `com.bbk.SuperPowerSave`, `com.vivo.systemuiplugin`, `com.bbk.account`, setup wizards, fingerprint/face UI, touch-panel tools (`chipone*`, `nvt*`, `nt36*`), `com.trustonic.teeservice`, `com.mediatek.*`, `vendor.*`, telephony/IMS, WhatsApp, PhonePe, Jio apps.

## Recommended order
1. Reboot (29 days) and re-snapshot at ~6 min.
2. Remove OneBoost + group A Facebook/auto-install/App Store.
3. Animations 0.5× (should work over ADB on vivo — to verify).
4. Walk group C with the phone's owner.

## Result after cleanup + restart (2026-12-14, 6 min after boot)
| Metric | Before (29 d uptime) | After (6 min) |
|---|---|---|
| MemAvailable | 1.01 GB | **1.60 GB** |
| Cached-app pool (recent apps kept warm) | 15 MB | **276 MB** (+84 MB "previous") |
| Swap used | 1.55 GB | 0.94 GB |
| Used RAM | 3.93 GB | 3.11 GB |
| system_server / SystemUI | 458 / 229 MB | 350 / 147 MB |
| Storage used | 63 GB (61%) | 33 GB (32%) |
| Enabled packages | 361 | 343 |
| Second GMS (clone user), Google app, FB services, logsystem, AI engine | running | gone |

Notes: load average on this MediaTek kernel stays high (~15–22) even at 90%+ CPU idle, so it is not a useful health signal here. Part of the gain is the reboot itself; removed resident services account for ~350 MB. Post-boot sync residents still seen: Gmail 154 MB (never opened), Meet 83 MB, vivo Game Watch 33 MB (locked).
