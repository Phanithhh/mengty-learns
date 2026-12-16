# Audit: java, spring, sql, foundations (2026-12-16)

Scope: 44 content pages plus 4 `index.mdx` files in `content/docs/{java,spring,sql,foundations}`. This was a read-only audit.
Axes: **M** meaning, **C** clarity, **I** interview, **P** practice, **X** correctness. Scale: 1 = poor, 5 = excellent.
Method: I did a quick pass on every page. I deep-read about 12 pages: hashmap, equals, concurrency, jvm, exceptions, bigdecimal, DI, proxies, transactional, persistence context, N+1, pool, lost-update, deadlocks, joins, explain and networking.
A script counted cards, quiz questions, TL;DR length and sentences over 25 words for each page.

## Summary of averages

| Section | M | C | I | P | X |
|---|---|---|---|---|---|
| java (12) | 3.6 | 4.8 | 2.6 | 3.3 | 4.3 |
| spring (13) | 3.8 | 4.7 | 2.9 | 2.4 | 4.5 |
| sql (9) | 4.1 | 4.9 | 3.2 | 3.3 | 4.7 |
| foundations (10) | 3.7 | 2.3 | 1.9 | 2.7 | 4.0 |

## (a) Score table

### java

| Page | M | C | I | P | X / note |
|---|---|---|---|---|---|
| java-for-typescript-developers | 4 | 5 | 2 | 3 | 5. Good bridge page. No interview answer. |
| jvm-compile-and-run | 3 | 4 | 2 | 2 | 3. Says G1 is the default without the Serial fallback. No metaspace, generations, GC roots or ZGC. 1 quiz question. No `tested_with`. |
| types-strings-and-equality | 4 | 5 | 3 | 4 | 5. Solid. Could add the `-XX:AutoBoxCacheMax` nuance. |
| money-with-bigdecimal | 4 | 5 | 3 | 4 | 5. Best page in the track. Missing: the immutability trap (`a.add(b)` without assigning), `HashSet` vs `TreeSet` with scale, `long` minor units. |
| collections-and-hashmap | 3 | 4 | 2 | 3 | 3. The "worst case stays O(log n)" claim is too loose. No load factor, resize, capacity 16, null key, fail-fast iterators or `LinkedList`. |
| equals-hashcode-records | 3 | 5 | 3 | 4 | 4. Gives only the hash rule, not the 5-part contract. The `instanceof` advice is risky. No JPA-entity equals. |
| exceptions | 4 | 5 | 3 | 3 | 4. Card leaves out `Error` as unchecked. Quiz says 400 while the page says 422 for business rules. |
| generics-streams-optional | 4 | 5 | 2 | 4 | 5. No wildcards or PECS (a common question). |
| concurrency-basics | 3 | 5 | 2 | 3 | 4. No Java memory model, `volatile`, happens-before, deadlock or `CompletableFuture`. Pinning (fixed in JDK 24) is not mentioned. |
| unit-testing-junit | 4 | 5 | 3 | 4 | 4. JUnit "6.1.3" is unverified. No Mockito `verify` example. |
| debugging-stack-traces | 4 | 4 | 3 | 3 | 5. Accurate Hikari message. 1 quiz question. No `tested_with`. |
| java-interview-cheatsheet | 3 | 5 | 3 | 2 | 4. Only 15 questions and 3 cards. The ArrayList/LinkedList row links to a page with no LinkedList content. The 25 row omits JEP 506/511/513/519. |

### spring

