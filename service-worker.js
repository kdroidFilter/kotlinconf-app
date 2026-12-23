// Written by pwa.mjs
const VERSION = 'd196298d69719505';
const FILES = {"404.html":"af4bf468b38904cb","about-app.html":"27f7d79362fe28d7","about-conference.html":"fb6defbd7ba1830c","aboutlibraries.json":"29d2665561bd936d","app-privacy-notice.html":"40387c1d630248a2","app-terms.html":"04a1e17da0220233","code-of-conduct.html":"2596da49efd6d1f7","developer-menu.html":"65233cb2d2d42b08","fonts/fonts.css":"f4438830d5d50dc4","fonts/jetbrains_sans_bold.ttf":"d26ef4ff3cd01ec6","fonts/jetbrains_sans_regular.ttf":"3c788f4a8030eeaa","fonts/jetbrains_sans_semibold.ttf":"f80b4f9da5682df6","golden-kodee.html":"c0e911a510efb42f","images/KotlinConf-icon-192.png":"ecdc9e409dec990b","images/KotlinConf-icon-360.png":"e2c6f03144307c02","images/KotlinConf-icon-512.png":"d664138d1e46d931","images/KotlinConf-icon-maskable-512.png":"a201b61e08403894","images/KotlinConf-splash-screen-dark.svg":"ddfc9a9e15d1ae4f","images/KotlinConf-splash-screen-light.svg":"5ae6bb7337d9b4ac","images/bluesky.svg":"17f31eeaeef812b3","images/golden_kodee_backdrop.png":"d118dbdc947d4b64","images/golden_kodee_banner.png":"eac09a0b138b1365","images/golden_kodee_winner.png":"915c8fef9f4da114","images/golden_kodee_winner_background.png":"2f8ee1b7f69f9a92","images/kodee_code_of_conduct.svg":"431d49db966038fd","images/kodee_emotion_negative.svg":"f9b9c7d12d084ade","images/kodee_emotion_neutral.svg":"a803827ac2dffdda","images/kodee_emotion_positive.svg":"431d49db966038fd","images/kodee_error_loading_anim_bg-dark.svg":"291bd24f939d9ba4","images/kodee_error_loading_anim_bg.svg":"8d6b562cfe40d3ed","images/kodee_error_lost.svg":"bb407422361520d9","images/kodee_frightened.png":"3bce4814bb1b8572","images/kodee_large_negative_dark.svg":"db6c9b82b3502d51","images/kodee_large_negative_light.svg":"1a7c30b37427f637","images/kodee_large_negative_selected.svg":"116873b3ce1b2ee7","images/kodee_large_neutral_dark.svg":"673b01d29cae74dc","images/kodee_large_neutral_light.svg":"e8fee1fd404d0bf5","images/kodee_large_neutral_selected.svg":"f1f3004702a88b01","images/kodee_large_positive_dark.svg":"9d07b423c1610b95","images/kodee_large_positive_light.svg":"736f471551d8e65a","images/kodee_large_positive_selected.svg":"9e5bd3e6935737ad","images/kodee_notifications.svg":"e2129b07fa0a31ac","images/kodee_privacy.svg":"bc3243ba1bd08749","images/kodee_small_negative_filled.svg":"af67bb8abcb7de05","images/kodee_small_negative_outline.svg":"c2e2cad14c6c6e30","images/kodee_small_neutral_filled.svg":"f87d3ff1ed8a40f2","images/kodee_small_neutral_outline.svg":"204e5cf01a256e2e","images/kodee_small_positive_filled.svg":"ea45bb71bdbf4ff1","images/kodee_small_positive_outline.svg":"d68ca42012b6e10c","images/made_with_junie-dark.svg":"b8fb9e3839a55900","images/made_with_junie.svg":"6ffdf1e2ab6b2c4b","images/play_video.svg":"44d3d15c1c6e9c4c","images/session_codelab.svg":"db4b73d2580da552","images/session_education.svg":"f60e1fdd498f8861","images/slack.svg":"c908ca5233207910","images/theme_dark.svg":"34a938a299409c57","images/theme_light.svg":"b889717d535126e8","images/theme_system.svg":"f53e6b08a59e0b46","images/twitter.svg":"1b04ecddbf291be0","index.html":"36746eaef8ceac3a","info.html":"8ef456bf226835cb","kotlinconf.js":"878f11b7d50f89a0","licenses.html":"b6d0d347963791fb","manifest.json":"9d6e1d817a358da3","map.html":"69f3caef084294fa","partners.html":"6d3b58bf69432bab","privacy-consent.html":"7c7f3621d9eaa798","privacy-notice.html":"6d37388de63a7023","settings.html":"acb40c668d8d8b8d","shots/golden-kodee-desktop-any-en.html":"51de3b5912b14762","shots/golden-kodee-phone-any-en.html":"fa1d8d4bd7ed2877","shots/info-desktop-any-en.html":"5ed97b4c850660ac","shots/info-phone-any-en.html":"5ed97b4c850660ac","shots/partners-desktop-any-en.html":"637737cb75c420e5","shots/partners-phone-any-en.html":"637737cb75c420e5","shots/schedule-desktop-any-en.html":"0521ea8c12c8469d","shots/schedule-phone-any-en.html":"97ab87bc3924383e","shots/speakers-desktop-any-en.html":"54e7a26c532ff2c9","shots/speakers-phone-any-en.html":"93ed2ebea43b6c63","shots/welcome-desktop-any-en.html":"8ad53f909ea47c24","shots/welcome-phone-any-en.html":"8ad53f909ea47c24","speakers.html":"735eb2e152a1fcf3","terms.html":"b70f721aa6957234","welcome.html":"31b55a400f3e21f6","welcome/notifications.html":"6268fa965e861ef8"};
const CORE = ["404.html","about-app.html","about-conference.html","app-privacy-notice.html","app-terms.html","code-of-conduct.html","developer-menu.html","fonts/fonts.css","fonts/jetbrains_sans_bold.ttf","fonts/jetbrains_sans_regular.ttf","fonts/jetbrains_sans_semibold.ttf","golden-kodee.html","images/KotlinConf-icon-192.png","images/KotlinConf-icon-360.png","images/KotlinConf-splash-screen-dark.svg","images/KotlinConf-splash-screen-light.svg","images/bluesky.svg","images/kodee_code_of_conduct.svg","images/kodee_emotion_negative.svg","images/kodee_emotion_neutral.svg","images/kodee_emotion_positive.svg","images/kodee_error_loading_anim_bg-dark.svg","images/kodee_error_loading_anim_bg.svg","images/kodee_error_lost.svg","images/kodee_frightened.png","images/kodee_large_negative_dark.svg","images/kodee_large_negative_light.svg","images/kodee_large_negative_selected.svg","images/kodee_large_neutral_dark.svg","images/kodee_large_neutral_light.svg","images/kodee_large_neutral_selected.svg","images/kodee_large_positive_dark.svg","images/kodee_large_positive_light.svg","images/kodee_large_positive_selected.svg","images/kodee_notifications.svg","images/kodee_privacy.svg","images/kodee_small_negative_filled.svg","images/kodee_small_negative_outline.svg","images/kodee_small_neutral_filled.svg","images/kodee_small_neutral_outline.svg","images/kodee_small_positive_filled.svg","images/kodee_small_positive_outline.svg","images/made_with_junie-dark.svg","images/made_with_junie.svg","images/play_video.svg","images/session_codelab.svg","images/session_education.svg","images/slack.svg","images/theme_dark.svg","images/theme_light.svg","images/theme_system.svg","images/twitter.svg","index.html","info.html","kotlinconf.js","licenses.html","manifest.json","map.html","partners.html","privacy-consent.html","privacy-notice.html","settings.html","speakers.html","terms.html","welcome.html","welcome/notifications.html"];
const DATA = ["https://kotlinconf-app-prod.labs.jb.gg/"];
const PICTURES = [];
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
const pageOf = (name) => [name || 'index.html', name + '.html', name.replace(/\/$/, '') + '/index.html', '404.html'].find((file) => file in FILES);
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
        else if (isData(url) || /\.(png|jpe?g|webp|avif|svg)$/.test(url.pathname) || PICTURES.some((start) => address.startsWith(start))) event.waitUntil(seen(new Request(address), true).catch(() => {}));
    }
});
// The site's own worker
// const KOTLIN_CONF_CACHE = 'kotlin-conf-cache';
// const staticUrlsToCache = [];
//
// self.addEventListener('install', function (event) {
//     event.waitUntil(
//         caches.open(KOTLIN_CONF_CACHE)
//             .then(cache =>
//                 Promise.all(
//                     staticUrlsToCache.map(file =>
//                         cache.add(file)
//                             .catch(_ => console.error(`Can't load ${file} to cache`))
//                     )
//                 )
//             ).then(_ => console.log("Offline mode is Ready!"))
//     );
// });
//
// self.addEventListener('fetch', event => {
//     if (event.request === "no-cache") return;
//
//     event.respondWith(
//         caches.match(event.request)
//             .then(response =>
//                 response ?? fetch(event.request)
//                     .then(response => {
//                         if (response == null || response.status !== 200) {
//                             return caches.match(event.request)
//                                 .then(cacheResponse => 
//                                   cacheResponse ?? response
//                                 );
//                         }
//
//                         const responseToCache = response.clone();
//
//                         caches.open(KOTLIN_CONF_CACHE)
//                             .then(cache => cache.put(event.request, responseToCache));
//
//                         return response;
//                     })
//                     .catch(error => caches.match(event.request))
//             )
//     )
// });
//
// self.addEventListener('activate', event => {
//     const cacheAllowlist = [KOTLIN_CONF_CACHE];
//
//     event.waitUntil(
//         caches.keys().then(cacheNames =>
//             Promise.all(
//                 cacheNames.map(cacheName => {
//                     if (cacheAllowlist.indexOf(cacheName) === -1) {
//                         return caches.delete(cacheName);
//                     }
//                 })
//             )
//         )
//     );
// });

const map = new Map()

self.addEventListener('message', function(event) {
    console.log('Service worker received a message: ', event.data);

    if (event.data.command === 'register-notification') {
        const id = setTimeout(() => {
          self.registration.showNotification(event.data.title, { body: event.data.body });
          map.delete(event.data.notificationId)
        }, event.data.delay)
        map.set(event.data.notificationId, id)
    }
    if (event.data.command === 'cancel-notification') {
        const id = map.get(event.data.notificationId)
        if (id != undefined) {
            clearTimeout(id)
            map.delete(event.data.notificationId)
        }
    }
  });
