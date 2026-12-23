// Without the version, ApplicationStorageImpl.kt clears the storage
const known = { storageVersion: '2026001', onboardingComplete: 'true' };

export default {
    pages: [
        { name: 'schedule', address: '/', storage: known, minimum: 3000 },
        { name: 'welcome', address: '/' },
        { name: 'speakers', address: '/speakers', storage: known, minimum: 1000 },
        { name: 'golden-kodee', address: '/golden-kodee', storage: known, minimum: 1000 },
        { name: 'partners', address: '/partners', storage: known, minimum: 30 },
        { name: 'info', address: '/info', storage: known, minimum: 60 },
    ],
    // As WindowSize.kt: the first whose query matches
    sizes: [
        { name: 'desktop', query: '(min-width: 600.02px) and (min-height: 480px)', width: 1280, height: 900, systems: [{ name: 'any' }] },
        { name: 'phone', width: 390, height: 844, systems: [{ name: 'any' }] },
    ],
    languages: ['en'],
    language: `() => 'en'`,
    // A new visitor is sent from the schedule to the welcome
    shown: [
        { files: ['index.html'], pick: `localStorage.getItem('onboardingComplete') === 'true' ? 'schedule' : 'welcome'` },
        ...['speakers', 'golden-kodee', 'partners', 'info'].map((name) => ({ files: [`${name}.html`], pick: `'${name}'` })),
    ],
};
