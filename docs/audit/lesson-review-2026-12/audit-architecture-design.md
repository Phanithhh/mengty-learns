# Audit: `architecture/` (32 pages) and `design/` (20 pages)

Date: 2026-12-16. Read-only audit. Repo: `D:\mengty\Projects\PD-ERP\mengty-learns-main`.
All paths below are relative to `content/docs/`. Line numbers are from the current files.
Learner target: mid-level Java backend at Cambodian banks and fintechs, including system design.

**How I scored.** Every page got a quick pass (frontmatter, TL;DR, headings, definitions, code language, quiz).
I read these ~12 pages in full: `event-driven-outbox`, `transactions-isolation`, `caching-redis`,
`queues-async`, `failure-modes-resilience`, `api-design`, `cqrs`, `event-sourcing`, `monolith-vs-microservices`,
`database-partitioning`, `database-indexing`, plus `solid` (S/L/D parts), `patterns-interview-cheatsheet` (tables),
`singleton-and-why-not` (Java part), `strategy` (head).
"Unverified" marks facts I did not re-check against the source today.

Axes: **M** meaning, **C** clarity, **I** interview, **P** practice, **X** correctness (1 = poor, 5 = excellent).

## Summary

| Section | M | C | I | P | X |
|---|---|---|---|---|---|
| architecture (31 scored) | 3.7 | 3.2 | **1.3** | 2.0 | 3.7 |
| design (19 scored) | 3.9 | 3.4 | 3.2 | 2.4 | 4.2 |

- **Architecture is accurate but not interview-ready.** None of its 32 pages has a "Say it in an interview" answer,
  follow-ups, or junior-vs-senior depth. No page teaches the design-interview method. That method lives in
  `career/system-design-framework`, and no architecture page links to it.
- **Architecture is TypeScript and Postgres only.** All 31 architecture code blocks are TS, SQL, GraphQL or Protobuf. There is no Java block.
  The site already has Java versions in `spring/`, `sql/`, `banking/` and `java/`. Architecture links to none of them.
- **Design is split in two.** The new top part of each pattern page ("Remember it" plus a 30-second answer) uses Java,
  Spring and banking. The body (problem, flow, code) still uses a TS DevOps example. The spoken answer and
  the worked example tell different stories.

## (a) Score table

Scores are written as M/C/I/P/X.

### architecture/

