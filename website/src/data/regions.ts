// Copy that differs between the two front doors (design system board 09).
// Example data only: never a real person, shop or place.

export type Region = 'intl' | 'gh';

export const homeCopy = {
  intl: {
    lang: 'en' as const,
    path: '/',
    title: 'Trackitt · See where your money went',
    description:
      'Free Android app that reads the payment SMS from your bank and wallet, on your phone, and sorts your spending. Open source.',
    badge: 'Free and open source, for Android',
    headline: ['See where your', 'money went.'],
    lede: 'Trackitt reads the payment SMS your bank and wallet already send, and sorts them into a calm month. No account, no typing.',
    moments: [
      { label: 'Budgets', text: "You're 58 under your food budget this week.", dot: '#3c6b3a' },
      { label: 'New payment', text: 'Corner Grocer, 42.50. Filed under Groceries.', dot: '#8dbb7f' },
      { label: 'Your own transfer', text: '200 moved to your wallet. Not spending.', dot: '#56b6c2' },
      { label: 'Heads-up', text: 'Transport is at 85% with 9 days to go.', dot: '#e6a817' },
    ],
    coverage: 'Works with banks and mobile money wallets in Ghana today. Other countries are on the way.',
    coverageLink: { label: 'Ask for your country', href: 'https://github.com/Ayko-Technologies/Trackitt/issues/new/choose' },
    budget: { label: 'Groceries · December', spent: '212', of: 'of 300', left: '88 left', headsUp: 'Heads-up: Transport is at 85%' },
    sms: {
      sender: 'Your bank · 2:14 PM',
      text: 'Card payment of 42.50 at CORNER GROCER. Available balance 1,847.50.',
    },
    sortedCaption: 'Food, transport, bills, airtime and more. If a guess is wrong, change it once and Trackitt remembers.',
    transferTo: 'To your wallet',
    transferCaption: 'Bank to wallet and back is linked up and left out of your totals.',
    faqCountries: 'Which countries, banks and wallets does it work with?',
  },
  gh: {
    lang: 'en-GH' as const,
    path: '/gh',
    title: 'Trackitt · See where your MoMo went',
    description:
      'Free Android app that reads your MoMo and bank SMS on your phone and sorts your spending. Works with MTN MoMo, Telecel Cash, AT Money and more.',
    badge: 'Free and open source, built in Ghana',
    headline: ['See where your', 'MoMo went.'],
    lede: 'Trackitt reads the SMS from MoMo, Telecel Cash, AT Money and your bank, and sorts them into a calm month. No account, no typing.',
    moments: [
      { label: 'Budgets', text: "You're GH₵58 under your food budget this week.", dot: '#3c6b3a' },
      { label: 'New payment', text: 'Trotro fare, GH₵7.00. Filed under Transport.', dot: '#8dbb7f' },
      { label: 'Your own transfer', text: 'GH₵200 moved to your MoMo. Not spending.', dot: '#56b6c2' },
      { label: 'Heads-up', text: 'Data bundles are at 85% with 9 days to go.', dot: '#e6a817' },
    ],
    coverage: 'Works with MTN MoMo, Telecel Cash, AT Money, GhanaPay and banks that send SMS alerts.',
    coverageLink: { label: 'Ask for your bank', href: 'https://github.com/Ayko-Technologies/Trackitt/issues/new/choose' },
    budget: { label: 'Groceries · December', spent: '212', of: 'of GH₵300', left: 'GH₵88 left', headsUp: 'Heads-up: Data bundles at 85%' },
    sms: {
      sender: 'MTN MoMo · 2:14 PM',
      text: 'Payment made for GHS42.50 to CORNER GROCER. Current Balance: GHS1,847.50.',
    },
    sortedCaption: 'Food, trotro, bills, data bundles and more. If a guess is wrong, change it once and Trackitt remembers.',
    transferTo: 'To your MoMo wallet',
    transferCaption: 'Bank to MoMo and back is linked up and left out of your totals.',
    faqCountries: 'Which networks and banks does it work with?',
  },
};
