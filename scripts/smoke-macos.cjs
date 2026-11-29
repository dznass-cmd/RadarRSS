// Smoke test for the packaged macOS Electron .app bundle on macos-latest runners.
const { spawn } = require('node:child_process');
const path = require('node:path');
const os = require('node:os');
const fs = require('node:fs');

function resolveMacExecutable() {
  const candidates = process.arch === 'arm64'
    ? [
        'release/mac-arm64/Radar RSS.app/Contents/MacOS/Radar RSS',
        'release/mac-universal/Radar RSS.app/Contents/MacOS/Radar RSS',
        'release/mac/Radar RSS.app/Contents/MacOS/Radar RSS',
      ]
    : [
        'release/mac/Radar RSS.app/Contents/MacOS/Radar RSS',
        'release/mac-universal/Radar RSS.app/Contents/MacOS/Radar RSS',
        'release/mac-arm64/Radar RSS.app/Contents/MacOS/Radar RSS',
      ];

  for (const rel of candidates) {
    const abs = path.resolve(rel);
    if (fs.existsSync(abs)) return abs;
  }
  throw new Error(`No packaged macOS Radar RSS executable found. Checked: ${candidates.join(', ')}`);
}

const executable = resolveMacExecutable();
const profile = fs.mkdtempSync(path.join(os.tmpdir(), 'radarrss-mac-smoke-'));
const child = spawn(executable, ['--user-data-dir=' + profile], {
  env: { ...process.env, ELECTRON_ENABLE_LOGGING: '1' },
  stdio: ['ignore', 'pipe', 'pipe'],
});

let output = '';
let debug = '';
let stopping = false;

const poll = setInterval(() => {
  try {
    debug = fs.readFileSync(path.join(profile, 'radar-debug.log'), 'utf8');
  } catch (_) {}
  verify();
}, 200);

const timer = setTimeout(
  () => finish(new Error('Packaged macOS application did not load within 45 seconds')),
  45000
);

function finish(error) {
  if (stopping) return;
  stopping = true;
  clearTimeout(timer);
  clearInterval(poll);
  if (error) {
    console.error(error, output, debug);
    process.exitCode = 1;
  } else {
    console.log(`Packaged macOS desktop (${path.basename(path.dirname(path.dirname(path.dirname(executable))))}) loaded its local server and renderer.`);
  }
  child.kill('SIGTERM');
  const killTimer = setTimeout(() => child.kill('SIGKILL'), 5000);
  killTimer.unref();
}

function collect(data) {
  output += data.toString();
  verify();
}

function verify() {
  if (/Server URL: http:\/\/127\.0\.0\.1:\d+ isUp: true/.test(debug) && output.includes('Page did-finish-load successfully!')) {
    finish();
  }
}

child.stdout.on('data', collect);
child.stderr.on('data', collect);
child.on('error', finish);
child.on('exit', (code, signal) => {
  if (!stopping) {
    finish(new Error(`Packaged macOS application exited early: ${code || signal}`));
  }
  fs.rmSync(profile, { recursive: true, force: true });
});
