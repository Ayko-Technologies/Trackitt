// Vercel Routing Middleware: sends visitors in Ghana from "/" to "/gh".
//
// - The country comes from Vercel's edge (x-vercel-ip-country). Nothing is stored or logged.
// - Only visits arriving from outside the site are redirected. A click from one of our own
//   pages (for example the footer country picker) is never bounced back, so no cookie is needed.
// - Crawlers get no special treatment: Google treats a crawler from a country like a visitor
//   from there, and every page carries hreflang + x-default.
// - The redirect is never cached, so one visitor's country can't be served to another.
import { geolocation, next } from '@vercel/functions';

export const config = { matcher: ['/'] };

const COUNTRY_PAGES: Record<string, string> = { GH: '/gh' };

export default function middleware(request: Request) {
  const url = new URL(request.url);
  if (url.pathname !== '/') return next();

  const referer = request.headers.get('referer');
  if (referer) {
    try {
      if (new URL(referer).host === url.host) return next();
    } catch {
      // A malformed Referer counts as an outside visit.
    }
  }

  const country = geolocation(request).country;
  const target = country ? COUNTRY_PAGES[country] : undefined;
  if (!target) return next();

  return new Response(null, {
    status: 307,
    headers: {
      Location: new URL(target, url).toString(),
      'Cache-Control': 'private, no-store',
    },
  });
}
