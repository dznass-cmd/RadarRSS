package com.dznasscmd.radarrss.wear.tile

import android.content.ComponentName
import android.content.Context
import androidx.wear.tiles.TileService
import androidx.wear.watchface.complications.datasource.ComplicationDataSourceUpdateRequester
import com.dznasscmd.radarrss.wear.complication.RadarComplicationService

/**
 * Triggers safe refreshes for both the Wear OS Tile and Watch Face Complication
 * whenever articles, read history, or theme settings change.
 */
object WatchSurfaceUpdater {
    fun requestAll(context: Context) {
        try {
            TileService.getUpdater(context).requestUpdate(RadarTileService::class.java)
        } catch (_: Exception) {
            // Safe no-op if tile host is unavailable
        }
        try {
            ComplicationDataSourceUpdateRequester
                .create(context, ComponentName(context, RadarComplicationService::class.java))
                .requestUpdateAll()
        } catch (_: Exception) {
            // Safe no-op if complication host is unavailable
        }
    }
}
