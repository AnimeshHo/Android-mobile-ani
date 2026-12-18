# Redmi 13 5G: second-pass review (2026-12-14, 13:00)

Snapshot: `snapshots/2026-12-14-session2/`. Read-only; no changes made.

## State at 10.5 h uptime
| Metric | Baseline (22 d uptime) | Now (10.5 h) |
|---|---|---|
| MemAvailable | 2.19 GB | 2.23 GB |
| Swap used | 2.26 GB | 1.29 GB (ZRAM 368 MB physical) |
| Enabled packages | 498 | 469 |
| /data | 70% (32 GB free) | 62% (40 GB free) |

## Storage findings
| Item | Size | Notes |
|---|---|---|
| Sound Recorder debug log `Android/data/com.android.soundrecorder/files/debug_log/com.android.soundrecorder.log` | **6.1 GB** | A single, never-rotated log file, growing since 2026-05-14. Each time the recorder runs (after every auto-recorded call) it rescans all recordings and logs one line per file. Pure junk. Truncate it. It will regrow. |
| OTA package `Download/downloaded_rom/breeze_in_global-ota_full-OS3.0.304.0…zip` | **4.7 GB** | Already installed (the running build is OS3.0.304.0.WNUINXM). Safe to delete. |
| Call recordings `MIUI/sound_recorder/call_rec` | 2.3 GB, 4,330 files (since 2026-05-14) | Auto call recording is on. |
| Recorder mirror `Android/data/com.android.soundrecorder/files/.backup/call_rec` | 2.3 GB | Appears to duplicate call_rec. Verify, and back up to the PC first. |
| Gallery thumbnail cache `Android/data/com.miui.gallery/files/gallery_disk_cache` | 2.8 GB | Not removed by trim-caches (it sits under files/). Rebuilds on demand. |
| WhatsApp media | 13 GB (video 6.8, images 2.9, docs 2.1) | User-managed: WhatsApp → Settings → Storage. |

## RAM / background candidates
- **Google Meet** `com.google.android.apps.tachyon`: 0 launches in the yearly window but resident (152 MB RSS, 63 MB PSS).
- **Group B, still present, never or barely used:** Play Music, Play Movies, Fit, Sheets, NotebookLM (2 launches), YouTube Music (1 launch).
- **Group C, never opened:** PANKAJLADHA (`com.pankajladha`, an online-coaching app restored from Play at phone setup on 2024-07-21), Perplexity, Dezerv, Adobe Scan, JioCinema, JioTV, Prime Video, Mi Screen Recorder.
- **Xiaomi, low risk:** `com.miui.misightservice` (MiSight diagnostics/telemetry, 89 MB RSS), `com.xiaomi.barrage` (game floating notifications), `com.xiaomi.aiasst.vision` (AI subtitles).
- **User's call:** Google Photos (1 launch this year, 210 MB RSS; matters only if Photos backup is used), Telegram (last opened 2026-11-14, 168 MB RSS), Keep (last opened 2026-10-06, 184 MB RSS).
- **Keep:** Android Auto (77 h use, last used 2026-12-13), Joyose (performance/thermal profiles), Xiaomi interconnect (`mi_connect_service`, `milink`, `hypercomm`) if Xiaomi earbuds, casting or Xiaomi devices are used.

## Update 2026-12-18: unused-app report (usage window 21 Jul – 18 Dec 2026)

Source: `dumpsys usagestats` yearly bucket (covers only ~5 months), `dumpsys diskstats` (approx. app + data size; unreliable for shared-UID Xiaomi system apps), `ps` RSS.

**A. Not opened once in the window → recommended for removal**
| App | Package | Type | Approx. size | Running now |
|---|---|---|---|---|
| Prime Video | com.amazon.avod.thirdpartyclient | Play | 419 MB | – |
| Adobe Scan | com.adobe.scan.android | Play | 260 MB | – |
| Perplexity | ai.perplexity.app.android | Play | 211 MB | – |
| Google Sheets | com.google.android.apps.docs.editors.sheets | Play | ~173 MB | – |
| Google Meet | com.google.android.apps.tachyon | system | 162 MB | – (63 MB PSS on 12-14) |
| JioCinema | com.jio.media.ondemand | Play | 144 MB | 69 MB |
| JioTV | com.jio.jioplay.tv | Play | 118 MB | – |
| Dezerv | com.dezerv.wealth.checkup | Play | 94 MB | – |
| Google Fit | com.google.android.apps.fitness | Play | 83 MB | – |
| Google TV / Play Movies | com.google.android.videos | system | 65 MB | – |
| PANKAJLADHA | com.pankajladha | Play | 63 MB | – |
| Google Play Music (service shut down 2020) | com.google.android.music | Play | 13 MB | – |
| Mi Screen Recorder | com.miui.screenrecorder | preload | small | – |
| MiSight (telemetry) | com.miui.misightservice | system | small | misight daemons |
| Game floating notifications | com.xiaomi.barrage | system | small | – |
| AI subtitles | com.xiaomi.aiasst.vision | system | small | – |

**B. Rarely used → user's call:** NotebookLM (2 opens, last 16 Aug), YouTube Music (1, 20 Sep), Keep (2, 6 Oct), Telegram (30, 14 Nov), Google Photos (2 opens, last 14 Dec, ~983 MB; backup may run without opening).
**C. Xiaomi interconnect, always running (~160 MB RSS):** mi_connect_service (55 MB), milink (60 MB), hypercomm (52 MB): needed for Xiaomi casting/sharing/earbuds.
**D. Used → keep:** Amazon Shopping (121 launches), Adobe Acrobat (72), Jio-bp pulse (30), MyJio (24), Android Auto.
