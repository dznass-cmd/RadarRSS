package com.dznasscmd.radarrss.wear.sync

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.wear.remote.interactions.RemoteActivityHelper
import com.google.android.gms.wearable.Wearable
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Handles optional communication with the paired RadarRSS Android phone app.
 * Fails gracefully when the phone is disconnected or does not yet expose the Wearable bridge,
 * letting the Galaxy Watch 7 operate seamlessly in standalone mode.
 */
class PhoneSyncManager(private val context: Context) {
    data class PhoneStatus(
        val connected: Boolean,
        val nodeName: String? = null,
    )

    suspend fun checkPhoneStatus(): PhoneStatus = withTimeoutOrNull(3_000L) {
        try {
            val nodes = Wearable.getNodeClient(context).connectedNodes.await()
            val nearby = nodes.firstOrNull { it.isNearby } ?: nodes.firstOrNull()
            PhoneStatus(connected = nearby != null, nodeName = nearby?.displayName)
        } catch (_: Exception) {
            PhoneStatus(connected = false)
        }
    } ?: PhoneStatus(connected = false)

    suspend fun requestSyncFromPhone(): Boolean = withTimeoutOrNull(4_000L) {
        try {
            val nodeClient = Wearable.getNodeClient(context)
            val nodes = nodeClient.connectedNodes.await()
            if (nodes.isEmpty()) return@withTimeoutOrNull false
            val msgClient = Wearable.getMessageClient(context)
            var sent = false
            for (node in nodes) {
                msgClient.sendMessage(node.id, DataLayerContract.PATH_REQUEST_SYNC, ByteArray(0)).await()
                sent = true
            }
            sent
        } catch (_: Exception) {
            false
        }
    } ?: false

    suspend fun notifyBookmarkToggle(articleId: String, bookmarked: Boolean): Boolean = withTimeoutOrNull(3_000L) {
        try {
            val nodes = Wearable.getNodeClient(context).connectedNodes.await()
            if (nodes.isEmpty()) return@withTimeoutOrNull false
            val payload = org.json.JSONObject()
                .put("id", articleId)
                .put("bookmarked", bookmarked)
                .toString()
                .toByteArray(Charsets.UTF_8)
            val msgClient = Wearable.getMessageClient(context)
            for (node in nodes) {
                msgClient.sendMessage(node.id, DataLayerContract.PATH_TOGGLE_BOOKMARK, payload).await()
            }
            true
        } catch (_: Exception) {
            false
        }
    } ?: false

    fun openArticleOnPhone(url: String): Boolean {
        if (!url.startsWith("http")) return false
        return try {
            val intent = Intent(Intent.ACTION_VIEW)
                .addCategory(Intent.CATEGORY_BROWSABLE)
                .setData(Uri.parse(url))
            RemoteActivityHelper(context).startRemoteActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }
}
