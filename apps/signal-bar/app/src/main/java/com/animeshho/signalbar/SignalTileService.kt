package com.animeshho.signalbar

import android.app.PendingIntent
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService

/** Quick Settings tile: shows "4G −97 · Fair"; tap opens the 4G/5G switch screen. */
class SignalTileService : TileService() {

    override fun onStartListening() {
        super.onStartListening()
        val r = LiveState.current
        val tile = qsTile ?: return
        tile.state = if (r.inService) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        tile.label = if (r.rsrp != null) r.shortText() else getString(R.string.tile_label)
        tile.subtitle = when {
            r.rsrp == null -> "Tap to switch"
            r.callsViaWifi -> "${r.quality.label} · Wi-Fi calls"
            else -> r.quality.label
        }
        tile.updateTile()
        // Make sure the monitor is running (e.g. after the app was force-stopped).
        runCatching { SignalService.start(this) }
    }

    override fun onClick() {
        super.onClick()
        val pi = PendingIntent.getActivity(this, 0, SignalService.switchIntent(), PendingIntent.FLAG_IMMUTABLE)
        startActivityAndCollapse(pi)
    }
}
