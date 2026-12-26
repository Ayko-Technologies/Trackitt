# Trackitt roadmap

Status: agreed, December 2026. The decisions are settled (see "Decisions" near the end), each item in the issue list is a GitHub issue, and they're worked through one by one. Done so far: the website at trackitt.app and the fake payment alert checks.

The doc covers two things:
- **Taking Trackitt beyond Ghana:** new countries, contributed parsers, currencies, Play, iOS and the privacy model.
- **What comes next in Ghana:** product features, on-device AI, Pro, the website, and fixes.

## Summary

Trackitt's edge is that it reads money SMS on the phone and **your messages and money never leave it**, and its generic parser reads message content rather than relying on per-sender templates. Today (v0.2) it has no internet permission at all. The plan keeps that build as an **offline edition**. The main app gains limited, listed connections (exchange rates, local AI model downloads, a possible Pro tier), each shown in an **in-app network log**. It goes after the markets where SMS is still how people learn about their money.

The recommendation, in order:

1. **Groundwork first** (about 6–8 weeks). Add currencies, region settings, a pure-Kotlin parser module, and a fixture-based test runner that contributors can use without sharing anyone's messages.
2. **Generic before specific.** Extend the Ghana approach (find the amount, read the words around it) with per-country "region packs". First measure how far that gets on public example messages, and write exact parsers only where it falls short.
3. **Kenya (M-Pesa) as the first new country**, then an MTN MoMo or Airtel Money country (Uganda or Zambia) or Bangladesh (bKash). Not Nigeria first: bank SMS there is declining, so email alerts matter more.
4. **Apply for Google Play's SMS exception with the full app.** A comparable open-source SMS tracker we researched is on Play with SMS access. Keep a no-SMS version as the fallback rather than the plan.
5. **Support multiple currencies.** Keep every amount in its own currency, with totals per currency or converted by rates the user can see. This also fixes Ghana today: dollar-account alerts are currently dropped.
6. **Add "Share to Trackitt"** for SMS and alert emails. It's a fallback for people who won't grant SMS access and for banks that only email.
7. **iOS is feasible but comes later.** A comparable app already ships on iPhone through Shortcuts, and having a Mac removes the main blocker. It still can't import past messages and is a second app to build (10–16 weeks). Decided: wait until Android has traction abroad.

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
| Dates | Reads `yyyy-MM-dd` (with or without time), `dd-MM-yyyy HH:mm:ss`, `dd-MMM-yyyy`, `dd-MMM-yy` and `dd/MM/yyyy`. Missing: M-Pesa's `d/m/yy`, US-style `MM/dd`, and dates embedded in transaction IDs. Dates are read in the device's time zone. | `GenericSmsParser`, `MoMoSmsParser` |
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
| Kenya, M-Pesa | Yes. Since 2026, numbers in person-to-person messages are partly masked, and optional "Jumbe" split notifications send a second SMS without a balance. | A comparable open-source app covers it | **First.** Biggest mobile-money market; well-known format. |
| Uganda, Zambia, Rwanda (MTN MoMo, Airtel Money) | Yes, but no public templates were found. | None found | **Strong second.** Closest to Trackitt's MoMo know-how. Needs local testers for real formats. |
| Bangladesh, bKash | Yes; bKash tells users to check the SMS. | A comparable open-source app covers it | Good second or third. |
| Tanzania, M-Pesa | Yes. Same sender as Kenya; twin Swahili and English messages. | A comparable open-source app | After Kenya, once Unicode and Swahili are handled. |
| Nigeria, bank alerts | Declining. SMS alert fees rose in 2025, users switch alerts off, and email alerts became free under the 2026 CBN framework (reported). | A comparable open-source app covers big banks | Through the generic parser and an NGN pack; not a lead market. |
| India, bank and UPI alerts | Yes for cards and banks, but small UPI payments send no SMS at some banks. | Crowded (several closed and open-source apps) | Last. |
| Pakistan, JazzCash and Easypaisa | Probably; no authoritative templates found. | Little | Later, with local contributors. |
| Philippines, GCash | No. Most confirmations moved to the in-app inbox in 2022. | n/a | Drop. |

### The closest comparable app

The closest comparable app we researched is open source (AGPL-3.0) and actively developed. It's written in Kotlin, with a shared parser module.

- **Coverage.** It parses about 180 banks and wallets across Kenya, Nigeria, Bangladesh and India.
- **Platforms.** It's on Google Play, the App Store and F-Droid.
- **Its Play build asks for much more than Trackitt:** SMS read and receive, internet, contacts, microphone and Play billing (a paid Pro tier). It uses the internet for exchange rates, AI features and the Pro tier.

Where Trackitt differs:

- **Your money data never leaves the phone, and you can check.** Every connection Trackitt makes is listed and logged in the app, and an offline edition has no internet permission at all, a guarantee that app can't offer.
- **Mobile money outside Kenya and India.** MTN MoMo and Airtel Money in other countries, Telecel, GhanaPay and AT Money are uncovered.
- **Content-based parsing.** New banks work without an update.

**Learning from apps like it is fine; copying from them isn't.** That app's licence is AGPL-3.0 and Trackitt's is Apache-2.0.

- **Fine:**
  - reading its parsers to learn each bank's message format and edge cases;
  - studying its iOS Shortcuts setup and how it tests its regexes across Android and iOS;
  - comparing its features.
- **Not fine:** copying its code, regexes, fixture messages or text word for word. Write our own from what we learn, and our own made-up test messages.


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
| Permissively licensed (MIT) open-source parsers for India and Ghana, and a budgeting app's open repository of bank message formats | Reuse with attribution in NOTICE, after checking each licence | Check the licence of every repo before use |
| Copyleft (AGPL/GPL) apps | Learn formats and edge cases | Don't copy their messages; write our own made-up equivalents |
| Banks' and wallets' own pages (FAQs, security tips, "what a genuine message looks like") | Learn formats | Public; rewrite with made-up details |
| Contributors in each country | The main long-term source | Only after running the redaction script on their own phone |
| Public datasets (Hugging Face, Kaggle) | Avoid | They mix in scam messages and have unclear licences |

Never commit a real person's message, name, number or balance, even "anonymised" by hand.

### Ghana coverage and format details

Coverage in Ghana isn't finished either:

- **Banks and wallets never checked against real messages.** Research found no public sample alerts for most Ghanaian banks or several wallets and payment services, so the generic parser's handling of them is untested:
  - banks: GCB, Absa, CalBank, Fidelity, Zenith, UBA, Access, GTBank, Stanbic, Standard Chartered, Prudential, CBG, ADB, FNB, Republic Bank;
  - wallets and payment services: G-Money, Hubtel, Chipper, Kowri, Juni, Slydepay.

  AT Money and direct Zeepay alerts are handled in code but have also never been seen in real messages. Collect redacted samples from users in Ghana, using the same redaction tool and fixtures as for new countries, and add a fixture for each.
