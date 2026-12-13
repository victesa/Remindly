# Remindly — Direction, Target & Stop/Continue Rules

*Follows `01-product-audit-and-research.md`. December 2026.*

> **Superseded:** the target user (students/graduates), positioning, scope and stop rules in this document are replaced by `03-tender-direction.md` and `04-validation-kit.md`. §1 (the planning and follow-through research) still applies.

## 1. The core problem, restated

The founder's own experience is the strongest signal so far:

> "You can send the job… it notifies you, but you don't have enough time to work on it."

Remembering the deadline isn't what goes wrong. What goes wrong is that **the work never gets scheduled**, so the reminder lands when it's already too late to do it properly. General AI assistants (ChatGPT Scheduled Tasks, Pixel Screenshots) can already set the reminder. None of them **plan and track the work** that leads up to a deadline.

### Evidence

| Finding | Source | What it means for Remindly |
|---|---|---|
| People badly underestimate how long tasks take. In one study, students predicted 34 days to finish a thesis, and it actually took 56; only ~30% finished on time. | Buehler, Griffin & Ross 1994, *JPSP* | Reminding someone "2 days before" is too late for real work. Work has to start weeks ahead. |
| Asking people to write down a **date and time** for an action raised follow-through by 4.2 percentage points (33% → 37%). Writing down **just a date** had no significant effect. | Milkman et al. 2011, *PNAS* (field experiment, 3,272 employees) | Committing to a specific time slot for the work is what changes behavior. A deadline reminder alone doesn't. |
| "If-then" plans have a medium-to-large effect on reaching goals (d ≈ 0.65 across 94 tests). | Gollwitzer & Sheeran 2006 | Turn each requirement into a step with a time attached. |
| Making a specific plan for an unfinished goal stops it nagging at you, even before you act on it. | Masicampo & Baumeister 2011, *JPSP* | Capture plus a plan gives relief right away, which is a reason to come back. |
| Self-set deadlines reduce procrastination but work less well than external ones. *(The replication is mixed.)* | Ariely & Wertenbroch 2002, *Psych Science*; NBER w19874 | Intermediate milestones can help. Treat this as weak evidence. |
| Application trackers (Huntr, Teal, Simplify) get dropped because users have to update every status by hand. Complaints also cite price and billing. | Secondary comparison blogs (see sources) — weak evidence | Keeping the tracker up to date has to take ~zero effort. |
| No mobile tool was found that turns opportunity posters or links (WhatsApp, Instagram, Telegram) into a tracked pipeline. Aggregators exist (OpportunityLab, CareerFlora), and so do spreadsheets and GitHub lists. | One extended web search — weak evidence of a gap | There may be an opening for mobile-first, share-to-capture, multi-type tracking (scholarships, internships, jobs). |

**Reddit:** Reddit blocks the research tools available here, so no threads were read directly. If you paste threads in, they can be added to this analysis.

## 2. The repositioned product

> **Remindly turns opportunities you find (jobs, internships, scholarships) into a plan you actually finish.**

The core loop changes from **capture → remind on deadline** to:

```
Share a post/screenshot/link
 → Remindly extracts the deadline AND the requirements (CV, essay, transcript, referees…)
 → It proposes a backwards plan: "Essay draft — Sat 10:00 (1h)", "Ask 2 referees — Mon"
 → You confirm with one tap (or move the slots)
 → Reminders fire at the WORK SESSIONS, not just the deadline
 → Each nudge is one-tap: Done · Snooze · Reschedule
 → Status moves on its own: Saved → Preparing → Applied → Result
 → Tracker view: everything you're pursuing, what's next, what's at risk
```

How this differs from general AI and from existing trackers:

1. **It plans the work, not just the date.** Assistants remind you. Trackers record what you did. Neither schedules the steps in between.
2. **Zero-effort upkeep.** Status updates happen through notification taps ("Did you submit? Yes / Not yet"). You never edit a Kanban board.
3. **Mobile-first capture from wherever opportunities are found:** group chats, social posters, links. Huntr, Teal and Simplify are built around desktop job boards and browser extensions.
4. **Memory across applications.** The app knows which documents you already have and which referees you've already asked. This gets more valuable over time, and a chat assistant doesn't hold it.

## 3. Target user (first version)

**Students and recent graduates who are applying to several opportunities at once** (scholarships, internships, fellowships, entry-level jobs), find them through social and group chats, and use Android.

- **Where to reach them:** the Reddit communities you already posted in (where your India installs came from), your friends and their campus networks, and student WhatsApp/Telegram groups.
- **Not the target, for now:** experienced professionals using LinkedIn plus desktop job boards (Huntr and Teal own that), and bill/travel reminders (generic AI covers these).

## 4. How we learn: build, measure, decide

Agreed: **don't stop to run interviews before building.** Instead:

1. **Instrument first (1–2 days).** Add Firebase Analytics events (already a dependency) before anything else. Without them, the next round of users teaches us nothing.
2. **Ship a small v2 fast (2–3 weeks).** Build only what tests the new loop (§5).
3. **Watch real people use it.** You already found the onboarding problem by watching one friend. Repeat that with 3–5 people, using a 15-minute screen-share instead of a survey.
4. **Collect feedback inside the app.** Add one question after their first plan: "Was this plan useful? 👍 / 👎 + why".
5. **Decide using the rules below, set in advance.**

### Events to track

