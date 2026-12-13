# Direction v2 — Helping Kenyan businesses win the tenders they find

*December 2026. Replaces the target-user and positioning sections of `02-direction-and-validation.md`. The research on planning and follow-through in 02 still applies.*

---

## 1. Why we changed direction

| Earlier assumption | Why it failed | New choice |
|---|---|---|
| General "capture anything, get reminded" | ChatGPT Scheduled Tasks and Pixel Screenshots already do this for free | Focus on one narrow job that general AI doesn't cover |
| Students and recent graduates | Can't pay, and the need ends once they win (one internship, then they're gone for a year) | **Businesses that bid on tenders.** The need never ends, and every win brings in money |
| Remind people of the deadline | The reminder arrived when it was too late to do the work (founder's own experience, and the planning-fallacy research) | **Plan the preparation backwards from the closing date** and track it until the bid is submitted |

## 2. Who we're building for

**Small Kenyan businesses that regularly bid on public and private tenders, where the owner or one staff member handles bids, usually from a phone.**

Core segments, in order of priority:
1. **Bid and tender consultants** who track tenders for several clients. They have the most volume, the most pain, and are the most likely to pay. One consultant using the app brings in several businesses.
2. **AGPO-registered youth, women and PWD businesses.** About 30% of public procurement is reserved for them, many are new to tendering, and they're easy to reach through AGPO trainings, groups and county offices.
3. **Small suppliers and contractors** (supplies, ICT, cleaning, catering, works), including firms in Westlands and other business districts.

**Not targeting yet:**
- Large firms with their own bid teams (they have their own processes and buy differently).
- NGOs and grants (a different buyer, different documents and different channels; this is the planned *next* segment, §8).
- Other countries.

> One-sentence test: *"Small Kenyan businesses that bid on tenders."* No "and", no commas.

### Assumptions to check before building (see `04-validation-kit.md`)
- A1. Small bidders lose tenders, or scramble, because of **preparation and document problems**, not only because they don't hear about tenders in time.
- A2. They track bids today in their heads, on paper, in WhatsApp or Excel, and it breaks down when they have several bids open at once.
- A3. Expiring compliance documents (KRA Tax Compliance Certificate, AGPO certificate, business permit, NCA registration) cause real disqualifications or last-minute panic.
- A4. They will pay roughly KES 1,000–1,500 a month for help winning, which is above the KES 500–800 that alert-only services charge.

## 3. Competitors and where we fit

| Product | What it does | Price signal |
|---|---|---|
| TenderSoko (Play Store, East Africa) | Tender discovery, keyword alerts | Paid tiers |
| Tenderyetu (Play Store) | Collects tenders from tenders.go.ke and newspapers | Free |
| Progigfinder | Listings plus daily email alerts | KES 800/month via mobile money |
| PPRA-data alert service (in development, GitHub) | Daily keyword emails from official data | KES 500/month |
| Tendakazi | Tenders, compliance and bid *services* | Closest competitor; study it in detail |
| tenders.go.ke, newspapers, AGPO Facebook | Official sources | Free |

**Where we fit: we're not a discovery app.** Discovery is a crowded race to list the most tenders, and we'd start far behind. Remindly takes over from the moment a business finds a tender, *wherever* they found it:

```
Found a tender (TenderSoko, newspaper, Facebook, PDF, WhatsApp)
 → Share or photograph it into the app
 → Every date extracted: clarification deadline, site visit, pre-bid meeting, closing date and time
 → Every required document extracted, as a checklist
 → Checklist compared with YOUR document vault:
     "You have 5 of 7. The tax compliance certificate expires before closing. A site visit is required on 14 Jan."
 → Backwards prep plan: "Renew tax certificate: start today (takes ~2 days)", "Site visit Tue 10:00", "Fill forms Thu"
 → Reminders fire for prep steps; each one has Done / Snooze / Reschedule
 → Bid pipeline: Found → Preparing → Submitted → Opened → Won / Lost
 → Results and history: win rate, value won, which documents cause trouble
```

This works *with* the alert apps instead of against them. Their users still need to prepare bids.

### Why a general AI chatbot can't easily copy this
1. **Document vault with expiry dates.** The app knows *your* certificates and when they expire, across every bid, for months. It's the "memory" part of the product and the reason to stay even between tenders.
2. **Multi-date, multi-requirement planning tied to a pipeline**, not a single reminder.
3. **Updates with one tap from notifications.** Users never have to maintain a board by hand, which is the main reason people abandon trackers.
4. **Built for Kenya:** AGPO, KRA, PPRA terms and forms, M-Pesa billing, Swahili-friendly copy, and newspaper photos treated as a normal way to capture.

## 4. Product scope for v1 (after validation passes)

**Keep and reuse from today's codebase:** share/photo/PDF capture, OCR and PDF extraction (50-page PDFs on Pro), reminders and scheduler, Room plus sync, billing, Play release pipeline.

**Build:**
1. **Tender extraction schema:** buyer, tender number, title, category, reservation (open / AGPO youth / women / PWD), all dates (clarification, site visit, pre-bid, closing date *and time*), bid security or securing declaration, and a list of mandatory documents.
2. **Review card:** every field editable, low-confidence fields highlighted.
3. **Document vault:** add a document (photo or PDF), type and expiry date. Expiry reminders. Each tender's checklist is matched against the vault automatically.
4. **Backwards prep plan** from closing date and requirements, accepted with one tap.
5. **Bid pipeline home:** *Next step*, *At risk* (missing or expiring documents, closing soon), *Pipeline* stages.
6. **Notifications with actions** (Done / Snooze / Reschedule) and one daily summary.
7. **Guest start** (anonymous auth), with an account offered when they add a second device or want backup.
8. **Analytics events** plus in-app 👍/👎 on extractions and plans.
9. Trust fixes from audit 01 (debug sheet, test tier button, false claims, silent deletion).

**Remove or hide:** consumer categories, the Calendar tab, the celebration overlays, launch promos, widgets (bring back later as "Next deadline"), and Google Calendar / voice claims.

**Later:** team access (consultant plus client, owner plus staff), a desktop/web companion for writing bids, win/loss analytics, a grants module.

## 5. Brand and naming

**Same codebase, new name.** "Remindly" signals a consumer reminder app, which is the wrong buyer and the wrong value.

- **Rename the existing Play listing** instead of creating a new one: there are only ~10 installs, and it keeps the release pipeline. The package ID `com.victorkirui.remindly` is hidden from users and stays.
- On Play, the app title affects search, so include "tender" in the title or subtitle (for example, "*Name* — Tender & Bid Tracker").
- **Avoid:** "Zabuni" (an existing Tanzanian tender platform) and "Tayari" (a Kenyan early-education programme).
- **Candidates, none checked yet:** BidKit, Bidwise, TenderPrep. Check each on the Play Store, for a .co.ke domain, with KIPI trademark search, and on social handles.
- **Naming must not block validation.** The test in `04-validation-kit.md` needs no app.

## 5b. Platforms: web app as the workspace, Android as the capture and alert companion, no native iOS

*Revised: tracking, the vault and bid preparation are desk work, so the web app is the main product.*

| Platform | Role | Why |
|---|---|---|
| **Web app** | **Main workspace.** Bid pipeline, tender detail and checklist, document vault, prep plan, team/client views (later), billing. | Bid paperwork happens on laptops: PDF forms, printing, comparing documents. StatCounter's 2026 readings for Kenya are inconsistent, but most put desktop at ~60–70% of web traffic. Consultants with several clients need a big screen. Works for iPhone users too, with no Apple account. |
| **Android app** | **Capture and alerts.** Share a tender from WhatsApp, TenderSoko or a PDF, photograph a newspaper, get reminders with Done/Snooze, see quick status. | ~93–95% of Kenyan mobile web traffic is Android (StatCounter, 2026). Tenders are *found* on phones (WhatsApp, Facebook, newspapers). Share-sheet capture, camera and reliable alarms are things the web does poorly. The app already exists. |
| **Native iOS** | **Not now** | iOS is ~5–7% of Kenyan mobile. iPhone users get the web app (upload or paste; no share-sheet capture; push only after adding it to the home screen). |

Same account and data on both: Firebase Auth plus the existing backend (`endpoints.md`). A tender captured on the phone appears on the laptop.

**The web app has the bigger screen but a weaker channel for reminders.** A browser closed on a laptop can't remind anyone. Reminders that cause action need a channel that reaches the phone: the Android app, plus email and, later, WhatsApp or SMS for web-only users.

**Tech choice for the web app:**
- **Recommended:** a mainstream web stack (React or Next.js + Firebase JS SDK + the existing API). It has the largest ecosystem for PDF viewing, tables and file upload, the most examples and help, and is the easiest to hire for later.
- **Alternative:** Compose Multiplatform for Web (Kotlin/Wasm). It reuses Kotlin skills, but the ecosystem for PDFs and document-heavy UI is smaller and it is less mature.

**Order:** validation (no app) → web app v1 (pipeline, tender upload and extraction, vault, plan) plus small Android changes so capture syncs to it → improve Android capture and alerts → iOS only if users ask for it and pay.

**What the web app can't do on iPhone:**
- It can't receive shares from other apps (no Web Share Target support on iOS).
- Push notifications only work once the user adds the web app to their home screen (iOS 16.4+), and there's no install prompt.

So on iPhone the web app is "upload or paste the tender, then check your pipeline," not instant capture. That's acceptable for a minority platform.

The interview script (`04-validation-kit.md`, Q3b) asks where bid work happens and which phone people use. It also tests a counter-risk: many small business owners in Kenya run everything from their phone. If most interviewees never use a laptop, swap the roles and make Android the main product again.

## 6. Pricing hypothesis (test before building)

| Plan | Price (test) | Includes |
|---|---|---|
| Free | KES 0 | 3 active bids, document vault (5 docs), reminders |
| Pro | **KES 1,000 vs 1,500 / month** (test both) | Unlimited bids, full vault with expiry alerts, long PDFs, prep plans, win/loss history |
| Consultant | ~KES 3,000–5,000 / month (test) | Multiple client profiles and vaults |

Customers will expect to pay through M-Pesa. Before building, check which payment methods Google Play billing offers in Kenya, and whether Play policy allows outside payment for business subscriptions. Annual plans should be cheaper. Tender spending follows Kenya's government fiscal year (July–June), so seasonality matters.

## 7. Metrics and stop/continue rules

**Validation stage (manual, no app), 2 weeks — see `04-validation-kit.md`:**

| Signal | Continue if | Stop or rethink if |
|---|---|---|
| Businesses or consultants who send ≥2 real tenders for checklists | ≥ 10 | < 5 |
| Interviewees who describe a real missed or disqualified bid, or last-minute document panic, in the last 12 months | ≥ 50% | < 25% |
| People who pre-pay, or firmly commit to pay, at the test price | ≥ 3 | 0 |

**After v1 ships (4 weeks, ≥ 30 businesses):** activation (≥1 tender captured on day 1) ≥ 50%; ≥ 1 document added to the vault ≥ 40%; active in week 4 ≥ 30%; ≥ 3 paying. These thresholds are higher than in the consumer plan because a business with an ongoing need should come back. If it doesn't, the idea is wrong.

## 8. Next segment (only after tenders work)

**NGOs and grant applicants:** they reuse the pipeline, the vault (with NGO documents) and the planning, with a different extraction schema and different channels. Then possibly other East African procurement markets.

## Sources
- Competitors: [TenderSoko](https://play.google.com/store/apps/details?id=com.tendersoko.app) · [Tenderyetu](https://play.google.com/store/apps/details?id=com.uwezodigital.tenderyetu) · [Tendakazi](https://tendakazi.com/?page_id=3514) · [Progigfinder](https://www.progigfinder.com/business/tenders/kenya) · [PPRA-data alert PR](https://github.com/essendisidney/afronomicsfeed/pull/92) · [Online Tenders Kenya](https://www.onlinetenders.co.za/tenders/kenya)
- AGPO: [National Treasury](https://treasury.go.ke/agpo) · [AGPO FAQs](https://agpo.go.ke/pages/faqs)
- Willingness to pay elsewhere: [Jorpex](https://jorpex.com/pricing) · [WinAContract](https://www.g2.com/products/winacontract/pricing) · [Instrumentl](https://www.capterra.com/p/233384/Instrumentl/pricing/)
- Beachhead strategy: [Lenny's Newsletter — Geoffrey Moore](https://www.lennysnewsletter.com/p/geoffrey-moore-on-finding-your-beachhead) · [Beachhead market pattern](https://commons-os.github.io/patterns/beachhead-market/)
- Naming conflicts: [Zabuni (Tanzania)](https://www.open-contracting.org/2021/08/09/tanzania-zabuni-app-shaking-up-procurement-landscape/)
- Planning research: see `02-direction-and-validation.md` §1.
