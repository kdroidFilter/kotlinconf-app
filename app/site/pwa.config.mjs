export default {
    // Written by prerender.mjs
    apart: [/^shots\//],
    // Kept from the first visit, beside the pages, the script and the styles. The rest is kept once seen
    core: [/^fonts\//, /^manifest\.json$/, /^images\/(?!golden_kodee_|.*-512\.png)/],
    // Data asked from the network first, given from the cache offline
    data: ['https://kotlinconf-app-prod.labs.jb.gg/'],
};
