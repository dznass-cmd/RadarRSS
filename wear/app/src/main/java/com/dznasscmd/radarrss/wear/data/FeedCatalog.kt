package com.dznasscmd.radarrss.wear.data

import com.dznasscmd.radarrss.wear.model.WatchFeed

/**
 * Curated discovery catalog mirroring RadarRSS's `src/data/globalFeeds.ts` plus popular
 * Brazilian, tech, finance, AI, and sports RSS feeds ready for one-tap install on Galaxy Watch 7.
 */
object FeedCatalog {
    val items: List<WatchFeed> = listOf(
        // Brazil
        WatchFeed("valor_economico", "Valor Econômico", "https://valor.globo.com/rss/valor/", "finance", "🇧🇷"),
        WatchFeed("g1_tech", "G1 Tecnologia", "https://g1.globo.com/rss/g1/tecnologia/", "tech", "🇧🇷"),
        WatchFeed("olhar_digital", "Olhar Digital", "https://olhardigital.com.br/feed/", "tech", "🇧🇷"),
        WatchFeed("canaltech", "Canaltech", "https://canaltech.com.br/rss/", "tech", "🇧🇷"),
        WatchFeed("folha_mundo", "Folha Mundo", "https://feeds.folha.uol.com.br/mundo/rss091.xml", "world", "🇧🇷"),
        WatchFeed("uol_economia", "UOL Economia", "https://rss.uol.com.br/feed/economia.xml", "finance", "🇧🇷"),
        WatchFeed("cnn_brasil", "CNN Brasil", "https://www.cnnbrasil.com.br/feed/", "brazil", "🇧🇷"),
        WatchFeed("agencia_brasil", "Agência Brasil", "https://agenciabrasil.ebc.com.br/rss/ultimasnoticias/feed.xml", "brazil", "🇧🇷"),
        WatchFeed("bbc_brasil", "BBC News Brasil", "https://feeds.bbci.co.uk/portuguese/rss.xml", "brazil", "🇧🇷"),
        WatchFeed("ge_globo", "GE Esporte", "https://ge.globo.com/rss/ge/", "sports", "🇧🇷"),
        WatchFeed("b9", "B9 Cultura", "https://www.b9.com.br/feed/", "entertainment", "🇧🇷"),

        // Tech & AI
        WatchFeed("ars_technica", "Ars Technica", "https://feeds.arstechnica.com/arstechnica/index", "tech", "🇺🇸"),
        WatchFeed("techcrunch", "TechCrunch", "https://techcrunch.com/feed/", "tech", "🇺🇸"),
        WatchFeed("theverge", "The Verge", "https://www.theverge.com/rss/index.xml", "tech", "🇺🇸"),
        WatchFeed("wired", "WIRED", "https://www.wired.com/feed/rss", "tech", "🇺🇸"),
        WatchFeed("mit_tech_ai", "MIT Tech AI", "https://www.technologyreview.com/topic/artificial-intelligence/feed", "ai", "🤖"),
        WatchFeed("openai_news", "OpenAI News", "https://openai.com/news/rss.xml", "ai", "🧠"),

        // Global
        WatchFeed("bbc_world", "BBC World", "https://feeds.bbci.co.uk/news/world/rss.xml", "world", "🇬🇧"),
        WatchFeed("guardian_world", "The Guardian", "https://www.theguardian.com/world/rss", "world", "🇬🇧"),
        WatchFeed("cnn_world", "CNN World", "https://rss.cnn.com/rss/edition_world.rss", "world", "🇺🇸"),
        WatchFeed("el_pais", "El País", "https://feeds.elpais.com/mrss-s/pages/ep/site/elpais.com/portada", "world", "🇪🇸"),
        WatchFeed("xataka", "Xataka", "https://feeds.weblogssl.com/xataka", "tech", "🇪🇸"),
        WatchFeed("publico_pt", "Público", "https://www.publico.pt/api/ops/rss", "world", "🇵🇹"),
        WatchFeed("pplware", "Pplware", "https://pplware.sapo.pt/feed/", "tech", "🇵🇹"),
        WatchFeed("france24", "France 24", "https://www.france24.com/fr/rss", "world", "🇫🇷"),
        WatchFeed("lemonde", "Le Monde", "https://www.lemonde.fr/rss/une.xml", "world", "🇫🇷"),
        WatchFeed("dw_world", "Deutsche Welle", "https://rss.dw.com/rdf/rss-en-world", "world", "🇩🇪"),
        WatchFeed("ansa_it", "ANSA Notizie", "https://www.ansa.it/sito/ansait_rss.xml", "world", "🇮🇹"),
        WatchFeed("nhk_world", "NHK World", "https://www3.nhk.or.jp/rss/news/cat0.xml", "world", "🇯🇵"),
        WatchFeed("clarin_ar", "Clarín", "https://www.clarin.com/rss/lo-ultimo/", "world", "🇦🇷"),
        WatchFeed("el_universal", "El Universal", "https://www.eluniversal.com.mx/rss.xml", "world", "🇲🇽"),
        WatchFeed("cbc_world", "CBC News", "https://www.cbc.ca/cmlink/rss-world", "world", "🇨🇦"),
        WatchFeed("abc_au", "ABC Australia", "https://www.abc.net.au/news/feed/51120/rss.xml", "world", "🇦🇺"),
    )
}
