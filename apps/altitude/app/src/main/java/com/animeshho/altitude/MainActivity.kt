package com.animeshho.altitude

import android.Manifest
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.location.GnssStatus
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.location.altitude.AltitudeConverter
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.util.Locale
import java.util.concurrent.Executors
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Height above mean sea level, from GPS. One screen, no libraries, no internet.
 *
 * The calculation: a GPS fix is a 3-D solution, so the receiver reports height h above the
 * WGS84 ellipsoid (a smooth mathematical Earth). Sea level follows the geoid, which sits N
 * metres above/below that ellipsoid (about -56 m around Kolkata). Height above sea level is
 * H = h - N. Android 14+ ships a geoid model on the phone; AltitudeConverter looks up N for
 * the current lat/lon and does the subtraction, offline.
 */
class MainActivity : Activity(), LocationListener {

    private lateinit var lm: LocationManager
    private val converter = AltitudeConverter()
    private val worker = Executors.newSingleThreadExecutor()
    private val ui = Handler(Looper.getMainLooper())

    private lateinit var card: LinearLayout
    private lateinit var altText: TextView
    private lateinit var feetText: TextView
    private lateinit var statusText: TextView
    private lateinit var detailText: TextView
    private lateinit var actionBtn: Button
    private lateinit var mapsBtn: Button

    private var fix: Location? = null
    private var satsUsed = 0
    private var satsSeen = 0
    private var listening = false
    private var askedPermission = false
    private var action = Action.NONE

    private enum class Action { NONE, PERMISSION, LOCATION_SETTINGS }

    /** Re-renders every second so the "fix age" and the stale warning stay current. */
    private val tick = object : Runnable {
        override fun run() {
            render()
            ui.postDelayed(this, 1000)
        }
    }

    private val gnss = object : GnssStatus.Callback() {
        override fun onSatelliteStatusChanged(status: GnssStatus) {
            var used = 0
            for (i in 0 until status.satelliteCount) if (status.usedInFix(i)) used++
            satsUsed = used
            satsSeen = status.satelliteCount
        }

        override fun onStopped() {
            satsUsed = 0
            satsSeen = 0
        }
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        lm = getSystemService(LocationManager::class.java)
        setContentView(buildUi())
    }

    override fun onResume() {
        super.onResume()
        if (!hasFine() && !askedPermission) requestLocation()
        startGps()
        ui.post(tick)
    }

    override fun onPause() {
        super.onPause()
        stopGps() // GPS runs only while the screen is visible: no battery use in the background.
        ui.removeCallbacks(tick)
    }

    override fun onDestroy() {
        super.onDestroy()
        worker.shutdown()
    }

    override fun onRequestPermissionsResult(code: Int, perms: Array<out String>, results: IntArray) {
        super.onRequestPermissionsResult(code, perms, results)
        startGps()
        render()
    }

    // ---- GPS ------------------------------------------------------------------------------

    private fun hasFine() =
        checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED

