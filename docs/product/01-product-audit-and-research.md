# Remindly — Product Audit & Research Review

*Phase 1 of the product overhaul. Engineering work comes later; this document decides **what** to change and **why**.*

Status: draft for review · December 2026

---

## 0. TL;DR

Remindly's core idea is strong and well-supported by research: people stash time-sensitive information as screenshots, links and PDFs, then forget to act on it. Turning that pile into dated, actionable reminders is a real job.

The product doesn't deliver that idea clearly yet. The five biggest problems:

1. **No clear user or job.** Onboarding talks about jobs and scholarships. The AI supports 16 categories (bills, travel, health, exams…). The paywall sells "AI memory." Users can't tell what Remindly is *for*.
2. **Users pay a lot before they get anything.** New users go through a 4-page carousel, a notification permission prompt, and a mandatory account wall, all before their first capture. A logged-out user who shares into Remindly gets a "User not logged in" failure notification.
3. **The AI has no "check my work" step.** Extracted titles and dates become reminders silently. Wrong dates are the worst error a reminder app can make, and the app gives users no moment to confirm or correct them.
4. **Reminders are hard to act on.** Notifications only offer "View Details" (no Done or Snooze). "Mark as Done" sits in an overflow menu and pops a "Success" dialog. Items are **silently deleted** 14 days after their deadline.
5. **Polish and trust leaks.** Production users can open a "Raw Backend Payload" debug sheet by tapping a deadline. "Take a Photo" opens the gallery, not the camera. Word files are accepted, then processed as PDFs. Copy reads "1 things," "Good night, User." Pro marketing promises features (Google Calendar sync) that the changelog says were removed.

The recommended direction, explained in §4: **position Remindly as "the app that turns screenshots and links into deadlines you won't miss."** Let users capture before they sign up, add a confirm step after AI extraction, and make the reminder notification the main interface.

---

## 1. What I reviewed

- All feature modules (`module-features/*`), navigation (`app/.../nav/RemidlyNavigation.kt`), `MainActivity`, `ShareActivity`, notification and reminder code, the data model, and `endpoints.md`.
- The Maestro screenshots in `screenshots/maestro/2026-12-09_035135` (Home, Inbox, Calendar, Details, Profile, Paywall, Capture).
- Onboarding flows: `OnboardingScreen.kt`, `FeatureWalkthroughOverlay.kt`, `PermissionsSetupScreen.kt`, `SignIn/SignUpScreen.kt`.

The research covers peer-reviewed HCI and psychology papers, papers from industry labs (Microsoft Research, Google, Telefónica), official platform guidance, and industry benchmark reports. Every source is cited in §5, and claims that come from vendor or secondary sources are labelled as such.

---

## 2. Current first-run journey (as built)

```
Install → Onboarding carousel (4 pages)
          1. "Stop Losing What Matters" (jobs, flyers, scholarships)
          2. "Share From Any App"
          3. "Automated in the Background … syncs with your calendar"
          4. Notification toggles → system POST_NOTIFICATIONS prompt
        → Sign In wall (Google / email). No guest mode.
          └─ Sign Up → feature walkthrough overlay (4 more cards)
          └─ Sign In → walkthrough skipped
        → Home (empty, nothing captured yet)
        → On some launches: Pro promo dialog
```

That's **about 8–10 screens and 2 system dialogs before any value**, and the user still hasn't captured anything. The walkthrough then explains the + button and share sheet *again*, as text, after the carousel already did.

---

## 3. Findings

Severity: **P0** = blocks the core value or damages trust · **P1** = significant friction or confusion · **P2** = polish.

### 3.1 Positioning & product clarity

