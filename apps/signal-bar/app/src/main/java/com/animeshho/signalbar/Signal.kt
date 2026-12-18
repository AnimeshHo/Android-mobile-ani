package com.animeshho.signalbar

import android.content.Context
import android.telephony.AccessNetworkConstants
import android.telephony.CellInfo
import android.telephony.CellSignalStrengthGsm
import android.telephony.CellSignalStrengthLte
import android.telephony.CellSignalStrengthNr
import android.telephony.CellSignalStrengthWcdma
import android.telephony.NetworkRegistrationInfo
import android.telephony.ServiceState
import android.telephony.SignalStrength
import android.telephony.TelephonyManager
import kotlin.math.min

/** Signal quality buckets. Colour is what the top strip and label use. */
enum class Quality(val label: String, val color: Int, val bars: Int) {
    EXCELLENT("Excellent", 0xFF2E9E3A.toInt(), 4),
    GOOD("Good", 0xFF7CB342.toInt(), 3),
    FAIR("Fair", 0xFFFFA000.toInt(), 2),
    POOR("Poor", 0xFFE53935.toInt(), 1),
    NONE("No signal", 0xFF757575.toInt(), 0);
}

/** One measurement of the serving cell, as reported by the modem. */
data class Reading(
    val tech: String,        // "5G", "4G", "3G", "2G" or "—"
    val rsrp: Int?,          // dBm (RSCP/RSSI for 3G/2G)
    val rsrq: Int?,          // dB
    val snr: Int?,           // dB (SS-SINR for 5G, RS-SNR for 4G)
    val quality: Quality,
    val callsViaWifi: Boolean,
    val inService: Boolean,
    val time: Long = System.currentTimeMillis(),
) {
    /** Short text for the status-bar label, e.g. "4G −97". */
    fun shortText(): String =
        if (!inService || rsrp == null) "No svc" else "$tech ${dbm(rsrp)}"

    companion object {
        val EMPTY = Reading("—", null, null, null, Quality.NONE, false, false, 0)
    }
}

/** Formats a dBm value with a real minus sign. */
fun dbm(v: Int): String = if (v < 0) "−${-v}" else "$v"

object Signal {
    private fun valid(v: Int) = v != CellInfo.UNAVAILABLE && v != Int.MAX_VALUE

    /**
     * Thresholds (RSRP, dBm):  ≥ −85 excellent · ≥ −95 good · ≥ −105 fair · below poor.
     * A noisy cell (SNR/SINR below 3 dB) drops one level: a strong but noisy signal still loses calls.
     */
    fun classify(rsrp: Int?, snr: Int?): Quality {
        if (rsrp == null) return Quality.NONE
        var level = when {
            rsrp >= -85 -> 0
            rsrp >= -95 -> 1
            rsrp >= -105 -> 2
            else -> 3
        }
        if (snr != null && snr < 3) level = min(3, level + 1)
        return Quality.entries[level]
    }

    private fun techName(networkType: Int): String? = when (networkType) {
        TelephonyManager.NETWORK_TYPE_NR -> "5G"
        TelephonyManager.NETWORK_TYPE_LTE -> "4G"
        TelephonyManager.NETWORK_TYPE_UMTS, TelephonyManager.NETWORK_TYPE_HSDPA,
        TelephonyManager.NETWORK_TYPE_HSUPA, TelephonyManager.NETWORK_TYPE_HSPA,
        TelephonyManager.NETWORK_TYPE_HSPAP, TelephonyManager.NETWORK_TYPE_TD_SCDMA -> "3G"
        TelephonyManager.NETWORK_TYPE_GSM, TelephonyManager.NETWORK_TYPE_GPRS,
        TelephonyManager.NETWORK_TYPE_EDGE -> "2G"
        else -> null
    }

