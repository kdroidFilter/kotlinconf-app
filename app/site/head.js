// Kobweb reads this script as XML: no ampersand nor less-than sign in it
// Before the first paint: the theme the visitor chose, which the app keeps under the key "theme"
(() => {
    const theme = localStorage.getItem('theme');
    const dark = theme === 'LIGHT' ? false : theme === 'DARK' || matchMedia('(prefers-color-scheme: dark)').matches;
    document.documentElement.classList.remove('silk-light', 'silk-dark');
    document.documentElement.classList.add(dark ? 'silk-dark' : 'silk-light');
})();
// Ktor looks for these on Node.js
window.process = { env: {}, release: {} };
// randomUUID is missing outside https and localhost
if (!crypto.randomUUID) {
    crypto.randomUUID = () => '10000000-1000-4000-8000-100000000000'.replace(/[018]/g, (c) =>
        (+c ^ (crypto.getRandomValues(new Uint8Array(1))[0] % (16 >> (+c / 4)))).toString(16));
}
window.supportsNotifications = 'Notification' in window;
if (!window.supportsNotifications) {
    window.Notification = class Notification {
        static permission = 'default';
        static requestPermission = async () => 'default';
    };
}
if ('serviceWorker' in navigator) addEventListener('load', () => navigator.serviceWorker.register('/service-worker.js'));