| # | Finding | Evidence | Sev |
|---|---|---|---|
| C1 | **Target user and job are unclear.** Onboarding page 1 names "job posts, flyers, scholarships." The backend extracts 16 categories (`JOB, EVENT, SCHOLARSHIP, MEETING, EXAM, ASSIGNMENT, BILL, PAYMENT, APPOINTMENT, SUBSCRIPTION, TRAVEL, HEALTH, SHOPPING, DOCUMENT, PERSONAL, OTHER`). The paywall says "Unleash your AI memory." The sign-in screen says "AI understands your content." | `OnboardingScreen.kt:53`, `endpoints.md:164`, paywall screenshot | P0 |
| C2 | **The promise is "AI" instead of an outcome.** Copy leads with the mechanism ("Smart Gemini AI Extraction," "AI SUMMARY," "Analyzed" badges) rather than the result ("You won't miss the deadline"). | Walkthrough, Home cards | P1 |
| C3 | **Pro sells features that may not exist.** Pro dialogs and the paywall promise "Google Calendar Auto-Sync" and "Gemini AI & Assistant Voice Actions." The CHANGELOG (2.0.0) says the Google Calendar integration was "completely removed." Onboarding page 3 also promises calendar sync to *every* user. | `RemidlyNavigation.kt` ProPerks, `CHANGELOG.md` | P0 (trust/compliance) |
| C4 | **The free tier hides the most valuable output.** Free users get no AI summary (`summary` is always null on free) and only 10 extractions a month. They can't experience the "wow" before deciding to pay. | `endpoints.md:164`, `CapturingUseCase.kt:80` | P1 |

### 3.2 First-run cost & onboarding

| # | Finding | Evidence | Sev |
|---|---|---|---|
| O1 | **Mandatory account before first capture.** `AppUiState` has no guest state: once onboarding is seen, the user is `Unauthenticated` until they sign in. | `AppViewModel.kt` | P0 |
| O2 | **Sharing while logged out fails.** `ShareActivity` toasts "Analyzing in background…", then `CapturingUseCase` returns `Error("User not logged in")`. The share sheet is the main entry point, so first-time users who try it first lose their content. | `ShareActivity.kt`, `CapturingUseCase.kt:48` | P0 |
| O3 | **Notification permission is requested with no context.** It's asked on carousel page 4, before the user has created anything worth being reminded about. Android's own guidance is to ask in context. | `OnboardingScreen.kt:110-120` | P1 |
| O4 | **Explanation instead of doing.** The carousel (4 pages) and walkthrough (4 cards) are passive text. There's no sample capture or "try it now" step. | `FeatureWalkthroughOverlay.kt` | P1 |
| O5 | **Inconsistent walkthrough.** Sign-up shows the walkthrough. Sign-in suppresses it, even on a new device or after reinstalling. | `RemidlyNavigation.kt` signIn/signUp | P2 |
| O6 | **Dead code.** `PermissionsSetupScreen` ("Google Calendar Sync" card) is never used. | grep | P2 |
| O7 | **Empty Home on day 1.** There's no seeded example and no "Share your first screenshot" call to action that teaches the share-sheet habit. | Home | P1 |

### 3.3 Capture & AI trust

| # | Finding | Evidence | Sev |
|---|---|---|---|
| A1 | **No confirm/correct step after extraction.** Results go straight to saved items and scheduled reminders. A wrong date (wrong year, US vs. EU format, event date vs. deadline) silently produces wrong alarms. | `CapturingUseCase.kt` | P0 |
| A2 | **Rejection of past dates loses the content.** `CaptureResult.Overdue` drops the item ("not saved because it is in the past"). If the AI misread the year, the user loses the capture and can't fix it. | `CaptureWorker.kt` | P1 |
| A3 | **Items with no date land nowhere useful.** Undated captures have no reminder and no "pick a date" prompt. | `CapturingUseCase.kt:118-140` | P1 |
| A4 | **"Take a Photo" opens the gallery** (`PickVisualMedia`), not the camera. | `CaptureOptionsBottomSheet.kt:121` | P1 |
| A5 | **Word/TXT files are accepted, then treated as PDF.** Anything that isn't an image is wrapped as `ShareContent.Pdf`. | `CaptureOptionsBottomSheet.kt:115`, `RemidlyNavigation.kt` | P1 |
| A6 | **Errors are vague.** "Capture Failed" + raw message, "Capture Exists," "Capture Overdue." None of them offers a next action. | `CaptureWorker.kt` | P2 |
| A7 | **No confidence signal.** The backend returns `confidenceScore`, but the UI never uses it to ask for review on low-confidence extractions. | `endpoints.md:214` | P1 |

### 3.4 Reminders & notifications (the actual product surface)

