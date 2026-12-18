package com.animeshho.signalbar

import android.annotation.SuppressLint
import android.content.Context
import android.content.res.Configuration
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.RectF
import android.graphics.Typeface
import android.hardware.display.DisplayManager
import android.provider.Settings
import android.view.Display
import android.view.Gravity
import android.view.View
import android.view.WindowManager

/**
 * A thin colour strip along the very top edge of the screen plus a small "4G −97" pill beside the
 * camera hole. Drawn as a non-touchable overlay *under* the status bar window (which is transparent),
 * so HyperOS's own icons stay on top and every touch passes straight through.
 */
class Overlay(private val service: Context) {

    private val windowCtx: Context = run {
        val display = service.getSystemService(DisplayManager::class.java).getDisplay(Display.DEFAULT_DISPLAY)
        service.createWindowContext(display, WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY, null)
    }
    private val wm = windowCtx.getSystemService(WindowManager::class.java)
    private var view: BarView? = null

    fun canShow() = Settings.canDrawOverlays(service)

    fun show() {
        if (view != null || !canShow()) return
        val v = BarView(windowCtx)
        val lp = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            statusBarHeight(),
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 0
            y = 0
            // Android 12+ only lets touches pass through an app overlay if its opacity is <= 0.8.
            alpha = 0.8f
            layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
            fitInsetsTypes = 0
            title = "SignalBar"
        }
        try {
            wm.addView(v, lp)
            view = v
            v.update(LiveState.current)
        } catch (e: Exception) {
            view = null
        }
    }

    fun hide() {
        view?.let { runCatching { wm.removeView(it) } }
        view = null
    }

    fun update(r: Reading) { view?.update(r) }

    fun onConfigurationChanged() {
        if (view != null) { hide(); show() }
    }

    @SuppressLint("DiscouragedApi", "InternalInsetsDefinition")
    private fun statusBarHeight(): Int {
        val id = service.resources.getIdentifier("status_bar_height", "dimen", "android")
        return if (id > 0) service.resources.getDimensionPixelSize(id) else dp(28f).toInt()
    }

    private fun dp(v: Float) = v * service.resources.displayMetrics.density

    /**
     * Draws a status-bar style signal icon:  4G ▂▄▆█  (optionally followed by "−97").
     * Bars filled = real quality (4 excellent … 1 poor), coloured green → red; unfilled bars are grey.
     */
    private inner class BarView(ctx: Context) : View(ctx) {
        private var reading: Reading = Reading.EMPTY
        private val fill = Paint(Paint.ANTI_ALIAS_FLAG)
        private val text = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textSize = dp(11.5f)
        }
        private val small = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textSize = dp(10.5f)
        }
        private val stripH = dp(3f)
        private val barW = dp(3.2f)
        private val barGap = dp(1.6f)
        private val iconH = dp(12f)
        private val off = 0x80A0A0A0.toInt()
        private val r = RectF()

        fun update(r: Reading) {
            if (r == reading) return
            reading = r
            invalidate()
        }

        override fun onDraw(c: Canvas) {
            val q = reading.quality
            if (Prefs.stripEnabled(service)) {
                fill.color = q.color
                c.drawRect(0f, 0f, width.toFloat(), stripH, fill)
            }
            if (resources.configuration.orientation != Configuration.ORIENTATION_PORTRAIT) return

            val tech = if (reading.inService) reading.tech else "✕"
            val dbmText = if (Prefs.dbmEnabled(service) && reading.rsrp != null && reading.inService)
                dbm(reading.rsrp!!) else null

            val techW = text.measureText(tech)
            val barsW = 4 * barW + 3 * barGap
            val dbmW = dbmText?.let { small.measureText(it) + dp(4f) } ?: 0f
            val total = techW + dp(3f) + barsW + dbmW

            // Sit just right of the top camera hole; centre of the bar if there is none.
            val cut = display?.cutout?.boundingRects?.firstOrNull { it.top <= 0 && it.width() < width / 2 }
            var x = if (cut != null) cut.right + dp(10f) else (width - total) / 2f
            val cy = height / 2f
            val bottom = cy + iconH / 2f

            text.color = q.color
            c.drawText(tech, x, cy - (text.descent() + text.ascent()) / 2f, text)
            x += techW + dp(3f)

            for (i in 0 until 4) {
                val h = iconH * (i + 1) / 4f
                r.set(x, bottom - h, x + barW, bottom)
                fill.color = if (i < q.bars) q.color else off
                c.drawRoundRect(r, dp(0.8f), dp(0.8f), fill)
                x += barW + barGap
            }

            if (dbmText != null) {
                small.color = q.color
                c.drawText(dbmText, x + dp(4f) - barGap, cy - (small.descent() + small.ascent()) / 2f, small)
            }
        }
    }
}
