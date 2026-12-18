# Redmi 9A: initial audit (2026-12-18)

Owner: the user's mother. She isn't technical, so cleanup is conservative: keep anything she might use. The phone's Android user profile is named "Archisman Hore".
Read-only. **No changes were made.** Raw data: `snapshots/redmi-9a/2026-12-18/`.

## Configuration

| Item | Value |
|---|---|
| Model | Redmi 9A, `M2006C3LI`, codename `dandelion` (`dandelion_in`) |
| OS | **MIUI 12.0.26 (V12.0.26.0.QCDINXM), Android 10 (API 29)** |
| Security patch | **2023-02-01** (no updates for almost 4 years) |
| SoC | MediaTek Helio G25 (MT6762G), 8× Cortex-A53, PowerVR GE8320 |
| Userspace | **32-bit (`armeabi-v7a`)**: Xiaomi's 32-bit build for low-RAM variants |
| RAM | **2 GB** (1.74 GiB usable) + 1 GB zram swap |
| Storage | 32 GB (23 GB `/data`): 12 GB used, **10 GB free (44%)**; microSD 60 GB, empty |
| Display | 720×1600, 320 dpi; font scale 1.17 (large text, keep) |
| Battery | 5000 mAh, health good, learned capacity about 5078 mAh |
| Bootloader / root | Locked (`verifiedbootstate=green`), not rooted |
| Users / profiles | Single user 0, no work profile, no device admin, no accessibility services, no VPN apps |
| SIM | Slot 2: Jio; slot 1 empty |
| Accounts | 1 Google, WhatsApp; **no Mi account** (same ADB restrictions as the Redmi 13 are expected) |
| ADB serial | `4DOVM7AY4DYTQCNJ` |
| Developer options | Already on; animations at 1.0× |

## Health at the time of the audit

- **Uptime: 198 days.** It hasn't been restarted since about June 2026. This is the biggest single factor.
- Memory: MemAvailable 526 MB, MemFree 26 MB. Status is **"low"**. Swap is 590 MB used of 1 GB (zram holds it in 132 MB physical, about 4.5× compression). Only 187 MB of cached apps can stay resident, so almost every app switch is a cold start.
- `kswapd0` has used **1,411 CPU-minutes (about 23.5 h)**. The kernel has spent a day of CPU time reclaiming memory, which shows constant memory pressure.
- The load average is about 27, but the CPU is **90% idle**. On MediaTek kernels, D-state kernel threads (`ipi_cpu_dvfs_rt`, `disp_check`) inflate the load average. This isn't a CPU hog. The constraint is RAM and the I/O of reclaiming it.
- Storage isn't a problem. User files total about 1.2 GB (DCIM 741 MB, WhatsApp 253 MB).

### Largest RAM users (PSS)

| Process | MB | Removable? |
|---|---|---|
| system_server | 215 | no |
| systemui | 166 | no |
| GMS (+ unstable, gservices, gapps) | 151 + 54 + 9 + 9 | no |
| surfaceflinger | 76 | no |
| **Google Photos** (background) | 75 | **candidate**: she also uses MIUI Gallery |
| MIUI launcher | 72 | no |
| Gboard (default keyboard) | 49 | keep |
| Security center (remote) | 43 | no |
| **Google app** (`googlequicksearchbox`) | 41 | **candidate**: Google Go swap, as on the vivo |
| **App Vault** (`globalminusscreen`) | 24 | **candidate** |
| **Weather** | 20 | candidate (unless she has a weather widget) |
| **Xiaomi Analytics** | 11 | **remove** |
| Mi Connect, mircs, cloudservice | 8–9 each | candidates |

## What she actually uses (usage stats, last 12 months)

Phone/dialer and contacts (heavy), **ZEE5** (`com.graymatrix.did`, 86 h, her main app), WhatsApp, YouTube, Chrome, Camera, MIUI Gallery, Google Photos, Clock, Notes, Messages, Calculator, the lock-screen wallpaper carousel (`fashiongallery`, 14 min), and Gmail (rarely).

**Never opened:** JioTV, Podcasts, Play Movies/Google TV, YouTube Music, Google Docs/Drive, Adobe Reader, Indus App Store, Mi Store, WPS, Duo/Meet, Google Pay, Maps, Google One, Android Auto, Mi Music, FM, Mi Pay, GetApps, plus all the Facebook preloads.

## Proposed cleanup (nothing done yet)

