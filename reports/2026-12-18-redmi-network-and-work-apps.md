# Redmi 13 5G: network, calling and work-app check (2026-12-18)

Read-only investigation, no changes made. Uptime 3 d 23 h (last reboot 14 Dec 02:34).
Sources: `dumpsys telephony.registry` (service-state history 16–18 Dec), radio logcat (17 Dec 20:00 → 18 Dec 02:02),
`dumpsys wifi` (connection/disconnect events since 14 Dec), `dumpsys connectivity`, `carrier_config`, app standby buckets, appops, deviceidle whitelist.
Raw dumps kept out of the repo (they contain IP/MAC/SIM identifiers).

## SIM / cellular
- One SIM: Jio in slot 1 (slot 2 empty). Network: **Jio True5G, 5G standalone (NR SA)**.
- Signal at home is weak: **RSRP −103 dBm, SINR 1 dB → Android level 1 ("poor")**, but HyperOS draws **4 bars** (`miuiLevel=4`). The bar icon overstates the signal.
- Carrier config: **VoNR disabled** (`vonr_enabled_bool=false`), VoLTE and Wi-Fi calling available. So on 5G SA, every call needs a fallback to 4G (EPS fallback) at call setup. On a weak SA cell this step is a known cause of incoming calls never ringing.
- No out-of-service periods in the 16–18 Dec history. Brief 4G (LTE) dips on 16 Dec 21:50 and 17 Dec 22:11.

## Wi-Fi calling (IMS)
- IMS stayed registered the whole time in the 6-hour radio log (no de-registration).
- It moves between Wi-Fi (IWLAN) and cellular many times a day, e.g. 17 Dec 10:38, 10:41, 10:44, 10:49, 11:02, 11:11, 11:14, 20:41–20:43 (4 switches in 2 min).
- The Wi-Fi-calling preference (Wi-Fi vs mobile preferred) can't be read over ADB (SIM table is phone-UID only).

## Home Wi-Fi
| SSID | Band | Device (OUI) | Events since 14 Dec |
|---|---|---|---|
| ATH | 5 GHz (ch. 5785) | main router, LAN 192.168.29.x | 14 connects |
| ATHBroadband | 2.4 GHz (ch. 2447) | **separate device** on the same LAN | 9 connects |
| Tata Motors 0000 | 5 GHz | car (Android Auto) | 7 |

- Near the router the link is excellent (−52 dBm, 433 Mbps, Wi-Fi 5).
- Drops happen at the edge: phone gives up on ATH at **−83 to −89 dBm** (link speed 32 Mbps) and on ATHBroadband at **−91 dBm** (7 Mbps). 16 Dec 18:49–19:34: 6 disconnects in 45 min.
- Because the two access points use **different names**, the phone can't roam. Each switch is a full disconnect → new IP → the Wi-Fi-calling tunnel is rebuilt (or the call moves to the weak 5G SA). Calls arriving during that gap, or while the phone is clinging to a −85 dBm link, are the likely "network shown but nobody can reach me" cases.
- Internet validation passed on every connection (61/61). No always-on VPN (Tailscale installed, not running). Private DNS automatic.

## Work apps (Teams, Outlook, Intune Company Portal, authenticators)
| App | Standby bucket | MIUI Autostart | Battery unrestricted |
|---|---|---|---|
| Teams | **RARE** | **off** | no |
| Company Portal | **RARE** | **off** | no |
| MS Authenticator | **RARE** | **off** | no |
| Okta Verify | **RARE** | **off** | no |
| RSA SecurID | **RARE** (notifications blocked) | **off** | no |
| Outlook | ACTIVE | **off** | no |
| Duo | ACTIVE | **off** | no |
| WhatsApp (reference) | EXEMPTED | on | yes |

- RARE bucket = background jobs about once a day and deferred network. With Autostart off and battery optimisation on, Company Portal's background compliance check-ins and the authenticators' push approvals can be delayed. That matches "sometimes validation with Company Portal fails".
- Teams and Outlook start Company Portal's Intune policy process (`omadm_client_process`, ~150–165 MB) on demand. It's a low-priority cached process and was killed for memory 5 times between 01:54 and 02:00. That hour included our uninstall and package work, which makes such kills more likely, so it isn't proof of a normal rate.

## Recommendations (pending user decision)
1. **Work apps:** Autostart ON + Battery saver "No restrictions" for Company Portal, Authenticator, Teams, Outlook (and Okta/Duo/RSA if used). Partly doable over ADB (`dumpsys deviceidle whitelist +pkg`, MIUI autostart appop 10008); otherwise in Settings → Apps.
2. **Home Wi-Fi:** give ATHBroadband the same name and password as ATH (or set it up as an access point or mesh node) so the phone roams instead of disconnecting, or move it to cover the weak rooms.
3. **Cellular at home:** test Preferred network type = 4G/LTE (direct VoLTE, no 5G-SA fallback step). Only a phone-side toggle; reversible.
4. Restart the phone (also realises today's removals).
