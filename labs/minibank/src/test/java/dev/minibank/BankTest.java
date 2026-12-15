package dev.minibank;

import dev.minibank.money.Currency;
import java.math.BigDecimal;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.testcontainers.postgresql.PostgreSQLContainer;

/** Real PostgreSQL, started once for all test classes. Every test starts from an empty bank. */
@SpringBootTest(properties = {"minibank.jobs.enabled=false", "spring.datasource.hikari.connection-timeout=30000"})
@AutoConfigureMockMvc
public abstract class BankTest {
    @ServiceConnection
    static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:18-alpine");

    static {
        POSTGRES.start();
    }

    @Autowired
    protected JdbcClient jdbc;

    private UUID cashUsd;
    private UUID cashKhr;

    @BeforeEach
    void emptyBank() {
        // TRUNCATE does not fire the row triggers that protect the ledger.
        jdbc.sql("TRUNCATE customer, customer_limit, account, transfer, ledger_entry, audit_event, outbox_event, limit_change RESTART IDENTITY CASCADE").update();
        cashUsd = insertAccount(null, "CASH-USD", Currency.USD);
        cashKhr = insertAccount(null, "CASH-KHR", Currency.KHR);
    }

    protected UUID customer(String subject, String dailyUsd) {
        UUID id = UUID.randomUUID();
        jdbc.sql("INSERT INTO customer (id, subject, full_name) VALUES (?, ?, ?)").params(id, subject, "Test " + subject).update();
        jdbc.sql("INSERT INTO customer_limit (customer_id, currency, daily_limit) VALUES (?, 'USD', ?), (?, 'KHR', 40000000)")
                .params(id, new BigDecimal(dailyUsd), id).update();
        return id;
    }

    /** Opens an account and funds it from the bank's cash account, so the ledger balances from the start. */
    protected UUID account(UUID customer, String number, Currency currency, String opening) {
        UUID id = insertAccount(customer, number, currency);
        BigDecimal amount = new BigDecimal(opening);
        if (amount.signum() > 0) {
            UUID posting = UUID.randomUUID();
            post(posting, currency == Currency.USD ? cashUsd : cashKhr, "DEBIT", amount);
            post(posting, id, "CREDIT", amount);
        }
        return id;
    }

    protected BigDecimal balance(UUID account) {
        return jdbc.sql("SELECT balance FROM account WHERE id = ?").param(account).query(BigDecimal.class).single();
    }

    protected long count(String table) {
        return jdbc.sql("SELECT count(*) FROM " + table).query(Long.class).single();
    }

    private UUID insertAccount(UUID customer, String number, Currency currency) {
        UUID id = UUID.randomUUID();
        jdbc.sql("INSERT INTO account (id, account_no, customer_id, kind, currency, status) VALUES (?, ?, ?, ?, ?, 'ACTIVE')")
                .params(id, number, customer, customer == null ? "INTERNAL" : "CUSTOMER", currency.name()).update();
        return id;
    }

    private void post(UUID posting, UUID account, String direction, BigDecimal amount) {
        BigDecimal signed = direction.equals("CREDIT") ? amount : amount.negate();
        jdbc.sql("UPDATE account SET balance = balance + ? WHERE id = ?").params(signed, account).update();
        jdbc.sql("""
                INSERT INTO ledger_entry (posting_id, account_id, direction, amount, balance_after, created_at)
                SELECT ?, id, ?, ?, balance, now() FROM account WHERE id = ?
                """).params(posting, direction, amount, account).update();
    }
}