**A. Remove: pure bloat and ads, never used** (`pm uninstall -k --user 0`, reversible)
- Facebook: `com.facebook.appmanager`, `com.facebook.services`, `com.facebook.system`
- Xiaomi ads and telemetry: `com.miui.msa.global`, `com.miui.analytics`, `com.miui.hybrid`, `com.miui.hybrid.accessory`
- App stores and shops: `com.indus.appstore`, `com.xiaomi.mipicks` (GetApps), `com.mi.global.shop`, `com.xiaomi.discover` (System apps updater; it installed Indus)
- Unused preloads: `cn.wps.xiaomi.abroad.lite`, `com.miui.yellowpage`, `com.mipay.wallet.in`, `com.google.android.apps.subscriptions.red` (Google One), `com.google.android.projection.gearhead` (Android Auto), `com.miui.player` (Mi Music), `com.android.egg`, `com.mint.keyboard` (Gboard is the default)
- Unused Play apps (full uninstall): JioTV `com.jio.jioplay.tv`, Podcasts, Google TV `com.google.android.videos`, YouTube Music, Duo/Meet `com.google.android.apps.tachyon`

**B. Needs her or your input**
- Google app → **Google Go** (about 40 MB plus less background work; she loses "Hey Google"). This worked well on the vivo.
- Google Photos: does she rely on its cloud backup? If not, remove it and keep MIUI Gallery (about 75 MB).
- App Vault (swipe-left screen), Weather (does she have a widget?), wallpaper carousel (ad-supported, uses data; she does look at it).
- Mi casting/interconnect: `com.xiaomi.mi_connect_service`, `com.milink.service`, `com.xiaomi.miplay_client` (only needed for casting to a Mi TV).
- FM radio, Docs/Drive, Adobe Reader, Maps, Google Pay: unused, but she may want some of them later.

**C. Settings and maintenance**
- **Restart** (198 days of uptime): the largest single gain, and free.
- Animations to 0.5× (may be blocked over ADB without a Mi account; she can set it by hand in Developer options).
- Leave font scale, screen timeout and wallpaper (static) as they are.
- Optional: a weekly scheduled restart (MIUI Security → Battery, or Settings → Scheduled power on/off).

## Honest expectation

2 GB RAM with Android 10, MIUI 12 and Google services is at the floor of what works. Group A plus the Google Go swap should free roughly 100–200 MB. Together with a restart, she'll notice the difference: faster app switching, and WhatsApp/ZEE5 won't cold-start every time. It won't feel like a new phone. The phone has had no security patches since Feb 2023 and runs a 32-bit userspace, which apps are gradually dropping. Plan its replacement within about a year.

## Do-not-touch (in addition to the global list in CLAUDE.md)
ZEE5, WhatsApp, YouTube, Chrome, Gboard, MIUI Gallery, Camera, Clock, Notes, Messages, Contacts/Phone, MediaTek telephony/IMS (`com.mediatek.ims`, `com.mediatek.telephony`, `com.android.phone`), Find Device (`com.xiaomi.finddevice`).

## Done: cleanup 2026-12-18 (user approved)
The user specified her needs: calls and ZEE5 only. WhatsApp, YouTube, Chrome and Camera stay. Remove everything else, and stop all updates.
- 53 packages removed (`pm uninstall -k --user 0`) and the wallpaper carousel disabled. Full list in CHANGELOG.md.
- Updates blocked: MIUI OTA updater, Xiaomi System apps updater, GetApps and Indus removed. Google Play is the only update channel left (turn off auto-update in the Play Store by hand).
- Verified afterwards: Gboard, MIUI launcher, dialer, SMS (Messages) and Chrome still default; ZEE5 launches. MemAvailable 526 → 636 MB before restart.
- Notes, Calculator, Calendar, Clock, Gallery, File Manager and Theme manager were kept (basic, idle, or needed by the system).

## After cleanup and restart (2026-12-18 13:33, 14 min uptime)
Snapshot: `snapshots/redmi-9a/2026-12-18-post-reboot/`

| Metric | Before (198 days uptime) | After |
|---|---|---|
| Memory status (Android) | **low** | **normal** |
| MemAvailable | 526 MB | **714 MB** |
| Cached-app pool (apps kept warm) | 187 MB | **343 MB** |
| Swap used | 590 MB | 355 MB |
| zram physical | 132 MB | 67 MB |
| CPU idle | 90% | 92% |
| Enabled packages | 281 | 224 |

YouTube, Play Store, Settings and the updater were open from the user's own changes (about 340 MB together), so idle numbers will be better still.
Known harmless side effect: Settings → "System apps updater" crashes Settings (`ActivityNotFoundException` for the removed `com.xiaomi.discover`). Only the Settings app closes, not the system. Restore if ever wanted: `cmd package install-existing com.xiaomi.discover`.
