// pwa.mjs [SITE]     : makes the exported site installable and usable offline (Node 22+). Run last.
// pwa.mjs check URL  : once online, tells whether the host serves the files the worker expects.
//
// It writes service-worker.js, which knows each file of the site by the hash of its content: a file is taken from the
// cache only under the hash of the current version, so an update cannot leave an old one behind. A new version is
// downloaded beside the current one, checked, and replaces it whole. pwa.config.mjs says what to keep from the start.
import { createHash } from 'node:crypto';
import { existsSync, readdirSync, readFileSync, statSync, writeFileSync } from 'node:fs';
import path from 'node:path';

const hashOf = (bytes) => createHash('sha256').update(bytes).digest('hex').slice(0, 16);

if (process.argv[2] === 'check') {
    const site = process.argv[3].replace(/\/?$/, '/');
    const answer = await fetch(`${site}service-worker.js`, { cache: 'no-store' });
    const worker = answer.ok ? await answer.text() : '';
    const read = (name) => JSON.parse(new RegExp(`const ${name} = (.*);`).exec(worker)?.[1] ?? 'null');
    const files = read('FILES'), core = new Set(read('CORE'));
    if (!files) {
        console.log(`${site}service-worker.js (${answer.status}) was not written by pwa.mjs`);
        process.exit(1);
    }
    const wrong = [], left = Object.keys(files);
    await Promise.all(Array.from({ length: 12 }, async () => {
        for (let name; (name = left.shift()); ) {
            const file = await fetch(`${site}${name}?v=${files[name]}`);
            if (!file.ok || hashOf(Buffer.from(await file.arrayBuffer())) !== files[name]) wrong.push(`${name} (${file.status}${core.has(name) ? ', blocks the update' : ', not kept offline'})`);
        }
    }));
    console.log(`version ${/const VERSION = '(.*)'/.exec(worker)[1]}: ${Object.keys(files).length - wrong.length} of ${Object.keys(files).length} files as expected`, wrong.join(', '));
    process.exit(wrong.length ? 1 : 0);
}

const { default: config } = await import('./pwa.config.mjs');
const site = path.resolve(process.argv[2] ?? path.join(import.meta.dirname, '.kobweb/site'));
const workerFile = path.join(site, 'service-worker.js');
// What the site's own worker does, notifications for example, is kept after the cache
const OWN = "// The site's own worker\n";
const found = existsSync(workerFile) ? readFileSync(workerFile, 'utf8') : '';
const own = (found.startsWith('// Written by pwa.mjs') ? found.slice(found.indexOf(OWN) + OWN.length) : found).trim();
// The path the site was exported for, "" at the root of its host
const home = readFileSync(path.join(site, 'index.html'), 'utf8');
const root = (/<script src="([^":]*)\/[^/"]+\.js"><\/script>\s*<\/body>/.exec(home) ?? /<link rel="preload" as="script" href="([^":]*)\/[^/"]+\.js"/.exec(home))[1];
// Files that aren't pages of the site, though they may end with .html
const apart = (name) => (config.apart ?? []).some((pattern) => pattern.test(name));

// Runs in the head of each page
const register = `(() => {
const workers = navigator.serviceWorker;
if (!workers) return;
let controlled = !!workers.controller, used = false, outdated = false;
['pointerdown', 'keydown', 'wheel'].forEach((type) => addEventListener(type, () => (used = true), { capture: true, passive: true }));
// A new version took over: shown at once when the visitor did nothing yet, else at the next link they follow
workers.addEventListener('controllerchange', () => {
    if (!controlled) return (controlled = true);
    outdated = true;
    if (!used) location.reload();
});
addEventListener('click', (event) => {
    const link = event.target.closest?.('a[href]');
    if (outdated && link?.origin === location.origin && link.pathname !== location.pathname) event.stopImmediatePropagation();
}, true);
addEventListener('load', async () => {
    const registration = await workers.register('${root}/service-worker.js', { updateViaCache: 'none' });
    const check = () => navigator.onLine && registration.update().catch(() => {});
    // At each opening: for a known worker register() asks nothing, and the browser's own check comes when it likes
    if (workers.controller) check();
    addEventListener('visibilitychange', () => document.visibilityState === 'visible' && check());
    setInterval(check, 3600000);
    // What this page loaded before the worker was there
    if (!workers.controller) {
        const { active } = await workers.ready;
        setTimeout(() => active.postMessage({ keep: performance.getEntriesByType('resource').map((entry) => entry.name) }), 3000);
    }
});
})();`;

for (const page of readdirSync(site, { recursive: true }).filter((name) => name.endsWith('.html') && !apart(name))) {
    const file = path.join(site, page);
    const html = readFileSync(file, 'utf8').replace(/<script id="pwa">[\s\S]*?<\/script>/, '');
    writeFileSync(file, html.replace('</head>', () => `<script id="pwa">${register}</script></head>`));
}

const names = readdirSync(site, { recursive: true })
    .map((name) => name.split(path.sep).join('/'))
    .filter((name) => statSync(path.join(site, name)).isFile() && !name.endsWith('.map') && !name.split('/').some((part) => part.startsWith('.')) && name !== 'service-worker.js')
    .sort();
