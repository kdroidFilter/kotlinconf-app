// prerender.mjs [SITE] : what each page shows once its data is there, kept as HTML beside the exported site (Node 22+, Chrome).
//
// Kobweb exports a page as it is before its data comes. Here each page is opened, left to load, and the top of its
// content is saved in shots/<page>-<size>-<system>-<language>.html. A script in the head of the page asks for the one of the
// visitor, shows it while the app starts under it, and takes it away as soon as the app shows as much.
// prerender.config.mjs says which pages, in which sizes and languages, and on which systems when the content follows them.
import { spawn } from 'node:child_process';
import { existsSync, mkdirSync, mkdtempSync, readFileSync, rmSync, statSync, writeFileSync } from 'node:fs';
import { createServer } from 'node:http';
import os from 'node:os';
import path from 'node:path';
import config from './prerender.config.mjs';

const site = path.resolve(process.argv[2] ?? path.join(import.meta.dirname, '.kobweb/site'));
// The path the site was exported for, "" at the root of its host
const root = /<script src="(.*)\/[^/"]+"><\/script>\s*<\/body>/.exec(readFileSync(path.join(site, 'index.html'), 'utf8'))[1];
const sleep = (ms) => new Promise((resolve) => setTimeout(resolve, ms));

const types = { '.html': 'text/html', '.js': 'text/javascript', '.css': 'text/css', '.json': 'application/json', '.svg': 'image/svg+xml' };
const server = createServer((request, response) => {
    const asked = decodeURIComponent(new URL(request.url, 'http://x').pathname).slice(root.length) || '/';
    const file = [asked, `${asked}.html`, `${asked}/index.html`].map((p) => path.join(site, p)).find((f) => f.startsWith(site) && existsSync(f) && statSync(f).isFile());
    response.writeHead(file ? 200 : 404, { 'content-type': types[path.extname(file ?? '')] ?? 'application/octet-stream' }).end(file && readFileSync(file));
});
await new Promise((resolve) => server.listen(0, resolve));
const origin = `http://localhost:${server.address().port}`;

// Runs in the page: null until its content is still, then the top of it as HTML
const capture = (minimum) => `(() => {
    const main = document.querySelector('#_kobweb-root main');
    const length = main?.textContent.length ?? 0;
    const now = performance.now();
    if (window.__length !== length) { window.__length = length; window.__since = now; }
    if (length < ${minimum} || now - window.__since < 1500) return null;
    const limit = innerHeight * 1.6;
    const cut = (element) => {
        for (const child of [...element.children]) {
            const box = child.getBoundingClientRect();
            if (box.height && box.top > limit) child.remove();
            else if (box.bottom > limit) cut(child);
        }
    };
    const copy = document.getElementById('_kobweb-root');
    cut(main);
    copy.querySelectorAll('style, script, dialog').forEach((e) => e.remove());
    copy.querySelectorAll('[autofocus]').forEach((e) => e.removeAttribute('autofocus'));
    // What the app writes on the root of the document, on which the styles depend
    const { lang, dir, style } = document.documentElement;
    return JSON.stringify({ lang, dir, style: style.cssText }) + '\\n' + copy.innerHTML;
})()`;

const CHROME = process.env.CHROME_PATH ?? ['/Applications/Google Chrome.app/Contents/MacOS/Google Chrome', '/usr/bin/google-chrome', '/usr/bin/chromium'].find(existsSync);
const profile = mkdtempSync(path.join(os.tmpdir(), 'prerender-'));
const chrome = spawn(CHROME, ['--headless=new', '--remote-debugging-port=0', `--user-data-dir=${profile}`, '--no-first-run', '--hide-scrollbars', '--disable-renderer-backgrounding', '--disable-background-timer-throttling', '--disable-backgrounding-occluded-windows']);
const address = await new Promise((resolve) => {
    let said = '';
    chrome.stderr.on('data', (text) => { said += text; const found = /ws:\/\/\S+/.exec(said); if (found) resolve(found[0]); });
});
const socket = new WebSocket(address);
await new Promise((resolve) => (socket.onopen = resolve));
const waiting = new Map();
let last = 0;
socket.onmessage = ({ data }) => { const { id, result, error } = JSON.parse(data); waiting.get(id)?.(error ? Promise.reject(new Error(error.message)) : result); waiting.delete(id); };
const send = (method, params = {}, sessionId) => new Promise((resolve) => { waiting.set(++last, resolve); socket.send(JSON.stringify({ id: last, method, params, sessionId })); });

async function shoot({ name, address: route, storage = {}, minimum = 60 }, size, system, language) {
    const { browserContextId } = await send('Target.createBrowserContext');
    const { targetId } = await send('Target.createTarget', { url: 'about:blank', browserContextId });
    const { sessionId } = await send('Target.attachToTarget', { targetId, flatten: true });
    const page = (method, params) => send(method, params, sessionId);
    await page('Emulation.setDeviceMetricsOverride', { width: size.width, height: size.height, deviceScaleFactor: 1, mobile: false });
    await page('Emulation.setEmulatedMedia', { features: [{ name: 'prefers-reduced-motion', value: 'reduce' }, { name: 'prefers-color-scheme', value: 'light' }] });
    if (system.agent) await page('Emulation.setUserAgentOverride', { userAgent: system.agent });
    await page('Page.addScriptToEvaluateOnNewDocument', {
        source: `window.__prerendering = true; Object.defineProperty(navigator, 'languages', { get: () => [${JSON.stringify(language)}] }); Object.defineProperty(navigator, 'language', { get: () => ${JSON.stringify(language)} });
            if (location.protocol === 'http:') Object.entries(${JSON.stringify(storage)}).forEach(([k, v]) => localStorage.setItem(k, v));`,
    });
    await page('Page.enable');
    await page('Page.navigate', { url: `${origin}${root}${route}` });
    const end = Date.now() + 25_000;
    let html = null;
    while (!html && Date.now() < end) {
        await sleep(200);
        html = (await page('Runtime.evaluate', { expression: capture(minimum), returnByValue: true })).result?.value ?? null;
    }
    await send('Target.disposeBrowserContext', { browserContextId });
    if (!html) throw new Error(`${name} ${size.name} ${system.name} ${language}: no content`);
    // The addresses of this machine must not leave it
    writeFileSync(path.join(site, 'shots', `${[name, size.name, system.name, language].join('-')}.html`), html.replaceAll(origin, '').replace(/>\s+</g, (gap) => (gap.length > 1 ? '> <' : gap)));
}

