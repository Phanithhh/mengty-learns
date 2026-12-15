# Banking backend plan: Java, SQL, Spring and banking systems

> Goal: one learning path that takes a working web developer to **mid-level Java backend engineer in banking or fintech**.
> Status: **plan only** (2026-12-15). Page work starts after the owner approves §8.
> Rules: `AGENTS.md`, `CONTENT-PLAN.md` §1 and `DIAGRAM-RULES.md` all apply.
> This repo is public. Nothing here may contain salary data, self-assessments, employer details or job-application notes.

## 1. Why this path, and why now

**The gap.** The site covers architecture, security, DevOps, interviews and English well. It has **no** Java, Spring or SQL page. Those are the subjects banks test first.

**What Cambodian bank postings ask for** (read on 2026-12-15):

| Posting | What it asks for | Source |
|---|---|---|
| Wing Bank, Senior Backend Developer (Java) | Java and Spring, SQL, normalisation and performance, SOLID, unit and automated tests, code review, releases, basic microservices, cloud familiarity. Jenkins and CI/CD are a plus | [posting](https://www.wingbank.com.kh/en/careers/senior-backend-developer-java) |
| KB PRASAC Bank, Senior Digital Backend Development Officer | 2–3 years, Java/Spring Boot or similar, REST APIs, server administration, vulnerability assessment, good English | [posting](https://www.kbprasacbank.com.kh/en/career/senior-digital-backend-development-officer/) |
| DGB Bank, Fresh Software Developer | OOP, Java, JavaScript, SQL, Spring (a plus), PostgreSQL/MySQL/Oracle, Git, Linux | [posting](https://www.dgbbank.com.kh/wp-content/uploads/2026/02/JD-Fresh-Software-Developer.pdf) |

This is a small sample, not a market survey. It sets the order of work: **Java, SQL and Spring first, then banking correctness, then delivery.** None of the three names Kafka or Kubernetes, so neither gets a new page here.

**What the regulator asks for.** The National Bank of Cambodia issued its *Technology and Cyber Risk Management Guidelines* (TCRMG) in **January 2026**, replacing the 2019 guidelines. Many clauses turn directly into developer work:

| Clause | Requirement, in short | Becomes |
|---|---|---|
| 3.6.4–3.6.6 | Changes are tested, approved, and have a backup and a rollback plan | `banking/change-and-release` |
| 3.7.1–3.7.3 | Separate environments. No one person can develop, compile and move code between them | `banking/change-and-release` |
| 4.3.7 | Whoever starts a transaction can't also verify it | `banking/maker-checker` |
| 4.10.6–4.10.10 | Protected logs with user, time and result. Critical-system user activity kept at least 3 years | `banking/audit-trail` |
| 4.11.5–4.11.8 | Security requirements set early, source review for critical apps, and tests of logic, security and performance | `banking/regulation-for-developers` |
| 5.1.1–5.1.2, 5.2.3 | Two-factor login for internet banking, short-lived OTPs, MFA for high-value transfers "whenever possible" | `banking/step-up-authentication` |
| 6.2.3, 6.2.5, 6.2.9 | Expiring API tokens, fast revocation, versioned APIs | `banking/regulation-for-developers` |

Source: [TCRMG, January 2026 (public mirror)](https://data.opendevelopmentcambodia.net/en/dataset/27b09d99-2577-49e7-a47e-ce2298c0c445/resource/befeafa2-8e1a-4eab-8ff3-b2c56237d8e0/download/national_bank_of_cambodia_tcrmg_2026.pdf). The central bank's own link returned 404 on 2026-12-15. Quote clause numbers, paraphrase the text, and never present a page as legal or compliance advice.

## 2. How these pages are written: author first

Interviews test recall and explanation. A page that an agent wrote doesn't build either one. So these sections use a different workflow:

| Step | Who | Output |
|---|---|---|
| 1. Study the official docs and build the lab step | Author | Working code and rough notes |
| 2. Write the TL;DR, "why" and gotchas from memory | Author | Draft in the author's words |
| 3. Check facts, links, versions and edge cases | Agent | A list of problems, not a rewrite |
| 4. Add template parts, the `<Flow>`, quiz and cards | Agent | Complete page |
| 5. Explain the page aloud for 2 minutes without notes | Author | Publish, or go back to step 2 |

- **Core pages (★) must follow every step.** Agents may draft the other pages, and the author reviews them.
- Lab business logic is written by the author. Agents may write the build files, CI and review comments.
- The existing `/review` cards do the spaced repetition. Practice testing and spaced practice have strong research support ([review](https://www.nature.com/articles/s44159-022-00089-1)).

## 3. Structure: a fifth track

| Track | Promise | Sections |
|---|---|---|
| **Banking Backend** (new) | "Move money safely" | `java` · `sql` · `spring` · `banking` |

A separate track keeps the whole path in one place. The alternative is adding the sections to Design & Code, which would double that track and hide the path.

Code needed (task B0): four section icons and one track icon, entries in `SECTION_ICON_NAMES`, `SECTION_COPY` and `TRACK_DEFINITIONS`, four `meta.json` files and landing pages, and a home layout that works with five tracks at 360px and 1280px. The learning map already follows sidebar order for nested sections, but these sections are flat, so it will sort them by `level`.

## 4. Versions

Checked on [endoflife.date](https://endoflife.date/spring-boot) on 2026-12-15. Check again when each page is written.

| Tool | Use | Why |
|---|---|---|
| Java | 25 (LTS), with notes on 17 and 21 | Banks often run older LTS versions |
| Spring Boot | 4.2 | Free support until 2027-12-31. **4.0 loses free support on 2026-12-31** and 3.5 already has |
| PostgreSQL | 18 | 19.0 came out on 2026-11-19. Move once its first patch releases are out |
| Keycloak | Latest 26.x | Only the newest minor gets free fixes |

Machine setup: the local JDK is 21, so install JDK 25 or build in a container before B1. `tested_with` lists only what actually ran.

## 5. Page map (46 new pages)

**★** = core page, author first. **Kind:** N note · C concept with a `<Flow>` · S cheatsheet · D decision · L lab.
"Links to" lists pages that already cover the general idea. New pages teach only the Java, SQL or banking part and link to the rest.

### 5.1 `java` (12)

| # | Page | Kind | Focus | Links to |
|---|---|---|---|---|
| 1 | `java/java-for-typescript-developers` | N | What carries over from TypeScript/Node and what doesn't | — |
| 2 | `java/jvm-compile-and-run` | C | Source → bytecode → JIT. Stack, heap and GC at interview depth | — |
| 3 | `java/types-strings-and-equality` ★ | N | Primitives, `==` vs `equals`, pass-by-value, String immutability | — |
| 4 | `java/money-with-bigdecimal` ★ | N | Why not `double`; scale, rounding, splitting with no lost cent | — |
| 5 | `java/collections-and-hashmap` ★ | C | Flow: key → hash → bucket → `equals`. Choosing a collection | — |
| 6 | `java/equals-hashcode-records` ★ | N | The contract, records, mutable-key bugs | — |
| 7 | `java/exceptions` ★ | N | Checked vs unchecked, try-with-resources, domain errors | `craft/error-handling-patterns` |
| 8 | `java/generics-streams-optional` | N | Type erasure, stream vs loop, where `Optional` belongs | — |
| 9 | `java/concurrency-basics` ★ | C | Race conditions, atomics, locks, executors, virtual threads | — |
| 10 | `java/unit-testing-junit` ★ | N | JUnit, AssertJ, Mockito, naming tests by behaviour | `process/testing-strategy` |
| 11 | `java/debugging-stack-traces` | N | Reading "Caused by", breakpoints, thread and heap dumps | `craft/debugging-method` |
| 12 | `java/java-interview-cheatsheet` | S | 15 short answers, and what changed across 8, 11, 17, 21 and 25 | `career/interview-loop` |

### 5.2 `sql` (9)

| # | Page | Kind | Focus | Links to |
|---|---|---|---|---|
| 1 | `sql/joins-and-grouping` ★ | N | INNER vs LEFT, WHERE vs HAVING, NULL traps | — |
| 2 | `sql/window-functions` ★ | N | Running balance, ranking, top-N per group | — |
| 3 | `sql/constraints-and-schema` ★ | N | CHECK, UNIQUE, FK and `numeric` as the last line of defence | `architecture/normalization-vs-denormalization` |
| 4 | `sql/reading-explain` ★ | C | Flow: query → plan → index → plan again | `architecture/database-indexing` |
| 5 | `sql/lost-update-and-locks` ★ | C | Two sessions overdraw an account, then four fixes compared | `architecture/transactions-isolation` |
| 6 | `sql/deadlocks` ★ | C | Opposite lock order, then consistent order | `architecture/transactions-isolation` |
| 7 | `sql/keyset-pagination` | N | Why OFFSET gets slow on transaction history | `architecture/api-design` |
| 8 | `sql/oracle-for-postgres-users` | S | Dialect differences and a first PL/SQL procedure | — |
| 9 | `sql/ten-banking-queries` ★ | L | Ten exercises with hidden solutions, on the lab schema | — |

### 5.3 `spring` (13)

| # | Page | Kind | Focus | Links to |
|---|---|---|---|---|
| 1 | `spring/dependency-injection` ★ | C | Container, beans, constructor injection, scopes | `design/dependency-injection` |
| 2 | `spring/auto-configuration-and-config` | N | Starters, profiles, typed config, overriding defaults | — |
| 3 | `spring/request-lifecycle` ★ | C | Filters → DispatcherServlet → controller → service → database | `foundations/networking-basics` |
| 4 | `spring/validation-and-problem-details` ★ | N | Format rules vs business rules, RFC 9457 errors | `architecture/api-design` |
| 5 | `spring/proxies-and-aop` ★ | C | Why self-invocation skips the proxy | `design/proxy` |
| 6 | `spring/transactional` ★ | C | Boundaries, rollback rules, propagation, no remote calls inside | `architecture/transactions-isolation` |
| 7 | `spring/jpa-persistence-context` ★ | C | Entity states, dirty checking, flush, **stale reads before a lock** | `architecture/orm-pitfalls` |
| 8 | `spring/jpa-fetching-n-plus-one` ★ | N | Find it with a query-count test, then fix it | `architecture/orm-pitfalls` |
| 9 | `spring/connection-pool` | N | Pool timeouts and how long transactions cause them | `architecture/failure-modes-resilience` |
| 10 | `spring/flyway-migrations` | N | Versioned SQL, expand and contract | `architecture/schema-migrations` |
| 11 | `spring/security-filter-chain` ★ | C | JWT validation, 401 vs 403, deny by default | `security/authn-vs-authz`, `security/sessions-vs-jwt` |
| 12 | `spring/object-level-authorization` ★ | N | Stop customer A reading customer B's data, with a test matrix | `security/owasp-top-10` |
| 13 | `spring/testing-with-testcontainers` ★ | N | Slices vs full tests, real PostgreSQL, concurrency tests | `process/testing-strategy` |

### 5.4 `banking` (12)

| # | Page | Kind | Focus | Links to |
|---|---|---|---|---|
| 1 | `banking/how-a-bank-system-fits-together` | C | Channels, core banking, payments, end-of-day | — |
| 2 | `banking/double-entry-ledger` ★ | C | Debits, credits, and balances you can prove | — |
| 3 | `banking/safe-money-transfer` ★ | C | The full transfer: check, lock, post, audit, commit | `architecture/transactions-isolation` |
| 4 | `banking/idempotency-keys` ★ | C | Double tap → one payment. The database constraint is the guarantee | `architecture/api-design` |
| 5 | `banking/payment-states-and-timeouts` ★ | C | A timeout isn't a failure: the UNKNOWN state and recovery | `design/state-machines` |
| 6 | `banking/reconciliation` ★ | C | Comparing balances with the ledger, and records with a partner | — |
| 7 | `banking/audit-trail` | N | What to record and protect (TCRMG 4.10) | `architecture/error-handling-logging` |
| 8 | `banking/maker-checker` | C | Two-person approval enforced on the server (TCRMG 4.3.7) | `design/state-machines` |
| 9 | `banking/step-up-authentication` | C | Stronger checks for high-value actions (TCRMG 5.1–5.2) | `security/keycloak-realms-clients-roles` |
| 10 | `banking/khqr-and-bakong-overview` | N | Concepts only, from official documents | — |
| 11 | `banking/change-and-release` | N | Approvals, separated duties, rollback (TCRMG 3.6–3.7), Jenkins stages | `ci-cd/deploy-and-rollback` |
| 12 | `banking/regulation-for-developers` | S | TCRMG clause → what you build → how you prove it | `security/compliance-pci-gdpr-soc2`, `security/asvs-5-overview` |

### 5.5 Existing sections

Interview material mostly extends pages that already exist, so this adds only one new page.

| Page | Change |
|---|---|
| `career/java-backend-interview` (new, not counted in the 46) | Written test, panel and scenario rounds, with a scoring rubric |
| `career/system-design-framework` | Add a second worked example: fund transfer |
| `career/story-bank` | Add prompts for production incidents |
| `craft/working-with-ai-assistants` | Add "keep your own skills": the 15/30-minute stuck rule and hint-only prompts |
| `english` waves E3–E5 | Add project walk-through and trade-off phrases to the existing syllabus. No separate section |

## 6. Labs: one project that grows

`labs/minibank` is a small teaching bank. Every page above takes its code from a tagged step, so examples are real and tested.

| Step | Adds | Proof |
|---|---|---|
| 1 | Plain Java: `Money`, `Account`, transfer rules | Unit tests |
| 2 | PostgreSQL schema, Flyway, the ten queries | Query tests |
| 3 | Spring Boot API: accounts and history | Web tests and error format |
| 4 | Transfers: locks, ledger, idempotency | **100 parallel transfers: no overdraft, ledger balances** |
| 5 | Security: Keycloak, ownership, maker-checker | Every endpoint × role × own/other data |
| 6 | Audit, outbox, reconciliation job | A planted mismatch is detected |
| 7 | Docker, Nginx, pipeline and scans | A clean clone starts with one command |

Cases the tests must cover, because simple designs get them wrong:

1. **Loading an account before locking it.** JPA may keep the first copy in memory, so the balance check can use old data. Lock first, or refresh after locking.
2. **The same idempotency key sent twice at once.** Both requests can pass the "already exists?" check. The unique constraint must decide, and the loser must return the winner's result.
3. **Daily limits across several accounts.** Locking one account doesn't protect a limit that belongs to the customer.
4. **Riel and dollars.** Riel amounts have no decimals here and dollars have two, so the currency must set the scale.

`Idempotency-Key` is still an [IETF draft](https://datatracker.ietf.org/doc/draft-ietf-httpapi-idempotency-key-header/), not a finished standard. Pages must say so.

CI: add a Java job to `labs.yml` that runs only when `labs/minibank/**` changes. Use fake data only, and no real bank names, hosts or credentials.

## 7. Waves

Pages follow the order in which they're needed, at about two per week.

| Wave | Content | Pages | Lab steps | Done when |
|---|---|---|---|---|
| **B0** | Track, icons, landing pages, lab skeleton, Java CI job | 0 | — | Five-track home page checked at both widths and themes |
| **B1** | `java` 1–10 | 10 | 1 | `Money` and `Account` tests pass; each ★ page explained aloud |
| **B2** | `sql` 1–7 and 9 | 8 | 2 | Lost update and deadlock shown live, then fixed |
| **B3** | `spring` 1–10 and 13 | 11 | 3 | API built from an empty project in 2 hours |
| **B4** | `banking` 1–6 | 6 | 4 | The 100-transfer test passes every time |
| **B5** | `spring` 11–12, `banking` 7–9 and 12 | 6 | 5–6 | Access matrix is green |
| **B6** | `java` 11–12, `sql` 8, `banking` 10–11, §5.5 changes | 5 | 7 | Clean-clone start and a full mock interview |

The total is 46 new pages plus `career/java-backend-interview`. Ship a MINOR release after B2, B4 and B6.

**If time runs short,** keep B1, B2, the ★ pages of B3, and `banking` 2–5. Drop `sql` 8 and `banking` 1, 10 and 11 first.

**Left out on purpose:** Kafka, service mesh, WebFlux, native images, core-banking products (T24, Flexcube) and hard algorithm problems.

## 8. Decisions for the owner

| # | Question | Recommendation |
|---|---|---|
| 1 | Fifth track, or sections inside Design & Code? | Fifth track |
| 2 | Author-first workflow for ★ pages? | Yes. It's the main reason to write them |
| 3 | Lab in this repo, or its own? | Build it here. Move it to its own repo at step 7, so it can also serve as a portfolio project |
| 4 | Order against the open S5/S6 showcase waves and English E2–E5? | B0–B2 first, then alternate |

## 9. Sources to start from

| Topic | Official source |
|---|---|
| Java | [dev.java](https://dev.java/learn/) · [Language specification](https://docs.oracle.com/javase/specs/) · [OpenJDK JEPs](https://openjdk.org/jeps/0) |
| SQL | [PostgreSQL isolation](https://www.postgresql.org/docs/current/transaction-iso.html) · [locking](https://www.postgresql.org/docs/current/explicit-locking.html) · [EXPLAIN](https://www.postgresql.org/docs/current/using-explain.html) · [window functions](https://www.postgresql.org/docs/current/tutorial-window.html) |
| Spring | [Framework](https://docs.spring.io/spring-framework/reference/) · [Boot](https://docs.spring.io/spring-boot/) · [Security](https://docs.spring.io/spring-security/reference/) · [Proxying](https://docs.spring.io/spring-framework/reference/core/aop/proxying.html) |
| Data access | [Hibernate](https://hibernate.org/orm/documentation/) · [Testcontainers](https://java.testcontainers.org/) |
| APIs | [RFC 9110](https://www.rfc-editor.org/rfc/rfc9110) · [RFC 9457](https://www.rfc-editor.org/rfc/rfc9457) |
| Security | [OWASP Top 10:2025](https://owasp.org/Top10/2025/) · [Cheat Sheets](https://cheatsheetseries.owasp.org/) |

**Still to verify:** the current official Bakong/KHQR developer documents. Searches found mostly unofficial SDKs and a 2021 guide, so `banking/khqr-and-bakong-overview` stays blocked until an official source is confirmed. Cambodia's personal data protection law was still a draft in the latest source found (July 2026), so check its status before mentioning it.
