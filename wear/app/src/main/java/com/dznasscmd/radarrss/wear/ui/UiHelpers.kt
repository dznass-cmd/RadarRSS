package com.dznasscmd.radarrss.wear.ui

import android.content.Context
import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.dznasscmd.radarrss.wear.R
import com.dznasscmd.radarrss.wear.model.FeedCategory
import java.util.Locale

fun formatRelativeTime(timestamp: Long, isPortuguese: Boolean): String {
    if (timestamp <= 0L) return ""
    val diffSec = ((System.currentTimeMillis() - timestamp) / 1000L).coerceAtLeast(0L)
    return when {
        diffSec < 60 -> if (isPortuguese) "agora" else "now"
        diffSec < 3600 -> "${diffSec / 60}m"
        diffSec < 86400 -> "${diffSec / 3600}h"
        else -> "${diffSec / 86400}d"
    }
}

@Composable
fun categoryLabel(category: FeedCategory): String = when (category) {
    FeedCategory.ALL -> stringResource(R.string.cat_all)
    FeedCategory.BOOKMARKS -> stringResource(R.string.cat_bookmarks)
    FeedCategory.TECH -> stringResource(R.string.cat_tech)
    FeedCategory.BRAZIL -> stringResource(R.string.cat_brazil)
    FeedCategory.WORLD -> stringResource(R.string.cat_world)
    FeedCategory.FINANCE -> stringResource(R.string.cat_finance)
    FeedCategory.AI -> stringResource(R.string.cat_ai)
    FeedCategory.SPORTS -> stringResource(R.string.cat_sports)
    FeedCategory.ENTERTAINMENT -> stringResource(R.string.cat_entertainment)
    FeedCategory.CUSTOM -> stringResource(R.string.cat_custom)
}

fun categoryLabelText(context: Context, category: FeedCategory): String = when (category) {
    FeedCategory.ALL -> context.getString(R.string.cat_all)
    FeedCategory.BOOKMARKS -> context.getString(R.string.cat_bookmarks)
    FeedCategory.TECH -> context.getString(R.string.cat_tech)
    FeedCategory.BRAZIL -> context.getString(R.string.cat_brazil)
    FeedCategory.WORLD -> context.getString(R.string.cat_world)
    FeedCategory.FINANCE -> context.getString(R.string.cat_finance)
    FeedCategory.AI -> context.getString(R.string.cat_ai)
    FeedCategory.SPORTS -> context.getString(R.string.cat_sports)
    FeedCategory.ENTERTAINMENT -> context.getString(R.string.cat_entertainment)
    FeedCategory.CUSTOM -> context.getString(R.string.cat_custom)
}

fun localizedContext(base: Context, languageOverride: String?): Context {
    if (languageOverride == null) return base
    val locale = if (languageOverride == "pt") Locale("pt", "BR") else Locale("en", "US")
    val config = Configuration(base.resources.configuration)
    config.setLocale(locale)
    return base.createConfigurationContext(config)
}
