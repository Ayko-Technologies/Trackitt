# Taking Trackitt beyond Ghana

Status: proposal for discussion, December 2026. Nothing here is built yet, and none of it touches the v0.2.x line or the 23 December Ghana launch.

## Summary

Trackitt's edge is that it reads money SMS on the phone with **no internet permission at all**, and its generic parser reads message content rather than relying on per-sender templates. No other SMS money tracker can make the no-internet guarantee. The plan below keeps that promise and goes after the markets where SMS is still how people learn about their money.

The recommendation, in order:

1. **Groundwork first** (about 6–8 weeks). Add currencies, region settings, a pure-Kotlin parser module, and a fixture-based test runner that contributors can use without sharing anyone's messages.
2. **Generic before specific.** Extend the Ghana approach (find the amount, read the words around it) with per-country "region packs". First measure how far that gets on public example messages, and write exact parsers only where it falls short.
3. **Kenya (M-Pesa) as the first new country**, then an MTN MoMo or Airtel Money country (Uganda or Zambia) or Bangladesh (bKash). Not Nigeria first: bank SMS there is declining, so email alerts matter more.
4. **Apply for Google Play's SMS exception with the full app.** PennyWise, a similar app, is on Play with SMS access. Keep a no-SMS version as the fallback rather than the plan.
5. **Add "Share to Trackitt"** for SMS and alert emails. It's a fallback for people who won't grant SMS access and for banks that only email.
6. **iOS is feasible but comes later.** PennyWise already ships on iPhone through Shortcuts, and having a Mac removes the main blocker. It still can't import past messages and is a second app to build (10–16 weeks). Revisit once Android has traction abroad.

About 4–5 months of one developer's time gets Kenya and one more market on a solid base.

## Where Trackitt stands today

- **Parsing.** `SmsTransactionParser` routes MTN MoMo, Telecel Cash and Ecobank to their own parsers and everything else to `GenericSmsParser`. The generic parser finds amounts, works out direction from CR/DR markers and verbs, checks the message is about the user's own account, and pulls out the counterparty. This is the asset to build on.
- **Categories.** These come from purpose keywords (168 curated lines plus about 7,100 WordNet pairs), a merchant dictionary, remembered merchants, and on-device Gemini Nano as a last resort.
- **Own transfers.** `OwnTransferMatcher` pairs a debit and a credit of the same amount across accounts within minutes.
- **Tests.** Parser tests use synthetic SMS written inline in JUnit. Local corpus harnesses (`SmsCorpusReport`, `AccountsCorpusReport`, `CategoryCorpusReport`) can check parsers against a private corpus through `TRACKITT_SMS_CORPUS` without committing it. That pattern is the right foundation for contributors.

### What assumes Ghana

| Area | Assumption | Where |
|---|---|---|
| Currency | No currency column; amounts are plain `Double`s. 37 hard-coded `GH₵`/`₵` strings. | `TransactionEntity`, `DisplayNumber`, `HomeScreen`, `BudgetScreen`, `RecapFormat`, and more |
| Amounts | Only GHS, GH₵, GHC, ¢ and "cedis". Only comma thousands; Indian `1,00,000` reads as 1. | `GenericSmsParser` `CURRENCY`, `NUMBER` |
| Dates | `dd/MM/yyyy` only; M-Pesa's `d/m/yy` isn't handled. | `GenericSmsParser`, `MoMoSmsParser` |
| Language | Direction and role words are English; Swahili M-Pesa Tanzania text fails. Keyword matching strips every non-ASCII letter. | `GenericSmsParser`, `KeywordMatcher` (`NON_WORD`) |
| Providers | Ghanaian sender IDs only; MTN, Airtel and bank names exist in several countries. Provider display name doubles as the account key. | `SmsProviders`, `TransactionEntity.source` |
| Phone numbers | Only the 233 country code is normalised. | `PayeeNumber` |
| Transfers | Ghanaian network and bank terms; amounts compared without currency. | `OwnTransferMatcher`, `ReceiptMatcher` (tolerance of 1.0) |
| Categories | Ghanaian dishes, trotro, ICGC, Melcom, ECG; fixed English labels. | `purpose-keywords.tsv`, `MerchantDictionary`, `Category` |
| AI prompts | "Ghana-based", "chop bars", "GH₵". | `CategorizationPrompt`, `InsightsPrompt`, `BudgetEstimatePrompt` |
| Translations | All UI text is hard-coded in Compose; `strings.xml` has one string. | UI |