| # | Finding | Evidence | Sev |
|---|---|---|---|
| R1 | **Notifications aren't actionable.** The only action is "View Details." There's no *Done*, *Snooze*, or *Remind me tomorrow*. | `NotificationHelper.kt:86` | P0 |
| R2 | **Fixed reminder schedule.** Every item gets "7 days, 2 days, morning of" regardless of type. A bill, a flight, and a scholarship need different lead times. | `ReminderScheduler.kt`, Profile | P1 |
| R3 | **Confusing settings.** Profile shows both "Deadline Alerts: 7 days, 2 days, morning of" and "Deadline Lead Time: 1 hour before," plus both "Notification Time" and "Morning Briefing at 08:00." | Profile screenshot | P1 |
| R4 | **Briefing filler.** When nothing is due, the briefing still fires a random "engagement" message ("A clear day ahead! Explore new goals…"). Low-value notifications train users to ignore or disable all of them. | `ReminderReceiver.kt:92-97` | P1 |
| R5 | **Silent deletion.** Items are purged 14 days after their deadline or event date, with no archive or warning. That's a trust risk for a "memory" product. | `LocalRepositoryImpl.kt:184` | P0 |
| R6 | **"Mark as Done" is buried** in the ⋯ menu and confirmed with a modal "Success" dialog. There's no swipe-to-complete and no undo snackbar. | `ItemDetailsScreen.kt:265, 350` | P1 |

### 3.5 Navigation & information architecture

| # | Finding | Evidence | Sev |
|---|---|---|---|
| N1 | **Three overlapping views of the same items.** Home (week strip + Today + Last Analyzed + Upcoming), Calendar (week strip + This Week + Later), and Inbox (by category). Home and Calendar share the same week strip. | Screenshots | P1 |
| N2 | **The Inbox is organized by AI category, not by what to do.** Users think "what's next / what's overdue / what needs my input," not "Scholarships." | Inbox screenshot | P1 |
| N3 | **Too much red urgency.** "8 days left" and "18 days left" use the same red pill as "Today." When everything looks urgent, nothing does. | Calendar screenshot | P2 |
| N4 | **Profile is a dumping ground.** Plan, notification settings, widgets, and account are all in one long scroll, and the FAB covers settings. | Profile screenshot | P2 |
| N5 | **Inconsistent edit navigation.** `EditItemScreen` navigates to tabs with plain `navigate()`, which grows the back stack. | `RemidlyNavigation.kt` edit route | P2 |

### 3.6 Monetization UX

| # | Finding | Sev |
|---|---|---|
| M1 | **Interruptive promo** on app launch (`shouldShowProAd`) before the user has gained any value. The upsell is better tied to moments of need, like hitting the quota or a capture with no summary. | P1 |
| M2 | **The paywall shows "Loading Play Store pricing…"** with no fallback. The CTA is visible before the price is. | P1 |
| M3 | **"Switch to Free (Test)"** appears in the subscription dialog for Pro users in production builds. | P1 |
| M4 | **Pro celebration:** a 4.5 s confetti overlay plus a perks dialog listing questionable features (see C3). | P2 |

### 3.7 Polish & trust leaks

| # | Finding | Evidence | Sev |
|---|---|---|---|
| P1 | **Debug sheet ships to users.** Tapping the deadline on an item opens "Raw Backend Payload" (raw JSON, system IDs, copy-to-clipboard). | `ItemDetailsScreen.kt:425, 438, 1650+` | P0 |
| P2 | Grammar: "You have 1 things needing attention today." | `HomeScreen.kt:1137` | P2 |
| P3 | "Good night, User" — "Good night" is a farewell, and the fallback name is "User." | `HomeScreen.kt:1119`, screenshot | P2 |
| P4 | Hard-coded colors (`Color(0xFF2D6A4F)`, `Color.White`, `Color.Black`) are used throughout, so dark mode and Material You are likely broken. | many files | P2 |
| P5 | Copy is hard-coded in Kotlin. There are no string resources, so localization isn't possible. | many files | P2 |

---

## 4. Research review — what the evidence says

### 4.1 People really do lose "information scraps"; the job is real

- **Bernstein, Van Kleek, Karger & schraefel (2008), *Information Scraps*, ACM TOIS.** Short, self-contained personal notes routinely escape conventional PIM tools, so people improvise their own storage. The paper describes a lifecycle: capture → transfer → reference → disposal. **Implication:** Remindly's real competitors are the camera roll, open tabs, and "note to self" chats. Capture must be faster than taking a screenshot, and the app has to support the whole lifecycle, *including retrieval and disposal*. Silent purging (R5) breaks that lifecycle.
- **Brewer et al. (2017), *How to Remember What to Remember: Exploring Possibilities for Digital Reminder Systems*, PACM IMWUT (Microsoft Research).** Reminder systems mostly trigger on time and place, and they fail when the action depends on information the person also has to remember. **Implication:** this is exactly Remindly's edge. The reminder should *carry the context*: the source screenshot or link, what to do, and the requirements. A reminder that just says "Senior Product Designer" isn't enough.
- **Binghamton University (press release on photo/screenshot memory).** Screenshotting can reduce what people remember about the content ("digital amnesia"), unless they review it later on purpose. This is a news release, not a peer-reviewed paper. **Implication:** capture without a later review step doesn't help. The morning briefing and a weekly review are where the value lands.

