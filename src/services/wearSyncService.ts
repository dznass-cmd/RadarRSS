import { Capacitor, registerPlugin } from '@capacitor/core';
import type { PluginListenerHandle } from '@capacitor/core';
import { AppSettings, NewsItem, RssFeed } from '../types';

export const WEAR_SYNC_PATHS = {
  FEEDS: '/radarrss/feeds',
  ARTICLES: '/radarrss/articles',
  SETTINGS: '/radarrss/settings',
  BOOKMARKS: '/radarrss/bookmarks',
  READ_IDS: '/radarrss/read_ids',
} as const;

interface WearSyncNode {
  id: string;
  displayName: string;
  isNearby: boolean;
}

interface WearSyncPluginInterface {
  isWatchConnected(): Promise<{ connected: boolean; nodes: WearSyncNode[] }>;
  pushData(options: { path: string; payload: string }): Promise<{ ok: boolean; path: string }>;
  addListener(
    eventName: 'requestSync',
    listenerFunc: (event: { sourceNodeId: string }) => void
  ): Promise<PluginListenerHandle>;
  addListener(
    eventName: 'toggleBookmark',
    listenerFunc: (event: { id: string; bookmarked: boolean }) => void
  ): Promise<PluginListenerHandle>;
}

const WearSync = registerPlugin<WearSyncPluginInterface>('WearSync');

export const isWearSyncAvailable = (): boolean => {
  return Capacitor.isNativePlatform() && Capacitor.getPlatform() === 'android';
};

function sanitizeSnippet(text: string | undefined, maxLen = 360): string {
  if (!text) return '';
  return text.replace(/\s+/g, ' ').trim().slice(0, maxLen);
}

async function safePush(path: string, payload: unknown): Promise<void> {
  if (!isWearSyncAvailable()) return;
  try {
    await WearSync.pushData({ path, payload: JSON.stringify(payload) });
  } catch {
    // Watch may be out of range or Google Play Services unavailable; ignore gracefully.
  }
}

export async function pushFeedsToWatch(feeds: RssFeed[]): Promise<void> {
  const compact = feeds.map((f) => ({
    id: f.id,
    title: f.title,
    url: f.url,
    category: f.category,
    icon: f.icon || '',
    active: f.active,
  }));
  await safePush(WEAR_SYNC_PATHS.FEEDS, compact);
}

export async function pushArticlesToWatch(articles: NewsItem[], maxItems = 40): Promise<void> {
  // Keep payload compact for Wearable DataItem (~100 KB practical Bluetooth limit).
  const compact = articles.slice(0, maxItems).map((a) => ({
    id: a.id,
    title: a.title,
    link: a.link,
    snippet: sanitizeSnippet(a.contentSnippet),
    pubDate: a.pubDate,
    timestamp: a.timestamp,
    sourceId: a.sourceId,
    sourceName: a.sourceName,
    sourceCategory: a.sourceCategory,
    author: a.author || null,
    imageUrl: a.imageUrl || null,
    isBreaking: Boolean(a.isBreaking),
  }));
  await safePush(WEAR_SYNC_PATHS.ARTICLES, compact);
}

export async function pushSettingsToWatch(settings: AppSettings): Promise<void> {
  await safePush(WEAR_SYNC_PATHS.SETTINGS, {
    accentColor: settings.accentColor || 'orange',
    breakingKeywords: settings.breakingKeywords || [],
    language: settings.language || null,
  });
}

export async function pushBookmarksToWatch(bookmarkIds: Iterable<string>): Promise<void> {
  await safePush(WEAR_SYNC_PATHS.BOOKMARKS, Array.from(bookmarkIds).slice(0, 200));
}

export async function pushReadIdsToWatch(readIds: Iterable<string>): Promise<void> {
  await safePush(WEAR_SYNC_PATHS.READ_IDS, Array.from(readIds).slice(-300));
}

export async function pushFullSnapshotToWatch(snapshot: {
  feeds: RssFeed[];
  articles: NewsItem[];
  settings: AppSettings;
  bookmarkedIds: Iterable<string>;
  readIds: Iterable<string>;
}): Promise<void> {
  if (!isWearSyncAvailable()) return;
  await Promise.all([
    pushFeedsToWatch(snapshot.feeds),
    pushSettingsToWatch(snapshot.settings),
    pushBookmarksToWatch(snapshot.bookmarkedIds),
    pushReadIdsToWatch(snapshot.readIds),
    pushArticlesToWatch(snapshot.articles),
  ]);
}

export function attachWearSyncListeners(handlers: {
  onRequestSync: () => void;
  onToggleBookmark: (id: string, bookmarked: boolean) => void;
}): () => void {
  if (!isWearSyncAvailable()) return () => {};
  const handles: PluginListenerHandle[] = [];
  let cancelled = false;

  WearSync.addListener('requestSync', () => {
    if (!cancelled) handlers.onRequestSync();
  })
    .then((h) => {
      if (cancelled) h.remove().catch(() => {});
      else handles.push(h);
    })
    .catch(() => {});

  WearSync.addListener('toggleBookmark', (event) => {
    if (!cancelled && event?.id) {
      handlers.onToggleBookmark(event.id, Boolean(event.bookmarked));
    }
  })
    .then((h) => {
      if (cancelled) h.remove().catch(() => {});
      else handles.push(h);
    })
    .catch(() => {});

  return () => {
    cancelled = true;
    handles.forEach((h) => h.remove().catch(() => {}));
  };
}