| Page | M/C/I/P/X | Note |
|---|---|---|
| index | n/a | Navigation only |
| layered | 4/3/1/3/4 | Fowler layering correct; no `## TL;DR`; lab now exists |
| hexagonal | 5/3/1/3/4 | Intent matches Cockburn; no `## TL;DR` |
| onion | 4/3/1/2/3 | Palermo rings OK; Flow return path still odd (L90-91) |
| clean | 4/3/1/2/4 | Martin's 4 circles + Dependency Rule correct |
| compare-styles | 4/3/2/2/4 | Good table; no `## TL;DR`; old Flow bug fixed |
| dependency-inversion | 4/3/1/2/4 | Only 3 cards; Martin's 2nd clause ("abstractions not on details") missing |
| vertical-slice | 4/3/1/2/4 | Bogard cited; fine |
| modular-monolith | 4/3/1/2/4 | Fine; no Spring Modulith / ArchUnit mention |
| monolith-vs-microservices | 3/4/2/2/3 | Team-size numbers unsourced (L47); "Sagas" named, no page |
| choosing-an-architecture | 3/3/2/2/4 | Generic; no interview frame |
| ddd-essentials | 3/3/1/2/4 | No core/supporting/generic subdomains; partial context-map list |
| ddd-tactical | 3/3/1/2/4 | Missing Vernon's aggregate rules; old Flow bug fixed |
| cqrs | 4/4/2/2/4 | Correct per Fowler; no CQS (Meyer) origin |
| event-driven-outbox | 4/3/1/2/4 | Correct; no consumer "inbox" code, ordering, or saga link |
| event-sourcing | 3/3/1/1/3 | "Banking ledgers" claim needs nuance (L34); no Flow; short |
| caching-redis | 3/4/1/2/3 | Write-through called "consistent"; Redis locks with no caveat |
| database-indexing | 4/3/1/2/3 | Leftmost-prefix rule outdated for PG 18+ skip scan |
| database-partitioning | 3/3/1/2/4 | No partitioning vs sharding terms; PG 17 vs 19 version mismatch |
| normalization-vs-denormalization | 3/3/1/2/4 | 3NF defined loosely ("one place"), not Codd's definition |
| transactions-isolation | 4/4/2/2/3 | Postgres-only table presented as general; no JPA `@Version` |
| orm-pitfalls | 3/3/1/2/4 | Prisma/Drizzle; Java learner needs JPA (it exists in `spring/`) |
| schema-migrations | 4/3/1/2/4 | Expand/contract correct; no Flyway link |
| error-handling-logging | 3/3/1/2/4 | TS `Result<T,E>`; Java uses exceptions plus problem details |
| failure-modes-resilience | 4/4/2/2/3 | Card contradicts code on 429; breaker order differs from Resilience4j |
| performance-budget | 3/3/1/2/3 | "Erodes by 200 ms per sprint" (TL;DR) is unsourced |
| queues-async | 3/4/1/2/3 | Check-then-act idempotency; no delivery-semantics table; no outbox link |
| api-design | 4/3/2/2/3 | Idempotency flow misses the concurrent duplicate case |
| graphql-trade-offs | 4/3/1/2/4 | DataLoader, depth limits correct |
| grpc-protobuf | 4/3/1/2/4 | Gotcha says "HTTP/1.1 L4" but means HTTP/2 (L91) |
| rest-graphql-grpc-decision | 4/3/2/2/4 | Good decision guide |
| c4-model | 5/4/1/2/4 | Correct per Simon Brown; FlowNode/C4DiagramNode mismatch still open |

### design/

| Page | M/C/I/P/X | Note |
|---|---|---|
| index | n/a | Navigation |
| oop-pillars | 5/4/5/4/5 | Best page: Java, banking, junior vs senior, practice |
| solid | 4/4/5/4/4 | SRP "actor" correct; LSP misses Liskov-Wing contract rules |
| patterns-interview-cheatsheet | 4/4/5/4/4 | Strong; does not say it covers 19 of the 23 GoF patterns |
| singleton-and-why-not | 5/4/4/2/5 | Enum, holder, DCL with `volatile`: all correct |
| proxy | 5/4/4/2/5 | JDK vs CGLIB, self-invocation: correct |
| adapter | 4/4/4/2/4 | Spoken answer is SMS vendor (Java); body is `BlobStore` (TS) |
| decorator | 4/4/4/2/4 | Java I/O example in table; body TS `HttpClient` |
| observer | 4/4/4/2/4 | `AFTER_COMMIT` listener shown as safe; not durable (L246) |
| strategy | 4/3/4/2/4 | Answer = `FeeRule` (Java); body = `DeployStrategy` (TS) |
| bridge | 4/3/3/3/4 | Intent is Shvets' wording, not GoF's |
| factory-method | 3/3/3/2/4 | Intent mixes in "concrete factories" (L56) |
| mediator | 4/3/3/2/4 | Body is a TS deploy example |
| state-machines | 4/3/3/2/4 | Good union-vs-GoF-State note; TS only |
| dependency-injection | 4/3/3/2/4 | Has a Java section; duplicates `spring/dependency-injection` |
| pattern-relations | 4/3/2/2/4 | TS body; no spoken answer |
| composition-vs-inheritance | 3/3/1/2/4 | TS mixins; no Java example; no Bloch or GoF quote |
| anti-patterns | 3/3/1/2/4 | Generic list; no Java/banking smells; few sources |
| use-case-and-class-design | 3/3/1/2/4 | No Cockburn/Jacobson source; no LLD interview method |
| yagni-kiss-dry | 4/3/1/2/4 | DRY not sourced to Hunt and Thomas |

