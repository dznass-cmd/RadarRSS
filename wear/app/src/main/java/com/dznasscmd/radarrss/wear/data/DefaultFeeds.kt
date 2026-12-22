package com.dznasscmd.radarrss.wear.data

import com.dznasscmd.radarrss.wear.model.WatchFeed

/**
 * Default feeds aligned with `src/data/defaultFeeds.ts` in RadarRSS.
 */
object DefaultFeeds {
    val list: List<WatchFeed> = listOf(
        // Tech & Dev
        WatchFeed("techcrunch", "TechCrunch", "https://techcrunch.com/feed/", "tech", "🔥"),
        WatchFeed("hackernews", "Hacker News", "https://news.ycombinator.com/rss", "tech", "🚀"),
        WatchFeed("theverge", "The Verge", "https://www.theverge.com/rss/index.xml", "tech", "⚡"),
        WatchFeed("wired", "WIRED", "https://www.wired.com/feed/rss", "tech", "💡"),
        WatchFeed("devto", "Dev.to", "https://dev.to/feed", "tech", "💻"),
        WatchFeed("tecnoblog", "Tecnoblog", "https://tecnoblog.net/feed/", "tech", "💻"),

        // World
        WatchFeed("bbc_world", "BBC World", "https://feeds.bbci.co.uk/news/world/rss.xml", "world", "🌍"),
        WatchFeed("guardian_world", "The Guardian", "https://www.theguardian.com/world/rss", "world", "📰"),

        // Brazil
        WatchFeed("cnn_brasil", "CNN Brasil", "https://www.cnnbrasil.com.br/feed/", "brazil", "📰"),
        WatchFeed("agencia_brasil", "Agência Brasil", "https://agenciabrasil.ebc.com.br/rss/ultimasnoticias/feed.xml", "brazil", "🏛"),
        WatchFeed("bbc_brasil", "BBC Brasil", "https://feeds.bbci.co.uk/portuguese/rss.xml", "brazil", "🌐"),

        // Finance
        WatchFeed("infomoney", "InfoMoney", "https://www.infomoney.com.br/feed/", "finance", "📈"),
        WatchFeed("exame", "Exame", "https://exame.com/feed/", "finance", "💼"),

        // AI
        WatchFeed("mit_tech_ai", "MIT Tech AI", "https://www.technologyreview.com/topic/artificial-intelligence/feed", "ai", "🤖"),
        WatchFeed("techcrunch_ai", "TechCrunch AI", "https://techcrunch.com/category/artificial-intelligence/feed/", "ai", "🧠"),

        // Sports & Entertainment
        WatchFeed("ge_globo", "GE Esporte", "https://ge.globo.com/rss/ge/", "sports", "⚽"),
        WatchFeed("b9", "B9", "https://www.b9.com.br/feed/", "entertainment", "🎬"),
    )
}
