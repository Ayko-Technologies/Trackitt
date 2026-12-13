// FAQ answers. Keep them true to the current release; check against the release notes.
export interface Faq {
  id: string;
  topic: 'safety' | 'getting' | 'using' | 'countries';
  q: string;
  a: string;
}

export const faqs: Faq[] = [
  {
    id: 'safe',
    topic: 'safety',
    q: 'Is it safe to let an app read my SMS?',
    a: 'Your messages, payees and amounts never leave your phone. Trackitt keeps only payment messages from banks and wallets, and its code is public, so anyone can check.',
  },
  {
    id: 'internet',
    topic: 'safety',
    q: 'Will Trackitt ever use the internet?',
    a: "Today's version doesn't use the internet at all. If a later version adds optional extras, such as live exchange rates, every connection will be listed in the app and on the privacy page, nothing personal will be sent, and an offline edition with no internet at all will stay available.",
  },
  {
    id: 'fake',
    topic: 'safety',
    q: 'Can a fake payment message fool Trackitt?',
    a: "Messages from ordinary phone numbers are never counted, which stops the usual \"I sent you money by mistake\" text. But Trackitt shows what your messages say, not what's in your account. Before you send back money someone says they sent by mistake, check your balance in your bank or wallet app, or by USSD.",
  },
  {
    id: 'countries',
    topic: 'countries',
    q: 'Which countries, banks and wallets does it work with?',
    a: 'Ghana today: MTN MoMo, Telecel Cash, AT Money, GhanaPay and banks that send SMS alerts. Other countries come next. Ask for yours on GitHub and tell us which bank or wallet you use.',
  },
  {
    id: 'cost',
    topic: 'getting',
    q: 'Does it cost anything?',
    a: 'No. Trackitt is free and open source, with no ads.',
  },
  {
    id: 'play',
    topic: 'getting',
    q: "Why isn't it on the Play Store?",
    a: "Google reviews every app that reads SMS, and Trackitt hasn't been through that review yet. Until then you install it from GitHub, where every release is signed and comes with a checksum you can match.",
  },
  {
    id: 'iphone',
    topic: 'getting',
    q: 'Is there an iPhone version?',
    a: "No. iPhones don't let apps read your SMS, so Trackitt needs an Android phone.",
  },
  {
    id: 'update',
    topic: 'getting',
    q: 'How do I update Trackitt?',
    a: 'Download the new version and install it over the old one; your data stays. Every release since 0.1.3 is signed with the same key. On an older version, make a backup first, then uninstall and install the new one.',
  },
  {
    id: 'data',
    topic: 'using',
    q: 'Does it need mobile data or Wi-Fi?',
    a: 'No. Everything happens on your phone. You only need data to download it.',
  },
  {
    id: 'phones',
    topic: 'using',
    q: 'What happens to my data if I change phones?',
    a: "Make a backup in Settings, to a file or your own Google Drive, and restore it on the new phone. Trackitt can also read the payment SMS that are already on the new phone.",
  },
  {
    id: 'category',
    topic: 'using',
    q: 'Why did a payment land in the wrong category?',
    a: 'Trackitt guesses from the reference, any note and who you paid. Open the payment and pick the right category. It remembers a business straight away, and a person once their last few payments all had the same category.',
  },
];

export const topics = [
  { id: 'safety', label: 'Safety' },
  { id: 'getting', label: 'Getting it' },
  { id: 'using', label: 'Using it' },
  { id: 'countries', label: 'Countries and banks' },
] as const;
