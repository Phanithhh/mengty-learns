# Content audit: banking, career, frontend, craft, process

Date: 2026-12-16. Read-only audit. Scope: `content/docs/{banking,career,frontend,craft,process}`, which is 69 content pages plus 5 index pages. The index pages are navigation only, so they are not scored.

**Method.** I read these 14 pages in full: all 12 banking pages, `career/java-backend-interview`, `career/behavioral-star`, `career/negotiating-an-offer`, `process/testing-strategy` and `process/code-review`. I read the key parts of `frontend/accessibility-wcag-basics`, `process/scrum-kanban-waterfall`, `process/dor-dod-quality-gates`, `career/system-design-framework` and `career/devops-sre-interview`.

For the other pages I did a structural pass: quiz count, sources, diagrams, interview and practice blocks, sentences over 25 words, and spot-checks of key claims. Those scores are estimates, so treat them as ±1.

I checked the MiniBank code claims against the lab. `labs/minibank` exists, and `TransferServiceTest`, `JobsTest` and `lockAllInIdOrder` are all in it. I did not fetch any external URL, so every Cambodian claim below is marked as unverified.

**Axes.** M = Meaning, C = Clarity, I = Interview, P = Practice, X = Correctness. Scores run from 1 to 5.

---

## (a) Score table

### Banking (12)

