// schema.org structured data (JSON-LD) for search engines. Facts come from release.ts and faq.ts,
// so they stay in step with the release and the visible page.
import { release, links } from './release';
import type { Faq } from './faq';

const SITE = 'https://trackitt.app';

const publisher = {
  '@type': 'Organization',
  '@id': `${SITE}/#publisher`,
  name: 'Ayko Technologies',
  url: links.company,
};

/** The site, the publisher and the app itself, for the two home pages. */
export function homeGraph(opts: { url: string; description: string; lang: string }) {
  return {
    '@context': 'https://schema.org',
    '@graph': [
      {
        '@type': 'WebSite',
        '@id': `${SITE}/#website`,
        url: `${SITE}/`,
        name: 'Trackitt',
        publisher: { '@id': publisher['@id'] },
      },
      publisher,
      {
        '@type': 'MobileApplication',
        '@id': `${SITE}/#app`,
        name: 'Trackitt',
        url: opts.url,
        description: opts.description,
        inLanguage: opts.lang,
        operatingSystem: `${release.minAndroid}.0 or later`,
        applicationCategory: 'FinanceApplication',
        softwareVersion: release.version,
        datePublished: release.isoDate,
        fileSize: release.size,
        downloadUrl: release.page,
        installUrl: `${SITE}/install`,
        image: `${SITE}/icon.png`,
        isAccessibleForFree: true,
        offers: { '@type': 'Offer', price: '0', priceCurrency: 'USD' },
        license: `${links.repo}/blob/main/LICENSE`,
        codeRepository: links.repo,
        publisher: { '@id': publisher['@id'] },
      },
    ],
  };
}

/** Questions and answers exactly as the FAQ page shows them. */
export function faqPage(items: Faq[]) {
  return {
    '@context': 'https://schema.org',
    '@type': 'FAQPage',
    mainEntity: items.map((f) => ({
      '@type': 'Question',
      name: f.q,
      acceptedAnswer: { '@type': 'Answer', text: f.a },
    })),
  };
}