## (b) Top 15 findings

P1 = fix before the next interview-prep cycle. P2 = this month. P3 = polish.

| # | Where | Finding | Fix | Prio |
|---|---|---|---|---|
| 1 | all 32 `architecture/*` | No spoken answer, follow-ups, or junior-vs-senior depth anywhere (grep "interview" = 0 hits) | Add the same "Say it (30 s)" callout and "Follow-ups" used in `design/` | P1 |
| 2 | `architecture/` (whole) | No repeatable system-design method; no link to `career/system-design-framework` | Add a "How to use this in a design interview" box to `index.mdx` and the 10 key pages | P1 |
| 3 | `failure-modes-resilience.mdx:19` vs `:136` | Card says "never retry 4xx". The code retries 429 (correctly). 408 is also retryable. | Card: "never retry 4xx except 408/429 (honour `Retry-After`)" | P1 |
| 4 | `failure-modes-resilience.mdx:109,254-256` | "Breaker wraps retries" is shown as the only right order. Resilience4j's default aspect order puts Retry **outermost**: Retry(CircuitBreaker(RateLimiter(TimeLimiter(Bulkhead)))). The page never names Resilience4j and never explains half-open. *(Unverified today; check the Resilience4j Spring Boot docs)* | Explain both orders. Show the Resilience4j order and how to stop retries on an open breaker (`CallNotPermittedException`). Add the half-open state. | P1 |
| 5 | `transactions-isolation.mdx:55-59` | The isolation table is true for **PostgreSQL** only, but reads as general. SQL-standard RR allows phantoms. MySQL InnoDB RR does **not** stop lost updates. Oracle has no RR, and its SERIALIZABLE is snapshot isolation (write skew possible). Banks often run Oracle. *(DDIA ch. 7; Oracle part unverified today)* | Label the table "PostgreSQL". Add a 3-row table for MySQL, Oracle and Postgres. Link `sql/oracle-for-postgres-users`. | P1 |
| 6 | `transactions-isolation.mdx:61-63` | No Java: no `@Transactional`, JPA `@Version` / `OptimisticLockException`, or retry on 40001 in Spring. All of this exists in `spring/transactional` and `sql/lost-update-and-locks`. | Add a "In Java/Spring" box with links. Add a write-skew example (on-call doctors or two withdrawals). | P1 |
| 7 | `api-design.mdx:89-92` | Idempotency steps miss two things. (a) Two **concurrent** requests with the same key both run: insert the key row first (unique constraint, "in progress") and return 409 to the second. (b) Storing the key in Redis is not atomic with the DB write. The IETF draft `draft-ietf-httpapi-idempotency-key-header` uses 409 for "still processing" and 422 for "reused with a different payload". *(Draft status unverified)* | Rewrite as 4 steps and link `banking/idempotency-keys`, which already does this with MiniBank. | P1 |
| 8 | `queues-async.mdx:98-103` | The worker checks the key, does the side effect, then records the key. This is check-then-act: a crash in the middle sends a duplicate. `Set` in memory is fine only as a sketch. | Say it plainly: record the key and the DB effect in **one transaction**. For external effects (email, card charge), pass the key to the provider. Name the pattern "idempotent consumer / inbox". | P1 |
| 9 | `queues-async.mdx`, `event-driven-outbox.mdx` | No delivery-semantics table (at-most, at-least, "effectively once"). No ordering, partitions or consumer groups. No Kafka vs RabbitMQ. `queues-async` L75 has the API "persist a job to the queue" (a dual write) and never links the outbox page. | Add a semantics table. Explain that Kafka's exactly-once covers Kafka-to-Kafka only. Add a partition-key ordering note. Cross-link the outbox page. | P1 |
| 10 | `caching-redis.mdx:50,55,134` | L50: write-through "stays consistent" is wrong; the two writes are not atomic. L55: "delete after update" still races with a stale read-fill. L134: suggests Redis for distributed locks, with no lease or fencing-token caveat (Kleppmann vs Redlock). Cache penetration and hot keys are missing. | Use "stays warm, not strictly consistent". Add the stale-fill race and fixes (short TTL, versioned keys, delayed double delete). Add a lock warning with fencing tokens. | P2 |
| 11 | `database-indexing.mdx:14,55` | "A query on `created_at` alone cannot use `(org_id, …)`" is outdated for PostgreSQL 18+, which added B-tree **skip scan**. The page claims PG 19. *(Unverified today; check the PG 18 release notes)* | Use "usually cannot; PG 18+ can skip-scan when the leading column has few distinct values". | P2 |
| 12 | `database-partitioning.mdx:1-36` | Single-node table partitioning only. In DDIA "partitioning" means **sharding**, so interviewers will mean that. Sharding, shard keys, consistent hashing and rebalancing are missing. Also, `tested_with` says PG 17, while sibling pages say 19. | Add a "Partitioning vs sharding" box and a link to a new sharding page. Align versions. | P2 |
| 13 | `ddd-tactical.mdx:15-16,69` | Aggregates are defined, but Vernon's 4 rules are missing: model true invariants, keep aggregates small, reference other aggregates by ID, change one aggregate per transaction (eventual consistency between them). These are the standard follow-ups. | Add the 4 rules plus a banking example (Account vs Transfer). | P2 |
| 14 | `design/strategy.mdx:44` vs `:59-61` (same at `adapter`, `decorator`, `observer`, `mediator`, `factory-method`, `bridge`) | The spoken answer uses Java/Spring (`FeeRule`, `SmsSender`), but the problem, Flow and code use a TS DevOps example (`DeployRunner`, `BlobStore`). The learner cannot reuse the worked code in an interview. | Port each body to the same Java banking example as its answer. Keep TS as a collapsed tab, or drop it. | P1 |
| 15 | `design/solid.mdx:223-226` | LSP is given only as "keep the promise". The Liskov-Wing (1994) rules that interviewers probe are missing: preconditions not stronger, postconditions not weaker, invariants kept, history constraint. The page cites the paper but does not use it. | Add a 4-row table of these rules with one Java line each. Also add Martin's 2nd DIP clause at L348. | P2 |

