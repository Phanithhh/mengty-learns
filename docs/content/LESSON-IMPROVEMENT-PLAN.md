# Lesson Improvement Plan: correct meaning, easy to understand, ready for interviews

> **Status:** plan, not started · **Written:** 2026-12-16 · **Covers:** all 22 sections, about 330 pages
> **Evidence:** six review reports in [`docs/audit/lesson-review-2026-12/`](../audit/lesson-review-2026-12/)

## In short

- The lessons are **mostly correct and clear**. They are **weak at interview answers and practice**.
- Fix in this order: **(1)** wrong content, **(2)** one standard lesson shape, **(3)** the 40 pages interviewers ask about most, **(4)** missing lessons, **(5)** everything else.
- Every lesson will give: the **standard meaning** (from the official source), a **simple explanation**, a **model interview answer**, and **practice with answers**.

**On this page:** [1. What we found](#1-what-we-found) · [2. The lesson standard](#2-the-lesson-standard) · [3. The plan in phases](#3-the-plan-in-phases) · [4. Phase 0 fix list](#4-phase-0-fix-list-wrong-content) · [5. Priority pages](#5-phase-2-the-40-interview-critical-pages) · [6. New lessons](#6-phase-3-new-lessons) · [7. How to improve one page](#7-how-to-improve-one-page-6090-minutes) · [8. Measures](#8-how-we-measure-progress) · [9. Questions for you](#9-questions-for-the-owner)

---

## 1. What we found

Six reviewers checked every page. Five scored each page from 1 (poor) to 5 (excellent) on five checks. The sixth researched official sources, interview standards and learning science.

| Check | Question it asks |
|---|---|
| **Meaning** | Is the term defined the way the official source defines it? |
| **Clarity** | Plain English, example before theory, short sentences? |
| **Interview** | Model spoken answer, follow-up questions, junior vs senior depth? |
| **Practice** | Worked example, exercise with a model answer, good quiz? |
| **Correctness** | Any technical errors or outdated facts? |

### Average scores by section

| Section group | Meaning | Clarity | Interview | Practice | Correct |
|---|---|---|---|---|---|
| Java, Spring, SQL | 3.8 | **4.8** | 2.9 | 3.0 | **4.5** |
| Foundations | 3.7 | 2.3 | 1.9 | 2.7 | 4.0 |
| Architecture | 3.7 | 3.2 | **1.3** | 2.0 | 3.7 |
| Design (OOP, patterns) | 3.9 | 3.4 | 3.2 | 2.4 | 4.2 |
| Security, DevOps (7 sections) | 3.9 | 3.3 | 2.2 | 2.2 | 3.8 |
| Banking | 3.8 | 3.8 | 2.4 | 2.0 | 3.6 |
| Career | 3.7 | 3.9 | 3.5 | 2.9 | 3.6 |
| Frontend, Craft, Process | 3.8 | 3.6 | **1.1** | 2.9 | 3.9 |
| English | 3.8 | 4.0 | 2.2 | 2.1 | 4.0 |
| Communication, Leadership, Business | 3.4 | 3.9 | 2.0 | 1.9 | 3.8 |

**Read it like this:** clarity and correctness are good. **Interview** and **practice** are low everywhere.

### Five problems that repeat on almost every page

| # | Problem | Fix (used on every page) |
|---|---|---|
| 1 | **No interview layer.** No model answer, no follow-ups, no junior vs senior | A "Say it in an interview" block (§2.3) |
| 2 | **Loose definitions.** Terms are explained, but not defined the standard way, or the source is a blog | A "Key terms" box in standard form (§2.1) |
| 3 | **Thin practice.** Most pages have 1–2 quiz questions with 2 options, and no exercise | 3+ quiz questions, 1 exercise with a hidden model answer (§2.4) |
| 4 | **Wrong language for the goal.** Many examples are TypeScript or DevOps, but the goal is Java banking | One Java or MiniBank example per page (§2.5) |
| 5 | **Islands and drift.** Sections don't link to each other; pages copy repo files that have changed since | Cross-links + "facts that change" review (§2.6) |

---

## 2. The lesson standard

Every lesson follows this shape. It comes from the learning-science research (retrieval practice and spacing have the strongest evidence; worked examples and self-explanation help beginners most). See [standards report §D](../audit/lesson-review-2026-12/standards-and-learning-science.md).

| Order | Block | Why it is there |
|---|---|---|
| 1 | **TL;DR** (3 lines max) | The whole idea in one breath |
| 2 | **Key terms** (standard definitions) | Learn the words before the idea (less mental load) |
| 3 | **Problem → idea → example** | Concrete example before theory |
| 4 | **Diagram next to its text** | Words + picture together are remembered better |
| 5 | **Worked example, then a "your turn" example** | Learn by seeing, then by doing |
| 6 | **Say it in an interview** | Turn knowledge into a spoken answer |
| 7 | **Practice + Check yourself** | Recall from memory, the strongest technique |
| 8 | **Cards** (3–5) | Spaced review in `/review` |
| 9 | **Sources** (official first) | Proof of the standard meaning |

### 2.1 Key terms: the standard definition format

Based on ISO terminology rules (ISO/IEC Directives Part 2, clause 16.5.6; ISO 704 "genus + differentia"):

```
**<term>**: <category one level up> that <what makes it different>, so that <purpose>.
Source: <official source + version + link>
Example: <one concrete fact>
Not the same as: <similar term>: <one-line difference>
```

**Example (from the Spring reference):**
> **bean**: an object that a Spring IoC container creates, wires and manages, so that the container controls its life and its dependencies.
> Not the same as: a GoF Singleton: Spring makes one bean per container, not one per class loader.

**Four checks before you publish a definition:**
1. **Swap test.** Put the definition in place of the term in a real sentence. It must still make sense.
2. **Not circular.** Don't use the term to define itself.
3. **Category one level up.** "An *object* that…", never "a *thing* that…".
4. **Matches the official source.** Link it. If you reword it, the meaning must stay the same.

### 2.2 Official sources by section

Definitions follow these sources. Blogs and tutorials may explain, but they don't define.

| Section | Define from (current version) |
|---|---|
| Java | Java Language Spec and JVM Spec (SE 25 LTS; SE 27 latest), dev.java, JDK Javadoc |
| Spring | Spring Framework 7.1 and Spring Boot 4.2 reference docs |
| SQL | PostgreSQL docs (current major), SQL:2023 for standard terms |
| Design | GoF *Design Patterns* (1994), Liskov & Wing (1994), Robert C. Martin's SOLID papers. Refactoring.Guru only to explain |
| Architecture | Fowler (bliki, *PoEAA*), Evans and Vernon (DDD), microservices.io, Kleppmann *DDIA* 2nd ed. (2026), AWS Well-Architected |
| Security | OWASP ASVS 5.0.0, OWASP Top 10:2025, NIST SP 800-63B-4, RFC 9110, RFC 9700, PCI DSS v4.0.1 |
| Containers, Kubernetes | OCI specs, Docker docs, kubernetes.io (glossary and concepts) |
| CI/CD, GitOps, IaC, Platform | Fowler on CI, DORA (now **5** metrics), OpenGitOps v1.0.0, Terraform/OpenTofu docs, CNCF Platforms white paper |
| Process | Scrum Guide 2020, Kanban Guide, Agile Manifesto, Google SRE books |
| Banking (Cambodia) | National Bank of Cambodia and bakong.nbc.gov.kh (official pages only), ISO 20022, PCI DSS v4.0.1 |
| English | Cambridge / Oxford learner's dictionaries (meaning, IPA), British Council grammar, CEFR (Council of Europe) |
| Writing | ISO 24495-1:2023 (plain language), digital.gov, Microsoft Style Guide (global English), Diátaxis |

**Facts that changed recently.** Check every page for these old beliefs:

| Old belief | Current fact |
|---|---|
| 4 DORA metrics | 5 metrics (rework rate added) |
| OWASP Top 10 2021 | Top 10:2025 |
| ASVS 4.0.3 | ASVS 5.0.0 |
| Passwords need symbols and must expire | NIST 800-63B-4: no composition rules, no forced expiry (PCI DSS still differs for card systems) |
| Java 21 is the newest LTS | Java 25 is the LTS |
| Spring Boot 3 | Spring Boot 4 |
| PCI DSS v4.0 | v4.0.1 is the only active version |
| `ingress-nginx` is the default ingress | Retired by Kubernetes in March 2026 |
| kube-proxy IPVS mode | Deprecated (Kubernetes 1.35) |

### 2.3 "Say it in an interview": the standard answer shapes

Every page that can come up in an interview ends its teaching part with this block.

**For a concept ("What is X?") use D-W-E-T:**

| Step | What to say | Length |
|---|---|---|
| **D**efinition | The standard meaning, in one sentence | 1 sentence |
| **W**hy | The problem it solves | 1 sentence |
| **E**xample | A real case, ideally your own (MiniBank, PD-ERP, work) | 1–2 sentences |
| **T**rade-off | The cost, and when you would **not** use it | 1 sentence |

Then add:
- **3 follow-up questions** the interviewer will likely ask, with short answers.
- **Junior vs senior:** the same question answered at two depths.

**For a behaviour question ("Tell me about a time…") use STAR:** Situation, Task, Action, Result. Say "I", not "we". Give numbers. (Amazon's public guidance.)

**For system design use the 4 steps:**

| Step | Time (45 min) |
|---|---|
| 1. Clarify requirements and scope | 3–10 min |
| 2. High-level design, agree with the interviewer | 10–15 min |
| 3. Deep dive on the hard parts and trade-offs | 10–25 min |
| 4. Wrap up: bottlenecks, failures, next steps | 3–5 min |

**For live coding: think aloud.** Clarify first, say the simple solution, improve it, test it yourself, ask when stuck.

### 2.4 Practice: recall, don't reread

| Part | Minimum |
|---|---|
| Quiz | **3 questions, 3–4 options each**, each wrong option explains why it is wrong |
| Exercise | **1 problem with a hidden model answer** (`<details>`), ideally a bank case |
| Mix | At least 1 question that uses an **earlier** topic (interleaving) |
| Speaking (English, communication, career) | **Speak aloud, then reveal the model answer**; a "rewrite this" drill |
| Cards | 3–5, one fact each, written as a question |

### 2.5 Examples match the goal

- **One Java or MiniBank example on every technical page.** TypeScript can stay as a second tab.
- Use `labs/minibank` code where possible, so examples are tested.
- Compile every Java snippet (JDK 25) and every TypeScript snippet before publishing.

### 2.6 Keep pages honest

- **Don't copy repo files into pages by hand.** Link to the file, or quote a short part with the path.
- **Cambodian facts need an official NBC or Bakong link and a "checked on" date.** No source → mark "needs source" or remove.
- Add **cross-links**: architecture ↔ java/spring/sql ↔ banking ↔ career.

### 2.7 Building blocks (keep it simple)

Start with the markdown already used on the design pages (a `<Callout>` plus tables). **Only after 5 pages use the same shape**, turn it into a component:

| Component | Holds | Build when |
|---|---|---|
| `<KeyTerms>` | Definitions in §2.1 form | After 5 pages use the box |
| `<InterviewAnswer>` | D-W-E-T, follow-ups, junior vs senior | After 5 pages use the block |
| `<SpeakDrill>` | Prompt, "think 60 seconds", model answer | For English and career pages |
| `<Exercise>` | Problem, hints, hidden model answer | After 5 pages use `<details>` |

A small script, `scripts/check-lessons.mjs`, will report (warning only, not blocking) for each page:
- TL;DR over 3 lines
- fewer than 3 quiz questions
- no "Say it in an interview" block
- descriptions over 160 characters
- sentences over 25 words

---

## 3. The plan in phases

| Phase | What | Pages | Time (about 1–2 h a day) |
|---|---|---|---|
| **0** | Fix wrong or outdated content (§4) | about 40 fixes | Week 1–2 |
| **1** | Lesson standard: update `CONTENT-PLAN.md`, templates, check script | 0 (tools) | Week 2 |
| **2** | Upgrade the 40 interview-critical pages (§5) | 40 | Week 3–8 |
| **3** | Write the missing lessons (§6) | about 20 new | Week 6–12 |
| **4** | Upgrade everything else, section by section | about 250 | Month 3–6 |
| **5** | Keep it correct: quarterly "facts that change" review | all | Every 3 months |

**Why this order:** wrong content does the most harm, so it goes first. The standard comes before mass edits, so pages aren't edited twice. The interview-critical pages come next because they matter most for your job search.

---

## 4. Phase 0 fix list: wrong content

**Rule:** check each fix against the official source **before** changing the page. Reviewers marked some facts as "from memory".

### 4.1 Teaches something wrong (fix first)

| Page | Problem | Fix |
|---|---|---|
| `banking/reconciliation.mdx:74` | "Not in partner report → refund" can pay twice | Wait for the time window; refund only after a confirmed final status |
| `banking/payment-states-and-timeouts.mdx:183` | No warning that the outbox can send twice after a crash | Explain at-least-once; the receiver must use idempotency |
| `architecture/queues-async.mdx:98-103` | Records the key after the work, so a crash makes duplicates | Record key and result in the same transaction; add delivery-guarantee table |
| `architecture/api-design.mdx:89-92` | Idempotency steps miss two requests with the same key at once | Unique constraint / insert first; don't use Redis for the key if the work is in the DB |
| `architecture/caching-redis.mdx:50,55,134` | Says write-through stays consistent; Redis lock without fencing | Explain the stale-refill race; add fencing tokens or avoid Redis locks |
| `architecture/transactions-isolation.mdx:55-59` | Table is PostgreSQL-only but reads as general | Label it PostgreSQL; add MySQL/Oracle differences; add `@Version` |
| `architecture/failure-modes-resilience.mdx:19` | Card says "never retry 4xx", code retries 429 | "Retry 429 and 503 with backoff; don't retry other 4xx" |
| `security/compliance-pci-gdpr-soc2.mdx:16,58,77,94` | Treats hashed personal data as anonymous under GDPR | Hashed = pseudonymised, still personal data; add PCI core terms |
| `security/passwords.mdx` | NIST only; hides PCI DSS differences | Add a NIST vs PCI DSS v4.0.1 table (verify clause numbers); Spring Security encoder |
| `frontend/accessibility-wcag-basics.mdx:40,43,68,103-106` | Quiz marks a WCAG failure as correct; lists removed rule 4.1.1 | Fix to WCAG 2.2; modals use `role="dialog"` |
| `english/g3/past-perfect.mdx:45` | Marks correct English as wrong | With "before", past simple is correct; relabel |
| `english/g3/future-continuous-and-perfect.mdx:51` | Marks correct English as wrong | Relabel as "different meaning", not "wrong" |
| `english/g3/future-forms.mdx:196` | Quiz answer wrong twice (CPU vs memory; "OOM-kill") | Fix the scenario and grammar |
| `english/placement-check.mdx` Q1, Q10, Q13, Q17 | Broken questions; Q13 marks correct English wrong | Rewrite the four questions |

### 4.2 Outdated or loose (fix next)

| Page | Problem |
|---|---|
| `kubernetes/service-routing.mdx:69,223`, `kubernetes/helm-basics.mdx:39` | Recommends retired `ingress-nginx`; kube-proxy modes wrong |
| `ci-cd/pipeline-anatomy.mdx:98-122` | Calls a snippet "the real ci.yml", but the real file pins actions to SHAs |
| 6 DevOps pages (see security/DevOps report) | Describe old deploy (static `out/`, Cloudflare Pages) instead of Workers |
| `containers/non-root-and-scanning.mdx:77` | Says `USER nextjs`; lab now uses `USER 1001:1001` |
| `security/oauth21-oidc-pkce.mdx:15,37,66` | OAuth roles not defined; PKCE rule overstated |
| `security/csrf-ssrf.mdx` | SSRF guard misses `::/96` and `64:ff9b::/96` |
| `java/collections-and-hashmap.mdx:16,58` | "Worst case O(log n)" missing the conditions |
| `java/jvm-compile-and-run.mdx:56` | "Default GC is G1" misses the small-container case |
| `java/equals-hashcode-records.mdx:13,107` | Only 1 of 5 equals rules |
| `spring/connection-pool.mdx:17` vs `spring/transactional.mdx:79` | Disagree on when the connection is taken |
| `spring/proxies-and-aop.mdx` | AOP terms never defined |
| `foundations/networking-basics.mdx:58-60` | DNS drawn as a layer under TCP |
| `architecture/database-indexing.mdx:14,55` | Leftmost-column rule may be outdated (check PostgreSQL skip scan) |
| `banking/double-entry-ledger.mdx:33,51` | "Money is never created" is loose; no debit/credit table |
| `banking/khqr-and-bakong-overview.mdx`, `banking/regulation-for-developers.mdx` | NBC facts from a mirror or a 2021 guide; clause numbers conflict |
| `leadership/coaching-feedback-growth.mdx:28,109` | Broken SBI source link; wrong step name |
| 6 English pages | Khmer-learner source cited wrongly (should be Bounchan & Moore 2010, LEiA) |
| `communication/writing-bottom-line-first.mdx:74` | "Concurrent index takes zero lock" is wrong |
| `career/negotiating-an-offer.mdx` | US-only; no "expected salary?" script for Cambodia |
| `design/solid.mdx` (Liskov) | Missing the formal rules: preconditions, postconditions, invariants |

Still-open items from the older backlogs (CNT-108, 111, 116, 118, 120–124) are listed in the reports. Fold them into the same pass.

---

## 5. Phase 2: the 40 interview-critical pages

These are the pages a Java backend interview at a bank is most likely to touch. Upgrade them to the full standard (§2) in this order.

| Order | Section | Pages |
|---|---|---|
| 1 | Java | `collections-and-hashmap`, `equals-hashcode-records`, `concurrency-basics`, `jvm-compile-and-run`, `exceptions`, `money-with-bigdecimal`, `generics-streams-optional` |
| 2 | Spring | `dependency-injection`, `transactional`, `proxies-and-aop`, `jpa-persistence-context`, `jpa-fetching-n-plus-one`, `security-filter-chain`, `validation-and-problem-details` |
| 3 | SQL | `lost-update-and-locks`, `joins-and-grouping`, `reading-explain`, `deadlocks`, `window-functions` |
| 4 | Architecture | `api-design`, `transactions-isolation`, `caching-redis`, `queues-async`, `event-driven-outbox`, `monolith-vs-microservices`, `failure-modes-resilience`, `database-indexing` |
| 5 | Banking | `double-entry-ledger`, `idempotency-keys`, `safe-money-transfer`, `payment-states-and-timeouts`, `reconciliation`, `maker-checker` |
| 6 | Security | `owasp-top-10`, `authn-vs-authz`, `oauth21-oidc-pkce`, `sessions-vs-jwt`, `passwords`, `sql-injection` |

**Done means:** Meaning ≥ 4, Interview ≥ 4, Practice ≥ 4, all snippets compiled.

---

## 6. Phase 3: new lessons

Ranked by how often interviews ask about them. Each reviewer checked the topic is really missing or too thin.

| Rank | New lesson | Section |
|---|---|---|
| 1 | **Tell me about yourself + expected salary** (Cambodia, spoken scripts) | career / english |
| 2 | **Design a payment / transfer system** (end to end, using the 4 steps) | architecture |
| 3 | **Java memory model**: `volatile`, happens-before, deadlock, `CompletableFuture`, virtual threads | java |
| 4 | **Clearing vs settlement**, nostro and suspense accounts | banking |
| 5 | **Saga vs two-phase commit** | architecture |
| 6 | **Kubernetes troubleshooting drills**: CrashLoopBackOff, Pending, OOMKilled | kubernetes |
| 7 | **Clarifying and explaining aloud**: phrases for questions, repairs, trade-offs | english |
| 8 | **CAP, PACELC and consistency models** | architecture |
| 9 | **HTTP methods and status codes for REST** | foundations |
| 10 | **JPA mapping**: relationships, cascade, `persist` vs `merge` | spring |
| 11 | **Kafka delivery guarantees and ordering** | architecture |
| 12 | **End-of-day batch**, `@Scheduled`, Spring Batch, cut-off times with `java.time` | banking / spring |
| 13 | **Available vs ledger balance, holds** | banking |
| 14 | **Encryption at rest, KMS and HSM, key rotation** | security |
| 15 | **PCI DSS v4.0.1 for developers** | security |
| 16 | **KYC/AML for developers** | banking |
| 17 | **Sharding, consistent hashing, replication lag** | architecture |
| 18 | **Distributed locks with fencing tokens** | architecture |
| 19 | **Low-level design (class design) interview method** | design |
| 20 | **Saying numbers, money, versions and dates aloud** | english |

Before writing each one, check that it doesn't duplicate a page in another section (for example, idempotency and rate limiting already exist).

---

## 7. How to improve one page (60–90 minutes)

1. **Read the page's row** in the review report. Note its scores and findings.
2. **Check the definition** against the official source (§2.2). Write the Key terms box (§2.1).
3. **Fix wrong facts.** Check the "facts that changed" table (§2.2).
4. **Rewrite the TL;DR** to 3 lines, plain English.
5. **Make sure the example comes before the theory.** Add a Java/MiniBank example.
6. **Add "Say it in an interview"**: D-W-E-T, 3 follow-ups, junior vs senior.
7. **Add practice:** 3+ quiz questions, 1 exercise with a hidden answer, 1 question that mixes in an earlier topic.
8. **Review the cards:** 3–5, one fact each.
9. **Add cross-links** to related pages in other sections.
10. **Verify:** compile the snippets, then run `pnpm lint && pnpm typecheck && pnpm test && pnpm build`.
11. **Self-test:** close the page and answer the interview question out loud in 60 seconds. If you can't, the page isn't clear enough yet.

---

## 8. How we measure progress

| Measure | Now | Target |
|---|---|---|
| Interview-critical pages at Interview ≥ 4 | about 5 of 40 | 40 of 40 by week 8 |
| Pages with ≥ 3 quiz questions | under 10% | 100% of interview-critical pages; 80% overall |
| Pages with a Key terms box from an official source | about 0 | all concept and note pages |
| Known wrong-content findings open | about 40 | 0 by week 2 |
| Java snippets compiled | design section only | all technical pages |
| Your own check | — | You can answer each top-40 question aloud in 60 seconds |

Re-run the same review (same five checks) **after Phase 2** and **after Phase 4**, so the scores are comparable.

---

## 9. Questions for the owner

1. **Priority:** should **banking + career** move ahead of Java/Spring in Phase 2, if a real interview is close?
2. **Language:** keep TypeScript as a second tab on design and architecture pages, or switch to **Java only**?
3. **Cambodian facts:** can you confirm NBC and Bakong details from official PDFs (the sites block automated download)?
4. **Speaking drills:** would short **audio** model answers help, or is text enough?
5. **Who does the work:** you, Claude worker agents (one section per brief, as `AGENTS.md` describes), or both?