    private fun requestLocation() {
        askedPermission = true
        requestPermissions(
            arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION), 1
        )
    }

    private fun startGps() {
        if (listening || !hasFine()) return
        try {
            // GPS_PROVIDER directly (not fused): the satellite fix is what carries a real height.
            lm.requestLocationUpdates(LocationManager.GPS_PROVIDER, 1000L, 0f, this, Looper.getMainLooper())
            lm.registerGnssStatusCallback(mainExecutor, gnss)
            listening = true
        } catch (_: SecurityException) {
        }
    }

    private fun stopGps() {
        if (!listening) return
        lm.removeUpdates(this)
        lm.unregisterGnssStatusCallback(gnss)
        listening = false
    }

    override fun onLocationChanged(location: Location) {
        // Recent Android versions already attach the sea-level height to GPS fixes. If this
        // one has not got it, compute it. AltitudeConverter reads its geoid tiles from disk,
        // so it must not run on the main thread. A single worker thread keeps fixes in order.
        worker.execute {
            if (location.hasAltitude() && !location.hasMslAltitude()) {
                try {
                    converter.addMslAltitudeToLocation(this, location)
                } catch (_: Exception) {
                    // Leave it unconverted; render() then shows the ellipsoid height, clearly labelled.
                }
            }
            ui.post {
                fix = location
                render()
            }
        }
    }

    // ---- Display --------------------------------------------------------------------------

    private fun render() {
        val f = fix
        when {
            !hasFine() -> blank(
                "Location permission needed",
                "Allow location and keep \"Use precise location\" on. GPS height needs a precise fix.",
                Action.PERMISSION, "Allow location"
            )

            !lm.isLocationEnabled -> blank(
                "Location is off",
                "Turn on Location to get a GPS fix.",
                Action.LOCATION_SETTINGS, "Open location settings"
            )

            f == null -> blank(
                "Searching for satellites… $satsSeen seen, $satsUsed used",
                "Stay where the sky is open. Without mobile data the first fix can take 1–2 minutes.",
                Action.NONE, null
            )

            else -> showFix(f)
        }
    }

    private fun blank(status: String, detail: String, act: Action, actLabel: String?) {
        altText.text = "— m"
        feetText.text = " "
        statusText.text = status
        statusText.setTextColor(Color.parseColor("#FFFFD54F"))
        detailText.text = detail
        card.alpha = 1f
        action = act
        actionBtn.visibility = if (actLabel == null) View.GONE else View.VISIBLE
        if (actLabel != null) actionBtn.text = actLabel
        mapsBtn.isEnabled = false
    }

    private fun showFix(f: Location) {
        action = Action.NONE
        actionBtn.visibility = View.GONE
        mapsBtn.isEnabled = true

        val ageS = (SystemClock.elapsedRealtimeNanos() - f.elapsedRealtimeNanos) / 1_000_000_000L
        val stale = ageS > 10

        val h = if (f.hasAltitude()) f.altitude else null
        val msl = if (f.hasMslAltitude()) f.mslAltitudeMeters else null
        val shown = msl ?: h
        val acc: Float? = when {
            msl != null && f.hasMslAltitudeAccuracy() -> f.mslAltitudeAccuracyMeters
            f.hasVerticalAccuracy() -> f.verticalAccuracyMeters
            else -> null
        }

        if (shown == null) {
            altText.text = "— m"
            feetText.text = "Position found, height not yet (needs 4+ satellites)"
        } else {
            altText.text = "%,d m".format(Locale.US, shown.roundToInt())
            val ft = "%,d ft".format(Locale.US, (shown * 3.28084).roundToInt())
            feetText.text = if (acc != null) "$ft   ·   ± ${acc.roundToInt()} m" else ft
        }

        if (stale) {
            statusText.text = "GPS signal lost: last fix ${age(ageS)} ago (value may be old)"
            statusText.setTextColor(Color.parseColor("#FFFFB74D"))
            card.alpha = 0.55f
        } else {
            statusText.text = "Live GPS   ·   $satsUsed of $satsSeen satellites used"
            statusText.setTextColor(Color.parseColor("#FF81C784"))
            card.alpha = 1f
        }

        val sb = StringBuilder()
        sb.append("Lat  ").append(coord(f.latitude, "N", "S"))
            .append("     Lon  ").append(coord(f.longitude, "E", "W")).append('\n')
        if (f.hasAccuracy()) sb.append("Position accuracy  ± ${f.accuracy.roundToInt()} m").append('\n')
        sb.append('\n').append("How the height is worked out").append('\n')
        if (h != null) sb.append("GPS height above ellipsoid   h = ${m(h)}").append('\n')
        if (h != null && msl != null) {
            sb.append("Sea-level (geoid) offset here N = ${m(h - msl)}").append('\n')
            sb.append("Height above sea level  H = h − N = ${m(msl)}")
        } else if (h != null) {
            sb.append("Sea-level correction not available: showing the ellipsoid height h.")
        }
        detailText.text = sb.toString()
    }

    private fun m(v: Double) = "%.1f m".format(Locale.US, v).replace('-', '−')

    private fun coord(v: Double, pos: String, neg: String) =
        "%.5f° %s".format(Locale.US, abs(v), if (v >= 0) pos else neg)

    private fun age(s: Long) = when {
        s < 120 -> "$s s"
        s < 7200 -> "${s / 60} min"
        else -> "${s / 3600} h"
    }

    private fun onAction() {
        when (action) {
            Action.PERMISSION ->
                if (!askedPermission || shouldShowRequestPermissionRationale(Manifest.permission.ACCESS_FINE_LOCATION)) {
                    requestLocation()
                } else {
                    // Denied twice: Android no longer shows the dialog, so open the app's settings page.
                    startActivity(
                        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", packageName, null))
                    )
                }

            Action.LOCATION_SETTINGS -> startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))
            Action.NONE -> {}
        }
    }

    /** Hands the current fix to Google Maps as a labelled pin (no API key needed). */
    private fun openMaps() {
        val f = fix ?: return
        val lat = "%.6f".format(Locale.US, f.latitude)
        val lon = "%.6f".format(Locale.US, f.longitude)
        val label = Uri.encode("Altitude ${altText.text}")
        val uri = Uri.parse("geo:$lat,$lon?q=$lat,$lon($label)")
        try {
            startActivity(Intent(Intent.ACTION_VIEW, uri).setPackage("com.google.android.apps.maps"))
        } catch (_: ActivityNotFoundException) {
            try {
                startActivity(Intent(Intent.ACTION_VIEW, uri))
            } catch (_: ActivityNotFoundException) {
            }
        }
    }

    // ---- Layout (built in code: no XML, no libraries) -------------------------------------

    private fun buildUi(): View {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(48), dp(20), dp(32))
        }

        root.addView(TextView(this).apply {
            text = getString(R.string.app_name)
            textSize = 24f
            typeface = Typeface.DEFAULT_BOLD
        })
        root.addView(TextView(this).apply {
            text = "Height above sea level, from GPS. Works with no mobile signal."
            textSize = 13f
            setPadding(0, dp(4), 0, dp(16))
        })

        card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(18), dp(28), dp(18), dp(22))
            background = GradientDrawable().apply {
                cornerRadius = dp(18).toFloat()
                setColor(Color.parseColor("#FF1E3A5F"))
            }
        }
        altText = TextView(this).apply {
            textSize = 64f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }
        feetText = TextView(this).apply {
            textSize = 18f
            setTextColor(Color.parseColor("#FFCFE0F5"))
            gravity = Gravity.CENTER
        }
        statusText = TextView(this).apply {
            textSize = 14f
            gravity = Gravity.CENTER
            setPadding(0, dp(14), 0, 0)
        }
        card.addView(altText)
        card.addView(feetText)
        card.addView(statusText)
        root.addView(card)

        detailText = TextView(this).apply {
            textSize = 13f
            typeface = Typeface.MONOSPACE
            setPadding(dp(4), dp(18), dp(4), dp(12))
            setLineSpacing(0f, 1.15f)
        }
        root.addView(detailText)

        actionBtn = Button(this).apply { setOnClickListener { onAction() } }
        root.addView(actionBtn)

        mapsBtn = Button(this).apply {
            text = "Open this spot in Google Maps"
            setOnClickListener { openMaps() }
        }
        root.addView(mapsBtn)

        root.addView(TextView(this).apply {
            text = "GPS height is usually within ±5–15 m in the open and ±10–30 m in deep valleys. " +
                "Open the app once where there is mobile data; later fixes are then quick even offline. " +
                "GPS runs only while this screen is open."
            textSize = 12f
            alpha = 0.7f
            setPadding(dp(4), dp(18), dp(4), 0)
        })

        render()
        return ScrollView(this).apply { addView(root) }
    }
}
