# Lab: MiniBank, moving money safely

A small teaching bank in Java 25, Spring Boot 4.2 and PostgreSQL 18. The pages in the
[Banking Backend track](https://mengtylearns.com/docs/banking) take their code from here, so every example has run.
**Fake data only.** No real bank, person, host or credential appears anywhere.

## What it shows

| Idea | Where | Proved by |
|---|---|---|
| Money with the right decimals (USD 2, KHR 0) | `money/Money.java` | `MoneyTest` |
| Transfer: lock in id order, double-entry ledger, audit, outbox, all in one transaction | `transfer/TransferService.java` | `TransferServiceTest`: 100 parallel transfers, no overdraft, no deadlock |
| Idempotency key: a double tap moves money once | `TransferService.findEarlier` + `UNIQUE (requested_by, idempotency_key)` | 10 identical requests at once → one transfer |
| Daily limit per customer, not per account | customer row lock | two accounts, two parallel transfers |
| Object-level authorization, deny by default | `security/SecurityConfig.java`, `findOwnedId` | `AccessMatrixTest`: every endpoint × role × own/other |
| Maker-checker | `limits/LimitChangeService.java` + a `CHECK` | `LimitChangeTest` |
| Reconciliation and an append-only ledger | `reconciliation/`, `V2__controls.sql` | `JobsTest`: a planted 0.01 difference is found |
| Errors as RFC 9457 problem details | `web/ApiErrors.java` | `ApiErrorsTest` |
| Claims made on the site pages | `src/test/java/dev/minibank/lessons/` | `JavaLessonsTest`, `SqlLessonsTest`, `SpringLessonsTest` |

## Prerequisites

- JDK 25 and Maven 3.9 (or only Docker: see below)
- Docker, because the tests start a real PostgreSQL with Testcontainers

## Run the tests

```bash
mvn -B test        # 98 tests, about 1 minute
```

## Run the whole stack with one command

```bash
./start.sh         # creates .env with random local passwords, then starts PostgreSQL, Keycloak, the API and Nginx
./demo.sh          # logs in as the fake users and checks 13 cases end to end
docker compose down -v
```

The API is at `http://localhost:8080/api/v1` and the login server at `http://localhost:8081`.
Keycloak runs in development mode, and the demo client uses the password grant. Both are for this local demo only.

## Two bugs the demo found that the tests missed

1. **Hibernate updates every column.** The app's database role may only change `balance`, `status` and `version`, so the first transfer failed with `permission denied`.
   Fix: `@Column(updatable = false)` on fixed columns, and a test that runs as the restricted role.
2. **Java keeps nanoseconds, PostgreSQL keeps microseconds.** A repeated request returned the same transfer with a different time.
   Fix: round the time to microseconds before saving it.