| Page | M | C | I | P | X · note |
|---|---|---|---|---|---|
| how-a-bank-system-fits-together | 3 | 4 | 2 | 2 | 4 · No clearing vs settlement, no end of day (the plan promised it), only the NBC homepage as a source |
| double-entry-ledger | 3 | 4 | 2 | 2 | 4 · No accounting equation or bank view, "money never created" is loose, 1 quiz |
| safe-money-transfer | 4 | 3 | 3 | 3 | 5 · Strong and tested, but dense: BOLA is not defined and 5 sentences are over 25 words |
| idempotency-keys | 5 | 4 | 3 | 2 | 4 · Matches the IETF draft (422 on reuse), but the SQL is in a ```java fence |
| payment-states-and-timeouts | 4 | 4 | 3 | 2 | 4 · Does not cover the outbox resend after a crash |
| reconciliation | 3 | 4 | 2 | 2 | 3 · "UNKNOWN + absent → refund" contradicts its own time-window gotcha |
| audit-trail | 4 | 4 | 2 | 2 | 4 · Good, but TCRMG is cited from a mirror |
| maker-checker | 4 | 4 | 2 | 2 | 4 · Three layers, well tested. The quiz names "Chan" without introducing him |
| step-up-authentication | 5 | 3 | 2 | 2 | 4 · RFC 9470 is accurate, `acr` is jargon-heavy, and the clause number conflicts with other pages |
| khqr-and-bakong-overview | 3 | 4 | 2 | 2 | 2 · Built on a 2021 guide that plan §9 said was blocked. The MD5 endpoint and 90-day token need a current source |
| change-and-release | 4 | 4 | 3 | 2 | 3 · Clause numbers come from a third-party mirror |
| regulation-for-developers | 3 | 4 | 3 | 1 | 2 · Clause 5.2.1 vs 5.2.3 conflict, mirror source, undated "draft" PDP law |

### Career (17)

| Page | M | C | I | P | X · note |
|---|---|---|---|---|---|
| back-of-envelope | 4 | 4 | 4 | 4 | 4 · Has a worked estimate |
| behavioral-star | 4 | 5 | 4 | 3 | 4 · The worked Result has no measure, which breaks its own gotcha |
| coding-interview-patterns | 4 | 3 | 4 | 4 | 4 · 5 quiz questions, long page |
| devops-sre-interview | 2 | 4 | 3 | 2 | 3 · No SLO, SLI or error budget anywhere |
| first-90-days | 3 | 4 | 2 | 2 | 3 · Source label is wrong (line 111) |
| frontend-interview | 3 | 4 | 3 | 2 | 3 · Generic |
| growing-mid-to-senior | 3 | 4 | 2 | 2 | 2 · "Google Engineering Career Ladder" links to the sre.google homepage |
| interview-loop | 4 | 4 | 4 | 3 | 4 · Good signal map, but no recruiter-screen script |
| java-backend-interview | 4 | 4 | 4 | 3 | 4 · Good rubric, but no model answers and 1 quiz |
| negotiating-an-offer | 3 | 4 | 2 | 2 | 2 · US-centric: 401(k), RSUs, Levels.fyi as "source of truth" |
| resume-for-engineers | 4 | 4 | 3 | 3 | 4 · No Cambodian CV norms (needs a source) |
| security-engineer-interview | 4 | 4 | 3 | 4 | 4 · 7 quiz questions |
| story-bank | 4 | 4 | 5 | 3 | 4 · Incident prompts added (plan §5.5 done) |
| system-design-framework | 4 | 3 | 4 | 3 | 4 · The fund-transfer example is a 5-row table only |
| system-design-url-shortener | 4 | 4 | 4 | 3 | 4 | 
| take-home-assignments | 4 | 4 | 3 | 3 | 4 | 
| think-aloud | 4 | 4 | 5 | 3 | 4 · Good dialogue |

### Frontend (13)

| Page | M | C | I | P | X · note |
|---|---|---|---|---|---|
| accessibility-wcag-basics | 2 | 4 | 1 | 3 | 2 · Wrong quiz (2.5.3), obsolete 4.1.1, misnamed 1.2.2, modal role |
| data-fetching-tanstack-query | 5 | 3 | 1 | 4 | 5 · The defaults (staleTime 0, gcTime 5 min) are correct |
| engineer-designer-handoff | 3 | 4 | 1 | 2 | 4 | 
| forms-react-hook-form-zod | 4 | 3 | 1 | 4 | 4 · 295 lines, long | 
| loading-error-empty-states | 4 | 4 | 1 | 2 | 4 | 
| motion-with-purpose | 4 | 4 | 1 | 2 | 4 · "200–300 ms" needs a source |
| nextjs-rendering-strategies | 4 | 3 | 1 | 4 | 4 · 8 sentences over 25 words |
| react-component-architecture | 4 | 3 | 1 | 4 | 4 · 5 long sentences |
| responsive-mobile-first | 3 | 4 | 1 | 2 | 3 · 44 px is presented as the rule, but WCAG 2.2 AA is 24 px (2.5.8) |
| tailwind-and-design-tokens | 4 | 3 | 1 | 3 | 4 | 
| typed-api-clients-openapi-orval | 4 | 4 | 1 | 2 | 4 | 
| url-state-nuqs | 4 | 4 | 1 | 3 | 4 | 
| vue-nuxt-composition-api | 4 | 4 | 1 | 3 | 4 | 

### Craft (12)

| Page | M | C | I | P | X · note |
|---|---|---|---|---|---|
| comments-that-earn-their-place | 4 | 4 | 1 | 3 | 4 | 
| debugging-method | 4 | 4 | 2 | 4 | 4 · Good before/after example |
| error-handling-patterns | 3 | 3 | 1 | 3 | 4 · TS only: no checked vs unchecked, no link to `java/exceptions` |
| functions-and-modules | 4 | 4 | 1 | 3 | 4 | 
| git-workflow-for-teams | 4 | 4 | 1 | 3 | 4 · No diagram |
| naming-things | 4 | 4 | 1 | 3 | 4 | 
| pairing-and-mob-programming | 4 | 4 | 1 | 2 | 4 | 
| reading-unfamiliar-code | 4 | 4 | 1 | 3 | 4 | 
| refactoring-safely | 5 | 4 | 2 | 4 | 5 · Fowler's definition is quoted correctly |
| reviewing-a-pr | 4 | 4 | 2 | 4 | 4 · Overlaps `process/code-review` |
| working-with-ai-assistants | 4 | 4 | 2 | 3 | 4 · Stuck rule added (plan §5.5 done) |
| writing-a-good-pr | 4 | 4 | 1 | 4 | 4 · Overlaps `process/code-review` |

### Process (15)

| Page | M | C | I | P | X · note |
|---|---|---|---|---|---|
| adr | 4 | 4 | 1 | 3 | 4 · ASCII box still there (CNT-123) |
| code-review | 4 | 3 | 1 | 3 | 3 · Card says "three checks", body says four; the 200–400 lines figure has no source |
| contract-testing | 4 | 3 | 1 | 2 | 4 | 
| dor-dod-quality-gates | 3 | 3 | 1 | 2 | 4 · Does not say DoR is not in the Scrum Guide; cards test repo trivia |
| e2e-playwright-cypress | 4 | 3 | 1 | 3 | 4 | 
| estimation-and-prioritization | 4 | 3 | 1 | 2 | 4 | 
| idea-to-production | 3 | 2 | 1 | 2 | 4 · DORA is cited but the metrics are never defined; 6 long sentences |
| incident-management | 4 | 4 | 2 | 4 | 4 · Has a training scenario |
| prd-and-user-stories | 4 | 4 | 1 | 2 | 4 | 
| project-kickoff-checklist | 3 | 4 | 1 | 3 | 4 | 
| raci | 4 | 4 | 1 | 3 | 3 · Generic PMI URL (CNT-123) |
| retrospectives | 4 | 4 | 1 | 2 | 4 | 
| scrum-kanban-waterfall | 3 | 3 | 1 | 2 | 3 · No Scrum commitments; "Kanban Guide 2025" not checked |
| tech-debt-tracking | 4 | 3 | 1 | 2 | 4 | 
| testing-strategy | 3 | 2 | 1 | 2 | 3 · No test-double vocabulary, trophy has no source, no Java tooling |

### Averages per section

| Section | M | C | I | P | X |
|---|---|---|---|---|---|
| Banking | 3.75 | 3.83 | 2.42 | 2.00 | 3.58 |
| Career | 3.65 | 3.94 | 3.53 | 2.88 | 3.59 |
| Frontend | 3.77 | 3.62 | 1.00 | 2.92 | 3.85 |
| Craft | 4.00 | 3.92 | 1.33 | 3.25 | 4.08 |
| Process | 3.67 | 3.27 | 1.07 | 2.47 | 3.73 |

---

## (b) Top 15 findings

| # | Where | Problem | Fix | Prio |
|---|---|---|---|---|
| 1 | `frontend/accessibility-wcag-basics.mdx:103-106` | The quiz marks `aria-label="Submit"` on a button that shows "Submit request" as **correct**. WCAG 2.2 SC 2.5.3 Label in Name (Level A) says the accessible name must contain the visible label text, so this is a failure. | Ask "Does this pass WCAG?" and make the answer "No, it fails 2.5.3". Cite the W3C Understanding 2.5.3 page. | High |
| 2 | `frontend/accessibility-wcag-basics.mdx:40,43,68` | Line 43: 4.1.1 Parsing is listed, but it is obsolete and removed in WCAG 2.2. Line 40: "1.2.2 Captions (Live)" is wrong, because 1.2.2 is Prerecorded and Live is 1.2.4. Line 68: modals are said to be announced with `role="alert"`. The ARIA APG dialog pattern uses `role="dialog"`, `aria-modal` and `aria-labelledby`, and focus moves into the dialog. None of the new 2.2 criteria are covered (2.4.11, 2.5.8, 3.3.8). | Remove 4.1.1, rename 1.2.2, and rewrite the modal line from the APG. Add a "New in 2.2" row. | High |
| 3 | `banking/reconciliation.mdx:74` vs `:78` | The table row "UNKNOWN + absent from partner report → mark FAILED, refund" conflicts with the time-window gotcha two lines later. A payment at 23:59 can be in tomorrow's report, and refunding it pays twice. The table also has no row for "we marked FAILED, partner shows settled", or for amount mismatches. | Change the action to "after the cut-off window and a status check → FAILED, then refund through a reviewed posting". Add rows for FAILED + present (incident) and amount mismatch (break). | High |
| 4 | `banking/regulation-for-developers.mdx:149,157-158,182`; `step-up-authentication.mdx:44`; `audit-trail.mdx:29-30`; `change-and-release.mdx:22-23` | TCRMG is cited from a third-party mirror (opendevelopmentcambodia.net), not from nbc.gov.kh. The MFA clause is "5.2.1" in the card and step-up page, "5.2.1, 5.2.3" in the table, and "5.2.3" in BANKING-BACKEND-PLAN §1. "January 2026" and "PDP law still draft" have no retrieval date. **Needs source.** | Check every clause number against an NBC-hosted PDF, and add `retrieved: YYYY-MM-DD`. If no NBC URL exists, say so in a visible note. Put a date on the PDP status ("draft as of <date>, <source>"). | High |
| 5 | `banking/khqr-and-bakong-overview.mdx:43-53`, cards `:17-18` | The whole page relies on the Aug 2021 guide v1.0.3. `docs/content/BANKING-BACKEND-PLAN.md` §9 says this page "stays blocked until an official source is confirmed". The MD5 status endpoint, the 90-day token, the 10-minute cap and "Bakong is NBC's payment system" all **need a current official source**. A card treats the 10-minute cap as a fact to memorise. | Either mark the page `status: draft` with a visible "unverified since 2021" banner, or re-source it from current bakong.nbc.gov.kh documents. Remove the 10-minute and 90-day cards until then. Name the standard as the EMVCo QR Code Specification for Payment Systems, merchant-presented mode. | High |
| 6 | `banking/double-entry-ledger.mdx:33,51,14` | "Money is never created or destroyed" is loose. Banks do create deposits; the real rule is "every posting balances". Line 51 says real accounting flips by account type but never explains it. Interviewers ask: "why does my bank statement say *credit* when money comes in?" The answer is that a customer deposit is a **liability** on the bank's books, and a credit increases a liability. There is no Assets = Liabilities + Equity, and no T-account example. | Replace line 33 with "every posting balances". Add a 4-row table (account, type, debit, credit) for a 25.00 transfer, plus a cash deposit, from the bank's view. Add a 3-question quiz. | High |
| 7 | `career/negotiating-an-offer.mdx:80,84,107-112` | This is a US big-tech frame: 401(k), RSUs, and Levels.fyi as "the best source of truth". The learner targets Cambodian banks, where Levels.fyi data is probably thin (**needs source**). There is no script for "What is your expected salary?", which is the question a recruiter screen asks first. | Add a "Cambodia context" box: currency (USD/KHR), how to find ranges (job posts, peers, recruiters), and benefits to ask about. Each item needs a source, or a mark that it is unverified. Add 3 scripted answers: give a range, defer, or ask for the band. Fix quiz Q2. | High |
| 8 | All 12 banking pages, e.g. `idempotency-keys.mdx:117-127` | Each page has **one** quiz question, usually with 2 options. No page except regulation has a "say it in an interview" block. There are no exercises with model answers, even though the plan's ★ pages are the core interview topics. | Add the standard interview block (see systemic issue 1) and a scenario exercise with a hidden model answer. Example for idempotency: "two taps 50 ms apart, the DB has no unique constraint, what happens?" Raise the quiz to 3 questions. | High |
| 9 | `banking/payment-states-and-timeouts.mdx:183-185` | Step 1 hands the payment to an outbox. Outbox relays are at-least-once, so a crash after sending but before marking SENT resends it. The page says "use the partner's id *if it has one*", but this is exactly the double-pay case it warns about. | Add a gotcha: "the relay can send twice. Use a stable payment reference that the partner deduplicates, and if the partner can't deduplicate, check status before any resend." | Med-High |
| 10 | `banking/how-a-bank-system-fits-together.mdx:121-122,146-157` | The page talks about "settlement report" and "payment rail" but never defines **clearing vs settlement**. End of day was in the plan's focus for this page (`BANKING-BACKEND-PLAN.md` §5.4 #1) and is missing. The only source is the NBC homepage. | Add a 2-row definition: clearing = exchanging and confirming payment instructions; settlement = the final transfer of funds between institutions. Cite a central-bank or BIS glossary. Add an "end of day" paragraph covering cut-off, batch, recon and interest. | Medium |
| 11 | `career/devops-sre-interview.mdx` (whole page) | An SRE interview page with **no** SLI, SLO or error budget. Those are the core terms in Google SRE ch. 4 and the most likely questions. | Add a section that defines SLI, SLO, SLA and error budget from the Google SRE Book ch. 4, with a worked example (99.9% → ~43 min/month). | Medium |
| 12 | `career/growing-mid-to-senior.mdx:120`; `career/first-90-days.mdx:111` | Wrong source labels. "Google Engineering Career Ladder" links to the sre.google homepage. "Google Engineering Onboarding Guide" links to an SRE on-call chapter. | Relabel them to what they are, or replace them with a real public ladder you have checked. | Medium |
| 13 | `process/code-review.mdx:17` vs `:62`; `:19,:45` | The card says "three mandatory checks" but the body lists four. "200–400 lines" and "surface more bugs per line" are stated without a source. The Google guide says "small CLs" without a line number. **Needs source** (a SmartBear/Cisco study is usually cited). This page also overlaps `craft/reviewing-a-pr` and `craft/writing-a-good-pr`. | Make the counts match. Cite the study or soften the claim to "small". Merge or cross-link the 3 pages, so each one has one job (process vs reviewer vs author). | Medium |
| 14 | `process/testing-strategy.mdx:16-17,67-69,85` | The "testing trophy" has no source (Kent C. Dodds). The test-double vocabulary (dummy, stub, spy, mock, fake; Meszaros / Fowler "Mocks Aren't Stubs") is missing, and it is a common interview question. The tooling is all TS, even though the learner targets Java (`spring/testing-with-testcontainers` and `java/unit-testing-junit` exist but are not linked). Line 85 says Lighthouse checks "Core Web Vitals", but Lighthouse is lab data, and INP is field data only. | Add the test-double table, cite the trophy, add a MiniBank JUnit/Testcontainers example and links, and change "Core Web Vitals" to "lab performance metrics". | Medium |
| 15 | `process/idea-to-production.mdx:27`; `process/scrum-kanban-waterfall.mdx:12,49` | DORA is only a source link. The metrics are never defined: deployment frequency, change lead time, change failure rate, and recovery time. **Check the current names at dora.dev**: recent reports renamed MTTR. The Scrum table lists artifacts without their commitments (Product Goal, Sprint Goal, DoD). "Kanban Guide 2025" is not checked. | Add a 4-row DORA table sourced from dora.dev. Add the commitments column. Check the Kanban Guide version on kanbanguides.org. | Medium |

Smaller items:

- `idempotency-keys.mdx:84`: a SQL block is fenced as `java`.
- `behavioral-star.mdx:90`: the Result has no number, which contradicts its own gotcha at `:134`.
- `maker-checker.mdx:103`: "Chan" is never introduced.
- `safe-money-transfer.mdx:188`: BOLA is not defined on first use.
- `dor-dod-quality-gates.mdx:19-20`: the cards test repo trivia ("which four pnpm commands").
- `responsive-mobile-first.mdx:17`: 44 px is presented without saying that WCAG 2.2 AA requires 24 px (2.5.8), and that 44 px is 2.5.5 AAA / platform guidance.

---

## (c) Old backlog items in these sections

| ID | Item | Status | Evidence |
|---|---|---|---|
| CNT-015 | Create the `process/` section | **Fixed** | 15 pages live |
| CNT-107 | dor-dod Quiz Q2 `out/` → Workers preview | **Fixed** | `dor-dod-quality-gates.mdx:108-110` |
| CNT-111 | Process descriptions ≤160 chars | **Partly fixed, regressed** | The original 3 (adr, dor-dod, incident) are fixed. These are now over 160: `e2e` 170, `kickoff` 164, `tech-debt` 172, `testing-strategy` 175. |
| CNT-111 (new in scope) | Same rule, other sections | **New** | banking: change-and-release 174, khqr 178, reconciliation 179, regulation 167. career: java-backend-interview 162. frontend: data-fetching 193, forms 180, react-arch 185, tailwind 168. |
| CNT-123 | Scrum commitments | **Open** | No "Product Goal", "Sprint Goal" or "Definition of Done" in `scrum-kanban-waterfall.mdx` |
| CNT-123 | Scrum `related` has no sibling process pages | **Open** | `scrum-kanban-waterfall.mdx:22-25` |
| CNT-123 | RACI specific PMI URL | **Open** | `raci.mdx:29,127` still point to `https://www.pmi.org/` |
| CNT-123 / Audit-2 L76 | ADR ASCII box → `<Diagram>` | **Open** | `adr.mdx:52-56` |

