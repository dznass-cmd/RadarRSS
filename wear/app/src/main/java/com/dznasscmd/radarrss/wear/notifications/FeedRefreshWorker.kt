package com.dznasscmd.radarrss.wear.notifications

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.dznasscmd.radarrss.wear.data.RadarCacheStore
import com.dznasscmd.radarrss.wear.data.RssFetcher
import com.dznasscmd.radarrss.wear.model.SyncOrigin
import com.dznasscmd.radarrss.wear.tile.WatchSurfaceUpdater
import java.util.concurrent.TimeUnit

/**
 * Battery-friendly periodic worker fetching RSS feeds in the background so breaking-news
 * notifications (with images), the Tile, and the Complication stay updated while the app is closed.
 */
class FeedRefreshWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val cache = RadarCacheStore(applicationContext)
        val settings = cache.loadSettings()
        if (!settings.notificationsEnabled) {
            return Result.success()
        }

        val fetched = RssFetcher(
            connectTimeoutMs = 5_000,
            readTimeoutMs = 6_000,
            maxConcurrentRequests = 3,
            maxItemsPerFeed = 5,
            maxTotalArticles = 40,
        ).fetchFeeds(cache.loadFeeds(), settings.breakingKeywords)

        if (fetched.articles.isNotEmpty()) {
            cache.saveArticles(fetched.articles, SyncOrigin.STANDALONE)
            WatchSurfaceUpdater.requestAll(applicationContext)
            WatchNotificationHelper.notifyIfEligible(applicationContext, fetched.articles)
        }

        return Result.success()
    }

    companion object {
        private const val WORK_NAME = "radarrss_wear_periodic_refresh"
        private const val INTERVAL_MINUTES = 30L

        fun schedule(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .setRequiresBatteryNotLow(true)
                .build()

            val request = PeriodicWorkRequestBuilder<FeedRefreshWorker>(
                INTERVAL_MINUTES,
                TimeUnit.MINUTES,
            )
                .setConstraints(constraints)
                .build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.UPDATE,
                request,
            )
        }

        fun cancel(context: Context) {
            WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
        }
    }
}