| Page | M | C | I | P | X / note |
|---|---|---|---|---|---|
| dependency-injection | 3 | 5 | 2 | 2 | 5. IoC is never defined. No `@Qualifier`, multiple beans, circular dependencies or lifecycle. 1 quiz question. |
| auto-configuration-and-config | 4 | 5 | 2 | 2 | 5. `@Conditional*` is not named, but it is the core mechanism. |
| request-lifecycle | 3 | 4 | 2 | 2 | 4. No HandlerMapping, HandlerAdapter, `HandlerInterceptor` or message converters. "Filter vs interceptor" is a classic question. |
| validation-and-problem-details | 5 | 4 | 3 | 3 | 5. Precise RFC 9457 coverage. |
| proxies-and-aop | 2 | 5 | 3 | 2 | 4. "AOP" is in the title but aspect, advice, pointcut and join point are never defined. Only one fix is offered for self-invocation. |
| transactional | 4 | 5 | 3 | 2 | 4. No `UnexpectedRollbackException`, isolation attribute or NESTED. Does not say REQUIRES_NEW needs a second connection. 1 quiz question. |
| jpa-persistence-context | 3 | 4 | 3 | 3 | 4. Definition is loose and never uses the term "first-level cache". No flush modes, `persist` vs `merge`, or `save()` = merge. |
| jpa-fetching-n-plus-one | 4 | 5 | 4 | 3 | 4. Does not name `MultipleBagFetchException`. |
| connection-pool | 4 | 5 | 3 | 2 | 3. The connection-acquisition timing is likely wrong (F7). No sizing formula. |
| flyway-migrations | 4 | 5 | 3 | 2 | 5. Flyway "12.11" is unverified. |
| security-filter-chain | 4 | 4 | 3 | 2 | 5. Could mention audience (`aud`) validation. |
| object-level-authorization | 5 | 5 | 4 | 3 | 5. Strong page. |
| testing-with-testcontainers | 4 | 5 | 3 | 3 | 5. Good concurrency test. |

### sql

| Page | M | C | I | P | X / note |
|---|---|---|---|---|---|
| joins-and-grouping | 4 | 5 | 3 | 4 | 5. No FULL, CROSS or self join, UNION vs UNION ALL, or join algorithms. |
| window-functions | 4 | 5 | 3 | 4 | 5. The card's running balance leaves out `PARTITION BY account_id`. |
| constraints-and-schema | 4 | 5 | 3 | 3 | 5. Could add a `BEFORE TRUNCATE` statement trigger. |
| reading-explain | 4 | 5 | 3 | 3 | 4. The "before" plan comes from a different query (`created_at`). |
| lost-update-and-locks | 4 | 5 | 4 | 3 | 5. No `NOWAIT`/`SKIP LOCKED`. Plain SELECT not blocking (MVCC) is not stated. |
| deadlocks | 5 | 5 | 4 | 3 | 4. The retry sketch could catch `ConcurrencyFailureException` or use Spring 7 `@Retryable`. |
| keyset-pagination | 4 | 5 | 3 | 3 | 5. Good. |
| oracle-for-postgres-users | 4 | 4 | 3 | 2 | 4. Not run. No 23ai notes (BOOLEAN, SELECT without FROM). 3 cards. |
| ten-banking-queries | 4 | 5 | 3 | 5 | 5. Best practice page. 3 cards. |

### foundations

| Page | M | C | I | P | X / note |
|---|---|---|---|---|---|
| networking-basics | 3 | 2 | 2 | 2 | 3. The diagram shows DNS as a layer under TCP. The TL;DR is 45 words. HTTP methods and status classes are missing. |
| linux-processes-signals | 3 | 2 | 2 | 3 | 4. "Linux sends SIGTERM" is wrong: the runtime or kubelet sends it. The example is Node, not Java. |
| git-internals | 4 | 3 | 2 | 3 | 4. "41-byte file" ignores packed refs and reftable. CNT-124 is still open. |
| git-cheatsheet | 4 | 4 | 2 | 2 | 5. Fine as a reference page. |
| reverse-proxy-tls | 4 | 2 | 2 | 3 | 4. TL;DR is 57 words. 10 sentences are over 25 words. |
| firewall-basics | 4 | 2 | 2 | 3 | 4. Dense B2+ wording. |
| linux-server-hardening | 4 | 2 | 2 | 3 | 4. Dense. |
| observability | 4 | 2 | 2 | 3 | 4. The code is TypeScript. No Micrometer or Actuator. CNT-124 is still open. |
| backups-and-dr | 4 | 2 | 2 | 3 | 4. Its CNT-117 item is fixed (the page now has a Diagram). TL;DR is 52 words. |
| sizing-and-cost | 3 | 2 | 1 | 2 | 4. Written about this site, so it has little interview value. |

## (b) Top 15 findings