BANKING-BACKEND-PLAN §5.5 extensions are all **done**: the java-backend-interview page, the fund-transfer example, the story-bank incident prompts, and the AI stuck rule. The plan's §9 "khqr stays blocked" was **not honoured** (finding 5).

---

## (d) Coverage gaps for bank and fintech backend interviews

I checked for each topic with grep across banking, java, sql, spring and career. Ranked by interview value:

| Rank | Gap | What exists now | Suggested page |
|---|---|---|---|
| 1 | **Clearing vs settlement, nostro/vostro, suspense accounts, interbank flow** | Only the words "settlement report" | `banking/clearing-and-settlement` (C, with a Flow). Cambodian rails (Bakong, others) only with NBC sources |
| 2 | **"Tell me about yourself" and the salary-expectations script** | None (grep finds 0 matches); the salary line is in frontend-interview only | `career/opening-and-salary-talk`: 60-second pitch template, 3 salary scripts, Cambodia context marked "needs source" |
| 3 | **End-of-day / batch**: cut-off, value date vs booking date, interest accrual, rerunnable jobs | None (plan listed it) | `banking/end-of-day-batch` (N): idempotent, restartable job; chunking; recon after EOD |
| 4 | **Available vs ledger balance, holds/earmarks, authorisation vs posting** | None | Section in `double-entry-ledger` or a new `banking/holds-and-available-balance` |
| 5 | **KYC/AML for developers**: CDD, sanctions screening, suspicious-transaction reports, data you must keep | None | `banking/kyc-aml-for-developers`. The Cambodian AML law and FIU need sources |
| 6 | **FX and dual currency (USD/KHR)**: rate source, rate lock, rounding, which leg is booked | `java/money-with-bigdecimal:95` mentions FX rounding only | `banking/fx-and-dual-currency` (rates and spread need sources) |
| 7 | **Message standards at interview depth**: ISO 20022 (pacs.008, camt.053 for reconciliation), ISO 8583 (cards), SWIFT MT→MX | None | `banking/payment-message-standards` (S, cheatsheet), sourced from iso20022.org and swift.com |
| 8 | **Bank-flavoured STAR stories**: money incident, compliance pushback, a maker-checker refusal | story-bank has general incident prompts | Add 3 bank prompts to `career/story-bank` |
| 9 | **PCI DSS v4.0.1 for a backend developer** | `security/compliance-pci-gdpr-soc2` (outside scope) | Link it from banking/index and regulation; add a card-data "never log PAN" row |
| 10 | **SLO/error budget and DORA metric definitions** | Missing (findings 11 and 15) | Fix the existing pages |
| 11 | Basel / operational risk | None | Low priority: one paragraph in regulation-for-developers at most |