const files = Object.fromEntries(names.map((name) => [name, hashOf(readFileSync(path.join(site, name)))]));
const core = names.filter((name) => !apart(name) && /\.(html|js|css|webmanifest)$/.test(name) || config.core.some((pattern) => pattern.test(name)));
const version = hashOf(JSON.stringify([files, core, config.data, config.pictures]) + own);

writeFileSync(workerFile, `// Written by pwa.mjs
const VERSION = '${version}';
const FILES = ${JSON.stringify(files)};
const CORE = ${JSON.stringify(core)};
const DATA = ${JSON.stringify(config.data ?? [])};
const PICTURES = ${JSON.stringify(config.pictures ?? [])};
const SCOPE = self.registration.scope;
// The caches belong to the whole origin, which other sites may share: the names carry the site's address
const SITE_CACHE = 'files ' + SCOPE, SEEN_CACHE = 'seen ' + SCOPE;
const keyOf = (name) => SCOPE + name + '?v=' + FILES[name];

const hashOf = async (bytes) =>
    [...new Uint8Array(await crypto.subtle.digest('SHA-256', bytes))].map((byte) => byte.toString(16).padStart(2, '0')).join('').slice(0, 16);

/** A file of the site, of this version and no other: null when neither the cache nor the host has it. */
async function fileOf(name) {
    const cache = await caches.open(SITE_CACHE);
    const kept = await cache.match(keyOf(name));
    if (kept) return kept;
    // First what the browser may have just loaded for the page, then the host's, past every cache on the way
    for (const [address, mode] of [[SCOPE + name, 'force-cache'], [keyOf(name), 'reload']]) {
        const answer = await fetch(address, { cache: mode });
        if (!answer.ok) continue;
        const bytes = await answer.arrayBuffer();
        if (await hashOf(bytes) !== FILES[name]) continue;
        const headers = { 'content-type': answer.headers.get('content-type') ?? 'application/octet-stream' };
        await cache.put(keyOf(name), new Response(bytes, { headers }));
        return new Response(bytes, { headers });
    }
    return null;
}

/** What comes from elsewhere: pictures from the cache then refreshed, data from the network and from the cache offline. */
async function seen(request, refreshed) {
    const cache = await caches.open(SEEN_CACHE);
    const asked = fetch(request.url, { mode: 'cors', credentials: 'omit', headers: request.headers }).then(async (answer) => {
        if (answer.ok) await cache.put(request.url, answer.clone());
        return answer;
    });
    const kept = await cache.match(request.url);
    if (refreshed && kept) { asked.catch(() => {}); return kept; }
    return asked.catch((error) => { if (kept) return kept; throw error; });
}

const nameOf = (url) => decodeURIComponent(url.pathname.slice(new URL(SCOPE).pathname.length));
const pageOf = (name) => [name || 'index.html', name + '.html', name.replace(/\\/$/, '') + '/index.html', '404.html'].find((file) => file in FILES);
const isData = (url) => DATA.some((start) => url.href.startsWith(start));

self.addEventListener('install', (event) => event.waitUntil((async () => {
    const left = [...CORE];
    // One file missing or wrong and the version is not installed: the current one stays, and the browser tries again later
    await Promise.all(Array.from({ length: 6 }, async () => {
        for (let name; (name = left.shift()); ) if (!(await fileOf(name))) throw new Error('Not this version: ' + name);
    }));
    await self.skipWaiting();
})()));

self.addEventListener('activate', (event) => event.waitUntil((async () => {
    const cache = await caches.open(SITE_CACHE);
    const current = new Set(Object.keys(FILES).map((name) => new URL(keyOf(name)).href));
    await Promise.all((await cache.keys()).filter(({ url }) => !current.has(url)).map((request) => cache.delete(request)));
    const others = await caches.open(SEEN_CACHE);
    const old = await others.keys();
    await Promise.all(old.slice(0, Math.max(0, old.length - 500)).map((request) => others.delete(request)));
    await self.clients.claim();
})()));

self.addEventListener('fetch', (event) => {
    const { request } = event;
    if (request.method !== 'GET' || request.headers.has('range') || request.headers.has('authorization')) return;
    const url = new URL(request.url);
    if (request.url.startsWith(SCOPE)) {
        const name = request.mode === 'navigate' ? pageOf(nameOf(url)) : nameOf(url);
        if (name in FILES) event.respondWith(fileOf(name).then((file) => file ?? fetch(request)));
    } else if (request.destination === 'image') {
        event.respondWith(seen(request, true).catch(() => fetch(request)));
    } else if (isData(url)) {
        event.respondWith(seen(request, false));
    }
});

self.addEventListener('message', (event) => {
    for (const address of event.data?.keep ?? []) {
        const url = new URL(address);
        const name = address.startsWith(SCOPE) ? nameOf(url) : null;
        if (name !== null) { if (name in FILES) event.waitUntil(fileOf(name).catch(() => {})); }
        else if (isData(url) || /\\.(png|jpe?g|webp|avif|svg)$/.test(url.pathname) || PICTURES.some((start) => address.startsWith(start))) event.waitUntil(seen(new Request(address), true).catch(() => {}));
    }
});
${OWN}${own}
`);
const weight = core.reduce((sum, name) => sum + statSync(path.join(site, name)).size, 0);
console.log(`version ${version}: ${names.length} files known, ${core.length} kept from the first visit (${Math.round(weight / 1024)} KB before compression)`);