### 4.2 Reminders in the wild — Microsoft Cortana logs

- **Graus, Bennett, White & Horvitz (2016), *Analyzing and Predicting Task Reminders*, UMAP (Best Student Paper; Microsoft Research).** This was a large-scale analysis of 6 months of Cortana reminders. Reminder types cluster into a small taxonomy, each with distinct timing patterns, and **when to notify is predictable from the creation time plus the text.**
  - **Implication (R2):** replace the fixed 7d/2d/morning schedule with **per-type defaults**. Examples: bills → 3 days + morning of; travel → 1 day + 3 hours before; job/scholarship → 7d + 2d + morning of; events → the evening before + 1 hour before. Let users adjust per item.
  - **Implication (C1):** a small taxonomy is fine for scheduling, but marketing to 16 categories is not positioning. Pick a beachhead.

### 4.3 Notifications: fewer, better-timed, actionable

- **Pielot, Church & de Oliveira (2014), *An In-Situ Study of Mobile Phone Notifications*, MobileHCI (Telefónica Research).** Participants got about 63 notifications a day and usually looked at them within minutes. Later work cites this study linking higher notification volume to more stress. **Implication:** Remindly competes for attention in a crowded tray. Every notification has to earn its place, so cut the filler briefings (R4).
- **Mehrotra et al. (2016), *My Phone and Me: Understanding People's Receptivity to Mobile Notifications*, CHI.** Even notifications with useful content cause disruption when they arrive at a bad moment. Content, sender, and context all affect receptivity. **Implication:** let users pick their briefing time (already supported), avoid firing deadline reminders at night, and make every notification something they can resolve inside the notification itself (R1).
- **Fitz et al. (2019), *Batching Smartphone Notifications Can Improve Well-Being*, Computers in Human Behavior (randomized field experiment, N=237).** Delivering notifications in 3 batches a day made people more attentive and productive, put them in a better mood, and gave them more sense of control. Hourly batching helped little. **Implication:** the **Morning Briefing is the right primary channel.** Fold non-urgent "7 days before" nudges into the daily digest, and reserve standalone alerts for day-of and time-critical items.
- **Auda et al. (CHI EA 2018) and Sarrafzadeh et al. (2019, WSDM; Microsoft Research), *Characterizing and Predicting Email Deferral Behaviour*.** Deferral ("snooze") is a normal, frequent triage behavior: 16% of daily active users deferred email, especially items that required action. **Implication:** **Snooze is a must-have notification action** (R1), along with Done.

### 4.4 Permissions & first-run

- **Android Developers, *Notification runtime permission* (official guidance).** On Android 13+, fresh installs start with notifications **off**. Google recommends asking *in context* (for example, after the user taps something that implies they want alerts) and explaining why.
- **Elbitar et al. (2021), *Explanation Beats Context*, USENIX Security.** Asking in context *always* raised grant rates, and a short rationale raised them further. Decisions vary by person, so no single strategy fits everyone.
- **Bonné et al. (2017), SOUPS (Google co-authored).** Users grant permissions mainly when they **expect the app to need them** at that moment.
- **Implication (O3):** ask for notification permission **right after the first successful capture**, with copy like: *"Want a heads-up 2 days before 'Senior Product Designer' closes on Dec 17?"* At that moment the user can see why the app needs it, so the expectation lines up.

### 4.5 Deferred sign-up

- **Evidence quality: medium-low.** I found no peer-reviewed controlled study. Baymard Institute (UX research firm) recommends moving account creation to *after* value in e-commerce checkout. Appcues and Auth0 (vendors) describe "lazy registration" and cite Duolingo, which lets users finish a full lesson before sign-up. Vendor claims such as "86% abandon at a login wall" are unsourced, so **I don't rely on them.**
- **Implication (O1/O2):** the principle is well-established even without a clean number. Firebase **Anonymous Auth** lets Remindly create a real UID immediately, so captures, quota, and reminders work. The anonymous account is then *linked* to Google/email later, when the user wants backup, sync, or Pro. This should be measured with an A/B test (§6), not assumed.

