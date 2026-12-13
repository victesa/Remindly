# Validation kit — two weeks, no app needed

Goal: check assumptions A1–A4 in `03-tender-direction.md` with real tender bidders before writing new code.

Method: **do the product's job by hand** (a "concierge" test). People send real tenders, and you send back a checklist and prep plan, using the current Remindly extraction plus manual cleanup. Watch what they do, not what they say.

---

## 1. WhatsApp / Facebook group post

Post in 2–3 tender groups (search Facebook for "Kenya tenders", "AGPO tenders", and ask business contacts which WhatsApp groups they're in). Read each group's rules first, and ask the admin if promotional posts aren't allowed.

**English**
> 👋 Bidding on tenders this month?
>
> Send me any tender (PDF, newspaper photo or link) and I'll send you back **for free** within a few hours:
> ✅ Every date: clarification, site visit, closing date & time
> ✅ A checklist of every mandatory document
> ✅ A day-by-day prep plan so nothing is left to the last day
>
> I'm building a tool for Kenyan bidders and testing it with real tenders. DM me or send to 07XX XXX XXX.

**Kiswahili**
> 👋 Unaomba tenda mwezi huu?
>
> Nitumie tenda yoyote (PDF, picha ya gazeti au link), nikurudishie **bure** ndani ya masaa machache:
> ✅ Tarehe zote: maswali, site visit, siku na saa ya kufunga
> ✅ Orodha ya stakabadhi zote zinazohitajika
> ✅ Mpango wa kujiandaa siku kwa siku, usibaki na kazi ya dakika za mwisho
>
> Ninatengeneza app ya kusaidia wanaoomba tenda Kenya na ninaijaribu na tenda halisi. Nitumie DM au 07XX XXX XXX.

*Get a native speaker to check the Kiswahili before posting.*

## 2. Walk-in / cold message opener (Westlands and other business areas)

> "Hi, I'm Victor, a developer building a tool for businesses that bid on tenders. I'm not selling anything today. Could I ask you 10 minutes of questions about how you handle tenders? If it's useful, I'll prepare a free checklist and prep plan for any tender you're working on now."

Ask to speak to **whoever actually prepares the bids**, not reception or the general manager.

## 3. Interview script (about 15 minutes)

Rules (from *The Mom Test*): ask about **past behaviour**, not opinions about the future. Don't pitch the app until the end. Write down exact quotes.

**Their situation**
1. How often do you bid on tenders? How many did you submit in the last 3 months?
2. Where do you find them? (TenderSoko, newspapers, tenders.go.ke, AGPO, contacts…)
3. Who prepares the bids? Do you use a consultant?
3b. Where do you do the bid work: on your phone, on a laptop or desktop, or at a cyber café? What phone do you use (Android or iPhone)?

**The last bid** (the most important part; get the details)
4. Tell me about the last tender you submitted. Walk me through it, from finding it to submitting.
5. How did you keep track of the dates and documents? *Can you show me?* (notebook, Excel, WhatsApp, memory)
6. What was the most stressful or last-minute part?

**Failures** (tests A1 and A3)
7. In the last 12 months, did you ever miss a tender you wanted to bid on? What happened?
8. Have you ever been disqualified or nearly missed a deadline because of a document, like an expired tax compliance certificate, a missing site visit form or a bid security? What did it cost you?
9. Which documents do you renew, and how do you remember when they expire?

**Money** (tests A4)
10. Do you pay for anything to help with tenders today: alert apps, consultants, cyber cafés, staff time? How much?
11. Roughly what is one tender win worth to your business?

**Closing** (only now mention the idea)
12. *Show the concept in one line:* "Share any tender to an app, and it gives you every date, a document checklist checked against your own certificates and their expiry dates, and a prep plan with reminders."
13. "If this existed today at KES [1,000 or 1,500 — alternate between interviews] a month, would you sign up now? I can take the first month by M-Pesa and give you early access." **Note the exact answer.**
14. "Who else do you know who bids on tenders?" (Referrals are a strong signal and give you more interviews.)

## 4. Delivering the free checklist (concierge)

When someone sends a tender:
1. Run it through the current Remindly extraction and fix anything wrong by hand.
2. Send back, within hours, in this format:

> **[Tender no.] — [Title] — [Buyer]**
> Reserved: [Open / AGPO Youth / Women / PWD]
> 📅 Clarification deadline: …
> 📅 Site visit / pre-bid: …
> ⏰ **Closes: [date] at [time]**
>
> **Mandatory documents**
> ☐ Certificate of incorporation / registration
> ☐ KRA tax compliance certificate (valid at closing date)
> ☐ CR12 (company officials)
> ☐ AGPO certificate (if reserved)
> ☐ Business permit
> ☐ Tender-securing declaration / bid security
> ☐ Confidential business questionnaire
> ☐ … *(as listed in this tender; requirements vary)*
>
> **Prep plan**
> Today: check the tax compliance certificate's expiry date; renew if needed
> [Date]: attend the site visit (bring the company stamp)
> [Date]: fill and sign the forms; make copies
> [Date − 1]: final check, then seal and submit before [time]

3. **Follow up 2 days before closing:** "How's the prep going? Anything still missing?" Record the reply. Did they find the follow-up useful? Did they submit?
4. **After closing:** "Did you submit? Would you want this for your next tender?"

## 5. Tracking sheet

Keep one row per contact (Google Sheet):

| Date | Name / business | Segment (consultant / AGPO / SME / large) | Device for bid work (phone / laptop / café) + phone OS | Source (group, walk-in, referral) | Tenders sent | Tracking method today | Missed or disqualified in last 12 months? (Y/N + quote) | Doc-expiry pain? (Y/N + quote) | Pays for tender help today? (what, KES) | Price shown | Response to price (pre-paid / committed / maybe / no) | Referrals given | Notes |
|---|---|---|---|---|---|---|---|---|---|---|---|---|---|

## 6. Decision at the end of week 2

| Signal | Continue | Stop / rethink |
|---|---|---|
| Contacts who sent ≥2 real tenders | ≥ 10 | < 5 |
| Interviewees with a real miss, disqualification or document panic in the last 12 months | ≥ 50% | < 25% |
| Pre-paid or firmly committed at the test price | ≥ 3 | 0 |

- **Continue:** build v1 (`03-tender-direction.md` §4). The interview quotes become the store listing and onboarding copy.
- **Mixed results** (e.g. lots of tenders sent, nobody pays): look at which segment did respond. Consultants only? Then narrow to consultants. If the pain is finding tenders rather than preparing them, we're competing with the alert apps, so rethink.
- **Stop:** fewer than 5 engaged bidders after real effort (3+ groups posted, 15+ walk-ins). Don't build. Revisit grants/NGOs or another segment with the same test.

## 7. Before you start (checklist)

- [ ] A WhatsApp Business number for the test
- [ ] Google Sheet from §5
- [ ] 2–3 real tenders from tenders.go.ke to practise the checklist format
- [ ] Kiswahili post checked by a native speaker
- [ ] Price to show: alternate KES 1,000 / KES 1,500
- [ ] M-Pesa till or Pochi la Biashara ready to accept pre-payments (refund anyone if v1 isn't built)
