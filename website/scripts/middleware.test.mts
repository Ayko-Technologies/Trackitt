import middleware from '../middleware.ts';
const cases: [string, Record<string, string>, string][] = [
  ['/', { 'x-vercel-ip-country': 'GH' }, 'redirect /gh'],
  ['/', { 'x-vercel-ip-country': 'GH', referer: 'https://trackitt.app/gh' }, 'stay'],
  ['/', { 'x-vercel-ip-country': 'GH', referer: 'https://wa.me/xyz' }, 'redirect /gh'],
  ['/', { 'x-vercel-ip-country': 'US' }, 'stay'],
  ['/', {}, 'stay'],
  ['/', { 'x-vercel-ip-country': 'GH', referer: 'not a url' }, 'redirect /gh'],
];
let fail = 0;
for (const [path, headers, want] of cases) {
  const res = middleware(new Request('https://trackitt.app' + path, { headers }));
  const got = res.status === 307 ? `redirect ${new URL(res.headers.get('location')!).pathname}` : 'stay';
  const nocache = res.status !== 307 || res.headers.get('cache-control') === 'private, no-store';
  const ok = got === want && nocache;
  if (!ok) fail++;
  console.log(ok ? 'ok  ' : 'FAIL', JSON.stringify(headers), '->', got);
}
process.exit(fail ? 1 : 0);
