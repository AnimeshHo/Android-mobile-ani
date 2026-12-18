# Phone Change Log

Every change made to the phone, with the command to restore it.
Restore with: `adb shell cmd package install-existing <package>` (works for all entries below; app data was kept via `-k`).

| Date | Action | Package | App | Type | Restore |
|---|---|---|---|---|---|
| 2026-12-14 | `pm uninstall -k --user 0` | `com.google.android.apps.chromecast.app` | Google Home | user | `cmd package install-existing com.google.android.apps.chromecast.app` |
| 2026-12-14 | `pm uninstall -k --user 0` | `com.miui.player` | Mi Music | system | `cmd package install-existing com.miui.player` |
| 2026-12-14 | `pm uninstall -k --user 0` | `com.indus.appstore` | Indus App Store | user | `cmd package install-existing com.indus.appstore` |
| 2026-12-14 | `pm uninstall -k --user 0` | `com.mi.globalminusscreen` | App Vault | system | `cmd package install-existing com.mi.globalminusscreen` |
| 2026-12-14 | `pm uninstall -k --user 0` | `com.mi.android.globalminusscreen` | App Vault (legacy) | user | `cmd package install-existing com.mi.android.globalminusscreen` |
| 2026-12-14 | `pm uninstall -k --user 0` | `com.xiaomi.mipicks` | GetApps | system | `cmd package install-existing com.xiaomi.mipicks` |
| 2026-12-14 | `pm uninstall -k --user 0` | `net.one97.paytm` | Paytm | user | `cmd package install-existing net.one97.paytm` (or reinstall from Play Store) |
| 2026-12-14 | `pm uninstall -k --user 0` | `com.miui.msa.global` | MIUI System Ads (MSA) | system | `cmd package install-existing com.miui.msa.global` |
| 2026-12-14 | `pm uninstall -k --user 0` | `com.facebook.services` | Facebook Services | system | `cmd package install-existing com.facebook.services` |
| 2026-12-14 | `pm uninstall -k --user 0` | `com.facebook.system` | Facebook App Installer | system | `cmd package install-existing com.facebook.system` |
| 2026-12-14 | `pm uninstall -k --user 0` | `com.facebook.appmanager` | Facebook App Manager | system | `cmd package install-existing com.facebook.appmanager` |
| 2026-12-14 | `am force-stop` + `pm uninstall -k --user 0` | `com.snapwork.hdfc` | HDFC Bank | user | `cmd package install-existing com.snapwork.hdfc` (or Play Store; expect bank re-registration via SMS/OTP) |
| 2026-12-14 | `pm uninstall -k --user 0` | `com.miui.analytics` | Xiaomi Analytics | system | `cmd package install-existing com.miui.analytics` |
| 2026-12-14 | `pm uninstall -k --user 0` | `com.mi.appfinder` | Xiaomi App Search | system | `cmd package install-existing com.mi.appfinder` |
| 2026-12-14 | `pm trim-caches 999G` | all apps (cache only) | Cache clear: free space 32 → 41 GB, /data 70% → 62% | – | Not needed; apps rebuild cache |
| 2026-12-14 | `pm uninstall -k --user 0` | `com.xiaomi.smarthome` | Mi Home | user | `cmd package install-existing com.xiaomi.smarthome` |
| 2026-12-14 | `pm uninstall -k --user 0` | `com.xiaomi.glgm` | Xiaomi Games | system | `cmd package install-existing com.xiaomi.glgm` |
| 2026-12-14 | `pm uninstall -k --user 0` | `cn.wps.xiaomi.abroad.lite` | WPS Office Lite | user | `cmd package install-existing cn.wps.xiaomi.abroad.lite` |
| 2026-12-14 | `pm uninstall -k --user 0` | `com.miui.yellowpage` | Yellow Pages | system | `cmd package install-existing com.miui.yellowpage` |
| 2026-12-14 | `pm uninstall -k --user 0` | `com.miui.fm` | FM Radio | system | `cmd package install-existing com.miui.fm` |
| 2026-12-14 | `pm uninstall -k --user 0` | `com.miui.fmservice` | FM Radio service | system | `cmd package install-existing com.miui.fmservice` |
| 2026-12-14 | `pm uninstall -k --user 0` | `com.miui.bugreport` | Feedback | system | `cmd package install-existing com.miui.bugreport` |
| 2026-12-14 | `pm uninstall -k --user 0` | `com.miui.miservice` | Services & feedback | system | `cmd package install-existing com.miui.miservice` |
| 2026-12-14 | `pm uninstall -k --user 0` | `com.xiaomi.discover` | System apps updater | system | `cmd package install-existing com.xiaomi.discover` |
| 2026-12-14 | `pm uninstall -k --user 0` | `com.android.egg` | Android easter egg | system | `cmd package install-existing com.android.egg` |
| 2026-12-14 | `pm disable-user --user 0` (uninstall blocked by MIUI, -1000) | `com.preff.kb.xm` | Mint keyboard | user | `pm enable com.preff.kb.xm` |
| 2026-12-14 | `pm disable-user --user 0` (uninstall blocked by MIUI, -1000) | `com.xiaomi.midrop` | ShareMe | user | `pm enable com.xiaomi.midrop` |
| 2026-12-18 | Backup (no phone change): `adb pull` of `/sdcard/MIUI/sound_recorder/call_rec`, 4,373 mp3, 2,452,769,699 bytes, all MD5s verified | – | Call recordings (14 May–17 Dec 2026) → `D:\PhoneBackups\Redmi13\call_rec_2026-12-18\` | user data | n/a (copy only; originals untouched) |
| 2026-12-18 | Emptied file (`: >`): `/sdcard/Android/data/com.android.soundrecorder/files/debug_log/com.android.soundrecorder.log`, 6.29 GB → 0. Internal free 38 → 44 GB | `com.android.soundrecorder` | Sound Recorder debug log | junk | Not restorable, not needed (debug text only; no audio or call history). Regrows; re-empty periodically |
| 2026-12-18 | Deleted file (`rm`): `/sdcard/Download/downloaded_rom/breeze_in_global-ota_full-OS3.0.304.0.WNUINXM-…zip` (4.9 GB). Installed build verified = OS3.0.304.0.WNUINXM. Internal free 44 → 48 GB | – | Applied HyperOS OTA package | junk | Not needed (already installed); re-downloadable via Settings → About phone → updates |
| 2026-12-18 | `pm uninstall` (full; Play-installed) | `com.amazon.avod.thirdpartyclient` | Prime Video | user | Reinstall from Play Store |
| 2026-12-18 | `pm uninstall` (full; Play-installed) | `com.jio.media.ondemand` | JioCinema | user | Reinstall from Play Store |
| 2026-12-18 | `pm uninstall` (full; Play-installed) | `com.jio.jioplay.tv` | JioTV | user | Reinstall from Play Store |
| 2026-12-18 | `pm uninstall` (full; Play-installed) | `com.dezerv.wealth.checkup` | Dezerv | user | Reinstall from Play Store |
| 2026-12-18 | `pm uninstall -k --user 0` | `com.google.android.apps.tachyon` | Google Meet | system | `cmd package install-existing com.google.android.apps.tachyon` |
| 2026-12-18 | `pm uninstall -k --user 0` | `com.miui.misightservice` | MiSight (telemetry; native `misight` daemons are vendor, left alone) | system | `cmd package install-existing com.miui.misightservice` |
| 2026-12-18 | `pm uninstall -k --user 0` | `com.xiaomi.barrage` | Game floating notifications | system | `cmd package install-existing com.xiaomi.barrage` |
| 2026-12-18 | `pm uninstall -k --user 0` | `com.xiaomi.aiasst.vision` | AI subtitles | system | `cmd package install-existing com.xiaomi.aiasst.vision` |
| 2026-12-18 | `pm disable-user --user 0` (uninstall blocked by MIUI, -1000) | `com.miui.screenrecorder` | Mi Screen Recorder | preload | `pm enable com.miui.screenrecorder` |
| 2026-12-18 | `dumpsys deviceidle whitelist +<pkg>` (battery unrestricted → standby bucket EXEMPTED) + `cmd appops set <pkg> 10008 allow` (MIUI Autostart on) | `com.microsoft.windowsintune.companyportal`, `com.azure.authenticator`, `com.microsoft.teams`, `com.microsoft.office.outlook` | Work apps: Company Portal, MS Authenticator, Teams, Outlook (were RARE bucket, Autostart off) | user | `dumpsys deviceidle whitelist -<pkg>` and `cmd appops set <pkg> 10008 ignore` |
| 2026-12-18 | Installed own app **Signal Bar** (`apps/signal-bar`, sideloaded via File Manager: `adb install` blocked by HyperOS without Mi account) + `appops set … SYSTEM_ALERT_WINDOW allow`, `cmd appops set … 10008 allow`, `dumpsys deviceidle whitelist +…` | `com.animeshho.signalbar` | Signal Bar (real signal icon in status bar; no internet permission) | user | `pm uninstall com.animeshho.signalbar` |
| 2026-12-19 | Installed own app **Altitude** (`apps/altitude`, pushed to `/sdcard/Download/Altitude.apk`, user installed it from File Manager and granted precise location in the app). No other settings changed. | `com.animeshho.altitude` | Altitude (GPS height above sea level for the Sikkim trip; location only, no internet permission, GPS only while on screen) | user | `pm uninstall com.animeshho.altitude` |
| 2026-12-19 | Updated **Altitude** to v1.1 (adds a Satellites section; same key, sideloaded over v1.0 via File Manager) | `com.animeshho.altitude` | Altitude | user | `pm uninstall com.animeshho.altitude` (no downgrade path needed) |

## vivo Y28s 5G (mother-in-law) — serial `10BEA71KCX003TN`

| Date | Action | Package | Restore |
|---|---|---|---|
| 2026-12-14 | Installed (user's own offline app, v1433.1, no permissions) | `bong.calendar` "বাংলা ক্যালেন্ডার" | remove: `pm uninstall bong.calendar` |
| 2026-12-14 | Uninstalled for user 0 (`-k`, data kept); replaced by `bong.calendar`. No home-screen widget was placed. | `com.appside.bongcal` (Bangla Calendar 4.0.05f, Play Store) | `cmd package install-existing com.appside.bongcal` |
| 2026-12-14 | Uninstalled for user 0 (`-k`) — vivo/Facebook bloat batch | `com.facebook.appmanager`, `com.facebook.services`, `com.facebook.system`, `com.bbk.iqoo.logsystem`, `android.autoinstalls.config.vivo.devices`, `com.vivo.browser`, `com.vivo.Tips`, `com.vivo.feedback`, `com.vivo.desktopstickers`, `com.yozo.vivo.office`, `com.vivo.unionpay` | `cmd package install-existing <pkg>` |
| 2026-12-14 | **Could not remove/disable** (vivo: `DELETE_FAILED_USER_RESTRICTED`, disable → "no root permission"). Notifications muted; `com.vivo.website` set to standby bucket *restricted* + `RUN_ANY_IN_BACKGROUND ignore`; `com.vivo.appstore` same appop but vivo keeps it EXEMPTED (bucket 5). | `com.vivo.appstore`, `com.vivo.website` | `cmd appops set <pkg> RUN_ANY_IN_BACKGROUND allow; am set-standby-bucket <pkg> active` |
| 2026-12-14 | **Notifications turned off** (POST_NOTIFICATIONS revoked + `user-set user-fixed` so apps can't re-prompt) for every third-party app except WhatsApp, plus noisy system apps (Chrome, Google app, YouTube, Photos, Maps, Gmail, Calendar, Meet, Gemini, Play Store, Files, vivo Gallery/Weather/Themes/iManager/EasyShare/Game/Notes/Music/etc.). Full list: `snapshots/vivo-y28s/2026-12-14/notifications_revoked.txt`. Left ON: WhatsApp, Messages (SMS), dialer/calls, clock, emergency alerts, Android/SystemUI, GMS, system updater. | (68 packages) | per app: `pm clear-permission-flags --user 0 <pkg> android.permission.POST_NOTIFICATIONS user-set user-fixed && pm grant --user 0 <pkg> android.permission.POST_NOTIFICATIONS` — or on the phone: Settings → Notifications → app → Allow |
| 2026-12-14 | **Fully uninstalled** (APK + data; checked first: no device-admin/accessibility/notification-listener rights) | `com.app.bluesun` (CoCoFlix — sideloaded June 2026, requested overlay + install-packages), `com.cleanteam.oneboost` (OneBoost booster) | not restorable from device; reinstall from source (don't) |
| 2026-12-14 | **Removed App clone user** (`pm remove-user 999`). It had 0 cloned apps and 118 KB of empty folders, but ran a 2nd GMS (~130 MB). | user 999 "App clone" | Settings → Apps → App clone re-creates it on demand |
| 2026-12-14 | Animations 0.5× (vivo allows `settings put global` over ADB) | `window_animation_scale`, `transition_animation_scale`, `animator_duration_scale` | `settings put global <key> 1.0` |
| 2026-12-14 | Uninstalled for user 0 (`-k`) | `com.vivo.nps` (satisfaction survey pop-ups), `com.vivo.game` (Game Center), `com.vivo.gamecube` (Ultra Game Mode), `com.vivo.aiengine`, `com.vivo.ai.intellicore` (vivo AI engine — camera tested OK after) | `cmd package install-existing <pkg>` |
| 2026-12-14 | **Could not remove** (`DELETE_FAILED_USER_RESTRICTED`) | `com.vivo.gamewatch`, `com.vivo.smartmultiwindow` | — |
| 2026-12-14 | vivo App Store: suspend / component-disable also refused ("no root permission"). Its home-screen promo folder must be removed by hand. | `com.vivo.appstore` | — |
| 2026-12-14 | Caches trimmed `pm trim-caches 999G`: 63 GB → 34 GB used (42 → 70 GB free) | all apps (EasyShare 14.8 GB, Play Store 6 GB, …) | n/a (caches rebuild) |
| 2026-12-14 | **Google app → Google Go swap.** Google Go installed from Play Store (tapped on phone); then Google app uninstalled for user 0. Verified: Gboard still default, voice typing (com.google.android.tts) intact, no crashes. Assistant role now empty ("Hey Google" / Gemini gone). Google Go notifications pre-blocked per "only SMS + WhatsApp" rule. | `com.google.android.googlequicksearchbox` removed; `com.google.android.apps.searchlite` added | `cmd package install-existing com.google.android.googlequicksearchbox` (then Play Store updates it); uninstall Google Go from Play Store |
| 2026-12-14 | Uninstalled for user 0 (`-k`) — Google Meet (83 MB resident after boot; opened 4× in ~7 weeks). Gmail kept. | `com.google.android.apps.tachyon` | `cmd package install-existing com.google.android.apps.tachyon` |

## Redmi 9A (mother) — serial `4DOVM7AY4DYTQCNJ`

Restore with: `adb -s 4DOVM7AY4DYTQCNJ shell cmd package install-existing <package>` (data kept via `-k`).

| Date | Action | Package | App | Type | Restore |
|---|---|---|---|---|---|
| 2026-12-18 | `pm uninstall -k --user 0` | `com.facebook.appmanager` | Facebook App Manager | system | `cmd package install-existing com.facebook.appmanager` |
| 2026-12-18 | `pm uninstall -k --user 0` | `com.facebook.services` | Facebook Services | system | `cmd package install-existing com.facebook.services` |
| 2026-12-18 | `pm uninstall -k --user 0` | `com.facebook.system` | Facebook App Installer | system | `cmd package install-existing com.facebook.system` |
| 2026-12-18 | `pm uninstall -k --user 0` | `com.miui.msa.global` | MIUI System Ads (MSA) | system | `cmd package install-existing com.miui.msa.global` |
| 2026-12-18 | `pm uninstall -k --user 0` | `com.miui.analytics` | Xiaomi Analytics | system | `cmd package install-existing com.miui.analytics` |
| 2026-12-18 | `pm uninstall -k --user 0` | `com.miui.hybrid` | Quick Apps | system | `cmd package install-existing com.miui.hybrid` |
| 2026-12-18 | `pm uninstall -k --user 0` | `com.miui.hybrid.accessory` | Quick Apps accessory | system | `cmd package install-existing com.miui.hybrid.accessory` |
| 2026-12-18 | `pm uninstall -k --user 0` | `com.xiaomi.mipicks` | GetApps | system | `cmd package install-existing com.xiaomi.mipicks` |
| 2026-12-18 | `pm uninstall -k --user 0` | `com.xiaomi.discover` | System apps updater | system | `cmd package install-existing com.xiaomi.discover` |
| 2026-12-18 | `pm uninstall -k --user 0` | `com.xiaomi.glgm` | Xiaomi Games | system | `cmd package install-existing com.xiaomi.glgm` |
| 2026-12-18 | `pm uninstall -k --user 0` | `com.miui.yellowpage` | Yellow Pages | system | `cmd package install-existing com.miui.yellowpage` |
| 2026-12-18 | `pm uninstall -k --user 0` | `com.mipay.wallet.in` | Mi Pay | system | `cmd package install-existing com.mipay.wallet.in` |
| 2026-12-18 | `pm uninstall -k --user 0` | `com.xiaomi.payment` | Mi payment service | system | `cmd package install-existing com.xiaomi.payment` |
| 2026-12-18 | `pm uninstall -k --user 0` | `com.mint.keyboard` | Mint keyboard | system | `cmd package install-existing com.mint.keyboard` |
| 2026-12-18 | `pm uninstall -k --user 0` | `com.miui.player` | Mi Music | system | `cmd package install-existing com.miui.player` |
| 2026-12-18 | `pm uninstall -k --user 0` | `com.miui.fm` | FM Radio | system | `cmd package install-existing com.miui.fm` |
| 2026-12-18 | `pm uninstall -k --user 0` | `com.miui.fmservice` | FM Radio service | system | `cmd package install-existing com.miui.fmservice` |
| 2026-12-18 | `pm uninstall -k --user 0` | `com.android.egg` | Android easter egg | system | `cmd package install-existing com.android.egg` |
| 2026-12-18 | `pm uninstall -k --user 0` | `com.google.android.apps.subscriptions.red` | Google One | system | `cmd package install-existing com.google.android.apps.subscriptions.red` |
| 2026-12-18 | `pm uninstall -k --user 0` | `com.google.android.projection.gearhead` | Android Auto | system | `cmd package install-existing com.google.android.projection.gearhead` |
| 2026-12-18 | `pm uninstall -k --user 0` | `com.google.android.apps.maps` | Google Maps | system | `cmd package install-existing com.google.android.apps.maps` |
| 2026-12-18 | `pm uninstall -k --user 0` | `com.google.android.apps.nbu.paisa.user` | Google Pay | system | `cmd package install-existing com.google.android.apps.nbu.paisa.user` |
| 2026-12-18 | `pm uninstall -k --user 0` | `com.google.android.gm` | Gmail | system | `cmd package install-existing com.google.android.gm` |
| 2026-12-18 | `pm uninstall -k --user 0` | `com.google.android.apps.googleassistant` | Assistant shortcut | system | `cmd package install-existing com.google.android.apps.googleassistant` |
| 2026-12-18 | `pm uninstall -k --user 0` | `com.google.android.googlequicksearchbox` | Google app | system | `cmd package install-existing com.google.android.googlequicksearchbox` |
| 2026-12-18 | `pm uninstall -k --user 0` | `com.google.ar.lens` | Google Lens | system | `cmd package install-existing com.google.ar.lens` |
| 2026-12-18 | `pm uninstall -k --user 0` | `com.google.android.apps.wellbeing` | Digital Wellbeing | system | `cmd package install-existing com.google.android.apps.wellbeing` |
| 2026-12-18 | `pm uninstall -k --user 0` | `com.mi.android.globalminusscreen` | App Vault | system | `cmd package install-existing com.mi.android.globalminusscreen` |
| 2026-12-18 | `pm uninstall -k --user 0` | `com.miui.weather2` | Weather | system | `cmd package install-existing com.miui.weather2` |
| 2026-12-18 | `pm uninstall -k --user 0` | `com.xiaomi.mi_connect_service` | Mi Connect | system | `cmd package install-existing com.xiaomi.mi_connect_service` |
| 2026-12-18 | `pm uninstall -k --user 0` | `com.milink.service` | MiLink (casting) | system | `cmd package install-existing com.milink.service` |
| 2026-12-18 | `pm uninstall -k --user 0` | `com.xiaomi.miplay_client` | MiPlay | system | `cmd package install-existing com.xiaomi.miplay_client` |
| 2026-12-18 | `pm uninstall -k --user 0` | `com.xiaomi.upnp` | UPnP (casting) | system | `cmd package install-existing com.xiaomi.upnp` |
| 2026-12-18 | `pm uninstall -k --user 0` | `com.xiaomi.midrop` | ShareMe | system | `cmd package install-existing com.xiaomi.midrop` |
| 2026-12-18 | `pm uninstall -k --user 0` | `com.miui.cleaner` | MIUI Cleaner | system | `cmd package install-existing com.miui.cleaner` |
| 2026-12-18 | `pm uninstall -k --user 0` | `com.miui.bugreport` | Feedback | system | `cmd package install-existing com.miui.bugreport` |
| 2026-12-18 | `pm uninstall -k --user 0` | `com.miui.miservice` | Services & feedback | system | `cmd package install-existing com.miui.miservice` |
| 2026-12-18 | `pm uninstall -k --user 0` | `com.miui.cloudbackup` | Mi Cloud backup | system | `cmd package install-existing com.miui.cloudbackup` |
| 2026-12-18 | `pm uninstall -k --user 0` | `com.miui.screenrecorder` | Screen recorder | system | `cmd package install-existing com.miui.screenrecorder` |
| 2026-12-18 | `pm uninstall -k --user 0` | `com.miui.touchassistant` | Quick ball | system | `cmd package install-existing com.miui.touchassistant` |
| 2026-12-18 | `pm uninstall -k --user 0` | `com.xiaomi.scanner` | Scanner | system | `cmd package install-existing com.xiaomi.scanner` |
| 2026-12-18 | `pm uninstall -k --user 0` → **RESTORED same day** (`install-existing`) | `com.android.updater` | MIUI system updater (OTA) | system | Restored. **Never remove on MIUI:** system_server bootloops (see SESSION_LOG) |
| 2026-12-18 | `pm uninstall -k --user 0` | `com.jio.jioplay.tv` | JioTV | user | `cmd package install-existing com.jio.jioplay.tv` |
| 2026-12-18 | `pm uninstall -k --user 0` | `cn.wps.xiaomi.abroad.lite` | WPS Office Lite | user | `cmd package install-existing cn.wps.xiaomi.abroad.lite` |
| 2026-12-18 | `pm uninstall -k --user 0` | `com.google.android.apps.podcasts` | Google Podcasts | user | `cmd package install-existing com.google.android.apps.podcasts` |
| 2026-12-18 | `pm uninstall -k --user 0` | `com.google.android.apps.tachyon` | Google Meet/Duo | user | `cmd package install-existing com.google.android.apps.tachyon` |
| 2026-12-18 | `pm uninstall -k --user 0` | `com.google.android.apps.docs` | Google Drive | user | `cmd package install-existing com.google.android.apps.docs` |
| 2026-12-18 | `pm uninstall -k --user 0` | `com.indus.appstore` | Indus App Store | user | `cmd package install-existing com.indus.appstore` |
| 2026-12-18 | `pm uninstall -k --user 0` | `com.google.android.videos` | Google TV | user | `cmd package install-existing com.google.android.videos` |
| 2026-12-18 | `pm uninstall -k --user 0` | `com.google.android.apps.photos` | Google Photos | user | `cmd package install-existing com.google.android.apps.photos` |
| 2026-12-18 | `pm uninstall -k --user 0` | `com.adobe.reader` | Adobe Acrobat Reader | user | `cmd package install-existing com.adobe.reader` |
| 2026-12-18 | `pm uninstall -k --user 0` | `com.mi.global.shop` | Mi Store | user | `cmd package install-existing com.mi.global.shop` |
| 2026-12-18 | `pm uninstall -k --user 0` | `com.google.android.apps.youtube.music` | YouTube Music | user | `cmd package install-existing com.google.android.apps.youtube.music` |
| 2026-12-18 | `pm disable-user --user 0` (uninstall blocked, -1000) | `com.miui.android.fashiongallery` | Wallpaper carousel | user | `pm enable com.miui.android.fashiongallery` |
| 2026-12-18 | Animations 0.5× (window, transition, animator), set by the user in Developer options (ADB write blocked) | – | Animation scales | setting | Developer options → Drawing → set each back to 1x |

## Redmi TV (MiTV-AXFR0) — ADB `192.168.29.93:5555`

Use: the TV is a pure display for the Jio STB on HDMI 1; the user approved removing everything not needed for HDMI (2026-12-19).

| Date | Action | Package | What | Type | Restore |
|---|---|---|---|---|---|
| 2026-12-19 | `pm uninstall -k --user 0` | `com.netflix.ninja` | Netflix | system (updated) | `cmd package install-existing com.netflix.ninja` |
| 2026-12-19 | `pm uninstall -k --user 0` | `com.amazon.amazonvideo.livingroom` | Prime Video | system (updated) | `cmd package install-existing com.amazon.amazonvideo.livingroom` |
| 2026-12-19 | `pm uninstall -k --user 0` | `com.google.android.youtube.tv` | YouTube | system (updated) | `cmd package install-existing com.google.android.youtube.tv` |
| 2026-12-19 | `pm uninstall -k --user 0` | `com.google.android.youtube.tvmusic` | YouTube Music | system (updated) | `cmd package install-existing com.google.android.youtube.tvmusic` |
| 2026-12-19 | `pm uninstall -k --user 0` | `in.startv.hotstar` | JioHotstar | user (Play) | `cmd package install-existing in.startv.hotstar` |
| 2026-12-19 | `pm uninstall -k --user 0` | `com.sonyliv` | SonyLIV | user (Play) | `cmd package install-existing com.sonyliv` |
| 2026-12-19 | `pm uninstall -k --user 0` | `com.google.android.videos` | Google TV (Play Movies; registers a TV input) | system (updated) | `cmd package install-existing com.google.android.videos` |
| 2026-12-19 | `pm uninstall -k --user 0` | `com.google.android.play.games` | Play Games | system (updated) | `cmd package install-existing com.google.android.play.games` |
| 2026-12-19 | `pm uninstall -k --user 0` | `com.google.android.apps.mediashell` | Chromecast built-in (the JioSTB still casts) | system (updated) | `cmd package install-existing com.google.android.apps.mediashell` |
| 2026-12-19 | `pm uninstall -k --user 0` | `com.google.android.backdrop` | Ambient screensaver | system (updated) | `cmd package install-existing com.google.android.backdrop` |
| 2026-12-19 | `pm uninstall -k --user 0` | `com.google.android.tvrecommendations` | Home-screen recommendations | system (updated) | `cmd package install-existing com.google.android.tvrecommendations` |
| 2026-12-19 | `pm uninstall -k --user 0` | `com.google.android.katniss` | Google Assistant / voice search | system (updated) | `cmd package install-existing com.google.android.katniss` |
| 2026-12-19 | `pm uninstall -k --user 0` | `com.google.android.marvin.talkback` | TalkBack | system (updated) | `cmd package install-existing com.google.android.marvin.talkback` |
| 2026-12-19 | `pm uninstall -k --user 0` | `com.google.android.tts` | Google text-to-speech | system (updated) | `cmd package install-existing com.google.android.tts` |
| 2026-12-19 | `pm uninstall -k --user 0` | `android.autoinstalls.config.xioami.dangal` | Play auto-install config (pushes OTT apps) | system (updated) | `cmd package install-existing android.autoinstalls.config.xioami.dangal` |
| 2026-12-19 | `pm uninstall -k --user 0` | `com.xm.webcontent` | Xiaomi web content | system (updated) | `cmd package install-existing com.xm.webcontent` |
| 2026-12-19 | `pm uninstall -k --user 0` | `com.mitv.tvhome.atv` | PatchWall (Xiaomi home screen) | system (updated) | `cmd package install-existing com.mitv.tvhome.atv` |
| 2026-12-19 | `pm uninstall -k --user 0` | `com.miui.tv.analytics` | Xiaomi TV analytics | system | `cmd package install-existing com.miui.tv.analytics` |
| 2026-12-19 | `pm uninstall -k --user 0` | `com.xiaomi.mimusic2` | Mi Music | system | `cmd package install-existing com.xiaomi.mimusic2` |
| 2026-12-19 | `pm uninstall -k --user 0` | `com.xiaomi.mitv.handbook` | Xiaomi TV handbook | user | `cmd package install-existing com.xiaomi.mitv.handbook` |
| 2026-12-19 | `adb install` own app (source `apps/hdmi-home`, v1.0) | `com.animeshho.hdmihome` | HDMI Home: home screen that forwards to HDMI (Home ×2 → Settings) | user (own) | see undo order below |
| 2026-12-19 | `cmd role add-role-holder --user 0 android.app.role.HOME com.animeshho.hdmihome 0` (+ `set-home-activity`) | – | Default home → HDMI Home | setting | `cmd role add-role-holder --user 0 android.app.role.HOME com.google.android.tvlauncher 0` |
| 2026-12-19 | `pm uninstall -k --user 0` | `com.google.android.tvlauncher` | Google TV home screen (replaced by HDMI Home) | system (updated) | `cmd package install-existing com.google.android.tvlauncher` |

**Undo HDMI Home (order matters, or the TV is left with no home screen):** 1) `cmd package install-existing com.google.android.tvlauncher` 2) `cmd role add-role-holder --user 0 android.app.role.HOME com.google.android.tvlauncher 0` 3) `adb -s 192.168.29.93:5555 uninstall com.animeshho.hdmihome`.