mkdirSync(path.join(site, 'shots'), { recursive: true });
const jobs = config.pages.flatMap((page) => config.sizes.flatMap((size) => size.systems.flatMap((system) => config.languages.map((language) => () => shoot(page, size, system, language)))));
const failures = [];
const total = jobs.length;
await Promise.all(Array.from({ length: 8 }, async () => {
    for (let job; (job = jobs.shift()); ) await job().catch(() => job()).catch((error) => failures.push(error.message));
}));
socket.close();
chrome.kill();
server.close();
await sleep(300);
rmSync(profile, { recursive: true, force: true, maxRetries: 5 });

// Runs in the head of each page. The app starts once the shot is drawn: with a script already in the cache, it would
// hold the page's thread before. Without a shot, or when it is late, it starts at once
const show = (pick, script) => `(() => {
let started = false;
const clean = () => document.querySelectorAll('#shot, style.shot').forEach((e) => e.remove());
const start = () => {
    if (started) return;
    started = true;
    document.head.append(Object.assign(document.createElement('script'), { src: '${script}' }));
};
const alone = () => { clean(); start(); };
if (window.__prerendering) return alone();
const name = ${pick};
const language = (${config.language})();
const size = ${JSON.stringify(config.sizes.map(({ name, query, systems }) => [name, query, systems.map((s) => [s.name, s.test])]))}.find(([, query]) => !query || matchMedia(query).matches);
const system = size[2].find(([, test]) => !test || new RegExp(test).test(navigator.userAgent));
if (!name || !language || !system) return alone();
setTimeout(start, 1000);
(${config.ahead ?? '() => []'})(language).forEach((file) => document.head.append(
    Object.assign(document.createElement('link'), { rel: 'preload', as: 'fetch', crossOrigin: 'anonymous', href: '${root}' + file }),
));
fetch('${root}/shots/' + [name, size[0], system[0], language].join('-') + '.html', { priority: 'high' }).then((r) => r.ok ? r.text() : null).then((saved) => {
    const begin = () => {
        const root = document.getElementById('_kobweb-root');
        if (!root) return requestAnimationFrame(begin);
        const enough = (element) => element?.textContent.length ?? 0;
        const line = saved.indexOf('\\n');
        const page = JSON.parse(saved.slice(0, line));
        const shot = document.createElement('div');
        shot.id = 'shot';
        shot.innerHTML = saved.slice(line + 1);
        const wanted = enough(shot.querySelector('main')) * 0.8;
        const ready = () => enough(root.querySelector('main')) >= wanted;
        if (ready()) return alone();
        Object.assign(document.documentElement, { lang: page.lang, dir: page.dir });
        document.documentElement.style.cssText += page.style;
        root.style.visibility = 'hidden';
        document.body.prepend(shot);
        (${config.placed ?? '() => {}'})(shot);
        const until = performance.now() + 12000;
        const watch = () => {
            if (!ready() && until > performance.now()) return requestAnimationFrame(watch);
            clean();
            root.style.visibility = '';
            performance.mark('app');
        };
        watch();
        // Once a frame showed it
        requestAnimationFrame(() => requestAnimationFrame(() => setTimeout(start)));
    };
    if (saved) begin(); else alone();
}).catch(alone);
})();`;
const style = '<style>body{position:relative}#shot{position:absolute;inset:0 0 auto;z-index:1}#shot,#shot *{animation:none!important;transition:none!important}</style>';
for (const { files, pick } of config.shown) {
    for (const file of files) {
        const html = readFileSync(path.join(site, file), 'utf8');
        // What the export drew of the page gives way to its content; its styles stay
        const start = html.indexOf('>', html.indexOf('id="_kobweb-root"')) + 1;
        const end = html.lastIndexOf('</div>', html.lastIndexOf('<script src='));
        // in the head, as the app empties the root before it draws its own
        const styles = (html.slice(start, end).match(/<style[\s\S]*?<\/style>/g)?.join('\n') ?? '').replaceAll('<style', '<style class="shot"');
        const [tag, script] = /<script src="([^"]+)"><\/script>/.exec(html.slice(end));
        const kept = html.slice(0, start) + html.slice(end).replace(tag, '');
        const fonts = (config.fonts ?? []).map((font) => `<link rel="preload" as="font" type="font/woff2" crossorigin href="${root}${font}">`).join('');
        const head = `<link rel="preload" as="script" href="${script}">${fonts}${styles}${style}<script>${show(pick, script)}</script></head>`;
        writeFileSync(path.join(site, file), kept.replace('</head>', () => head));
    }
}
console.log(`${total - failures.length} of ${total} shots`, failures.join('\n'));
if (failures.length) process.exitCode = 1;
