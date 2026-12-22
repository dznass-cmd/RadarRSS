# Keep Wearable Data Layer listener, Tile, Complication, and Worker entry points
-keep class com.dznasscmd.radarrss.wear.sync.WearDataListenerService { *; }
-keep class com.dznasscmd.radarrss.wear.tile.RadarTileService { *; }
-keep class com.dznasscmd.radarrss.wear.complication.RadarComplicationService { *; }
-keep class com.dznasscmd.radarrss.wear.notifications.FeedRefreshWorker { *; }
-keep class com.dznasscmd.radarrss.wear.model.** { *; }