### 4.6 Human-AI interaction — the AI must be checkable

- **Amershi et al. (2019), *Guidelines for Human-AI Interaction*, CHI (Microsoft; 18 guidelines, validated with 49 practitioners on 20 products).** The guidelines most relevant to Remindly:
  - **G1/G2: Make clear what the system can do, and how well.** → Tell users which kinds of content work best. Don't over-promise "Capture Anything."
  - **G9: Support efficient correction.** → Use a one-screen *review card* after extraction, with editable title and date chips (A1).
  - **G10: Scope services when in doubt.** → When `confidenceScore` is low or no date was found, *ask* instead of guessing (A3, A7).
  - **G11: Make clear why the system did what it did.** → Show "Deadline found: 'Applications close 17 Dec'" with the source snippet highlighted.
  - **G15/G17: Encourage feedback and give global controls.** → Corrections feed back into the model, and users get per-category reminder preferences.
- **Google PAIR, *People + AI Guidebook*.** The *Mental Models*, *Explainability + Trust*, and *Errors + Graceful Failure* chapters argue that users should **calibrate** their trust rather than trust the AI blindly, and that errors are a chance to teach the system's limits. **Implication:** the "Analyzed" badge plus a silent save teaches *blind* trust. A visible quick-confirm teaches *calibrated* trust.

### 4.7 From reminder to action

- **Gollwitzer & Sheeran (2006), *Implementation Intentions and Goal Achievement: A Meta-analysis*, Advances in Experimental Social Psychology.** Across 94 tests, "if-then" plans had a medium-to-large effect on goal attainment (d ≈ 0.65) compared with goal intentions alone. **Implication:** the existing "Actionable Steps" checklist is a genuine differentiator. Make it prominent, interactive (steps can be checked off and given their own sub-dates), and part of the reminder ("2 days left · next step: Prepare case study"). Right now it's Pro-gated and read-only. Consider giving free users the steps.
- **Clinical prospective-memory RCTs (e.g., J Am Geriatr Soc 2022; AppReminders pilot, 2024).** Reminders measurably improve task completion, but **usage drives the benefit, and people need help adopting the tool.** **Implication:** onboarding should build the share-to-Remindly habit by doing, not reading.

### 4.8 Retention context

- Secondary summaries of AppsFlyer/Adjust/UXCam benchmarks put the cross-category average around **~25% D1 → ~5–7% D30**. Productivity apps are among the better-retaining categories (estimates vary widely, roughly 7–18% D30). These are directional only, since the figures conflict across sources.
- **Airship benchmarks:** Android opt-in fell after Android 13 made notifications opt-in, though Airship's 2023 report found no large drop. **For Remindly, notification opt-in is the retention metric.** A reminder app with notifications off is a list app.

---

## 5. Sources

