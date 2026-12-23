package com.dznasscmd.radarrss.wear

import com.dznasscmd.radarrss.wear.model.WatchArticle
import com.dznasscmd.radarrss.wear.notifications.WatchNotificationHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NotificationPolicyTest {
    private fun article(id: String, breaking: Boolean = false) = WatchArticle(
        id = id,
        title = "Title $id",
        link = "https://example.com/$id",
        snippet = "Snippet $id",
        pubDate = "",
        timestamp = 1_766_340_000_000L,
        sourceId = "src",
        sourceName = "Source",
        sourceCategory = "tech",
        isBreaking = breaking,
    )

    @Test
    fun seedsSilentlyOnFirstRunWithoutFlooding() {
        val articles = listOf(article("a1", true), article("a2", false))
        val res = WatchNotificationHelper.selectAlertsToPost(
            articles = articles,
            readIds = emptySet(),
            notifiedIds = emptySet(),
            alreadySeeded = false,
            notifyAllHeadlines = true,
        )
        assertTrue(res.toPost.isEmpty())
        assertTrue(res.shouldMarkSeeded)
        assertTrue(res.updatedNotifiedIds.containsAll(listOf("a1", "a2")))
    }

    @Test
    fun breakingOnlyFiltersOutRegularNewsAndReadItems() {
        val articles = listOf(
            article("read_breaking", true),
            article("already_seen", true),
            article("regular", false),
            article("fresh_breaking", true),
        )
        val res = WatchNotificationHelper.selectAlertsToPost(
            articles = articles,
            readIds = setOf("read_breaking"),
            notifiedIds = setOf("already_seen"),
            alreadySeeded = true,
            notifyAllHeadlines = false,
        )
        assertFalse(res.shouldMarkSeeded)
        assertEquals(listOf("fresh_breaking"), res.toPost.map { it.id })
    }

    @Test
    fun capsAlertsPerBatchAndMarksRemainingSeen() {
        val articles = listOf(
            article("n1", true),
            article("n2", true),
            article("n3", true),
        )
        val res = WatchNotificationHelper.selectAlertsToPost(
            articles = articles,
            readIds = emptySet(),
            notifiedIds = emptySet(),
            alreadySeeded = true,
            notifyAllHeadlines = false,
            maxPerBatch = 2,
        )
        assertEquals(listOf("n1", "n2"), res.toPost.map { it.id })
        assertTrue(res.updatedNotifiedIds.contains("n3"))
    }
}