| # | File:line | Pri | Finding → fix |
|---|---|---|---|
| 1 | all 34 java/spring/sql pages | High | No page has a model spoken answer, follow-up questions or a junior-vs-senior split. The 3-step "answer shape" exists only in the cheatsheet (`java/java-interview-cheatsheet.mdx:69-72`), and it skips the trade-off. → Add an `<InterviewAnswer>` block (see pattern P1). |
| 2 | `java/collections-and-hashmap.mdx:16,58` | High | "Worst case stays O(log n)" is too loose. Buckets become trees only at 8+ entries **and** table capacity 64+ (otherwise the table resizes). O(log n) holds only when keys are `Comparable` (OpenJDK `HashMap` source comments). The page also lacks load factor 0.75, resize/rehash, capacity 16, one null key, fail-fast iterators and `ConcurrentModificationException`. → Add an "Internals in numbers" table and a quiz question on resize. |
| 3 | `java/concurrency-basics.mdx:33-55` | High | There is no Java memory model anywhere on the site (grep finds no `volatile` or happens-before in java/). Visibility, `volatile`, happens-before (JLS §17.4) and deadlock are top-5 Java interview questions. → Add a section (or a new page) on visibility vs atomicity, with a `volatile boolean running` example. |
| 4 | `spring/proxies-and-aop.mdx:33,45` | High | The page never defines AOP terms. → Add the Spring reference definitions in one table: aspect, join point, advice (before/after/around), pointcut, weaving. Add self-injection, `TransactionTemplate` and AspectJ as more fixes for self-invocation. |
| 5 | `java/jvm-compile-and-run.mdx:56` | High | "The default collector on servers is G1" leaves out the container trap. The JDK 25 GC Tuning Guide (Ergonomics) picks G1 only when the JVM sees 2+ CPUs and 1792 MB or more. Otherwise it picks **Serial**, which happens in small pods. → Say this and add `-XX:+UseG1GC` or a CPU request of 2 or more. Also add metaspace, young/old generations, GC roots, ZGC, and OOM types (heap, metaspace, "unable to create native thread"). |
| 6 | `spring/transactional.mdx:53,14-21,152-160` | High | The page misses three common follow-ups. First, an inner REQUIRED method that throws marks the transaction rollback-only; if the outer method catches it, commit throws `UnexpectedRollbackException`. Second, REQUIRES_NEW takes a second pool connection, so it can deadlock the pool. Third, the `isolation` attribute. → Add 3 rows or gotchas, and grow the quiz to 3 questions. |
| 7 | `spring/connection-pool.mdx:17` | Medium | The card says a connection is held "from the first database use". This conflicts with `spring/transactional.mdx:79` ("The proxy takes a connection and starts a transaction"). With Spring's transaction managers, the connection is normally taken at transaction **begin**. Spring offers `LazyConnectionDataSourceProxy` to delay it. (Likely; check against Spring Framework docs or a test.) → Align both pages and mention the lazy proxy. |
| 8 | `foundations/networking-basics.mdx:58-60,36` | Medium | The diagram puts DNS *below* TCP as a dependency layer. DNS is an application-layer protocol, usually over UDP. It is a prior step, not a lower layer. The TL;DR is one 45-word sentence. HTTP method safety and idempotency (RFC 9110 §9.2) and status classes are missing. → Redraw as a sequence, split the TL;DR, and add a methods/status table. |
| 9 | `java/equals-hashcode-records.mdx:13-14,107` | Medium | The page gives only one rule of the contract. The `Object.equals` Javadoc lists reflexive, symmetric, transitive, consistent and non-null. "Use `instanceof` … not `getClass()`" can break symmetry for non-final classes. → List the 5 rules. Say: `instanceof` for final classes and records; `getClass()` when subclasses add state. Add a JPA-entity equals note (id-based, constant hashCode). |
| 10 | `spring/jpa-persistence-context.mdx:15-16` | Medium | "Hibernate's per-transaction map" is loose. The Jakarta Persistence spec defines it as "a set of entity instances in which, for any persistent entity identity, there is a unique entity instance." In Spring it is transaction-scoped, unless open-in-view stretches it to the whole request. → Use the spec wording and name it the "first-level cache". Add flush modes and `persist` vs `merge`. |
| 11 | `spring/dependency-injection.mdx:14-21,47-55` | Medium | IoC is never defined; the Spring reference treats IoC and DI as the same idea. No `@Qualifier`/`@Primary` for two beans of one type. Boot 2.6+ refuses circular references by default; the page does not say so. No lifecycle (`@PostConstruct`). → Add a short "Two beans, one interface" section and a quiz question. |
| 12 | all foundations pages | Medium | Readability rules are broken. Every TL;DR is one sentence of 27–57 words, and 5–10 sentences per page are over 25 words. → Rewrite to the java/sql style (P3). |
| 13 | `foundations/linux-processes-signals.mdx:38,95`; `observability.mdx:94` | Medium | "Linux sends SIGTERM" is wrong: the container runtime or kubelet sends it. The examples are Node and TypeScript on a Java-focused track. → Fix the wording. Add Spring Boot graceful shutdown (`server.shutdown`; default graceful since Boot 3.4, check this) and Micrometer + Actuator examples. |
| 14 | 24 of 34 java/spring/sql pages | Medium | The quiz has only 1–2 questions, and all are 2-option recall. There are no practice problems with model answers outside `ten-banking-queries`. → At least 3 questions per page (1 scenario, 1 "spot the bug" code, 1 trade-off), plus a `<Practice>` task with a hidden answer. |
| 15 | `sql/reading-explain.mdx:85-89`; `sql/window-functions.mdx:16`; `java/exceptions.mdx:15,127` | Low | The "before" plan comes from a different ORDER BY, so the comparison is weak. The running-balance card has no `PARTITION BY`. The unchecked-exception card leaves out `Error`, and the quiz says 400 while the page says 422. → Rerun the plan, fix the card, and align the statuses. |

