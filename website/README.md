# trackitt.app

The Trackitt website: a static Astro site served by Vercel. Designs live in Paper ("Website — Pages v2"; design system board 10).

```sh
npm install
npm run dev      # http://localhost:4321
npm run build    # static HTML in dist/
npm test         # checks the country routing in middleware.ts
npm run og       # re-renders the link-preview images (needs Chromium)
```

## How it fits together

- **Pages:** `src/pages`. `/` and `/gh` share `src/components/HomePage.astro`; their wording is in `src/data/regions.ts`.
- **Country routing:** `middleware.ts` (Vercel Routing Middleware) sends visitors in Ghana from `/` to `/gh`, using the country Vercel adds at its edge. Clicks from the site's own pages are never redirected, so the footer country picker works without a cookie. Nothing is stored.
- **Release facts:** `src/data/release.ts` holds the version, size, checksum and certificate. Update it with every release.
- **No third parties:** fonts are self-hosted, and the Content-Security-Policy in `vercel.json` only allows this site's own files.

## Deploying

Vercel project with **Root Directory** `website`, framework preset **Other** (set in `vercel.json`). The country header only exists on deployed URLs, so test routing on a preview deployment.