**Also noted** (smaller):
- `design/observer.mdx:246`: `@TransactionalEventListener(AFTER_COMMIT)` is not durable. A crash after the commit loses the SMS. Say so and link the outbox page.
- `design/factory-method.mdx:56`: GoF intent is "let subclasses decide which class to instantiate". "Or concrete factories" blurs it with Simple Factory and Abstract Factory.
- `design/bridge.mdx:55`, `mediator`, `observer`: intents follow refactoring.guru, not GoF. No pattern page cites Gamma et al. (1994). Add the one-line GoF intent as a quote.
- `design/patterns-interview-cheatsheet.mdx:117-123`: "the 3 Cs" lists 19 patterns. It omits Flyweight, Interpreter, Memento and Visitor without saying so. Add "GoF has 23; these 4 are rare in interviews".
- `design/composition-vs-inheritance.mdx`: TS mixins don't help a Java learner. Use Bloch's *Effective Java* Item 18 (`InstrumentedHashSet`, the classic fragile-base-class case) and the GoF quote "favor object composition over class inheritance".
- `architecture/event-sourcing.mdx:34`: most bank ledgers are append-only double-entry journals, not event-sourced aggregates. Link `banking/double-entry-ledger`. The "90% of apps" claim (L31) is opinion; move it to `<MyTake>`.
- `architecture/grpc-protobuf.mdx:91`: the gotcha is labelled "HTTP/1.1 L4 load balancing" but describes HTTP/2.
- `architecture/monolith-vs-microservices.mdx:47`: team-size bands (1–3, 2–30+, 30+) are unsourced.
- `architecture/api-design.mdx:13`: "OpenAPI 3.2.1" is unverified (3.2.0 was the latest I know of).