Already covered: ledger, idempotent payments, maker-checker, audit, reconciliation (partly; see finding 3), STAR, and the fund-transfer system design (thin).

---

## (e) Systemic issues and reusable fixes

1. **The interview axis is missing outside career.** Frontend scores 1.0, process 1.07 and craft 1.33. Most banking pages have no spoken model answer either.
   - **Fix:** add a standard block `## Say it in an interview` with four parts:
     - (a) a model answer of 4 sentences or fewer: definition → why it matters → example from MiniBank or work → trade-off / when not;
     - (b) 2 likely follow-ups with one-line answers;
     - (c) one line on "junior says / mid-level adds".
   - Add it to the page template and a lint check.
2. **Practice is thin.** Banking averages 2.0: one quiz with 2 options per page and no exercises.
   - **Fix:** a minimum of 3 quiz questions (scenario, "what's wrong with this code or SQL", trade-off), plus one `Exercise` with a hidden model answer.
   - For banking, reuse the MiniBank tests as exercises: "predict the result of 100 parallel transfers without the customer lock".
3. **Unsourced or weakly sourced local claims.** This covers the TCRMG mirror and clause conflicts, the 2021 KHQR guide, the undated PDP status, and US-only career sources.
   - **Fix:** a "local claim" rule. Every Cambodia or NBC claim cites an nbc.gov.kh or bakong.nbc.gov.kh URL with a `retrieved` date. If not, it renders with a visible "needs source" marker and has no flashcard.
   - Add a "Cambodia context" box to career pages, with every line sourced or marked unverified.
4. **The examples are drifting away from the learner's goal.** Process, craft and testing pages use this Next.js site and TypeScript as the only worked example, and their cards test repo trivia. The goal is Java banking interviews.
   - **Fix:** add one MiniBank (Java/Spring) example per process and craft page, and link the existing `java/*` and `spring/*` pages.
   - Change cards to transferable concepts.
   - Merge the 3 overlapping code-review pages into one page each for process, reviewer and author.
5. **Readability and metadata drift.** 13 descriptions are over 160 characters, and CNT-111 has regressed. Some pages have many sentences over 25 words: nextjs-rendering 8, idea-to-production 6, safe-money-transfer 5, react-arch 5. Jargon is used before it is defined (BOLA, acr, outbox, WORM).
   - **Fix:** a CI content lint that fails on a description over 160 characters, warns on sentences over 25 words, and checks that each `**term**` in the first section has a definition or glossary link.