## Which markets, and why

SMS is only worth parsing where it is still the main receipt. That changes the order from "biggest market first".

| Market | SMS still the receipt? | Competition | Verdict |
|---|---|---|---|
| Kenya, M-Pesa | Yes. Since 2026, numbers in person-to-person messages are partly masked, and optional "Jumbe" split notifications send a second SMS without a balance. | PennyWise covers it | **First.** Biggest mobile-money market; well-known format. |
| Uganda, Zambia, Rwanda (MTN MoMo, Airtel Money) | Yes, but no public templates were found. | None found | **Strong second.** Closest to Trackitt's MoMo know-how. Needs local testers for real formats. |
| Bangladesh, bKash | Yes; bKash tells users to check the SMS. | PennyWise covers it | Good second or third. |
| Tanzania, M-Pesa | Yes. Same sender as Kenya; twin Swahili and English messages. | PennyWise | After Kenya, once Unicode and Swahili are handled. |
| Nigeria, bank alerts | Declining. SMS alert fees rose in 2025, users switch alerts off, and email alerts became free under the 2026 CBN framework (reported). | PennyWise covers big banks | Through the generic parser and an NGN pack; not a lead market. |
| India, bank and UPI alerts | Yes for cards and banks, but small UPI payments send no SMS at some banks. | Crowded (Axio, PennyWise and others) | Last. |
| Pakistan, JazzCash and Easypaisa | Probably; no authoritative templates found. | Little | Later, with local contributors. |
| Philippines, GCash | No. Most confirmations moved to the in-app inbox in 2022. | n/a | Drop. |

### The main competitor: PennyWise