## (c) Still-open items from old backlogs (only these touch my sections)

| ID | Status | Evidence |
|---|---|---|
| CNT-117 (backups-and-dr Diagram) | **Fixed** for my page | `foundations/backups-and-dr.mdx` has a `<Diagram>`. I did not check the other 3 pages, which are outside my sections. |
| CNT-124 (`kind:'response'` on forward edges) | **Open** for foundations | `foundations/git-internals.mdx:93` and `foundations/observability.mdx:87` still have `kind: 'response'`. |
| CONTENT-AUDIT.md proposed `foundations/reverse-proxy-tls-firewall`, `observability-backups-dr` | Done (as split pages) | `reverse-proxy-tls`, `firewall-basics`, `observability`, `backups-and-dr` all exist. |

No other backlog rows name java, spring or sql pages. Those sections were written after both audits.

## (d) Coverage gaps, ranked by how often interviews ask

"Elsewhere" means another section covers it. Then the gap is only a missing link or Java-specific depth.

| # | Topic | State |
|---|---|---|
| 1 | Java memory model, `volatile`, happens-before, deadlock, `CompletableFuture`, `ExecutorService` sizing | **Missing** |
| 2 | HashMap internals depth (resize, load factor), `ConcurrentHashMap` internals, `LinkedList`, `TreeMap`/`Comparable`/`Comparator` | Thin |
| 3 | JVM memory areas and GC (generations, metaspace, G1 vs ZGC, OOM kinds, container ergonomics) | Thin |
| 4 | Spring Data JPA mapping: relationships, owning side, cascade, `orphanRemoval`, `persist`/`merge`, flush, optimistic `@Version` page | Thin (spread over 2 pages) |
| 5 | Spring AOP definitions, bean lifecycle and scopes in depth, `@Qualifier`, circular dependencies | Thin |
| 6 | Isolation levels and indexes | Elsewhere (`architecture/transactions-isolation`, `architecture/database-indexing`). The SQL section has no page and no index entry. → Link them in `sql/index.mdx`. |
| 7 | Idempotency | Elsewhere (`banking/idempotency-keys`) |
| 8 | HTTP semantics (methods, idempotent and safe, status codes, keep-alive, HTTP/2) for REST interviews | Thin (`architecture/api-design` covers part) |
| 9 | REST clients and resilience in Spring (`RestClient`, timeouts, retry, circuit breaker, Spring 7 `@Retryable`) | Missing in spring/ (`architecture/failure-modes-resilience` is generic) |
| 10 | Scheduling and batch (`@Scheduled`, ShedLock, Spring Batch, end-of-day jobs) | **Missing** (grep finds 0 hits) |
| 11 | `java.time`, time zones and cut-off times (Asia/Phnom_Penh, `Instant` vs `LocalDate`) | Missing as a topic |
| 12 | Spring Boot Actuator and Micrometer, graceful shutdown | Missing (observability is TS-only) |
| 13 | Caching in Spring (`@Cacheable`) | Elsewhere (`architecture/caching-redis`) |
| 14 | Messaging with Kafka/RabbitMQ from Spring | Elsewhere at concept level only |
| 15 | OOP basics: interface vs abstract class, `String`/`StringBuilder`, `final`/`finally`/`finalize`, `static` | Partly in `design/oop-pillars`; missing from the Java cheatsheet |
| 16 | SQL: CTE/recursive, views and materialized views, UNION, subquery vs join, normalization | Thin (normalization is elsewhere) |
| 17 | Oracle PL/SQL depth (cursors, packages, exceptions, bulk ops), which bank core systems often use | Thin (1 page, not run) |
| 18 | Testing: Mockito `verify`/`ArgumentCaptor`, `@WebMvcTest`/`@DataJpaTest` slices | Thin |

