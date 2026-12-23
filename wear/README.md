# Radar RSS for Wear OS (Samsung Galaxy Watch 7)

Native Wear OS companion and standalone app for **Radar RSS**, optimized for the circular AMOLED display and rotary bezel/touch scrolling of the **Samsung Galaxy Watch 7** (Wear OS 5 / One UI 6 Watch, compatible with Wear OS 3+ / API 30+).

It lives in the separate `wear/` Gradle project so the existing Capacitor Android app (`android/`) remains untouched.

## Features

- **Hybrid RSS mode**:
  - **Standalone**: fetches RSS 2.0 / Atom feeds directly over Wi-Fi or LTE using the same 17 default RadarRSS feeds (`DefaultFeeds.kt`).
  - **Phone Companion Sync**: implements Google Play Services Wearable Data Layer (`WearDataListenerService` + `PhoneSyncManager`) to receive synced feeds, articles, settings, bookmarks, and read IDs from the paired RadarRSS Android phone app (`applicationId = com.dznasscmd.radarrss`).
- **Circular AMOLED UI** (Jetpack Compose for Wear OS):
  - **Headlines**: breaking news highlights, unread dots, source + relative time, compact Coil thumbnails (`RGB_565`, downsampled `96×96`), quick Filter / Refresh / Settings controls.
  - **Categories**: filter by category (Brazil, Tech, AI, World, Finance, Sports, Culture, Saved) plus an **Unread only** toggle and shortcut to **Discover RSS**.
  - **Discover & Add RSS (`DiscoverFeedsScreen`)**: browse a curated global catalog (`FeedCatalog.kt`, 33+ feeds across Brazil, tech, AI, and world news) for one-tap install/remove, or add any website/feed URL via native Wear OS voice/keyboard/phone input with automatic RSS/Atom/RDF discovery (`RssDiscoveryEngine.kt`). Manage active/paused/custom feeds and restore defaults anytime.
  - **Quick Reader**: distraction-free summary view with optional hero image banner, **Open on phone** (`RemoteActivityHelper`), bookmark toggle, and mark read/unread.
  - **Settings**: phone connection status, manual sync, **Show images** toggle, **Notifications** toggle (breaking-only or all new headlines with Android 13+ permission prompt), 8 RadarRSS accent colors, runtime **PT-BR / EN / System** language switcher, and clear read history.
- **Rich Notifications & Background Refresh**:
  - `WatchNotificationHelper` posts `BigPictureStyle` alerts (when images are enabled and available) with silent first-run seeding, deduplication, and anti-flood batch caps.
  - `FeedRefreshWorker` checks RSS feeds every 30 minutes when notifications are enabled (plus instant alerts when the phone pushes breaking news over Bluetooth).
- **Wear OS Tile (`RadarTileService`)**:
  - Shows the latest 3 headlines and unread count when swiping from the watch face.
  - Tapping any headline deep-links directly into the article reader.
  - Includes a quick **Open** pill and a manual refresh button.
- **Watch Face Complication (`RadarComplicationService`)**:
  - Supports `SHORT_TEXT` (unread count + radar icon) and `LONG_TEXT` (latest unread headline + count).
  - Tapping opens Radar RSS directly on the watch.
- **Phone Sync Bridge**:
  - The Android phone app includes `WearSyncPlugin.java` (registered in `MainActivity.java`) and `src/services/wearSyncService.ts` to push feeds, latest articles (up to 40 compact items), bookmarks, read IDs, and settings automatically.
- **Localization**: English (`values/strings.xml`) and Brazilian Portuguese (`values-pt-rBR/strings.xml`).

## Build & Test

Requirements: JDK 17+ and Android SDK 35.

```bash
cd wear
./gradlew testDebugUnitTest
./gradlew assembleDebug
```

Debug APK output:
`wear/app/build/outputs/apk/debug/app-debug.apk`

For signed release builds, reuse the same signing configuration as `android/` (`~/.config/RadarRSS/signing.properties`, `wear/signing.properties`, or `RADARRSS_*` environment variables) so phone ↔ watch Data Layer sync matches signatures.

## Install on Samsung Galaxy Watch 7 (ADB over Wi-Fi)

1. On the watch: **Settings → About watch → Software information → tap Software version 7 times** to enable Developer options.
2. Open **Settings → Developer options → ADB debugging** and turn on **Wireless debugging**.
3. On your computer, pair and connect:
   ```bash
   adb pair <watch-ip>:<pair-port> <pairing-code>
   adb connect <watch-ip>:<connect-port>
   adb install -r wear/app/build/outputs/apk/debug/app-debug.apk
   ```
4. Long-press the watch face or open the Galaxy Wearable app → **Tiles** → add **Radar RSS Headlines**.

## Wearable Data Layer Contract (Phone Integration)

To push updates from the RadarRSS Android phone app (`android/`), both apps must share:
- `applicationId`: `com.dznasscmd.radarrss`
- Signing certificate

Data Layer paths used by `DataLayerContract.kt`:

| Path | Type | Direction | JSON Payload |
| --- | --- | --- | --- |
| `/radarrss/feeds` | DataItem (`payload_json`) | Phone → Watch | Array of `{id, title, url, category, icon, active}` |
| `/radarrss/articles` | DataItem or Message | Phone → Watch | Array of `{id, title, link, snippet/contentSnippet, pubDate, timestamp, sourceId, sourceName, sourceCategory, author, imageUrl, isBreaking}` |
| `/radarrss/settings` | DataItem (`payload_json`) | Phone → Watch | `{accentColor, breakingKeywords, language}` |
| `/radarrss/bookmarks` | DataItem (`payload_json`) | Phone → Watch | Array of bookmarked article IDs |
| `/radarrss/read_ids` | DataItem (`payload_json`) | Phone → Watch | Array of read article IDs |
| `/radarrss/request_sync` | Message | Watch → Phone | Empty byte array (request full snapshot) |
| `/radarrss/toggle_bookmark` | Message | Watch → Phone | `{id, bookmarked}` |
