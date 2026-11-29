const { test } = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const { createAutoStart } = require('../electron/autostart.cjs');
const { buildMacMenuTemplate } = require('../electron/macos-menu.cjs');

test('macOS autostart uses Electron login-item settings', () => {
  let settingsState = { openAtLogin: false, openAsHidden: false };
  const app = {
    getPath: () => '/unused',
    getLoginItemSettings: () => settingsState,
    setLoginItemSettings: (value) => {
      settingsState = { ...value };
    },
  };

  const auto = createAutoStart(app, { platform: 'darwin', env: {} });
  assert.equal(auto.get(), false);
  assert.equal(auto.set(true), true);
  assert.equal(settingsState.openAtLogin, true);
  assert.equal(settingsState.openAsHidden, true);
  assert.equal(auto.set(false), false);
  assert.equal(settingsState.openAtLogin, false);
});

test('macOS application menu exposes standard Edit shortcuts and triggers callbacks', () => {
  const calls = [];
  const template = buildMacMenuTemplate({
    appName: 'Radar RSS',
    onRefreshFeeds: () => calls.push('refresh'),
    onFocusSearch: () => calls.push('search'),
    onToggleBookmarks: () => calls.push('bookmarks'),
    onOpenCreateBlock: () => calls.push('newBlock'),
    onToggleTheme: () => calls.push('theme'),
    onOpenSettings: () => calls.push('settings'),
    onCheckForUpdates: () => calls.push('updates'),
  });

  const editMenu = template.find((item) => item.label === 'Editar');
  assert.ok(editMenu, 'Editar menu is required for Cmd+C/V/X/A on macOS');
  const editRoles = new Set(editMenu.submenu.map((entry) => entry.role).filter(Boolean));
  for (const requiredRole of ['undo', 'redo', 'cut', 'copy', 'paste', 'selectAll']) {
    assert.ok(editRoles.has(requiredRole), `Missing Edit menu role: ${requiredRole}`);
  }

  const allSubmenus = template.flatMap((section) => section.submenu || []);
  for (const accel of ['CmdOrCtrl+,', 'CmdOrCtrl+R', 'CmdOrCtrl+N', 'CmdOrCtrl+F', 'CmdOrCtrl+B', 'CmdOrCtrl+D']) {
    const entry = allSubmenus.find((item) => item.accelerator === accel);
    assert.ok(entry, `Missing accelerator ${accel}`);
    entry.click();
  }

  const updatesEntry = allSubmenus.find((item) => item.label === 'Verificar Atualizações...');
  assert.ok(updatesEntry);
  updatesEntry.click();

  assert.deepEqual(calls, ['settings', 'refresh', 'newBlock', 'search', 'bookmarks', 'theme', 'updates']);
});

test('macOS packaging assets, entitlements, and Electron/Tauri configs are configured', () => {
  const root = path.resolve(__dirname, '..');

  const icnsHeader = fs.readFileSync(path.join(root, 'src-tauri/icons/icon.icns')).subarray(0, 4).toString('ascii');
  assert.equal(icnsHeader, 'icns');

  const plist = fs.readFileSync(path.join(root, 'electron/entitlements.mac.plist'), 'utf8');
  for (const key of [
    'com.apple.security.cs.allow-jit',
    'com.apple.security.cs.disable-library-validation',
    'com.apple.security.network.client',
    'com.apple.security.network.server',
  ]) {
    assert.ok(plist.includes(key), `Missing entitlement ${key}`);
  }

  const pkg = JSON.parse(fs.readFileSync(path.join(root, 'package.json'), 'utf8'));
  assert.ok(pkg.scripts['build:mac']);
  assert.equal(pkg.build.mac.icon, 'build/icon.icns');
  assert.equal(pkg.build.mac.entitlements, 'electron/entitlements.mac.plist');
  assert.equal(pkg.build.mac.entitlementsInherit, 'electron/entitlements.mac.plist');
  assert.equal(pkg.build.mac.darkModeSupport, true);
  assert.ok(pkg.build.dmg);

  const targets = pkg.build.mac.target;
  const dmgTarget = targets.find((t) => t.target === 'dmg');
  const zipTarget = targets.find((t) => t.target === 'zip');
  assert.deepEqual(dmgTarget.arch, ['arm64', 'x64']);
  assert.deepEqual(zipTarget.arch, ['arm64', 'x64']);

  const tauriConf = JSON.parse(fs.readFileSync(path.join(root, 'src-tauri/tauri.conf.json'), 'utf8'));
  assert.ok(tauriConf.bundle.macOS);
  assert.equal(tauriConf.bundle.resources['../dist/server.cjs'], 'server.cjs');
});