Peer-reviewed / industry-lab research
1. Graus, Bennett, White, Horvitz. *Analyzing and Predicting Task Reminders.* UMAP 2016. [Microsoft Research](https://www.microsoft.com/en-us/research/publication/analyzing-predicting-task-reminders/) · [PDF](https://www.erichorvitz.com/Cortana-reminders_UM_2016.pdf)
2. Amershi et al. *Guidelines for Human-AI Interaction.* CHI 2019. [Microsoft Research](https://www.microsoft.com/en-us/research/publication/guidelines-for-human-ai-interaction/) · [PDF](https://research.microsoft.com/%7Ehorvitz/Guidelines_Human_AI_Interaction.pdf)
3. Brewer et al. *How to Remember What to Remember: Exploring Possibilities for Digital Reminder Systems.* PACM IMWUT 1(3), 2017. [Microsoft Research](https://www.microsoft.com/en-us/research/publication/remember-remember-exploring-possibilities-digital-reminder-systems/) · [PDF](https://www.microsoft.com/en-us/research/wp-content/uploads/2017/07/memory_imwut2017.pdf)
4. Pielot, Church, de Oliveira. *An In-Situ Study of Mobile Phone Notifications.* MobileHCI 2014. [PDF](https://ic.unicamp.br/~oliveira/doc/MHCI2014_An-in-situ-study-of-mobile-phone-notifications.pdf)
5. Mehrotra, Pejovic, Vermeulen, Hendley, Musolesi. *My Phone and Me: Understanding People's Receptivity to Mobile Notifications.* CHI 2016. [PDF](https://discovery.ucl.ac.uk/1502364/1/CHI16.pdf)
6. Fitz et al. *Batching Smartphone Notifications Can Improve Well-Being.* Computers in Human Behavior 101, 2019. [PDF](https://static1.squarespace.com/static/57a40c19414fb54f51f8095f/t/614a55faa7b89e25f4e48ad1/1632261627146/2019+Fitz+Batching.pdf)
7. Sarrafzadeh et al. *Characterizing and Predicting Email Deferral Behaviour.* WSDM 2019. [Microsoft Research](https://www.microsoft.com/en-us/research/publication/characterizing-and-predicting-email-deferral-behaviour/)
8. Bernstein, Van Kleek, Karger, schraefel. *Information Scraps.* ACM TOIS 26(4), 2008. [PDF](https://people.csail.mit.edu/msbernst/papers/TOIS-final-with-refs.pdf)
9. Gollwitzer & Sheeran. *Implementation Intentions and Goal Achievement: A Meta-analysis.* Adv. Exp. Soc. Psych. 38, 2006. [PDF](https://kops.uni-konstanz.de/server/api/core/bitstreams/eb48c8cf-7855-478e-90ec-1ea6d44f8252/content)
10. Bonné et al. *Exploring Decision Making with Android's Runtime Permission Dialogs Using In-Context Surveys.* SOUPS 2017. [USENIX](https://www.usenix.org/conference/soups2017/technical-sessions/presentation/bonne)
11. Elbitar et al. *Explanation Beats Context: The Effect of Timing & Rationales on Users' Runtime Permission Decisions.* USENIX Security 2021. [USENIX](https://www.usenix.org/conference/usenixsecurity21/presentation/elbitar)
12. *Using smartphone technology to improve prospective memory functioning: an RCT.* J Am Geriatr Soc 2022. [PubMed](https://pubmed.ncbi.nlm.nih.gov/34786698/) · *AppReminders pilot RCT* (2024) [PMC](https://www.ncbi.nlm.nih.gov/pmc/articles/PMC11166046/)

Platform guidance & industry
13. Google PAIR. *People + AI Guidebook.* [pair.withgoogle.com](https://pair.withgoogle.com/guidebook-v2/chapters)
14. Android Developers. *Notification runtime permission.* [developer.android.com](https://developer.android.com/develop/ui/views/notifications/notification-permission)
15. Airship. *Mobile App Push Notification Benchmarks* (2023, 2025, 2026). [airship.com](https://www.airship.com/resources/mobile-app-push-notification-benchmarks-2026/)
16. Baymard Institute. *Delayed account creation.* [baymard.com](https://baymard.com/blog/delayed-account-creation) · Appcues, *Gradual engagement* (vendor) [appcues.com](https://www.appcues.com/blog/gradual-engagement-mobile-app-first-screen)
17. Retention benchmarks (secondary, directional only): [UXCam](https://uxcam.com/blog/mobile-app-retention-benchmarks/) · [AppsFlyer 2025](https://appsflyer.com/?p=453529)
18. Binghamton University, *Digital amnesia* (press release). [binghamton.edu](https://www.binghamton.edu/news/story/6397/digital-amnesia-taking-screenshots-makes-you-more-likely-to-forget-information)

---

## 6. Recommended product direction

### 6.1 Positioning (decide first — everything else follows)

> **Remindly turns the screenshots, links and PDFs you save "for later" into deadlines you actually meet.**

- **Beachhead user:** students and early-career people chasing **opportunities with deadlines**: jobs, internships, scholarships, applications, events. This matches the current onboarding, demo data, and the "Actionable Steps" feature, and it's the audience where a missed deadline hurts most.
- **Keep the other categories working** (bills, travel, appointments) without marketing them. They're secondary jobs for the same user.
- **Lead with the outcome in copy.** "AI" is how it works, not why anyone should care.

### 6.2 New first-run flow (target: first capture in under 60 seconds)

```
Install
 → 1 welcome screen: value prop + "Try it with an example" / "Share something now"
 → Instant anonymous session (Firebase Anonymous Auth): no account wall
 → Guided first capture (paste a link, pick a screenshot, or use a built-in sample)
 → Review card: "We found: Senior Product Designer · Deadline Dec 17 · 3 steps" [Looks right] [Edit]
 → In-context permission ask: "Get a heads-up 2 days before Dec 17?" → system prompt
 → Home, with the first item in it + a one-time tip: "Next time, tap Share → Remindly from any app"
 → Account prompt later, when it's useful: before the 3rd capture, on backup/sync, or on upgrade
```

The carousel and the separate walkthrough go away. Teaching happens through one real capture, plus contextual tips the first time each surface appears.

### 6.3 Prioritized roadmap

**Now: trust & first-run (P0)**
1. Remove the debug payload sheet from release builds (P1-polish) and the "Switch to Free (Test)" button (M3).
2. Align Pro and onboarding copy with what actually ships. Remove the Calendar and voice claims unless they work (C3).
3. Stop silent deletion: auto-archive to a "Done & past" view instead of purging, or warn first and let users opt out (R5).
4. Guest mode via anonymous auth, including share-sheet captures while logged out (O1, O2).
5. Post-extraction review card with editable date and title. Ask when no date is found or confidence is low. Keep "past date" captures as editable drafts instead of dropping them (A1, A2, A3, A7).
6. Notification actions: **Done**, **Snooze** (1h / tomorrow morning / pick), **Open** (R1).

**Next: core loop quality (P1)**
7. Ask for notification permission in context after the first capture, and remove it from onboarding (O3).
8. Per-category reminder schedules, adjustable per item. Fold far-out nudges into the Morning Briefing. Drop filler briefings, so no notification is sent when nothing is due (R2, R4).
9. Simplify settings: one "Daily briefing" time, and one "Reminder style" (Light / Standard / Persistent) (R3).
10. Restructure the IA (N1, N2):
    - **Today**: overdue, today, needs-review, and this week.
    - **All captures**: search, filter by category or status, swipe to complete.
    - **Calendar**: month view only.
    - **Settings** (behind an avatar button, not a tab).
11. Swipe to complete with an undo snackbar. Remove the "Success" dialog (R6).
12. Fix capture mislabels: real camera capture, and Word/TXT handling (A4, A5).
13. Move the upsell to moments of need: hitting the quota, viewing a summary-locked item, adding a widget. Remove the launch promo (M1). Paywall price fallback (M2).
14. Free tier: show the steps checklist and a short summary on the first N captures, so users experience the value before the paywall (C4).

**Later: polish (P2)**
15. Urgency color scale (neutral > 7d, amber ≤ 3d, red ≤ 1d / overdue) (N3).
16. Copy fixes: pluralization, greeting, "User" fallback (P2, P3). Move strings to resources for localization (P5). Theme tokens and dark mode (P4).
17. Weekly review notification ("3 deadlines next week, 2 captures need a date").

### 6.4 How we'll know it worked

Instrument these with Firebase Analytics, which is already integrated:

| Metric | Why |
|---|---|
| **Time to first capture** (install → first saved item) | Measures first-run cost; target < 60 s median |
| **Activation**: % of installs with ≥1 confirmed capture in D0 | Core value moment |
| **Share-sheet adoption**: % of captures via share vs. FAB | Measures whether the habit formed |
| **Notification opt-in rate** | A reminder app without notifications is just a list |
| **Extraction correction rate** (edits on the review card) | AI quality and trust calibration |
| **Reminder action rate** (Done / Snooze / Open vs. dismissed) | Notification usefulness |
| **D1 / D7 / D30 retention** | Overall outcome |
| **Free → Pro conversion and trigger** | Validates moment-of-need upselling |

Run **guest mode vs. sign-up wall** and **in-context vs. onboarding permission** as A/B tests (Firebase Remote Config), since the public evidence for both is directional, not definitive.

---

## 7. Open questions for you

1. **Beachhead:** do you agree with "opportunity deadlines" (jobs, scholarships, applications, events) for students and early-career people, or is there a different core user you have in mind?
2. **Google Calendar sync:** is it shipped, planned, or dropped? This determines what the paywall and onboarding are allowed to say.
3. **Guest mode and quota:** are you OK with anonymous users consuming AI extractions? The backend would need to accept anonymous Firebase tokens and enforce per-UID quota, which it already does by UID.
4. **Free tier generosity:** can we afford summaries and steps for free users' first few captures?