## (c) Old backlog items for these sections

| ID | Item | Status now |
|---|---|---|
| CNT-002 | compare-styles Flow response edges | **Fixed** (L141, L164 end at `http`) |
| CNT-003 | Missing labs `arch-order-service`, `bridge-pattern-ts` | **Fixed** (both in `labs/`) |
| CNT-005 | schema-v2, cards, Quiz on 6 pages | **Fixed** (cards + Quiz present). But `layered`, `hexagonal`, `compare-styles`, `dependency-inversion` still have **no `## TL;DR`** (rule §1.2) |
| CNT-008 | TS `5.x` → `7.0.2` | **Fixed** for the 5 pages |
| CNT-010 | Bridge original domain | **Fixed** (`OrderExporter` / `PostgresDriver`) |
| CNT-104 | ddd-tactical Flow agg→repo | **Fixed** (L90-96) |
| CNT-112 | `## TL;DR` on 5 design pages | **Fixed** |
| CNT-113 | `ServiceLocator` snippet `not run` | **Fixed** (`dependency-injection.mdx:109`) |
| CNT-114 | caching-redis SET OK vs Hit | **Fixed** (L82-85) |
| CNT-114 | onion Flow retrace `domsvc` | **Partly open.** L90 `domsvc->ui` labelled "DIP", then L91 response `ui->appsvc`. The response still goes through the outer ring backwards and reads as confusing. |
| CNT-122 | adapter power-plug analogy | **Open** (`adapter.mdx:42,90`; cheatsheet L141 uses it too) |
| CNT-122 | "Dogmatically" capital D | **Open** (`composition-vs-inheritance.mdx:112`) |
| CNT-122 | `maxAttempts >= 1` guard | **Open** (`decorator.mdx:170-184`: `maxAttempts = 0` throws `undefined`) |
| CNT-122 | factory-method `category: 'edge'` | **Open** (`factory-method.mdx:109,133`) |
| CNT-123 | c4-model `FlowNode` vs `C4DiagramNode` | **Open** (`c4-model.mdx:122,126`) |
| CNT-123 | `tested_with: typescript` on pages with no TS run | **Open** (`monolith-vs-microservices.mdx:10-11` has no code; `queues-async.mdx:11` code is "not run") |

## (d) Coverage gaps, ranked by interview frequency

First I checked the whole site. Several topics exist **outside** these sections; for those the gap is only a missing link.