`app_open`, `onboarding_complete`, `capture_started{source: share|fab}`, `capture_saved`, `extraction_corrected`, `plan_accepted`, `plan_edited`, `notification_permission{granted}`, `reminder_shown{type}`, `reminder_action{done|snooze|reschedule|open|dismiss}`, `status_changed{from,to}`, `account_linked`, `paywall_viewed`, `purchase`.

### Stop / continue rules

Measure **4 weeks after v2 ships**, with at least **30 new users** who weren't asked by you personally. These thresholds are judgment calls, not industry standards. Their job is to force a decision instead of drifting.

| Signal | Continue if | Rethink if |
|---|---|---|
| **Activation**: new users who save ≥1 capture on day 0 | ≥ 40% | < 20% → first-run still too costly |
| **Plan value**: activated users who accept a plan | ≥ 50% | < 25% → the planning idea isn't landing |
| **Follow-through**: activated users who mark ≥1 work step done in week 1 | ≥ 25% | < 10% → still "remind and ignore" |
| **Return**: users active in week 2 | ≥ 15% | < 7% |
| **Founder test**: you use it for your own applications at least weekly, without forcing it | Yes | No → strongest stop signal |

- **Continue:** most rows are in "Continue." Then add accounts/sync, Pro, and polish.
- **Rethink:** two or more rows are in "Rethink." Run one more focused iteration on the weakest step.
- **Stop:** if the next iteration also fails, archive Remindly. It's been a good learning project.

With 30 users the numbers are noisy. Treat them as direction, not proof.

## 5. Scope for v2 (what to build, what to cut)

**Build**
1. Guest start (Firebase anonymous auth). No sign-in wall, and share-sheet capture works when signed out.
2. One welcome screen and a guided first capture (sample poster available). The carousel and walkthrough are removed.
3. Extraction review card: title, deadline, **requirements list**, all editable.
4. **Backwards plan generator:** propose 2–4 work sessions before the deadline, based on the requirements. Accept with one tap or move the slots.
5. Notification permission asked right after the first plan ("Remind you Sat 10:00 to draft the essay?").
6. Notifications with **Done / Snooze / Reschedule**, and a weekly "what's at risk" digest.
7. Tracker home: **Next up** (the next work step), **At risk**, and **Pipeline** (Saved → Preparing → Applied → Result).
8. Analytics events (§4) and the in-app 👍/👎.
9. Trust fixes from audit 01: remove the debug sheet, remove the test tier button, fix false Pro claims, stop silent deletion.

**Cut or hide for v2**
- Calendar tab (replaced by the plan view), widgets, the Pro celebration overlay and promo dialog, the 16-category Inbox (replaced by the pipeline), Google Calendar/voice claims.
- Paywall stays reachable but isn't pushed. Monetization comes after the continue signal.

## Sources

- Buehler, Griffin & Ross (1994). *Exploring the "Planning Fallacy."* JPSP 67(3). [PDF](https://bear.warrington.ufl.edu/brenner/mar7588/Papers/buehler-et-al-1994.pdf)
- Milkman et al. (2011). *Using Implementation Intentions Prompts to Enhance Influenza Vaccination Rates.* PNAS 108(26). [NBER](https://www.nber.org/papers/w17183) · [NIH release](https://www.nih.gov/node/22131)
- Gollwitzer & Sheeran (2006). *Implementation intentions and goal achievement: a meta-analysis.* [PDF](https://kops.uni-konstanz.de/server/api/core/bitstreams/eb48c8cf-7855-478e-90ec-1ea6d44f8252/content)
- Masicampo & Baumeister (2011). *Consider it done!* JPSP 101(4). [PubMed](https://pubmed.ncbi.nlm.nih.gov/21688924/)
- Ariely & Wertenbroch (2002). *Procrastination, deadlines, and performance.* [PubMed](https://pubmed.ncbi.nlm.nih.gov/12009041/) · replication concerns: [SAGE 2026](https://journals.sagepub.com/doi/full/10.1177/09567976261460772), [NBER w19874](https://www.nber.org/papers/w19874.pdf)
- Tracker abandonment (secondary): [ClickRoles Teal vs Huntr](https://www.clickroles.com/blog/job-application-tracker-comparison) · [TrackJobs Huntr vs Teal](https://trackjobs.co/blog/huntr-vs-teal) · [AIApplyd](https://aiapplyd.com/blog/kanban-trackers-vs-auto-apply-2026) · [Teal on Trustpilot](https://no.trustpilot.com/review/tealhq.com)
- Scholarship tracking practice: [SpotScholarships](https://spotscholarships.com/scholarship-application-tracking-track-every/) · [AwardScholar tracker](https://www.awardscholar.com/tools/scholarship-deadline-tracker)
- Opportunity landscape: [OpportunityLab](https://opportunitylab.net/) · [CareerFlora](https://careerflora.com/) · [GitHub opportunity-tracker](https://github.com/ArjunTheUnique/opportunity-tracker)
- Ignored reminders (vendor pages): [TechCrunch 2016](https://techcrunch.com/2016/04/02/why-its-so-easy-to-ignore-your-to-do-list-app-but-get-distracted-by-twitter)
- Assistants: [ChatGPT Scheduled tasks](https://help.openai.com/en/articles/10291617-scheduled-tasks-in-chatgpt) · [Pixel Screenshots tips](https://blog.google/products/pixel/google-pixel-screenshots-tips/)