Already covered (do not add): BigDecimal and money, N+1, connection pools, Testcontainers, virtual threads (basic), optimistic and pessimistic locking (`lost-update-and-locks`, `jpa-persistence-context`), deadlocks, keyset pagination.

## (e) Systemic patterns and reusable fixes

**P1. No interview layer.** No page gives a spoken answer, follow-ups or a depth ladder, yet `interview` is in the tags of about 15 pages.
Fix: add a standard `<InterviewAnswer>` block after the TL;DR on every `interview`-tagged page:
- *Say it (30–45 s):* definition (in the official source's words) → why it exists → MiniBank example → trade-off or when not to use it.
- *Follow-ups:* 3 likely questions, each with a one-line answer.
- *Junior vs senior:* what a junior says, and what a senior adds (failure modes, numbers, alternatives).

**P2. Definitions are paraphrased, not anchored.** Core terms (IoC, AOP, persistence context, equals contract, checked exception) are paraphrased loosely, and some are never defined.
Fix: add a "Definition" line in the Mental model with a short quote or close paraphrase from the official source, plus a link (JLS section, Javadoc, Spring reference, PostgreSQL doc).

**P3. Foundations uses the old template.** Single-sentence TL;DRs of 40–57 words, dense jargon, and no Java context.
Fix: rewrite to the java/sql house style (2 short lines, B1 words). Add a "In a Spring Boot service" paragraph to each page: graceful shutdown, Micrometer, `server.forward-headers-strategy` behind a proxy.

**P4. Practice is thin.** Most spring and sql pages have 1 two-option quiz question and no practice task. Only `ten-banking-queries` has graded exercises.
Fix: add a standard `<Practice>` block: one task, the expected output, and a hidden model answer, tested in MiniBank where possible. Raise the quiz minimum to 3 questions (scenario, spot-the-bug, trade-off).

**P5. Pages answer "what we did" but not "what else exists".** MiniBank-first pages are accurate but narrow. Examples: one fix for self-invocation, one N+1 cause, no `@Qualifier`, no `SKIP LOCKED`. Interviewers probe for alternatives.
Fix: add an "Other options and when" table (3–4 rows) to each concept page, next to Pros/Cons.

## Unverified items
- JUnit 6.1.3, Flyway 12.11, Hibernate 7.4.15, Testcontainers 2.0.5 and Spring Boot 4.2.0 version strings. They are plausible for Dec 2026; I did not check them.
- Finding 7 (when the connection is taken) comes from how Spring's transaction managers work. A test should confirm it.
- Spring Boot graceful shutdown default since 3.4: from memory; check the release notes.
- Verified online: JDK 25 GC ergonomics (G1 only with 2+ CPUs and 1792 MB or more, otherwise Serial).