| Rank | Topic | Exists now? | Action |
|---|---|---|---|
| 1 | Design a money transfer / payment system (end to end) | Partly: `career/system-design-framework` L165 (short), `banking/safe-money-transfer`, `banking/payment-states-and-timeouts` | New `architecture/design-a-payment-system`. Use the full method: requirements → estimates → API → data model → design → deep dive (idempotency, ledger, outbox, reconciliation) → trade-offs |
| 2 | Saga (orchestration vs choreography, compensation) vs 2PC/XA | **Missing.** Named only in `monolith-vs-microservices:44`, `mediator`, the cheatsheet | New page. Source: microservices.io "Saga"; Garcia-Molina and Salem 1987 |
| 3 | CAP / PACELC and consistency models (linearizable, read-your-writes, eventual) | **Missing** in architecture. "CAP" appears only in `foundations/backups-and-dr` and `platform/vault-secrets` | New page. Sources: Gilbert and Lynch 2002, Brewer 2012 "CAP twelve years later", Abadi (PACELC), DDIA ch. 9. Stress that "pick 2 of 3" is a misreading |
| 4 | Message delivery semantics, ordering, Kafka partitions and consumer groups | Thin (see finding 9) | Extend `queues-async` or add `architecture/kafka-essentials` |
| 5 | Idempotency (API + consumer) | Exists: `banking/idempotency-keys` | Link from `api-design`, `queues-async`, `failure-modes-resilience` |
| 6 | Replication, read replicas, replication lag | Mentioned only | New page or a section in partitioning/sharding |
| 7 | Sharding and consistent hashing | Only in `career/system-design-url-shortener` | New page (finding 12) |
| 8 | Distributed locks (leases, fencing tokens) and leader election | **Missing.** One line in caching-redis | New short page. Sources: Kleppmann "How to do distributed locking", DDIA ch. 8 |
| 9 | Rate limiter design (distributed, Redis + Lua, token bucket) | Exists: `security/rate-limiting` | Add a link and a "design a rate limiter" interview frame |
| 10 | Double-entry ledger | Exists: `banking/double-entry-ledger` | Link from `event-sourcing`, `transactions-isolation` |
| 11 | Observability (RED/USE, tracing, correlation IDs) | Exists: `foundations/observability`, `platform/*` | Link from `error-handling-logging`, `monolith-vs-microservices` |
| 12 | API versioning and backward compatibility | Thin (`api-design` §6, 3 bullets) | Expand: deprecation, `Sunset` header, consumer-driven contract tests |
| 13 | Low-level design (OOD) interview: ATM, parking lot, class diagrams | **Missing.** `use-case-and-class-design` has no interview method | Add an LLD method plus one banking worked example (ATM withdrawal) |
| 14 | Batch / end-of-day jobs, reconciliation at scale | Exists: `banking/reconciliation` | Link only |
| 15 | Webhooks (signing, retries, replay) | **Missing** | Small page; fits KHQR/Bakong callbacks |

## (e) Systemic issues and reusable fixes

1. **Architecture has no interview layer.** Fix: one shared MDX block on every architecture page, the same one `design/`
   already uses. It holds a 30-second answer (definition → why → example → trade-off/when not), 3 follow-ups,
   and a "junior says / senior adds" pair. Add a CI lint: a page with `kind: concept` in `architecture/` must contain `Say it in an interview`.
2. **Two languages, two stories.** Pattern and architecture bodies are TS/DevOps; the learner and the new answers are Java/banking.
   Fix: one shared Java example domain (MiniBank: `Transfer`, `FeeRule`, `SmsSender`, `Account`) for every pattern
   and style page. Take code from `labs/minibank` so it is tested (rule §1.4). Put TS in a collapsed tab, or drop it.
3. **Islands, not a curriculum.** `architecture/` and `design/` never link to `java/`, `spring/`, `sql/`, `banking/` or `career/`.
   There are duplicate pairs with different depth: `transactions-isolation` ↔ `sql/lost-update-and-locks`, `sql/deadlocks`;
   `database-indexing` ↔ `sql/reading-explain`; `api-design` ↔ `banking/idempotency-keys`, `sql/keyset-pagination`;
   `orm-pitfalls` ↔ `spring/jpa-fetching-n-plus-one`; `design/dependency-injection` ↔ `spring/dependency-injection`.
   Fix: for each pair, choose a "concept" page and an "in Java" page and link both ways (a `related` slug plus a
   "Java version" callout). A link checker can require at least one cross-section `related` slug.
4. **Definitions follow refactoring.guru, not the primary source.** No pattern page cites GoF. LSP skips the Liskov-Wing rules,
   3NF skips Codd, and DDD skips Vernon's aggregate rules. Fix: every concept page opens with a quoted one-line
   primary-source definition plus the citation, then a plain-English version. Interviewers reward the canonical wording.
5. **Practice is a 2–3 question quiz only.** No architecture page has a practice problem with a model answer.
   Fix: add a "Practice: solve it, then explain it" section (as in `oop-pillars:450`) with one scenario and a model answer.
   On system pages, make it a mini design prompt (e.g. "Design idempotent transfer retries for KHQR callbacks").

Unverified items in this report: Resilience4j default aspect order, PostgreSQL 18 skip scan, Oracle isolation
behaviour, IETF idempotency draft status codes, OpenAPI 3.2.1, Prisma 8.x. Check each before you change a page.