PennyWise ([github.com/sarim2000/pennywiseai-tracker](https://github.com/sarim2000/pennywiseai-tracker)) is open source (AGPL-3.0, about 630 stars, actively developed). It's written in Kotlin, with a shared parser module.

- **Coverage.** It parses about 180 banks and wallets across Kenya, Nigeria, Bangladesh and India.
- **Platforms.** It's on [Google Play](https://play.google.com/store/apps/details?id=com.pennywiseai.tracker) and the [App Store](https://apps.apple.com/us/app/pennywise-ai-expense-tracker/id6793073167), and has an F-Droid build.
- **Its Play build asks for much more than Trackitt:** SMS read and receive, internet, contacts, microphone and Play billing (a paid Pro tier). It uses the internet for exchange rates, AI features and the Pro tier.

Where Trackitt differs:

- **No internet permission at all.** A guarantee anyone can verify; PennyWise can't make it.
- **Mobile money outside Kenya and India.** MTN MoMo and Airtel Money in other countries, Telecel, GhanaPay and AT Money are uncovered.
- **Content-based parsing.** New banks work without an update.

**Learning from PennyWise is fine; copying from it isn't.** Its licence is AGPL-3.0 and Trackitt's is Apache-2.0.

- **Fine:**
  - reading its parsers to learn each bank's message format and edge cases;
  - studying its iOS Shortcuts setup and how it tests its regexes across Android and iOS;
  - comparing its features.
- **Not fine:** copying its code, regexes, fixture messages or text word for word. Write our own from what we learn, and our own made-up test messages.

Several other App Store apps are also called "PennyWise". It's a common English word, which is why the name is hard for anyone to protect. See "Protecting the name" below.

## Parsers anyone can contribute

### Proposed shape

1. **`:parser-core`, a pure-Kotlin Gradle module.** The parsers, `SmsProviders` and `ParsedTransaction` already have no Android imports. Swap `SimpleDateFormat` for `kotlinx-datetime` and the module is ready for Kotlin Multiplatform later at little cost.
2. **A `RegionPack` for the generic parser.** It covers:
   - currency tokens and symbol;
   - number grouping (comma, space, dot, lakh);
   - date formats;
   - direction and role words per language;
   - network and bank names;
   - phone country code.

   Ghana becomes the `gh` pack. Most new countries start as a region pack alone, and the generic parser covers the long tail.
3. **Exact parsers only for high-volume formats** (M-Pesa, MoMo), behind an `SmsParser` interface with a registry instead of today's hard-coded `when`.
4. **Region-qualified provider IDs** (`gh.mtn`, `ug.mtn`, `ke.mpesa`), separate from display names, so the same brand in two countries never collides.
5. **A currency on every transaction.** New `currency` column on transactions and receipts, with a Room migration that defaults existing rows to `GHS`. One `MoneyFormatter` replaces the 37 hard-coded symbols, and chart abbreviations learn "M" for UGX and TZS.

### Generic first: measure before writing parsers

Ghana's `GenericSmsParser` already works without per-bank templates. It finds every amount and reads the words around it ("debited", "received", "balance"), which is why new Ghanaian banks work without an update. Only a few things in it are Ghana-specific: currency words, how numbers are written, date formats, English direction words and network names. Those move into the region pack.

Before building any exact parser, **run an experiment** (1–2 days):

1. Collect 20–30 public example messages per country (sources below), rewritten with made-up names, numbers and balances.
2. Run them through the generic parser with only that country's currency words added.
3. Record, per country and provider, whether it found the right amount, direction, counterparty and balance.

What we expect:
- English-language alerts (Kenya, Uganda, Zambia, Nigeria, most Indian and Bangladeshi bank SMS) mostly work with a region pack alone.
- Swahili M-Pesa Tanzania needs Swahili direction words.
- Indian amounts like 1,00,000 need a number-format rule.
- M-Pesa's masked names need handling.

Exact parsers are written only where the hit rate says they're needed, and for the highest-volume formats such as M-Pesa.

### Where sample messages come from

| Source | Use | Notes |
|---|---|---|
| Permissively licensed projects: `transaction-sms-parser` (MIT, India), `momo-parse` (MIT, Ghana), ZenMoney `sms-formats` | Reuse with attribution, after checking each licence | Check the licence of every repo before use |
| PennyWise (AGPL) | Learn formats and edge cases | Don't copy its messages; write our own made-up equivalents |
| Banks' and wallets' own pages (FAQs, security tips, "what a genuine message looks like") | Learn formats | Public; rewrite with made-up details |
| Contributors in each country | The main long-term source | Only after running the redaction script on their own phone |
| Public datasets (Hugging Face, Kaggle) | Avoid | They mix in scam messages and have unclear licences |

Never commit a real person's message, name, number or balance, even "anonymised" by hand.

### Contributor workflow

Code isn't the bottleneck; **safe sample messages are**. So:

- **Fixtures.** Use `fixtures/<region>/<provider>/*.txt`, each an example SMS with its expected result. A test runner loads them all, so adding a country needs no Kotlin.
- **A redaction script.** It replaces names, phone numbers, account numbers, references and balances with consistent fake values. Contributors run it on their own messages before sharing anything.
- **The corpus harnesses** are documented in CONTRIBUTING, with a per-region mode, so a contributor can check a pack against their own phone's messages locally and share only the pass and fail counts.
- **An "Add your country" guide** walks through region pack, fixtures, redaction and CI.

### Rule files: later, not first

Don't design a rule-file format up front. Build Kenya in Kotlin, then extract a declarative format once two or three countries show the common shape. The best model found is ZenMoney's `sms-formats`: a folder per bank with sender IDs, and per format a regex, a column mapping and example messages, where CI checks each example matches its own format and no other. hledger's CSV rules and Actual Budget's payee rules are good models for the rename and categorise layer.

### Keeping categories and transfers working per country

- **Keyword files per region:** `purpose-keywords.<region>.tsv` plus a regional merchant list, loaded alongside a shared base.
- **Unicode-aware matching:** `KeywordMatcher` matches `\p{L}`; plural rules are per language.
- **Regional categories:** keep the enum, but let regions relabel and hide categories. AIRTIME and CHURCH make sense in many target markets; POCKET_MONEY may not.
- **AI prompts** take the region and currency as parameters instead of saying "Ghana-based".
- **Transfer matching** compares currency as well as amount, uses a currency-scaled tolerance, and gets network and bank words from the region pack.

## People who won't share their SMS, and Google Play

**Google Play has a real exception:** "SMS-based money management, for example apps that track and manage budget", covering READ_SMS and RECEIVE_SMS. It's granted case by case through the Permissions Declaration Form, which requires a video and takes up to several weeks. The policy also says money apps "may not exfiltrate or share non-financial or personal SMS history". **An app with no internet permission is the strongest possible answer to that.**

Outcomes vary, but approval is clearly possible:
- **PennyWise was approved.** Its Play build (the "standard" flavour) declares `READ_SMS` and `RECEIVE_SMS`, alongside internet, contacts, microphone and billing, with no separate SMS-free build for Play. So an app that tracks and budgets from SMS passed the declaration. We can't see how long its review took.
- **Finvantage, an offline app, was rejected**, with "manual input is an alternative" given as the reason. It also asked for call-log access.

Trackitt asks for less than PennyWise and can't send data anywhere, so its case should be at least as strong.

**Recommendation:**

1. **Add product flavours now** (there are none): `full` (SMS) and `nosms`. It costs little and keeps options open.
2. **Submit the full app to Play first**, with a clear video showing the no-internet manifest and on-device processing.
3. **The no-SMS flavour is the fallback.** Without SMS, Trackitt is just another manual tracker in a crowded category. Give it two capture paths so it's still useful:
   - **Share to Trackitt:** a user shares one SMS or several from their messages app.
   - **Statement import.** An M-Pesa statement PDF is the most valuable target. It's feasible offline with PdfBox-Android, but table layout is fragile and the library was last updated in 2024; budget 3–4 weeks per format.
4. **The GitHub APK stays the full app.** Sideloading friction is rising:
   - Android 15+ "restricted settings" already block SMS access until the user allows it; v0.2.0 handles this with an in-app guide.
   - Google's developer verification for sideloaded apps starts rolling out in 2027 and needs watching.

## Email alerts

Some banks are moving alerts from SMS to email, most clearly in Nigeria: SMS alert fees went up and, under the 2026 CBN framework, email alerts are reportedly free. Email can be a source, but only in ways that keep the no-internet promise.

| Approach | Works offline? | Verdict |
|---|---|---|
| Read the user's inbox (Gmail API, IMAP) | No. Needs internet, a Google sign-in, and Google's restricted-scope verification, which includes a paid third-party security assessment. | **No.** It breaks the core promise. |
| **Share to Trackitt.** The user taps Share on an alert email in Gmail (or any mail app) and picks Trackitt. | Yes. The email text arrives through Android's share sheet. | **Yes.** It's the same feature as sharing SMS. |
| **Open a statement attachment.** The user saves a PDF or CSV statement and opens it in Trackitt. | Yes | **Yes,** with the statement-import work below. |
| Read notifications from mail and banking apps (`NotificationListenerService`) | Yes | **No for now.** Previews are usually cut off; it's another restricted permission for sideloaded installs on Android 15+; and Play needs a separate declaration. |

How "Share to Trackitt" should work:

- **Accept many shares at once.** Accept `ACTION_SEND` and `ACTION_SEND_MULTIPLE` with `text/plain` and `text/html`. Strip the HTML to text.
- **Parse like an SMS.** Run each shared text through the same parsers, using the region pack, with the mail app or "email" as the source. The `GenericSmsParser` content-based approach already suits alert emails, which use the same "credited/debited … balance" wording.
- **Show a preview first.** The user confirms or fixes what was found before anything is saved; there's no silent import from shared text.
- **Avoid duplicates.** When the same payment arrives by SMS and by email, dedupe on transaction reference and amount.
- **Use it in both flavours.** It's a main capture path for the Play version without SMS, and useful in the full app for banks that only email.

Effort: about 1–2 weeks once the parser core (phase 2) exists, plus bank-specific fixtures from contributors.

## iOS

**What works.**
- A Shortcuts personal automation triggered by "Message" can run without asking, and can pass the message text to an App Intent that saves it without opening the app.
- PennyWise does exactly this, and several App Store expense apps document it.
- The privacy story survives: the text goes from Shortcuts straight to the app on the phone.

**The limits.**
- Users must build the automation themselves, one keyword filter at a time. The sender filter can't select short codes or alphanumeric senders.
- A banner may appear on each run; whether it can be fully hidden on current iOS is unverified.
- **There is no history import.** Only messages that arrive after setup are captured, which is a big step down from Android's first-run backfill. Statement import would have to fill the gap.
- Apple's SMS filter extension only classifies messages from unknown senders and can't hand content to the app, so it's no use for capture.

**Sharing code.**

| Option | Effort, one developer | Note |
|---|---|---|
| Kotlin Multiplatform `:parser-core` used from SwiftUI | 2–4 weeks for the parser; 2–4 more to share storage | KMP is stable; Swift export is still alpha, so interop goes through the Objective-C header |
| Separate Swift port | 3–6 weeks | Permanent drift |
| Shared rule files both apps load | 3–5 weeks | Needs a restricted regex subset |
| Rust core | 6–10 weeks | Hard to justify for one developer |

**Why it's 10–16 weeks.** It's a second app, not a port. Trackitt's screens use Android-only tools, so the iPhone version needs:
- its own screens, in SwiftUI or after moving the app to Compose Multiplatform, which is itself a big refactor;
- a database;
- onboarding that teaches people to set up the Shortcuts automation;
- the Shortcuts hook (an App Intent);
- statement import, to make up for having no message history;
- testing and App Store review.

The shared parser is the 2–4 week part; the rest is most of the time.

**What it needs.**
- **A Mac**, because Xcode only runs on macOS and it's needed to build, sign, simulate and submit. David has one, so this isn't a blocker. Cloud Macs (GitHub Actions macOS runners, Codemagic) can build releases too.
- **An Apple Developer account:** $99 a year.

**The main technical risk is regex behaviour.** Android, the JVM used for tests, Kotlin/Native and Swift each use a different regex engine. Keep a golden test file generated on the JVM and replay it on iOS. PennyWise does this, and its setup is worth studying (not copying).

**Mac app.** A macOS version is a separate, later question. Once a shared core exists, Compose Multiplatform desktop or a Mac Catalyst build of the iOS app are the likely routes. A Mac can't read phone SMS, so it would rely on statement import, or on syncing from the phone without the internet (a backup file).

**Recommendation:** extract `:parser-core` now, since it helps Android anyway and is the shared base iOS would need. Start the iOS app once international Android use shows it's worth 3–4 months. If David wants an earlier signal, build a small proof of concept first (1–2 weeks): Shortcuts passes a message to an App Intent, the shared parser reads it, and the result shows in a single list screen.

## Protecting the name

Copies are a real risk for an app people trust with their money. A fake "Trackitt" that does have internet access would be a perfect scam. On the App Store, several unrelated apps share the name "PennyWise", because it's a common word. Apple bans copycat apps (guidelines 4.1 and 5.2) but mostly acts on complaints, and acts readily only on registered trademarks.

- **Register "Trackitt" as a trademark in Ghana** with the Registrar-General's Department, and later in each country Trackitt expands to. "Trackitt" is distinctive, which makes it registrable and enforceable on both stores.
- **Reserve the name on the stores early.**
  - Create the App Store Connect record before an iPhone version exists; it needs the developer account.
  - Claim the Play listing when the Play submission starts.
- **On Android, the signing key is the real protection.** A copy can reuse the name but can't sign with Trackitt's key.
  - Keep publishing the certificate fingerprint in the README, the release notes and on the website.
  - Keep one official download link.
- **If a copy appears:** report it through Google Play's and Apple's IP complaint forms, citing the trademark. Warn users on the website and in the WhatsApp groups where Trackitt was shared.

## The basics for every new country

- **Currency and number formatting** come from the region, not `Locale.US`.
- **Translations:** move UI text into string resources first (it's all hard-coded today), then add languages as contributors appear. Swahili and French are the likely first pair.
- **The privacy promise is unchanged.** No internet permission in any flavour, including the Play build. Exchange rates, if ever needed, are entered by hand or imported from a file.
- **Free and open source.** Donations or sponsorship (GitHub Sponsors, Open Collective) can come later without changing the app. A paid tier would need a server and would break the promise, so it's out.

## Phases

| # | Phase | Effort | Notes |
|---|---|---|---|
| 1 | Groundwork | 3–4 wks | Currency column and migration, MoneyFormatter, region setting, region-qualified provider IDs, product flavours, start extracting strings |
| 2 | Parser core | 3–4 wks | Start with the generic-parser experiment (1–2 days). Then the `:parser-core` module, parser interface and registry, `RegionPack`, Ghana as `gh`, fixture runner, redaction script, CONTRIBUTING guide |
| 3 | Play submission | ~1 wk, then review | Runs in parallel with phase 2 |
| 4 | Kenya | 2–3 wks + testers | M-Pesa rules, masked counterparties, dedupe on transaction code, KES pack, Kenyan keywords and merchants |
| 5 | Categories everywhere | 1–2 wks | Unicode matching, per-region keyword files, regional labels, region-aware prompts |
| 6 | Second market | 2–3 wks each | Uganda or Zambia (MoMo/Airtel), or Bangladesh; then Tanzania |
| 7 | Rule-file format | 3–5 wks | Extracted from what the real regions share |
| 8 | Share to Trackitt (SMS and email) | 1–2 wks | Share sheet in, preview, dedupe across SMS and email; needed by the no-SMS flavour |
| 9 | Statement import | 3–4 wks per format | M-Pesa PDF first; the main feature of the no-SMS flavour |
| 10 | iOS | 10–16 wks | Optional 1–2 week proof of concept first; the full app only with clear Android traction abroad |
| any time | Protect the name | Days, plus registry time | Ghana trademark filing; reserve store listings |

## Risks and unknowns

1. Play rejection, or inconsistent reviews.
2. Getting real message formats for Airtel, MTN outside Ghana, and JazzCash/Easypaisa without handling anyone's data. This depends on local testers and the redaction tool.
3. Format changes: M-Pesa masking and Jumbe duplicates.
4. The currency migration and the provider-ID change to `source`: both touch stored data, so back up and migrate carefully.
5. One sender ID or brand spanning countries (M-Pesa Kenya and Tanzania; MTN, Airtel and banks in several countries).
6. Maintenance load for one developer across many countries.
7. Android developer verification for sideloaded apps from 2027.
8. PennyWise's head start on M-Pesa, Nigerian banks, bKash and iOS.
9. Copycat apps using the Trackitt name.

## Decisions for David

1. Is Kenya first, then Uganda/Zambia or Bangladesh, the right order? Or is there a market with ready contributors (friends, church network, diaspora)?
2. Should the full SMS app go to Play, with the no-SMS flavour only as a fallback?
3. Should phases 1–2 start after the 23 December launch settles?
4. iOS: wait for Android traction abroad, or build the 1–2 week proof of concept sooner?
5. Should the Ghana trademark filing for "Trackitt" start now?

## Sources

- PennyWise source, used as a format reference only (AGPL, do not copy): https://github.com/sarim2000/pennywiseai-tracker
- PennyWise on Google Play: https://play.google.com/store/apps/details?id=com.pennywiseai.tracker
- PennyWise on the App Store: https://apps.apple.com/us/app/pennywise-ai-expense-tracker/id6793073167
- transaction-sms-parser (MIT): https://github.com/saurabhgupta050890/transaction-sms-parser
- momo-parse (MIT): https://github.com/theboylexis/momo-parse-api
- App Store Review Guidelines (4.1 copycats, 5.2 intellectual property): https://developer.apple.com/app-store/review/guidelines/
- M-Pesa masked numbers: https://techcabal.com/2026/03/16/how-safaricoms-new-m-pesa-masked-phone-number-feature-will-work/
- M-Pesa Jumbe split notifications: https://techweez.com/2026/10/06/safaricom-jumbe-mpesa-split-notifications/
- MTN MoMo Uganda: https://mtn.co.ug/momo/customer
- MoMo in Rwanda (USENIX Security 2026): https://www.usenix.org/conference/usenixsecurity26/presentation/adewusi
- GCash moves messages to app inbox: https://www.gmanetwork.com/news/money/companies/846641/gcash-moves-transaction-messages-to-app-inbox-removes-links-in-sms-emails/story
- Nigeria SMS alert fees: https://nairametrics.com/2025/05/01/fidelity-bank-union-bank-increase-sms-alert-fees-by-50-amid-telecom-tariff-hike
- Nigerians disabling SMS alerts: https://dailytrust.com/more-nigerians-disable-sms-alert-over-charges/
- CBN framework, free email alerts (secondary report): https://www.legit.ng/business-economy/economy/1708374-cbn-scraps-card-maintenance-fees-email-alerts-free-4-banking-charges-effect/
- India DLT sender suffixes: https://msg91.com/help/dlt-registration-in-india/suffix-in-sms-sender-id
- HDFC UPI SMS change: https://www.business-standard.com/finance/personal-finance/hdfc-bank-to-stop-sms-alerts-for-upi-payments-up-to-rs-100-check-details-124052901252_1.html
- bKash security tips: https://www.bkash.com/en/page/security-tips
- Google Play SMS and Call Log policy: https://support.google.com/googleplay/android-developer/answer/10208820
- Permissions Declaration Form: https://support.google.com/googleplay/android-developer/answer/9214102
- Android 15 restricted settings for sideloaded apps: https://9to5google.com/2024/09/12/android-15-sideloaded-apps-restrictions/
- Android developer verification: https://developer.android.com/developer-verification/guides
- Shortcuts automations: https://support.apple.com/guide/shortcuts/apdfbdbd7123/
- SMS filter extension limits: https://developer.apple.com/documentation/identitylookup/sms-and-mms-message-filtering
- Compose Multiplatform for iOS stable: https://blog.jetbrains.com/kotlin/2025/05/compose-multiplatform-1-8-0-released-compose-multiplatform-for-ios-is-stable-and-production-ready/
- Kotlin Swift export (alpha): https://kotlinlang.org/docs/native-swift-export.html
- ZenMoney sms-formats: https://github.com/zenmoney/sms-formats
- hledger CSV rules: https://hledger.org/csv.html
- Actual Budget rules: https://actualbudget.org/docs/budgeting/rules/
- M-Pesa statements: https://www.safaricom.co.ke/personal/m-pesa/do-more-with-m-pesa/m-pesa-statement
- mpesa2csv: https://github.com/davidamunga/mpesa2csv
- PdfBox-Android: https://github.com/TomRoush/PdfBox-Android