    fun read(ss: ServiceState?, sig: SignalStrength?): Reading {
        val nris = ss?.networkRegistrationInfoList.orEmpty()

        // Which radio carries voice on the mobile side (CS domain, cellular transport).
        val voiceNri = nris.firstOrNull {
            it.transportType == AccessNetworkConstants.TRANSPORT_TYPE_WWAN &&
                (it.domain and NetworkRegistrationInfo.DOMAIN_CS) != 0 && it.isNetworkRegistered
        }
        val dataNri = nris.firstOrNull {
            it.transportType == AccessNetworkConstants.TRANSPORT_TYPE_WWAN &&
                (it.domain and NetworkRegistrationInfo.DOMAIN_PS) != 0 && it.isNetworkRegistered
        }
        // IMS over Wi-Fi registers a PS domain on the WLAN transport (IWLAN): that is "VoWiFi".
        val viaWifi = nris.any {
            it.transportType == AccessNetworkConstants.TRANSPORT_TYPE_WLAN && it.isNetworkRegistered
        }
        val inService = ss?.state == ServiceState.STATE_IN_SERVICE

        var nr: CellSignalStrengthNr? = null
        var lte: CellSignalStrengthLte? = null
        var wcdma: CellSignalStrengthWcdma? = null
        var gsm: CellSignalStrengthGsm? = null
        sig?.cellSignalStrengths?.forEach {
            when (it) {
                is CellSignalStrengthNr -> nr = it
                is CellSignalStrengthLte -> lte = it
                is CellSignalStrengthWcdma -> wcdma = it
                is CellSignalStrengthGsm -> gsm = it
            }
        }

        val tech = techName(voiceNri?.accessNetworkTechnology ?: -1)
            ?: techName(dataNri?.accessNetworkTechnology ?: -1)
            ?: when {
                nr != null -> "5G"
                lte != null -> "4G"
                wcdma != null -> "3G"
                gsm != null -> "2G"
                else -> "—"
            }

        var rsrp: Int? = null
        var rsrq: Int? = null
        var snr: Int? = null
        val n = nr
        val l = lte
        if (tech == "5G" && n != null && valid(n.ssRsrp)) {
            rsrp = n.ssRsrp
            rsrq = n.ssRsrq.takeIf(::valid)
            snr = n.ssSinr.takeIf(::valid)
        } else if (l != null && valid(l.rsrp)) {
            rsrp = l.rsrp
            rsrq = l.rsrq.takeIf(::valid)
            snr = l.rssnr.takeIf(::valid)
        } else if (n != null && valid(n.ssRsrp)) {
            rsrp = n.ssRsrp
            rsrq = n.ssRsrq.takeIf(::valid)
            snr = n.ssSinr.takeIf(::valid)
        } else {
            wcdma?.dbm?.takeIf(::valid)?.let { rsrp = it }
                ?: gsm?.dbm?.takeIf(::valid)?.let { rsrp = it }
        }
        // Normalise vendors that report RSRP as a positive number.
        rsrp = rsrp?.let { if (it > 0) -it else it }

        val quality = if (!inService) Quality.NONE else classify(rsrp, snr)
        return Reading(tech, rsrp, rsrq, snr, quality, viaWifi, inService)
    }
}

/** Last reading per radio type, so 5G and 4G can be compared after switching. */
object History {
    private const val PREFS = "history"

    fun save(ctx: Context, r: Reading) {
        if (r.rsrp == null || (r.tech != "5G" && r.tech != "4G")) return
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putInt("${r.tech}_rsrp", r.rsrp)
            .putInt("${r.tech}_snr", r.snr ?: Int.MIN_VALUE)
            .putString("${r.tech}_q", r.quality.name)
            .putLong("${r.tech}_t", r.time)
            .apply()
    }

    /** e.g. "5G last: −103 dBm, Poor (14 min ago)" or null if never seen. */
    fun describe(ctx: Context, tech: String): String? {
        val p = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val t = p.getLong("${tech}_t", 0)
        if (t == 0L) return null
        val rsrp = p.getInt("${tech}_rsrp", 0)
        val q = runCatching { Quality.valueOf(p.getString("${tech}_q", "NONE")!!) }.getOrDefault(Quality.NONE)
        return "$tech: ${dbm(rsrp)} dBm, ${q.label} (${ago(t)})"
    }

    fun ago(t: Long): String {
        val s = (System.currentTimeMillis() - t) / 1000
        return when {
            s < 60 -> "now"
            s < 3600 -> "${s / 60} min ago"
            s < 86400 -> "${s / 3600} h ago"
            else -> "${s / 86400} d ago"
        }
    }
}

/** User options. */
object Prefs {
    private fun p(ctx: Context) = ctx.getSharedPreferences("settings", Context.MODE_PRIVATE)
    /** Master switch: the signal icon in the status bar. */
    fun barEnabled(ctx: Context) = p(ctx).getBoolean("bar", true)
    fun setBarEnabled(ctx: Context, v: Boolean) = p(ctx).edit().putBoolean("bar", v).apply()
    /** Show the dBm number after the bars. */
    fun dbmEnabled(ctx: Context) = p(ctx).getBoolean("dbm", false)
    fun setDbmEnabled(ctx: Context, v: Boolean) = p(ctx).edit().putBoolean("dbm", v).apply()
    /** Thin colour strip along the very top edge. */
    fun stripEnabled(ctx: Context) = p(ctx).getBoolean("strip2", false)
    fun setStripEnabled(ctx: Context, v: Boolean) = p(ctx).edit().putBoolean("strip2", v).apply()
}

/** In-process live state shared by the service, activity and tile. */
object LiveState {
    @Volatile var current: Reading = Reading.EMPTY
    private val listeners = mutableSetOf<(Reading) -> Unit>()
    fun addListener(l: (Reading) -> Unit) { synchronized(listeners) { listeners.add(l) } }
    fun removeListener(l: (Reading) -> Unit) { synchronized(listeners) { listeners.remove(l) } }
    fun publish(r: Reading) {
        current = r
        val copy = synchronized(listeners) { listeners.toList() }
        copy.forEach { it(r) }
    }
}
