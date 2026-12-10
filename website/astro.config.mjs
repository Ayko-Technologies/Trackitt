import { defineConfig } from 'astro/config';

// Plain static site. Vercel serves it; middleware.ts (Vercel Routing Middleware)
// does the country routing for "/" only.
export default defineConfig({
  site: 'https://trackitt.app',
  trailingSlash: 'never',
  build: { format: 'file' },
});
