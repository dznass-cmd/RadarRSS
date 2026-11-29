/**
 * Returns true when running inside macOS (Electron darwin or macOS browser/Tauri webview).
 */
export function isMacOS(): boolean {
  if (typeof window === 'undefined') return false;
  if (window.electronAPI?.platform) {
    return window.electronAPI.platform === 'darwin';
  }
  return /Mac|iPod|iPhone|iPad/i.test(navigator.platform || navigator.userAgent);
}

/**
 * Returns the platform-appropriate primary shortcut modifier symbol ("⌘" on macOS, "Ctrl" elsewhere).
 */
export function getModifierKey(): string {
  return isMacOS() ? '⌘' : 'Ctrl';
}
