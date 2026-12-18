package com.animeshho.hdmihome

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.media.tv.TvContract
import android.media.tv.TvInputInfo
import android.media.tv.TvInputManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.provider.Settings
import android.util.Log

/**
 * HDMI Home: a home screen that is never seen.
 *
 * Every time Android shows "home" (after boot, or when the remote's Home key is pressed)
 * this activity forwards straight to an HDMI input through the system Live TV app.
 *
 * Which HDMI port:
 *   1. the last port we opened, if it currently has a signal;
 *   2. otherwise the lowest-numbered HDMI port that has a signal;
 *   3. otherwise (nothing has a signal yet, e.g. the set-top box is still booting)
 *      the last port we opened, or HDMI 1 the very first time.
 *
 * Home pressed twice within 1.5 s opens the TV's Settings instead.
 */
class HomeActivity : Activity() {

    private val handler = Handler(Looper.getMainLooper())
    private var openSettingsNext = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        lastHomeAt = SystemClock.elapsedRealtime()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        val now = SystemClock.elapsedRealtime()
        if (now - lastHomeAt < DOUBLE_PRESS_MS) openSettingsNext = true
        lastHomeAt = now
    }

    override fun onResume() {
        super.onResume()
        handler.removeCallbacksAndMessages(null)
        if (openSettingsNext) {
            openSettingsNext = false
            lastHomeAt = 0L // a third press goes back to HDMI, not Settings again
            launch(Intent(Settings.ACTION_SETTINGS))
            return
        }
        goToHdmi(attempt = 0)
    }

    override fun onPause() {
        super.onPause()
        handler.removeCallbacksAndMessages(null)
    }

    private fun goToHdmi(attempt: Int) {
        val tim = getSystemService(TvInputManager::class.java)
        val hdmi = tim?.tvInputList.orEmpty()
            .filter { it.type == TvInputInfo.TYPE_HDMI && it.isPassthroughInput && it.parentId == null }
            .sortedWith(compareBy({ portNumber(it.id) }, { it.id }))

        if (hdmi.isEmpty()) {
            // Right after boot the TV input services may not have registered yet.
            if (attempt < MAX_RETRIES) {
                handler.postDelayed({ goToHdmi(attempt + 1) }, RETRY_MS)
            } else {
                Log.w(TAG, "No HDMI inputs found; opening Live TV as fallback")
                launch(Intent(Intent.ACTION_MAIN).setClassName(LIVE_TV_PKG, "$LIVE_TV_PKG.MainActivity"))
            }
            return
        }

        val withSignal = hdmi.filter { tim!!.getInputState(it.id) == TvInputManager.INPUT_STATE_CONNECTED }
        val prefs = getSharedPreferences("hdmi", MODE_PRIVATE)
        val last = prefs.getString(KEY_LAST, null)

        val target = when {
            last != null && withSignal.any { it.id == last } -> last
            withSignal.isNotEmpty() -> withSignal.first().id
            last != null && hdmi.any { it.id == last } -> last
            else -> hdmi.first().id
        }
        prefs.edit().putString(KEY_LAST, target).apply()
        Log.i(TAG, "HDMI inputs=${hdmi.map { it.id }} withSignal=${withSignal.map { it.id }} -> $target")

        val view = Intent(Intent.ACTION_VIEW, TvContract.buildChannelUriForPassthroughInput(target))
        if (!launch(view)) {
            launch(Intent(Intent.ACTION_MAIN).setClassName(LIVE_TV_PKG, "$LIVE_TV_PKG.MainActivity"))
        }
    }

    private fun launch(intent: Intent): Boolean = try {
        startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        true
    } catch (e: ActivityNotFoundException) {
        Log.e(TAG, "Cannot start $intent", e)
        false
    }

    /** "…/Hdmi2InputService/HW6" -> 2; unknown -> large, so it sorts last. */
    private fun portNumber(id: String): Int =
        Regex("""Hdmi(\d+)""", RegexOption.IGNORE_CASE).find(id)?.groupValues?.get(1)?.toIntOrNull() ?: 99

    companion object {
        private const val TAG = "HdmiHome"
        private const val KEY_LAST = "last_input"
        private const val LIVE_TV_PKG = "com.android.tv"
        private const val DOUBLE_PRESS_MS = 1500L
        private const val RETRY_MS = 500L
        private const val MAX_RETRIES = 30 // 15 s
        private var lastHomeAt = 0L
    }
}
