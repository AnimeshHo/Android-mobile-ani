package com.animeshho.signalbar

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Switch
import android.widget.TextView

/** Simple status screen + switches. Built in code (no layout XML, no libraries). */
class MainActivity : Activity() {

    private lateinit var card: LinearLayout
    private lateinit var big: TextView
    private lateinit var sub: TextView
    private lateinit var calls: TextView
    private lateinit var last5g: TextView
    private lateinit var last4g: TextView
    private lateinit var permOverlay: Button
    private lateinit var permNotif: Button

    private val listener: (Reading) -> Unit = { r -> runOnUiThread { render(r) } }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        actionBar?.hide()
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(48), dp(20), dp(24))
        }

        root.addView(TextView(this).apply {
            text = getString(R.string.app_name)
            textSize = 24f
            typeface = Typeface.DEFAULT_BOLD
        })
        root.addView(TextView(this).apply {
            text = "Real mobile signal, measured by the modem. HyperOS's own bars are not used."
            textSize = 13f
            setPadding(0, dp(4), 0, dp(16))
        })

        card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(16), dp(18), dp(16))
        }
        big = TextView(this).apply { textSize = 30f; typeface = Typeface.DEFAULT_BOLD; setTextColor(Color.WHITE) }
        sub = TextView(this).apply { textSize = 15f; setTextColor(Color.WHITE) }
        calls = TextView(this).apply { textSize = 15f; setTextColor(Color.WHITE); setPadding(0, dp(6), 0, 0) }
        card.addView(big); card.addView(sub); card.addView(calls)
        root.addView(card)

        root.addView(section("Last seen on each network"))
        last5g = TextView(this).apply { textSize = 15f }
        last4g = TextView(this).apply { textSize = 15f }
        root.addView(last5g); root.addView(last4g)

        root.addView(Button(this).apply {
            text = "Switch 4G / 5G (opens SIM settings)"
            setOnClickListener { startActivity(SignalService.switchIntent()) }
        })

        root.addView(section("Display"))
        fun option(label: String, get: () -> Boolean, set: (Boolean) -> Unit) = Switch(this).apply {
            text = label
            textSize = 15f
            setPadding(0, dp(6), 0, dp(6))
            isChecked = get()
            setOnCheckedChangeListener { _, on ->
                set(on)
                SignalService.start(this@MainActivity, SignalService.ACTION_REFRESH)
            }
        }
        root.addView(option("Real signal icon in the status bar (4G ▂▄▆█)",
            { Prefs.barEnabled(this) }, { Prefs.setBarEnabled(this, it) }))
        root.addView(option("Show dBm number next to the bars",
            { Prefs.dbmEnabled(this) }, { Prefs.setDbmEnabled(this, it) }))
        root.addView(option("Thin colour strip along the top edge",
            { Prefs.stripEnabled(this) }, { Prefs.setStripEnabled(this, it) }))

        root.addView(section("Permissions"))
        permOverlay = Button(this).apply {
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
            }
        }
        permNotif = Button(this).apply {
            setOnClickListener { requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1) }
        }
        root.addView(permOverlay); root.addView(permNotif)

        root.addView(section("What the colours mean"))
        root.addView(TextView(this).apply {
            textSize = 14f
            text = "Signal strength (RSRP):\n" +
                "  4 bars, green        better than −85 dBm (excellent)\n" +
                "  3 bars, light green  −85 to −95 dBm (good)\n" +
                "  2 bars, amber        −95 to −105 dBm (fair, calls usually OK)\n" +
                "  1 bar, red             below −105 dBm (poor, calls may fail)\n" +
                "A noise margin under 3 dB lowers the rating one step.\n\n" +
                "Calls: Wi-Fi = Wi-Fi calling (VoWiFi) is carrying your calls.\n" +
                "Android only measures the network the phone is set to, so after switching 4G↔5G " +
                "the other one shows its last reading."
        })

        setContentView(ScrollView(this).apply { addView(root) })
        SignalService.start(this)
    }

    private fun section(title: String) = TextView(this).apply {
        text = title
        textSize = 16f
        typeface = Typeface.DEFAULT_BOLD
        setPadding(0, dp(22), 0, dp(6))
    }

    override fun onResume() {
        super.onResume()
        LiveState.addListener(listener)
        render(LiveState.current)
        SignalService.start(this, SignalService.ACTION_REFRESH)
    }

    override fun onPause() {
        LiveState.removeListener(listener)
        super.onPause()
    }

    private fun render(r: Reading) {
        card.background = GradientDrawable().apply {
            cornerRadius = dp(16).toFloat()
            setColor(r.quality.color)
        }
        big.text = when {
            !r.inService -> "No service"
            r.rsrp == null -> "${r.tech}  measuring…"
            else -> "${r.tech}   ${dbm(r.rsrp)} dBm"
        }
        sub.text = buildString {
            append(r.quality.label)
            r.snr?.let { append("  ·  noise margin $it dB") }
            r.rsrq?.let { append("  ·  RSRQ $it dB") }
        }
        calls.text = if (r.callsViaWifi) "Calls are going over Wi-Fi (VoWiFi)" else "Calls are going over mobile (${r.tech})"
        last5g.text = History.describe(this, "5G") ?: "5G: not measured yet"
        last4g.text = History.describe(this, "4G") ?: "4G: not measured yet"

        val overlayOk = Settings.canDrawOverlays(this)
        permOverlay.text = if (overlayOk) "✓ Display over other apps: allowed" else "Allow \"display over other apps\" (needed for the strip)"
        permOverlay.isEnabled = !overlayOk
        val notifOk = checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        permNotif.text = if (notifOk) "✓ Notifications: allowed" else "Allow notifications (needed for the details panel)"
        permNotif.isEnabled = !notifOk
        permNotif.visibility = View.VISIBLE
        permOverlay.gravity = Gravity.CENTER
    }
}