- **Spoofed sender IDs.** See [Fake payment alerts](#fake-payment-alerts).
- **Time zones.** Message dates are read in the phone's time zone. Region packs should record each provider's time zone, and transactions should keep the time zone they happened in, so travellers and cross-border accounts show correct days.
- **Reversals.** A reversal message that cites the original transaction's code should be linked to it, so the pair cancels out instead of showing as a new credit.
- **Format details for the region packs**, from public examples:
  - the naira written as a bare "N" ("N5,737.16");
  - Tanzanian shillings with no decimals;
  - advert text glued onto a number ("…106.00.PIN");
  - two balances in one message (current and available; a savings wallet and the main wallet);
  - malformed numbers, such as three decimal places;
  - M-Pesa's `d/m/yy` dates, US-style `MM/dd`, and dates inside transaction IDs.

  Each region pack's fixtures should include these.
- **Free promotional filter in India.** Since May 2025, sender IDs end in -P (promotional), -S (service), -T (transactional) or -G (government). The India pack should skip -P senders outright.
- **Amounts in emails** use the same before-or-after currency patterns as SMS. The Share to Trackitt path reuses the same amount rules.

### Fake payment alerts

A common scam: someone sends a text that looks like a MoMo or bank alert ("You have received GHS 500…"), then calls to say it was a mistake and asks for the money back. If Trackitt counted that text, it would back up the lie. Trackitt shows what messages say, not what the bank holds, so it should never make a fake alert look real.

How Trackitt handles them:

1. **Phone-number senders are never counted.** A sender of 9 or more digits is a person, so a fake alert from an ordinary number never becomes a transaction or a receipt.
2. **Lookalike sender names.** Fraudsters use near-copies of real sender IDs: extra words, a country suffix, punctuation, digits for letters, or a letter changed ("MoMo-Alert", "MobileMoneyGH", "M0BILEMONEY", "MobileMony"). `SenderCheck` spots a sender that resembles a known provider without matching it. Money in from it is held (item 4) with a warning that names the provider it imitates.
3. **Short numeric senders.** Senders of 3 to 8 digits pass the phone-number check, so each one is treated as its own unknown sender rather than all sharing one "SMS" name.
4. **Money in from unknown senders waits for a yes.** When "new banks and wallets automatically" finds money in from a sender Trackitt doesn't know, and the user has never counted money from it, it's saved but left out of totals and marked "Not counted yet", on Home, in lists and on the payment. "It's real, count it" counts it and every other held payment from that sender, and trusts the sender from then on. Money out is counted as before: it can't fool anyone into sending money.
5. **Balance-chain check.** Every real alert states the balance afterwards, so consecutive alerts from one account add up (`BalanceReconciler` already uses this to spot missed messages). A fake alert under a real sender ID can't add up. Money in is left out of totals, with a notification, when:
   - its stated balance breaks the chain on both sides;
   - the real alerts either side add up without it;
   - its balance follows from no other alert of that account within two days, so a real alert that arrived out of order isn't flagged.

   It works even when the sender ID is an exact copy, which no app can tell apart from the real one. It needs the next real alert, so the newest alert can't be judged until another arrives. On six months of real alerts it flagged nothing; it caught 93% of fake deposits slipped in between them (the rest had invented balances that happened to fit).
6. **Say it plainly.** Every held payment, its notification and the website FAQ say: check your balance in your bank or wallet app, or by USSD, before sending back money "sent by mistake".

Not possible on Android: proving that an SMS really came from the provider. Sender IDs aren't authenticated, so the balance chain and the user's own balance check are the real defence.

Later: catch a fake before the next real alert arrives. When money in states a balance that doesn't follow from the previous alert, ask the user to check it. A missed SMS causes the same break, so this is a question, not a hold.

### Contributor workflow

Code isn't the bottleneck; **safe sample messages are**. So:

- **Fixtures.** Use `fixtures/<region>/<provider>/*.txt`, each an example SMS with its expected result. A test runner loads them all, so adding a country needs no Kotlin.
- **A redaction script.** It replaces names, phone numbers, account numbers, references and balances with consistent fake values. Contributors run it on their own messages before sharing anything.
- **The corpus harnesses** are documented in CONTRIBUTING, with a per-region mode, so a contributor can check a pack against their own phone's messages locally and share only the pass and fail counts.
- **An "Add your country" guide** walks through region pack, fixtures, redaction and CI.

### Rule files: later, not first

Don't design a rule-file format up front. Build Kenya in Kotlin, then extract a declarative format once two or three countries show the common shape. The best model found is a budgeting app's open repository of bank message formats: a folder per bank with sender IDs, and per format a regex, a column mapping and example messages, where CI checks each example matches its own format and no other. Rule files from a plain-text accounting tool and payee rules from an open-source budgeting app are good models for the rename and categorise layer.

### Keeping categories and transfers working per country

- **Keyword files per region:** `purpose-keywords.<region>.tsv` plus a regional merchant list, loaded alongside a shared base.
- **Unicode-aware matching:** `KeywordMatcher` matches `\p{L}`; plural rules are per language.
- **Regional categories:** keep the enum, but let regions relabel and hide categories. AIRTIME and CHURCH make sense in many target markets; POCKET_MONEY may not.
- **AI prompts** take the region and currency as parameters instead of saying "Ghana-based".
- **Transfer matching** compares currency as well as amount, uses a currency-scaled tolerance, and gets network and bank words from the region pack.

## Multiple currencies

Multi-currency support isn't only for other countries. It's needed in Ghana today:

- **Dollar, pound and euro (domiciliary) accounts.** The generic parser only recognises cedi amounts (`CURRENCY` matches GH₵, GHS, GHC and ¢), so a "USD 200.00 credited" alert finds no amount and is **silently dropped**.
- **Card payments in another currency** (online shopping, subscriptions, travel), where the SMS can show both the foreign amount and the cedi amount charged.
- **People with accounts in two countries**, such as Ghana and Nigeria, or diaspora with a UK account.
- **Every new country's home currency.**

Today a payment has no currency (`amount: Double`), an "account" is just the provider's display name (`source`), and budgets are plain numbers. Everything is assumed to be cedis.

### Principles

1. **Keep every amount in its own currency.** Never convert on import. The SMS said USD 200, so Trackitt stores USD 200.
2. **Never add different currencies together silently.** A total is either per currency, or converted with a rate the user can see, marked "≈".
3. **Rates never need your data.** The main app can fetch public rates, asking only "USD to GHS on this date". The offline edition uses rates the user enters, imports from a file or that come from their own messages.
4. **Cedis stay the default.** Existing data, Ghana users and the first-run experience don't change.

### Data model

- **Payments and receipts get a `currency` column:** an ISO 4217 code (`GHS`, `USD`, `KES`). The migration defaults existing rows to `GHS`.
- **Store amounts as whole minor units** (`Long` pesewas or cents) instead of `Double`. Take each currency's decimal places from an ISO 4217/CLDR table rather than assuming 2:
  - GHS, KES, NGN, TZS, BDT and USD have 2;
  - UGX has 0;
  - TZS is whole shillings in cash and mobile money (CLDR `cashDigits=0`).

  Integer minor units make sums exact. It touches every amount, so it belongs in the same migration as the currency column rather than a second one later.
- **A Money value type**, an immutable amount plus currency. Arithmetic across currencies is refused rather than silently allowed, and splitting an amount never loses a pesewa (100 into three is 34, 33 and 33).
- **Foreign card payments keep both amounts.** The amount and currency are what left the account. `originalAmount` and `originalCurrency` hold the foreign price shown in the SMS. The fee stays in the account's currency.
- **A real `accounts` table:** id, region-qualified provider key, display name, currency, and the last digits of the account number when the SMS gives them. A cedi account and a dollar account at the same bank become two accounts, which today's `source` string can't express. Balances, own-transfer matching and the balance strip work per account.
- **A home currency setting.** It defaults from the region (GHS in Ghana) and is the currency for totals, budgets and the recap.
- **An `exchange_rates` table:** date, from, to, rate (stored as an exact decimal, not a `Double`), and source: `sms`, `transfer`, `manual`, `import` or `fetched`. When several rates exist for a day, the preferred order is: the bank's own figure from an SMS, then the user's entry, then imported, then fetched.
- **Every converted value keeps its rate.** Store the converted amount together with the rate, the rate's date and its source, so reports are reproducible and a corrected rate can be re-applied.
- **Budgets get a currency**, defaulting to the home currency.

### Reading currencies from SMS

- **Region packs list their currency words and symbols**, and the parser also always knows the common ones. Examples:
  - US$, USD and $;
  - £ and GBP, € and EUR;
  - KSh and KES, ₦ and NGN, UGX, TSh, Tk and ৳, Rs and ₹.
- **Ambiguous symbols use the region.** `$` is USD unless the region says otherwise; `Rs` is INR in India and PKR in Pakistan.
- **When an SMS shows two amounts** (for example "USD 20.00 … GHS 312.40"), the account's currency decides which is the amount and which is the original. The pair also gives an exchange rate for free.
- **An amount in an unfamiliar currency is never dropped.** It becomes a payment that needs checking, so the user can confirm the currency.

### Totals, budgets and the recap

- **Home shows the home-currency total**, as now. If there's spending in other currencies, a line under it shows those separately, for example "Also US$120 this month".
- **Optional conversion.** With a rate for that month, foreign spending can be counted in the home total, marked "≈". It's off until the user turns it on.
- **Budgets** count spending in their own currency. Other currencies count only when converted, and the budget says so.
- **The year recap** uses the home currency, and lists foreign spending separately or converted with "≈".

### Exchange rates

Rates come from these places, in this order of trust:

1. **The bank's own figure.** Card payments that show both currencies, and transfers between the user's dollar and cedi accounts, give the rate the bank actually used.
2. **Entered by the user**, for example "1 USD = 15.20 GHS", from a Rates screen in Settings.
3. **Imported from a file.** This works in both editions:
   - Trackitt opens a ready-made rates link in the browser, which needs no internet permission in Trackitt itself;
   - the user saves the file;
   - they open or share it into Trackitt.

   It accepts the CSV (`date,base,quote,rate`) and JSON formats of the public sources below.
4. **Fetched** (main edition only). One small dated request per currency pair, for example "USD to GHS on 2026-12-03". It's sent through the network module and appears in the network log.

**Public rate sources checked** (December 2026):

| Source | Covers GHS, KES, UGX, NGN, TZS, BDT? | Terms | History | Use |
|---|---|---|---|---|
| Frankfurter v2 (`api.frankfurter.dev/v2`) | Yes, all six | MIT code, no key, no quotas | Full (GHS from 2007) | **Primary.** Can return a single central bank's figures (`providers=BOG` for the Bank of Ghana; also the central banks of Kenya, Nigeria, Tanzania and Bangladesh). Returns CSV with `Accept: text/csv`. Its blended default is its own calculation, not an official fixing, so prefer the central-bank series. |
| Free daily currency API on jsDelivr (`fawazahmed0/exchange-api`) | Yes, all six | CC0, no key, no limits | Only from March 2024 | **Fallback**, and safe to bundle a dated snapshot in a release. Upstream source undisclosed. |
| open.er-api.com | Yes | Attribution required; **redistribution not allowed**; rate limited | Not stated | Avoid. |
| exchangerate.host | — | Now needs a key; 100 requests a month free | — | Avoid. |
| Bank of Ghana and Central Bank of Kenya websites | Their own currency | Bank of Ghana: all rights reserved; Central Bank of Kenya: export button | Yes | Reach them through Frankfurter's provider option instead. |

**Rules for using rates:**
- **Spending and income reports** use the rate for each payment's date. **Balances "as of today"** use the latest rate. Each screen says which.
- **A missing rate shows as "rate missing"**, never as a silent 1:1. Some apps we researched fall back to 1, which quietly corrupts totals.
- **Rate maths** uses exact decimals at high precision, rounds once to the target currency's minor unit with banker's rounding (half-even), and never changes the original SMS amount.
- Converted figures always show "≈" and which rate was used.

**Privacy of a rate request.** It contains only currency codes and a date, but the rate provider still sees the phone's IP address. The network section lists the host. The offline edition never makes the request.

### Own transfers across currencies

Moving money from a cedi account to a dollar account is an own transfer, but the amounts differ.

- **Pairing rule.** The matcher pairs a debit and a credit in different currencies when they're within the time window, name each other or share a reference, and the implied rate is close to a known rate.
- **Both legs keep their own amounts.** A transfer is two linked records, each in its own account's currency. The rate is implied by the two amounts and is never forced to match a published rate.
- **Learning the rate.** The pair's rate is saved with source `transfer` for that date.

### Formatting

- **One `MoneyFormatter(currency, locale)`** replaces the 37 hard-coded `GH₵`/`₵` strings and the `Locale.US` formatting. It handles the symbol, decimal places, grouping (including Indian lakh grouping) and chart short forms (k, M).
- **Use Android's ICU formatter** (`android.icu.text.NumberFormat`, or `android.icu.number.NumberFormatter` on Android 11+) with the region's locale. It gets symbols and decimal places from CLDR:
  - `en-GH` writes the cedi as **GH₵** and the dollar as **US$**;
  - `en-KE` gives Ksh, `en-UG` gives USh, `en-NG` gives ₦.

  A bare "₵" is the app's own short form for charts only. It isn't a standard symbol, and it can be confused with the old cedi and with ¢.
- **Ambiguous symbols:** show the code or the locale-qualified symbol whenever more than one currency is on screen. Never decide a currency from "$" or "Rs" alone in an SMS; use the sender, the account and the region.

### Backups and migration

- **Backups.** The backup file carries currencies. A backup from an older version restores as all-GHS.
- **Migration** (database version 9):
  - add the currency columns, defaulting to GHS;
  - convert amounts to minor units;
  - create the accounts table from the existing distinct `source` values, all GHS;
  - create the exchange-rate table.

  Test it on a copy of a real database on an emulator before any phone gets it, and save a backup first.

### What we learned from other money apps

We read the code and documentation of eight open-source money apps, chosen for their multi-currency handling.

**Worth copying:**
- **Both legs of a cross-currency transfer**, each in its own currency.
- **A dated rates table with a source column**, so a bank's figure, a user's entry and a fetched rate can sit side by side.
- **A per-payment record of the rate used**, or the converted amount.
- **The user's or bank's figure overrides the calculated one.**
- **Integer minor units**, as several of the more careful apps use.

**To avoid:**
- **Storing money as floating-point numbers.** The most popular open-source mobile tracker does this.
- **Keeping only today's rate.** Last year's totals then change every day.
- **Silently using a rate of 1 when one is missing.**
- **Relying on a rate source that doesn't cover the currencies you need.** The European Central Bank's list, which many apps use, has no cedi, shilling or naira.

### Effort

| Step | Effort | What users see |
|---|---|---|
| Schema, minor units, accounts table, MoneyFormatter | 1–1.5 wks | Nothing changes; everything is still cedis |
| Read foreign-currency SMS, accounts per currency, two-amount card payments | about 1 wk | Dollar accounts and foreign card payments appear in Ghana |
| Home currency, per-currency totals, Rates screen, rate import and fetching, conversion, budgets, recap | 2–2.5 wks | Foreign spending is visible and optionally counted |

The first step folds into phase 1. The second is worth doing early, even before any new country, because it fixes dropped dollar-account alerts in Ghana.

## People who won't share their SMS, and Google Play

**Google Play has a real exception:** "SMS-based money management, for example apps that track and manage budget", covering READ_SMS and RECEIVE_SMS. It's granted case by case through the Permissions Declaration Form, which requires a video and takes up to several weeks. The policy also says money apps "may not exfiltrate or share non-financial or personal SMS history". Trackitt's answer is strong: SMS is processed on the phone, nothing personal is ever sent, every connection is listed and visible in the network log, and an offline edition with no internet permission exists.

Outcomes vary, but approval is clearly possible:
- **A comparable app was approved.** Its Play build (the "standard" flavour) declares `READ_SMS` and `RECEIVE_SMS`, alongside internet, contacts, microphone and billing, with no separate SMS-free build for Play. So an app that tracks and budgets from SMS passed the declaration. We can't see how long its review took.
- **An offline finance app was rejected**, with "manual input is an alternative" given as the reason. It also asked for call-log access.

Trackitt asks for less than that app and can't send data anywhere, so its case should be at least as strong.

**Recommendation:**

1. **Add product flavours now** (there are none): `full` (SMS) and `nosms`. It costs little and keeps options open.
2. **Submit the full app to Play first**, with a clear video showing on-device processing, the network log, and that no messages or money data are ever sent.
3. **The no-SMS flavour is the fallback.** Without SMS, Trackitt is just another manual tracker in a crowded category. Give it two capture paths so it's still useful:
   - **Share to Trackitt:** a user shares one SMS or several from their messages app.
   - **Statement import.** An M-Pesa statement PDF is the most valuable target. It's feasible offline with PdfBox-Android, but table layout is fragile and the library was last updated in 2024; budget 3–4 weeks per format.
4. **The GitHub APK stays the full app.** Sideloading friction is rising:
   - Android 15+ "restricted settings" already block SMS access until the user allows it; v0.2.0 handles this with an in-app guide.
   - Google's developer verification for sideloaded apps starts rolling out in 2027 and needs watching.

## Email alerts

Some banks are moving alerts from SMS to email, most clearly in Nigeria: SMS alert fees went up and, under the 2026 CBN framework, email alerts are reportedly free. Email can be a source, but only in ways that keep messages and money data on the phone.

| Approach | Works offline? | Verdict |
|---|---|---|
| Read the user's inbox (Gmail API, IMAP) | No. Needs internet, a Google sign-in, and Google's restricted-scope verification, which includes a paid third-party security assessment. | **No.** It would send a mailbox's worth of personal data through Google sign-in, against the core promise. |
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

## Try it with example data

Several money apps we researched let people explore with demo data before connecting anything. Trackitt should do the same. It matters more for Trackitt than most, because the first thing it asks for is SMS access, the permission people are most wary of.

- **On first launch, offer two choices:** "Use my SMS" and "Explore with example data".
- **The example data is a believable, made-up month**: MoMo payments, trotro, data bundles, a church offering, a salary, a budget nearly used up. It's built from the same made-up fixtures the parser tests use, so it stays realistic. Other regions get their own example month from their region pack.
- **It's always clearly labelled.** A banner reads "Example data" with a button for "Start with my own SMS". The example data lives in a separate database file, so it can never mix with real data, and switching deletes it.
- **Why it's worth it:**
  - People see what Trackitt does before granting anything, which builds trust.
  - iPhone visitors and people who won't share SMS can still explore.
  - Google Play's SMS declaration needs a demo video, and this gives a safe one.
  - Website screenshots and the share card can use the same data, so marketing never shows anyone's real money.
  - Translators can check every screen.

Effort: about 1 week.

## iOS

**What works.**
- A Shortcuts personal automation triggered by "Message" can run without asking, and can pass the message text to an App Intent that saves it without opening the app.
- A comparable open-source app does exactly this, and several App Store expense apps document it.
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
- **A Mac**, because Xcode only runs on macOS and it's needed to build, sign, simulate and submit. The maintainer has one, so this isn't a blocker. Cloud Macs (GitHub Actions macOS runners, Codemagic) can build releases too.
- **An Apple Developer account:** $99 a year.

**The main technical risk is regex behaviour.** Android, the JVM used for tests, Kotlin/Native and Swift each use a different regex engine. Keep a golden test file generated on the JVM and replay it on iOS. A comparable app does this, and the approach is worth studying (not copying).

**Mac app.** A macOS version is a separate, later question. Once a shared core exists, Compose Multiplatform desktop or a Mac Catalyst build of the iOS app are the likely routes. A Mac can't read phone SMS, so it would rely on statement import, or on moving data from the phone without any server (a backup file).

**Distribution.** Outside the EU, an iPhone app can't be sideloaded like an Android APK. Options:
- **TestFlight** for up to 10,000 testers, with builds lasting 90 days;
- an **unlisted App Store app**, reachable only by link;
- a normal **App Store** listing.

Start with TestFlight for friends and family. In the EU, alternative app marketplaces are possible, but that's not a priority.

**AI on iPhone.** Apple's on-device model (iOS 26 and later, on supported phones) replaces Gemini Nano for category guesses. It's reached through the same kind of prompt layer, region-aware.

**Paste and share.** Besides the Shortcuts automation, people can long-press an SMS, copy it and paste it into Trackitt, or share it from Messages. This is the same Share to Trackitt path as on Android, and works for one-off messages and older ones.

**Recommendation:** extract `:parser-core` now, since it helps Android anyway and is the shared base iOS would need. Decided: no iOS work, not even the 1–2 week proof of concept, until international Android use shows it's worth 3–4 months. When that happens, the proof of concept comes first: Shortcuts passes a message to an App Intent, the shared parser reads it, and the result shows in a single list screen.

## Protecting the name

Copies are a real risk for an app people trust with their money. A fake "Trackitt" that sends data to a server would be a perfect scam. On the App Store, several unrelated money apps share one common-word name, which nobody can protect. Apple bans copycat apps (guidelines 4.1 and 5.2) but mostly acts on complaints, and acts readily only on registered trademarks.

- **A Ghana trademark for "Trackitt": not now.** Decided to revisit later (#95). When it happens, it's filed with the Registrar-General's Department, and later in each country Trackitt expands to. "Trackitt" is distinctive, which makes it registrable and enforceable on both stores.
- **Reserve the name on the stores early.**
  - Create the App Store Connect record before an iPhone version exists; it needs the developer account.
  - Claim the Play listing when the Play submission starts.
- **On Android, the signing key is the real protection.** A copy can reuse the name but can't sign with Trackitt's key.
  - Keep publishing the certificate fingerprint in the README, the release notes and on the website.
  - Keep one official download link.
- **If a copy appears:** report it through Google Play's and Apple's IP complaint forms, citing the trademark. Warn users on the website and in the WhatsApp groups where Trackitt was shared.

## Privacy promise, network use and the offline edition

v0.2 has no internet permission at all, and every promise so far rests on that. To allow live exchange rates, downloadable on-device AI models and a possible Pro tier, the promise changes from "**Trackitt can't connect to anything**" to "**your messages and money never leave your phone, and you can check**". A build that can't connect stays available.

### Two editions from the same code

| | Main edition | Offline edition |
|---|---|---|
| Internet permission | Yes, for the listed connections only | **None.** Android blocks every connection |
| Exchange rates | Fetched from a public rate source; also entered by hand or read from your SMS | Entered by hand, imported from a file, or read from your SMS |
| On-device AI | Built-in (Gemini Nano where available), plus downloadable local models | Built-in only; models can be imported as a file |
| Pro | Possible | Not available, or unlocked offline with a licence file |
| Where | Google Play, GitHub | GitHub, F-Droid |

Both editions read SMS, categorise, budget and back up exactly the same way. Releases publish both APKs with checksums. The offline one is named clearly, for example `Trackitt-0.3.0-offline.apk`.

### Rules for every connection

1. **Listed in public.** A table in the README and on the website names every host the main edition contacts, what it sends and why. Adding one is a reviewed change to that table.
2. **Nothing personal is sent.** A rate request asks for currency codes and a date. A model download fetches a file. A Pro check sends only what the store requires. Never sent: SMS text, payees, amounts, balances, categories, phone numbers, or device or advertising IDs.
3. **One network client.** All connections go through one small module with an allowlist of hosts, so a stray library can't quietly connect elsewhere. A build-time check fails if any other code or library uses the network.
4. **No analytics, ads, crash reporting or tracking SDKs.** Never.
5. **The core works with the network off.** Rates and models are nice to have. If a connection fails, nothing important breaks.

### Third-party libraries

The network module's allowlist covers Trackitt's own requests, but a library can open its own connections. On 4 November, Google's on-device AI library was found trying to send usage logs; removing the internet permission blocked it. Once the main edition has internet:
- **Disable that library's logging explicitly**, by turning off or removing its telemetry components in the manifest.
- **Add a release check:** run the app on an emulator with a traffic recorder and fail if any host outside the allowlist is contacted.
- **Review every new dependency** for network use before it's added.

### The network log

- **Settings > Network log** lists every request the app made: time, host, purpose ("exchange rates", "model download", "Pro check"), size, and whether it succeeded.
- It's kept on the phone for 30 days and can be cleared.
- It's generated by the same network module that makes the requests, so it can't miss one.
- A one-line summary on the privacy screen, such as "3 connections this month, all exchange rates", makes the promise visible without digging.

### What this changes elsewhere

- **v0.2 stays as it is.** Its release notes and README are true for it.
- **The website** says "Your money never leaves your phone" for the main edition, and "No internet permission" only for the offline edition. Each download card names its edition.
- **Google Play:** the Data safety form declares no data collected or shared. The SMS declaration leans on on-device processing and the network log.
- **The release workflow** checks each edition's manifest. The offline APK must have no internet permission; the main APK's permissions must match an expected list.

Effort: about 1–1.5 weeks for the second edition, the network module, the build check and the log screen.

## The basics for every new country

- **Currency and number formatting** come from the region, not `Locale.US`. See "Multiple currencies".
- **Translations:** move UI text into string resources first (it's all hard-coded today), then add languages as contributors appear. Swahili and French are the likely first pair.
- **The privacy promise travels with the app.** See "Privacy promise, network use and the offline edition".
- **Free and open source.** The core stays free: reading SMS, categories, budgets, insights, backups. Donations or sponsorship (GitHub Sponsors, Open Collective) can come any time. A Pro tier is possible in the main app; see the privacy section for the rules it must follow.

## Transfers and categories

Gaps in how own transfers and remembered categories work today:

1. **Own transfers where the amounts differ.** A move between the user's own accounts where the fee comes out of the amount sent (sent 100, received 99) is never paired, because the matcher needs equal amounts. Allow a difference that matches a known fee, or a small percentage, when the other conditions agree. (The cross-currency case is under "Multiple currencies".)
2. **One-sided moves.** When only one side sends an SMS (for example a payout service paying into a wallet), the user has to mark it as a transfer by hand. Suggest it instead, for example "Was this your own money?", for repeated credits from the same payout service, with one tap to accept.
3. **Person or business.** Remembered categories depend on guessing whether a payee is a person (whom you pay for different things) or a business (usually the same thing), and the guess can be wrong. Let the user set it on the payee.
4. **How many payments before a category is remembered for a person.** It's fixed at the last 5 payments all agreeing. It was suggested it could go up to 8. Make it a setting (5 by default), or tune it with real usage.
5. **Rules the user writes.** For example "if the message or payee contains X, set category Y" or "rename Z". Basic rules stay free. The Pro section's "unlimited custom rules" is only about the limit.
6. **Lent and borrowed** (see Product features) builds on the same transfer marking.

## Product features for Ghana now

These came from studying other money apps' onboarding, home, planning and settings screens. None exist in Trackitt yet. Most matter in Ghana today, before any new country. Decided: the first batch is 1–4 (payday budget month, hide amounts, money lent and borrowed, recurring payments).

1. **Budget month starts on payday.** The user picks the day their budget month starts (for example the 25th), because many salaries land before month-end and a calendar month splits one pay period in two. Home, budgets and insights use that cycle, and Home shows "28 days left".
2. **Hide amounts.** An eye button on Home turns totals and balances into "••••", for using the app in public (trotro, church, the office). It's remembered until switched back. Notifications need the same care: if the phone shows full notification content on the lock screen, Trackitt's budget and new-payment notifications show amounts there. Add a setting to leave amounts out of notifications.
3. **Money lent and borrowed.** Mark a payment as a loan to or from someone, see who owes what, and mark it repaid. Lending to family and friends is common, and today it's just a transfer.
4. **Recurring payments.** Rent, school fees, data bundles and subscriptions are detected or set up by hand. Due dates are shown, and cash ones can be added automatically. **The screen is a wall calendar, and this interaction is required, not optional:**
   - **Header:** a big total, "₵X left to pay this month". On any other month it reads "₵X due in February".
   - **The calendar is drawn as a wall calendar:** a white card with a row of spiral binding rings along its top edge, the month and year, and arrows to move between months.
   - **Each due date shows the payment's icon** as a small rounded tile in that day's cell, with the day number as a small badge on its corner. A payment already made this month gets a small green tick. Today is a filled dark circle.
   - **Changing month flips the page.** Tapping an arrow or swiping turns the current month's page up and over the rings, as when you flip a wall calendar, with the next month already underneath. It's a real rotation around the top edge, with shading as the page lifts, in about 450ms. Going back flips the page down again.
   - **The new month settles in:** its icons pop in with a small overshoot, a few milliseconds apart. The total rolls digit by digit to the new month's amount, and its label crossfades ("left to pay this month" becomes "due in February").
   - **"Upcoming" sits below the calendar:** the next payments in date order, with icon, name, date and amount. Rows slide to their new places when the month changes.
   - **Tapping an icon** opens that payment.
   - **With "Remove animations" on,** the page crossfades instead of flipping and the total changes without rolling.
   - **Icons:** Trackitt has no internet access, so icons are bundled or drawn: category icons, or the payee's initial on a coloured tile. Never downloaded logos.
5. **Groups for events.** Tag payments from different categories to a wedding, funeral, trip or project, and see the event's total.
6. **Onboarding that says what's coming.** The first screen lists the steps ahead (your currency, SMS access, the first scan, notifications) and asks for the home currency, defaulting from the region. It ties in with "Multiple currencies" and "Try it with example data".
7. **"Didn't find your bank? Request it."** When a scan finds nothing, or a sender keeps failing to parse, offer a button that opens a ready-made "add my bank or wallet" request. The request asks for a sample message run through the redaction tool first. It feeds the contributor workflow.
8. **Budget empty state with smart defaults.** "Use smart defaults" (the on-device AI suggests budgets from past spending) or "Create custom".
9. **A Help screen.** Links to the FAQ, a user guide and "Report a problem" (the GitHub issue templates). It also shows the version number and the privacy promise with the network-log summary.
10. **CSV export.** Payments as a CSV file the user saves wherever they like, for spreadsheets or an accountant.
11. **Monthly and yearly PDF reports**, saved or shared by the user.
12. **Merge duplicate accounts**, for when the same wallet or bank shows up under two names.
13. **Savings goals.** A target amount and date, with progress taken from a chosen account or category.
14. **A mascot, used consistently.** Other apps use one character as the logo mark, the AI button and empty states (including a sad face when there's no budget). Trackitt's version is the "cookie with moods" proposal on the website design board. Decided: the cookie gets a face.

## On-device AI

Trackitt already uses Gemini Nano where the phone has it. Next:

- **Downloadable local models** (main edition) for phones without Gemini Nano. Comparable apps download models of about 1.5–1.6 GB, so show the size, say "use Wi-Fi", and allow pausing and deleting. In the offline edition a model can be imported as a file. Each download appears in the network log.
- **Chat to add and ask.** Typing "trotro 7" or "chop bar 45 at Auntie Ama's" proposes a payment, and nothing is saved until the user taps to confirm. Questions like "How much on food this month?" are answered from on-device data. Suggested prompts: "Spending this month", "Top categories", "Compare with last month".
- **Not planned: letting outside AI apps read Trackitt's data.** One comparable app offers this as a paid feature. It cuts against "your money never leaves your phone".

## Pro

A Pro tier is allowed in the main edition, as long as the core stays free: reading SMS, categories, budgets, insights, backups and the privacy features.

- **How to sell it: a licence key**, bought on the website and entered in the app, rather than Google Play billing. It works the same in the Play, GitHub and F-Droid builds. A licence file could even work in the offline edition. Checking a key online goes through the network module and shows in the log.
- **Candidate Pro features**, taken from what comparable apps charge for:
  - unlimited custom rules and statement imports;
  - CSV export and PDF reports;
  - merging duplicate accounts;
  - goals;
  - downloadable AI models.
- **Honest framing works.** One app says "Built by a solo dev — Pro funds what's next", which reads as trustworthy rather than pushy.
- **When Pro comes, its upgrade screen is animated with the same care** as onboarding: a short, lively preview of what Pro adds, never a wall that blocks the core.
- **Decided: no Pro yet.** What goes in it is decided once the on-device AI features and reports exist. Until then, donations or sponsorship.

## Backups

- **Check the Drive backup end to end.** Backups to Google Drive go through Android's file picker, and so does the weekly automatic backup. A user once got an error saving to Drive, and the fix was never confirmed on a real phone. Test saving, the weekly run and restoring, on a test phone or emulator with Drive signed in, never a personal phone.
- **Keep a history.** The backup is one file, overwritten each time. Keep the last few dated copies (for example the last 4 weekly ones), or offer "keep a dated copy" for manual saves, so a bad backup can't replace the only good one.
- **Backups carry currencies and accounts** after the currency migration (see "Multiple currencies").

## Website

The website is the link people share and the page search engines find. Its job is trust first, then the download.

**International first, with a route per country.** The main site speaks to anyone whose money moves by SMS. Each country gets its own route, starting with **`/gh`** for Ghana. Country routes carry the local detail: networks and banks, the local currency in examples, local words, and the install guide as people there experience it. New routes (`/ke`, `/ug`, `/ng` and so on) are added as each region pack ships.

**Done:** a website design system in Paper (the trackitt file, "Website — Design System" page). It covers colour, type, shapes, components, voice, page rules and the share card, all built from the app's own palette, fonts and shapes. Its copy and some rules were written Ghana-first: GH₵ examples, `lang="en-GH"`, phone-share figures for Ghana. It needs a pass to split what's international from what belongs on `/gh`.

**To do:**
1. **Page designs in Paper**, then the build. Done: the site is live at trackitt.app.
2. **The mascot** is decided: the cookie gets a face. It still has to be drawn and used on the site.
3. **Site structure:**

   | Route | Audience | Content |
   |---|---|---|
   | `/` (international home) | Anyone with money SMS | What Trackitt does, in neutral words ("your money messages" rather than MoMo) and neutral example amounts; the privacy promise; which countries are supported today; "Request your country"; download |
   | `/gh` (Ghana) | Visitors in Ghana | MoMo, Telecel Cash, AT Money, GhanaPay and the banks by name; GH₵ examples; local words (trotro, data bundles, church offering); the Ghana install guide; Ghana FAQ |
   | `/privacy`, `/verify` (check your download), `/install`, `/faq`, `/releases` | Everyone | Shared pages. Country routes link to them and add local notes where needed |
   | `/ke`, `/ug`, `/ng`… | Later | Added as each region pack ships |

4. **Sending visitors to their country's page automatically (decided 7 December), the way Netflix does it:**
   - **Visitors in Ghana land on `/gh`; everyone else stays on `/`.** The country comes from the visitor's IP address, which Vercel adds to each request at its edge (`x-vercel-ip-country`). No outside lookup service, and the site doesn't store or log it.
   - **A country picker in the footer**, as on Netflix, Apple and Airbnb, for anyone placed in the wrong country. No cookie: the site only redirects visitors arriving from outside (a typed address, a shared link, a search result). A click from one of the site's own pages, such as the picker, is never redirected, because the browser reports it came from the same site. The choice isn't remembered between visits, which is fine because `/gh` has everything `/` has. The site keeps saying "no cookies", truthfully.
   - **Accurate enough at country level, never finer.** Providers report over 99% country accuracy, and a study of African mobile networks found under 1% of lookups in the wrong country, even though most were over 100 km off within the country. So route by country only, never by city. Known misses: VPNs, travellers, and Opera Mini's data-saving proxy.
   - **Search engines.** Google crawls from several countries and treats each crawler like a visitor from there, so crawlers get no special handling. Each page carries hreflang (`en`, `en-GH`) and `x-default` pointing at `/`.
   - **No caching mix-ups.** The redirect is decided per request and never cached, so one visitor's country can't be served to another.
   - **Test before launch** on a preview deployment (Vercel only sets the header when deployed): MTN, Telecel and AT mobile data, home broadband, Opera Mini, and a VPN.
   - **Links shared in Ghana point straight to `/gh`:** the 23 December WhatsApp groups and the X post.
5. **Honest about coverage.** The home page says which countries Trackitt reads SMS from today (Ghana), what's coming, and offers "Request your country". This links to the same request flow as "Request your bank", so international visitors know where they stand before installing.
6. **Pages:** each has a version or local notes per route where needed:
   - privacy and "Check your download" (checksum and certificate fingerprint);
   - an install guide with screenshots, including the Android 15+ "Allow restricted settings" steps;
   - the FAQ;
   - release notes.
7. **Screenshots** from the example-data mode only, never real data. The home page uses a neutral example set; `/gh` uses the Ghana one (GH₵, MoMo).
8. **Platform-aware download.** The Android card by default; an honest "On an iPhone?" card for iOS visitors. In Ghana about 30% of phones are iPhones, so `/gh` says so plainly. Download links go to the GitHub release only.
9. **Editions.** Once the offline edition exists, each download card names its edition, and "No internet permission" appears only on the offline one.
10. **Performance and privacy rules:**
    - design at 360px first, the most common phone width in Ghana and common across Africa and South Asia;
    - under 250 KB for the first screen;
    - self-hosted fonts;
    - no third-party requests, trackers or cookie banners.
11. **SEO foundations, per route:**
    - **Basics:** one H1 per page, titles under 60 characters, descriptions under 155, canonical URLs, a sitemap listing every route, and robots.txt.
    - **Language tags:** `lang="en"` on international pages and `lang="en-GH"` on `/gh`. `hreflang` links tie each country route to the international page, with `x-default` pointing to `/`.
    - **Structured data:** SoftwareApplication data (free, Android 8+), with supported countries listed as they're added.
    - **Share images:** one 1200×630 image per route, each under 300 KB so WhatsApp shows it. The international one says "See where your money went"; the Ghana one "See where your MoMo went".
12. **Where it lives.** Decided and done: its own domain, trackitt.app, hosted on Vercel and deployed from GitHub Actions. The options that were weighed are kept below for the record. A `.com.gh` domain no longer fits an international site; `/gh` covers Ghana. The options:

    | Option | For | Against |
    |---|---|---|
    | A page on the Ayko Technologies site | Nothing new to buy; builds Ayko's name | Harder to share; Trackitt gets no address of its own; tied to that site's stack |
    | A subdomain of Ayko's domain | Free; clearly from Ayko; own pages and sitemap | A longer link to share |
    | Its own domain (`.com` or `.app`) | Short and memorable; best for sharing and search; works for every country | A yearly cost; must be renewed, or a scammer could take it |

    The site's source stays in this repo, so its history is public like the code.
13. **Ongoing SEO**, in small steps:
    - **International:** one helpful article a month on topics that travel, such as tracking spending from SMS, a private budget app with no account, and what a money app can see on your phone.
    - **Ghana (`/gh`):** one article or FAQ a week, such as MoMo fees explained, budgeting on a salary that comes early, tracking susu and lending to family, and reading your MoMo statement.
    - **A monthly Search Console check per route:** what people searched, which pages they found, any errors.
    - **Starting phrases:** internationally "SMS expense tracker", "mobile money tracker" and "private budget app"; on `/gh`, "MoMo expense tracker", "track mobile money spending" and "budget app Ghana". Adjust to what Search Console shows.
14. **Review another budgeting app's onboarding and demo-account flow** once screenshots are available, and fold what works into the example-data mode.
15. **The voice** (decided). The international site is plain and calm: short, neutral sentences that translate well, no jokes. `/gh` keeps the same tone with light local flavour: MoMo, Telecel Cash, AT Money, trotro, data bundles, GH₵ amounts and networks by name. No Pidgin.
16. **Translations later.** French and Swahili routes or languages arrive with those countries, from the same string files as the app.

## Fixes and housekeeping

- **An own transfer was only half linked.** In one case, a MoMo-to-bank transfer was marked as an own transfer on the bank side but not on the wallet side, so the amount counted as spending. Investigate `OwnTransferMatcher` with a made-up reproduction.
- **A lint warning on the SMS permission.** `lintRelease` reports `PermissionImpliesUnsupportedChromeOsHardware` for `RECEIVE_SMS`. Add `<uses-feature android:name="android.hardware.telephony" android:required="false" />`, and consider running lint in CI.
- **Releasing guide out of date.** `docs/RELEASING.md` says `TRACKITT_DEV_KEYSTORE_BASE64` lets CI debug builds share the dev key, but `ci.yml` only runs tests and never uses it. Either use it in CI or drop the line.
- **Moving a phone from a debug to a release build** means saving a backup, uninstalling, installing and restoring, because the signing keys differ. Show this in the in-app update note and the install guide for anyone coming from an old debug preview.
- **Fingerprint prompt in landscape.** On a short landscape screen, the system fingerprint panel pops up over the lock screen automatically. Decide whether it should wait for a tap in landscape.
- **CI does too little.** It runs only the unit tests. Add:
  - a release build (debug-signed in CI);
  - lint;
  - the database migration tests on an emulator in CI. These have only ever been run on a personal phone, which must not be used for them.
- **One pull request was merged without CI running**, even though CI is set to run on every pull request. Find out why (a workflow or branch setting), so checks are required before merging.
- **Stale branches.** Delete the merged feature and release branches (`sideload-sms-access`, `subscriptions-category`, `release-0.2.0`), locally and on GitHub.
- **Merge this roadmap by squash**, and delete its branch.

## Phases

| # | Phase | Effort | Notes |
|---|---|---|---|
| 1a | Editions and network log | 1–1.5 wks | Offline edition, single network module with allowlist, build check, network log screen, release workflow checks both APKs |
| 1 | Groundwork | 3–4 wks | Currency columns, minor units, accounts table and migration, MoneyFormatter, region setting, region-qualified provider IDs, product flavours, start extracting strings |
| 2 | Parser core | 3–4 wks | Start with the generic-parser experiment (1–2 days). Then the `:parser-core` module, parser interface and registry, `RegionPack`, Ghana as `gh`, fixture runner, redaction script, CONTRIBUTING guide |
| 2b | Foreign currencies in Ghana | about 1 wk | Dollar/pound/euro account alerts, accounts per currency, two-amount card payments |
| 3 | Play submission | ~1 wk, then review | The full SMS app; runs in parallel with phase 2 |
| 4 | Kenya | 2–3 wks + testers | M-Pesa rules, masked counterparties, dedupe on transaction code, KES pack, Kenyan keywords and merchants |
| 4b | Totals and rates | 1.5–2 wks | Home currency, per-currency totals, Rates screen, optional conversion, budgets and recap |
| 5 | Categories everywhere | 1–2 wks | Unicode matching, per-region keyword files, regional labels, region-aware prompts |
| 6 | Second market | 2–3 wks each | Uganda or Zambia (MoMo/Airtel), or Bangladesh; then Tanzania |
| 7 | Rule-file format | 3–5 wks | Extracted from what the real regions share |
| 7b | Example data | about 1 wk | "Explore with example data" at first launch, separate database, clear label; also feeds the Play video and website screenshots |
| 8 | Share to Trackitt (SMS and email) | 1–2 wks | Share sheet in, preview, dedupe across SMS and email; needed by the no-SMS flavour |
| 9 | Statement import | 3–4 wks per format | M-Pesa PDF first; the main feature of the no-SMS flavour |
| 10 | iOS | 10–16 wks | Only with clear Android traction abroad; a 1–2 week proof of concept comes first then |
| later | Protect the name | Days, plus registry time | Ghana trademark filing deferred (#95); reserve store listings |

## Risks and unknowns

1. Play rejection, or inconsistent reviews.
2. Getting real message formats for Airtel, MTN outside Ghana, and JazzCash/Easypaisa without handling anyone's data. This depends on local testers and the redaction tool.
3. Format changes: M-Pesa masking and Jumbe duplicates.
4. The currency and minor-unit migration, the new accounts table and the provider-ID change to `source` all touch stored data, so back up and migrate carefully.
5. One sender ID or brand spanning countries (M-Pesa Kenya and Tanzania; MTN, Airtel and banks in several countries).
6. Maintenance load for one developer across many countries.
7. Android developer verification for sideloaded apps from 2027.
8. A comparable open-source app's head start on M-Pesa, Nigerian banks, bKash and iOS.
9. Copycat apps using the Trackitt name.

## Decisions

All settled in December 2026 (#109). The sections above follow them.

1. **Market order:** Kenya first, then Uganda or Zambia, or Bangladesh.
2. **Google Play:** apply with the full SMS app and the SMS permission declaration. The no-SMS flavour goes to Play only if Google refuses. Website downloads continue either way.
3. **When phases 1–2 start:** after the 23 December launch settles. Fix what the launch turns up first, then start in early January 2027.
4. **iOS:** wait for Android traction abroad. No proof of concept before then.
5. **Ghana trademark:** not now. Revisit later (#95).
6. **Currencies:** switch to whole minor units in the same migration. Foreign spending counts in the home total only when the user turns conversion on.
7. **Pro:** none yet. Decide what it includes once the on-device AI features and reports exist; donations or sponsorship meanwhile. The core (reading SMS, categories, budgets, backups) never needs it.
8. **Mascot:** the cookie gets a face.
9. **Website:** its own domain, trackitt.app, hosted on Vercel. `/gh` serves Ghana.
10. **First Ghana features:** payday budget month (#57), hide amounts (#58, #59), money lent and borrowed (#60) and recurring payments (#61).

Also decided: the website voice (#94), described under "Website".

## Issue list

Each line becomes one GitHub issue, labelled by group. The section named in brackets has the detail.

**Privacy and editions**
- [ ] Offline edition build with no internet permission, and the release workflow checking both APKs (Privacy promise)
- [ ] Single network module with a host allowlist, and a build check that fails on any other network use (Privacy promise)
- [ ] Disable the AI library's telemetry, and add a release traffic check against the allowlist (Privacy promise)
- [ ] F-Droid listing for the offline edition (Privacy promise)
- [ ] Network log screen and the privacy-screen summary (Privacy promise)
- [ ] Public table of hosts the main edition contacts, in the README and on the website (Privacy promise)

**Currencies**
- [ ] Currency columns, whole minor units, accounts table and migration to database version 9 (Multiple currencies)
- [ ] Money value type and MoneyFormatter on Android ICU, replacing the 37 hard-coded cedi strings (Multiple currencies)
- [ ] Read dollar, pound and euro account SMS in Ghana; accounts per currency; two-amount card payments (Multiple currencies)
- [ ] Rates table, Rates screen, rate import from a file, and rates from SMS and transfers (Multiple currencies)
- [ ] Fetch rates from Frankfurter v2, with central-bank sources, in the main edition (Multiple currencies)
- [ ] Currency-scaled tolerance for receipt matching, replacing the fixed 1.0 (Multiple currencies)
- [ ] Home currency, per-currency totals, optional conversion, and budgets and recap across currencies (Multiple currencies)
- [ ] Own transfers across currencies (Multiple currencies)

**Parsers and countries**
- [ ] Generic-parser experiment on public example messages per country (Parsers)
- [ ] Pure-Kotlin parser module, parser interface and registry (Parsers)
- [ ] Region packs, with Ghana as `gh`, and region-qualified provider IDs (Parsers)
- [ ] Fixture-directory test runner (Parsers)
- [ ] Redaction script and an "Add your country" guide in CONTRIBUTING (Parsers)
- [ ] Unicode-aware keyword matching and per-region keyword files (Parsers)
- [ ] Region-aware AI prompts (Parsers)
- [ ] Kenya: M-Pesa parser, KES pack, masked names, deduplication on transaction code (Which markets)
- [ ] Second market: Uganda or Zambia MoMo/Airtel, or Bangladesh bKash (Which markets)
- [ ] Tanzania, with Swahili twin messages (Which markets)
- [ ] Rule-file format, once the regions show a common shape (Parsers)
- [ ] "Request your bank" button and issue template (Product features)
- [ ] Collect redacted samples and add fixtures for untested Ghanaian banks and wallets (Ghana coverage)
- [ ] Time zones per provider and per transaction (Ghana coverage)
- [ ] Link reversal messages to their original transaction (Ghana coverage)
- [ ] Format details in region-pack fixtures: bare "N" naira, TZS without decimals, glued advert text, two balances, malformed numbers, more date styles (Ghana coverage)
- [ ] India pack: skip promotional (-P) senders (Ghana coverage)
- [ ] Regional category labels: relabel or hide categories per region (Parsers)

**Fake payment alerts**
- [x] Guard against spoofed sender IDs that resemble real providers (Fake payment alerts)
- [x] Treat short numeric senders like unknown senders (Fake payment alerts)
- [x] Money in from unknown senders waits for "Count it", which trusts the sender (Fake payment alerts)
- [x] Balance-chain check: leave out money in that the balances before and after contradict (Fake payment alerts)
- [x] "Check your balance before sending money back" in the app and the website FAQ (Fake payment alerts)
- [ ] Catch a fake before the next real alert arrives (Fake payment alerts)

**Capture without SMS**
- [ ] Product flavours: full and no-SMS (Google Play)
- [ ] Share to Trackitt for SMS and alert emails, with preview and deduplication (Email alerts)
- [ ] Statement import, starting with the M-Pesa PDF; CSV and Excel too (Google Play)
- [ ] Example-data mode at first launch (Try it with example data)

**Google Play**
- [ ] SMS Permissions Declaration with a demo video, and the Data safety form (Google Play)
- [ ] Reserve the Play listing (Protecting the name)

**Transfers and categories**
- [ ] Own transfers where the fee comes out of the amount (Transfers and categories)
- [ ] Suggest "own money" for repeated one-sided credits (Transfers and categories)
- [ ] Let the user mark a payee as a person or a business (Transfers and categories)
- [ ] Make the remembered-category threshold a setting (Transfers and categories)
- [ ] User-written rules: set a category or rename by text (Transfers and categories)

**Product (Ghana now)**
- [ ] Budget month starting on payday (Product features)
- [ ] Hide amounts (Product features)
- [ ] Leave amounts out of notifications, as a setting (Product features)
- [ ] Money lent and borrowed (Product features)
- [ ] Recurring payments, on a wall-calendar screen with a page-flip between months (Product features)
- [ ] Groups for events (Product features)
- [ ] Onboarding steps overview and home-currency choice (Product features)
- [ ] Budget empty state with smart defaults (Product features)
- [ ] Help screen (Product features)
- [ ] CSV export (Product features)
- [ ] Monthly and yearly PDF reports (Product features)
- [ ] Merge duplicate accounts (Product features)
- [ ] Savings goals (Product features)
- [ ] Draw the mascot (the cookie, with a face), then use it across the app and the website (Product features, Website)

**Backups**
- [ ] Verify Drive backup, the weekly automatic backup and restore end to end on a test device (Backups)
- [ ] Keep a history of dated backup copies (Backups)

**On-device AI and Pro**
- [ ] Downloadable local models, with size and Wi-Fi warning, and file import in the offline edition (On-device AI)
- [ ] Chat to add and ask, confirming before saving (On-device AI)
- [ ] Decide what's in Pro, then licence-key purchase and check (Pro)
- [ ] Donations or sponsorship: GitHub Sponsors, Open Collective (The basics)

**Translations**
- [ ] Move UI text into string resources (The basics)
- [ ] First translations, likely Swahili and French (The basics)

**iOS**
- [ ] iOS proof of concept: Shortcuts to an App Intent to the shared parser (iOS)
- [ ] iOS distribution: TestFlight first, then an unlisted or public App Store listing (iOS)
- [ ] Apple's on-device model for category guesses on iPhone (iOS)
- [ ] Paste and share capture on iPhone (iOS)
- [ ] Full iOS app, once Android traction abroad justifies it (iOS)
- [ ] Mac app, later (iOS)

**Website**
- [x] Revise the Paper design system: split international from `/gh` copy and rules (Website)
- [x] Page designs in Paper: international home and `/gh` (Website)
- [x] Decide the domain and hosting (Website)
- [x] Build the site: `/`, `/gh`, privacy, check your download, install guide, FAQ, release notes (Website)
- [x] Country routing from the IP address at the Vercel edge, plus a cookie-free footer country picker (Website)
- [ ] "Supported countries" and "Request your country" on the home page (Website)
- [x] SEO per route: titles, hreflang and x-default, structured data, sitemap, a share image per route (Website)
- [ ] Monthly international article, weekly `/gh` article, and the Search Console routine (Website)
- [ ] Review another app's onboarding and demo-account flow (Website)
- [x] Decide the voice for the international site and `/gh`, with sample lines (Website)

**Name and trust**
- [ ] File a Ghana trademark for "Trackitt" (Protecting the name)
- [ ] Reserve the App Store name when iOS starts (Protecting the name)
- [ ] Register for Android developer verification before it applies to sideloaded apps in 2027 (Risks)

**Fixes and housekeeping**
- [ ] Half-linked own transfer between a wallet and a bank (Fixes)
- [ ] Telephony `uses-feature` for the lint warning; lint in CI (Fixes)
- [ ] Releasing guide: the dev-key line versus CI (Fixes)
- [x] Debug-to-release move: note in the app and install guide (Fixes)
- [ ] Fingerprint prompt in landscape: wait for a tap? (Fixes)
- [ ] CI: release build, lint, and migration tests on an emulator (Fixes)
- [ ] Find out why a pull request merged without CI, and require checks (Fixes)
- [ ] Delete stale branches (Fixes)
- [x] Squash-merge this roadmap and delete its branch (Fixes)

## Sources

- App Store Review Guidelines (4.1 copycats, 5.2 intellectual property): https://developer.apple.com/app-store/review/guidelines/
- M-Pesa masked numbers: https://techcabal.com/2026/03/16/how-safaricoms-new-m-pesa-masked-phone-number-feature-will-work/
- M-Pesa Jumbe split notifications: https://techweez.com/2026/10/06/safaricom-jumbe-mpesa-split-notifications/
- MTN MoMo Uganda: https://mtn.co.ug/momo/customer
- MoMo in Rwanda (USENIX Security 2026): https://www.usenix.org/conference/usenixsecurity26/presentation/adewusi
- GCash moves messages to app inbox: https://www.gmanetwork.com/news/money/companies/846641/gcash-moves-transaction-messages-to-app-inbox-removes-links-in-sms-emails/story
- Nigeria SMS alert fees: https://nairametrics.com/2025/05/01/fidelity-bank-union-bank-increase-sms-alert-fees-by-50-amid-telecom-tariff-hike
- Nigerians disabling SMS alerts: https://dailytrust.com/more-nigerians-disable-sms-alert-over-charges/
- Frankfurter v2 API and providers: https://frankfurter.dev/llms.txt, https://api.frankfurter.dev/v2/providers, https://frankfurter.dev/methodology/
- Free daily currency API: https://github.com/fawazahmed0/exchange-api
- ExchangeRate-API open access terms: https://www.exchangerate-api.com/docs/free
- exchangerate.host pricing: https://exchangerate.host/pricing
- Bank of Ghana historical interbank rates: https://www.bog.gov.gh/treasury-and-the-markets/historical-interbank-fx-rates/
- Central Bank of Kenya forex rates: https://www.centralbank.go.ke/rates/forex-exchange-rates/
- Fowler, Money pattern: https://martinfowler.com/eaaCatalog/money.html
- CLDR currency data (decimal places, cash digits): https://github.com/unicode-org/cldr-json
- Android ICU NumberFormatter: https://developer.android.com/reference/android/icu/number/NumberFormatter
- Android Currency: https://developer.android.com/reference/java/util/Currency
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
- M-Pesa statements: https://www.safaricom.co.ke/personal/m-pesa/do-more-with-m-pesa/m-pesa-statement
- PdfBox-Android: https://github.com/TomRoush/PdfBox-Android
