# Initial Audit: Redmi 13 5G (2026-12-14)

Read-only audit over ADB. **Nothing was changed on the phone.**
Raw dumps: [snapshots/2026-12-14/](../snapshots/2026-12-14/)

## 1. Device profile

| Item | Value |
|---|---|
| Device | Redmi 13 5G (`2406ERN9CI`, codename `breeze`, region `breeze_in`) |
| OS | **Xiaomi HyperOS 3.0** (`OS3.0.304.0.WNUINXM`) on **Android 16** (SDK 36) |
| Security patch | 2026-10-01 |
| SoC | Qualcomm Snapdragon 4 Gen 2 (`SM4450`, platform `parrot`), 8 cores, arm64 |
| RAM | ~6 GB physical (5.28 GiB visible to the OS) + 6 GB swap (ZRAM / memory extension) |
| Storage | 128 GB (104 GB user partition): **74 GB used / 31 GB free (71%)** |
| Bootloader | Locked, verified boot `green` (stock, not rooted) |
| Users | Only user 0. No work profile, no Device Owner (Intune is installed as an app only) |
| Uptime at audit | **22 days 7 h, never rebooted** |
| Battery | 69%, health good, 31 °C, thermal status 0 (no throttling) |

## 2. Why it feels slow: findings

1. **22 days without a reboot.** HyperOS leaks memory over time in system_server (526 MB PSS) and SystemUI (348 MB). 2.2 GB is already pushed to swap, so the system is under memory pressure and keeps compressing and decompressing pages.
2. **RAM is the main constraint for a 6 GB device.** Resident heavy hitters: system_server 526 MB, SystemUI 348 MB, GMS 229 MB, MIUI Home 179 MB, Netflix 136 MB (running in background), WhatsApp 109 MB, Google app ×3 processes (~184 MB), Play Store ×2 (~155 MB).
3. **Storage at 71%.** That's OK, but app data is bloated:
   - `com.android.soundrecorder`: **7.7 GB** (call or voice recordings)
   - `com.miui.gallery`: 2.8 GB of data (thumbnails, trash, cloud cache)
   - **Clearable cache across apps: ~7.45 GB** (Play Store 2.47 GB, Chrome 1.88 GB, YouTube 0.90 GB, Photos 0.58 GB, Maps 0.35 GB)
4. **498 packages installed**: 391 system and 107 user. That includes a lot of Xiaomi, Facebook and Google preloads that run background services, plus MIUI ad and analytics daemons (`com.miui.msa.global`, `com.miui.analytics`).
5. **Animations at 1.0×**: window, transition and animator scales. Setting them to 0.5× gives a noticeable perceived-speed gain.
6. No thermal throttling and CPU is mostly idle (771% of 800% idle), so the slowness is memory and I/O, not CPU.

## 3. Candidates for removal (proposal, not yet actioned)

Method on a non-rooted phone: `pm uninstall -k --user 0 <pkg>` for system apps. The app is removed for the user but stays in the system image, and `cmd package install-existing <pkg>` restores it. That's reversible and makes no OTA risk. User apps are uninstalled normally.

### A. Xiaomi / OEM bloat and ad services (safe to remove for user 0)
| Package | What it is |
|---|---|
| `com.miui.msa.global` | MIUI System Ads (MSA): ad injection service |
| `com.miui.analytics` | Xiaomi analytics / telemetry |
| `com.mi.globalminusscreen`, `com.mi.android.globalminusscreen` | App Vault (left-swipe feed) |
| `com.xiaomi.mipicks` | GetApps (Xiaomi app store) |
| `com.xiaomi.discover` | Xiaomi "System apps updater" |
| `com.miui.yellowpage` | Yellow pages / caller business lookup |
| `com.xiaomi.glgm` | Xiaomi Games |
| `com.miui.player` | Mi Music |
| `com.miui.fm`, `com.miui.fmservice` | FM radio |
| `com.miui.bugreport`, `com.miui.miservice` | Feedback / Services & feedback |
| `com.xiaomi.midrop` | ShareMe (never used) |
| `com.xiaomi.smarthome` | Mi Home (never used) |
| `cn.wps.xiaomi.abroad.lite` | WPS Office Lite (never used) |
| `com.preff.kb.xm` | Mint keyboard (never used; Gboard is installed) |
| `com.facebook.services`, `com.facebook.system`, `com.facebook.appmanager` | Facebook preload stubs (no Facebook app installed) |
| `com.android.egg` | Android easter egg |

### B. Google preloads that are probably unneeded
| Package | Note |
|---|---|
| `com.google.android.music`, `com.google.android.videos` | Defunct Play Music / Play Movies |
| `com.google.android.apps.chromecast.app` | Google Home: never used (keep if you have Chromecast/Nest) |
| `com.google.android.apps.fitness` | Google Fit: never used |
| `com.google.android.apps.docs.editors.sheets` | Sheets: never used |
| `com.google.android.apps.youtube.music` | YouTube Music: your call |
| `com.google.android.apps.labs.language.tailwind` | NotebookLM: used once |

### C. User apps with no recorded launch in the usage-history window
The full table is in [snapshots/2026-12-14/user_apps_usage.tsv](../snapshots/2026-12-14/user_apps_usage.tsv). These need your decision because some are "rarely used but needed":

- **Entertainment (likely remove):** JioCinema `com.jio.media.ondemand`, JioTV `com.jio.jioplay.tv`, Prime Video `com.amazon.avod.thirdpartyclient`, Mi Screen Recorder
- **Probably remove:** Perplexity, Dezerv, Adobe Scan (Xiaomi Scanner and Lens cover it), `com.pankajladha` (unknown, needs identification)
- **Govt / finance / insurance (keep-if-needed):** mAadhaar, DigiLocker, Sanchar Saathi, NPS, eCourts, NTES, Max Bupa, ICICI iMobile, RBL MyCard
- **Work:** Workday (never opened). Keep if employer requires it.
- **Keep (system-ish):** Find My Device `apps.adm`, `safetycore`, `contactkeys`, `verifier`

### D. Do NOT touch
Work/auth: Intune Company Portal, Microsoft Authenticator, Okta Verify, RSA SecurID, Duo, Teams, Outlook, ServiceNow.
Core: `com.miui.home`, `com.android.systemui`, `com.miui.securitycenter`, `com.lbe.security.miui`, `com.miui.powerkeeper`, `com.xiaomi.xmsf`, `com.miui.guardprovider`, `com.miui.core`, `com.miui.rom`, GMS / GSF / Play Store, any `com.qualcomm.*`, `com.qti.*` or `vendor.*`, telephony / IMS / carrier packages, `com.android.*` providers.

## 4. Recommended plan (pending your go-ahead)
1. Back up recordings: pull `/sdcard/MIUI/sound_recorder` to PC, then prune (frees about 7.7 GB).
2. Clear app caches (frees about 7.45 GB). Use `pm trim-caches` or per-app clearing.
3. Debloat lists A and B, plus approved items from C, using `pm uninstall --user 0` (reversible). Log every package.
4. Set animation scales to 0.5×.
5. Turn off MSA ads and personalized recommendations in the Settings toggles.
6. Reboot, then re-measure with a fresh snapshot and compare.
