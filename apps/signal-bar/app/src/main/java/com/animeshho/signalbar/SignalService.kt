package com.animeshho.signalbar

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.drawable.Icon
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.SystemClock
import android.provider.Settings
import android.service.quicksettings.TileService
import android.telephony.ServiceState
import android.telephony.SignalStrength
import android.telephony.TelephonyCallback
import android.telephony.TelephonyManager

/** Foreground service: listens to the modem, drives the overlay, notification and tile. */
class SignalService : Service() {

    companion object {
        const val ACTION_TOGGLE_BAR = "com.animeshho.signalbar.TOGGLE_BAR"
        const val ACTION_REFRESH = "com.animeshho.signalbar.REFRESH"
        private const val CHANNEL = "signal"
        private const val NOTIF_ID = 1
        private const val MIN_NOTIF_INTERVAL_MS = 3000L

        fun start(ctx: Context, action: String? = null) {
            val i = Intent(ctx, SignalService::class.java).setAction(action)
            ctx.startForegroundService(i)
        }

        /** Opens the screen that holds "Preferred network type" (4G / 5G). */
        fun switchIntent(): Intent =
            Intent(Settings.ACTION_NETWORK_OPERATOR_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }

    private lateinit var tm: TelephonyManager
    private lateinit var overlay: Overlay
    private val main = Handler(Looper.getMainLooper())
    private var lastSS: ServiceState? = null
    private var lastSig: SignalStrength? = null
    private var lastNotified: Reading? = null
    private var lastNotifyAt = 0L
    private var notifyPending = false

    private val callback = object : TelephonyCallback(),
        TelephonyCallback.SignalStrengthsListener,
        TelephonyCallback.ServiceStateListener {
        override fun onSignalStrengthsChanged(s: SignalStrength) { lastSig = s; recompute() }
        override fun onServiceStateChanged(s: ServiceState) { lastSS = s; recompute() }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        val nm = getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL, getString(R.string.channel_name), NotificationManager.IMPORTANCE_LOW).apply {
                description = getString(R.string.channel_desc)
                setShowBadge(false)
            }
        )
        startForeground(NOTIF_ID, buildNotification(LiveState.current), ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)

        overlay = Overlay(this)
        if (Prefs.barEnabled(this)) overlay.show()

        tm = getSystemService(TelephonyManager::class.java)
        tm.registerTelephonyCallback(mainExecutor, callback)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_TOGGLE_BAR -> {
                val on = !Prefs.barEnabled(this)
                Prefs.setBarEnabled(this, on)
                if (on) overlay.show() else overlay.hide()
                pushNotification(force = true)
            }
            ACTION_REFRESH -> {
                if (Prefs.barEnabled(this)) { overlay.hide(); overlay.show() } else overlay.hide()
                pushNotification(force = true)
            }
        }
        return START_STICKY
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        overlay.onConfigurationChanged()
    }

    override fun onDestroy() {
        runCatching { tm.unregisterTelephonyCallback(callback) }
        overlay.hide()
        main.removeCallbacksAndMessages(null)
        super.onDestroy()
    }

    private fun recompute() {
        val r = Signal.read(lastSS, lastSig)
        val prev = LiveState.current
        LiveState.publish(r)
        History.save(this, r)
        overlay.update(r)
        if (prev.tech != r.tech || prev.quality != r.quality || prev.shortText() != r.shortText()) {
            TileService.requestListeningState(this, ComponentName(this, SignalTileService::class.java))
        }
        pushNotification(force = false)
    }

    /** Rate-limits notification updates to one every few seconds. */
    private fun pushNotification(force: Boolean) {
        val now = SystemClock.elapsedRealtime()
        val wait = MIN_NOTIF_INTERVAL_MS - (now - lastNotifyAt)
        if (!force && wait > 0) {
            if (!notifyPending) {
                notifyPending = true
                main.postDelayed({ notifyPending = false; pushNotification(force = true) }, wait)
            }
            return
        }
        val r = LiveState.current
        if (!force && r == lastNotified) return
        lastNotified = r
        lastNotifyAt = now
        getSystemService(NotificationManager::class.java).notify(NOTIF_ID, buildNotification(r))
    }

    private fun buildNotification(r: Reading): Notification {
        val open = PendingIntent.getActivity(
            this, 0, Intent(this, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE,
        )
        val switch = PendingIntent.getActivity(this, 1, switchIntent(), PendingIntent.FLAG_IMMUTABLE)
        val toggle = PendingIntent.getService(
            this, 2, Intent(this, SignalService::class.java).setAction(ACTION_TOGGLE_BAR),
            PendingIntent.FLAG_IMMUTABLE,
        )

        val title = if (!r.inService) "No mobile service"
        else if (r.rsrp == null) "${r.tech} · measuring…"
        else "${r.tech} · ${dbm(r.rsrp)} dBm · ${r.quality.label}"

        val detail = buildList {
            if (r.snr != null) add("Noise margin ${r.snr} dB")
            if (r.inService) add(if (r.callsViaWifi) "Calls: Wi-Fi" else "Calls: mobile (${r.tech})")
        }.joinToString(" · ")

        val other = if (r.tech == "5G") "4G" else "5G"
        val big = buildString {
            append(detail)
            History.describe(this@SignalService, other)?.let { append("\nLast ").append(it) }
        }

        return Notification.Builder(this, CHANNEL)
            .setSmallIcon(statusIcon(r))
            .setColor(r.quality.color)
            .setContentTitle(title)
            .setContentText(detail)
            .setStyle(Notification.BigTextStyle().bigText(big))
            .setContentIntent(open)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setShowWhen(false)
            .setCategory(Notification.CATEGORY_STATUS)
            .setVisibility(Notification.VISIBILITY_PUBLIC)
            .addAction(Notification.Action.Builder(null, "Switch 4G/5G", switch).build())
            .addAction(
                Notification.Action.Builder(
                    null, if (Prefs.barEnabled(this)) "Hide icon" else "Show icon", toggle,
                ).build()
            )
            .build()
    }

    /** Small status-bar icon: radio type on top, dBm (without the minus) below. */
    private fun statusIcon(r: Reading): Icon {
        if (r.rsrp == null) return Icon.createWithResource(this, R.drawable.ic_stat_signal)
        val size = 96
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        p.textSize = 40f
        c.drawText(r.tech, size / 2f, 38f, p)
        p.textSize = 50f
        c.drawText("${-r.rsrp}", size / 2f, 90f, p)
        return Icon.createWithBitmap(bmp)
    }
}
