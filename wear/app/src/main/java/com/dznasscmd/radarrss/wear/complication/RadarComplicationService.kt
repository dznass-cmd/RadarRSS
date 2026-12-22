package com.dznasscmd.radarrss.wear.complication

import android.app.PendingIntent
import android.content.Intent
import android.graphics.drawable.Icon
import androidx.wear.watchface.complications.data.ComplicationData
import androidx.wear.watchface.complications.data.ComplicationType
import androidx.wear.watchface.complications.data.LongTextComplicationData
import androidx.wear.watchface.complications.data.MonochromaticImage
import androidx.wear.watchface.complications.data.PlainComplicationText
import androidx.wear.watchface.complications.data.ShortTextComplicationData
import androidx.wear.watchface.complications.datasource.ComplicationRequest
import androidx.wear.watchface.complications.datasource.SuspendingComplicationDataSourceService
import com.dznasscmd.radarrss.wear.MainActivity
import com.dznasscmd.radarrss.wear.R
import com.dznasscmd.radarrss.wear.data.RadarCacheStore
import com.dznasscmd.radarrss.wear.ui.localizedContext

/**
 * Watch face complication provider for Samsung Galaxy Watch 7.
 * - SHORT_TEXT: displays unread article count with a monochrome radar icon.
 * - LONG_TEXT: displays the latest unread headline and unread count.
 */
class RadarComplicationService : SuspendingComplicationDataSourceService() {

    override fun getPreviewData(type: ComplicationType): ComplicationData? {
        val icon = MonochromaticImage.Builder(
            Icon.createWithResource(this, R.drawable.ic_radar_tile)
        ).build()

        return when (type) {
            ComplicationType.SHORT_TEXT -> ShortTextComplicationData.Builder(
                text = PlainComplicationText.Builder("12").build(),
                contentDescription = PlainComplicationText.Builder(
                    getString(R.string.complication_unread_desc, 12)
                ).build(),
            )
                .setTitle(PlainComplicationText.Builder("RSS").build())
                .setMonochromaticImage(icon)
                .build()

            ComplicationType.LONG_TEXT -> LongTextComplicationData.Builder(
                text = PlainComplicationText.Builder(
                    getString(R.string.complication_preview_headline)
                ).build(),
                contentDescription = PlainComplicationText.Builder(
                    getString(R.string.complication_label)
                ).build(),
            )
                .setTitle(PlainComplicationText.Builder("Radar · 12").build())
                .setMonochromaticImage(icon)
                .build()

            else -> null
        }
    }

    override suspend fun onComplicationRequest(request: ComplicationRequest): ComplicationData? {
        val cache = RadarCacheStore(applicationContext)
        val settings = cache.loadSettings()
        val ctx = localizedContext(applicationContext, settings.languageOverride)
        val articles = cache.loadArticles()
        val readIds = cache.loadReadIds()
        val unreadArticles = articles.filter { !readIds.contains(it.id) }
        val unreadCount = unreadArticles.size
        val displayCount = if (unreadCount > 99) "99+" else unreadCount.toString()
        val latestHeadline = unreadArticles.firstOrNull()?.title
            ?: articles.firstOrNull()?.title
            ?: ctx.getString(R.string.complication_no_news)

        val tapIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val tapPendingIntent = PendingIntent.getActivity(
            this,
            0,
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val icon = MonochromaticImage.Builder(
            Icon.createWithResource(this, R.drawable.ic_radar_tile)
        ).build()

        return when (request.complicationType) {
            ComplicationType.SHORT_TEXT -> ShortTextComplicationData.Builder(
                text = PlainComplicationText.Builder(displayCount).build(),
                contentDescription = PlainComplicationText.Builder(
                    ctx.getString(R.string.complication_unread_desc, unreadCount)
                ).build(),
            )
                .setTitle(PlainComplicationText.Builder("RSS").build())
                .setMonochromaticImage(icon)
                .setTapAction(tapPendingIntent)
                .build()

            ComplicationType.LONG_TEXT -> LongTextComplicationData.Builder(
                text = PlainComplicationText.Builder(latestHeadline).build(),
                contentDescription = PlainComplicationText.Builder(
                    ctx.getString(R.string.complication_unread_desc, unreadCount)
                ).build(),
            )
                .setTitle(PlainComplicationText.Builder("Radar · $displayCount").build())
                .setMonochromaticImage(icon)
                .setTapAction(tapPendingIntent)
                .build()

            else -> null
        }
    }
}
