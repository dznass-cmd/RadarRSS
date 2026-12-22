package com.dznasscmd.radarrss.wear.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.toBitmap
import coil.imageLoader
import coil.request.ImageRequest
import coil.request.SuccessResult
import com.dznasscmd.radarrss.wear.MainActivity
import com.dznasscmd.radarrss.wear.R
import com.dznasscmd.radarrss.wear.data.RadarCacheStore
import com.dznasscmd.radarrss.wear.model.WatchArticle
import com.dznasscmd.radarrss.wear.model.WatchSettings
import com.dznasscmd.radarrss.wear.ui.localizedContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Posts rich Wear OS notifications with optional article hero images (BigPictureStyle)
 * while enforcing silent startup seeding, deduplication, and anti-flood batch caps.
 */
object WatchNotificationHelper {
    const val CHANNEL_ID = "radarrss_news_alerts"
    private const val MAX_ALERTS_PER_BATCH = 2
    private const val IMAGE_TIMEOUT_MS = 3_500L
    private const val IMAGE_MAX_PX = 320

    data class SelectionResult(
        val toPost: List<WatchArticle>,
        val updatedNotifiedIds: Set<String>,
        val shouldMarkSeeded: Boolean,
    )

    /**
     * Pure selection policy (unit-tested) preventing startup notification floods and duplicates.
     */
    fun selectAlertsToPost(
        articles: List<WatchArticle>,
        readIds: Set<String>,
        notifiedIds: Set<String>,
        alreadySeeded: Boolean,
        notifyAllHeadlines: Boolean,
        maxPerBatch: Int = MAX_ALERTS_PER_BATCH,
    ): SelectionResult {
        if (articles.isEmpty()) {
            return SelectionResult(emptyList(), notifiedIds, false)
        }
        // First time seeing articles: record them silently so the watch never floods old headlines.
        if (!alreadySeeded) {
            return SelectionResult(
                toPost = emptyList(),
                updatedNotifiedIds = notifiedIds + articles.map { it.id },
                shouldMarkSeeded = true,
            )
        }

        val candidates = articles.filter { article ->
            !readIds.contains(article.id) &&
                !notifiedIds.contains(article.id) &&
                (notifyAllHeadlines || article.isBreaking)
        }
        val toPost = candidates.take(maxPerBatch)
        // Mark all currently fetched articles seen so non-breaking backlog won't alert later if toggled.
        val updated = notifiedIds + toPost.map { it.id } + candidates.drop(maxPerBatch).map { it.id }
        return SelectionResult(
            toPost = toPost,
            updatedNotifiedIds = updated,
            shouldMarkSeeded = false,
        )
    }

    fun hasNotificationPermission(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun ensureChannel(context: Context, settings: WatchSettings) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val ctx = localizedContext(context, settings.languageOverride)
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        if (manager.getNotificationChannel(CHANNEL_ID) != null) return

        val channel = NotificationChannel(
            CHANNEL_ID,
            ctx.getString(R.string.notif_channel_name),
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
            description = ctx.getString(R.string.notif_channel_desc)
            enableVibration(true)
        }
        manager.createNotificationChannel(channel)
    }

    suspend fun notifyIfEligible(
        context: Context,
        articles: List<WatchArticle>,
        forceSeedCheckOnly: Boolean = false,
    ) = withContext(Dispatchers.IO) {
        val cache = RadarCacheStore(context)
        val settings = cache.loadSettings()
        if (!settings.notificationsEnabled || !hasNotificationPermission(context)) {
            if (!cache.hasSeededNotifications() && articles.isNotEmpty()) {
                val seeded = selectAlertsToPost(
                    articles = articles,
                    readIds = cache.loadReadIds(),
                    notifiedIds = cache.loadNotifiedIds(),
                    alreadySeeded = false,
                    notifyAllHeadlines = settings.notifyAllHeadlines,
                )
                cache.saveNotifiedIds(seeded.updatedNotifiedIds)
                cache.markNotificationsSeeded()
            }
            return@withContext
        }

        ensureChannel(context, settings)

        val selection = selectAlertsToPost(
            articles = articles,
            readIds = cache.loadReadIds(),
            notifiedIds = cache.loadNotifiedIds(),
            alreadySeeded = cache.hasSeededNotifications(),
            notifyAllHeadlines = settings.notifyAllHeadlines,
        )

        if (selection.shouldMarkSeeded) {
            cache.saveNotifiedIds(selection.updatedNotifiedIds)
            cache.markNotificationsSeeded()
            return@withContext
        }
        if (forceSeedCheckOnly || selection.toPost.isEmpty()) return@withContext

        cache.saveNotifiedIds(selection.updatedNotifiedIds)

        val localized = localizedContext(context, settings.languageOverride)
        val manager = NotificationManagerCompat.from(context)
        val accentArgb = settings.accentColor.hex.toInt()

        for (article in selection.toPost) {
            val bitmap = if (settings.showImages && !article.imageUrl.isNullOrBlank()) {
                loadNotificationBitmap(context, article.imageUrl)
            } else {
                null
            }
            postSingleNotification(localized, manager, article, bitmap, accentArgb)
        }
    }

    private suspend fun loadNotificationBitmap(context: Context, url: String): Bitmap? =
        withTimeoutOrNull(IMAGE_TIMEOUT_MS) {
            try {
                val request = ImageRequest.Builder(context)
                    .data(url)
                    .size(IMAGE_MAX_PX, IMAGE_MAX_PX)
                    .allowHardware(false)
                    .bitmapConfig(Bitmap.Config.RGB_565)
                    .crossfade(false)
                    .build()
                val result = context.imageLoader.execute(request)
                if (result is SuccessResult) result.drawable.toBitmap() else null
            } catch (_: Exception) {
                null
            }
        }

    private fun postSingleNotification(
        context: Context,
        manager: NotificationManagerCompat,
        article: WatchArticle,
        bitmap: Bitmap?,
        accentArgb: Int,
    ) {
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(MainActivity.EXTRA_ARTICLE_ID, article.id)
        }
        val requestCode = article.id.hashCode()
        val pendingIntent = PendingIntent.getActivity(
            context,
            requestCode,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val titlePrefix = if (article.isBreaking) "⚡ ${article.sourceName}" else article.sourceName
        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_radar_tile)
            .setColor(accentArgb)
            .setContentTitle(titlePrefix)
            .setContentText(article.title)
            .setSubText(article.sourceCategory.uppercase())
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setPriority(
                if (article.isBreaking) NotificationCompat.PRIORITY_HIGH
                else NotificationCompat.PRIORITY_DEFAULT
            )
            .addAction(
                R.drawable.ic_radar_tile,
                context.getString(R.string.notif_action_open),
                pendingIntent,
            )

        if (bitmap != null) {
            builder
                .setLargeIcon(bitmap)
                .setStyle(
                    NotificationCompat.BigPictureStyle()
                        .bigPicture(bitmap)
                        .bigLargeIcon(null as Bitmap?)
                        .setSummaryText(article.snippet.ifBlank { article.title })
                )
        } else {
            builder.setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText(article.snippet.ifBlank { article.title })
            )
        }

        try {
            manager.notify(requestCode, builder.build())
        } catch (_: SecurityException) {
            // Permission revoked between check and notify
        }
    }
}
