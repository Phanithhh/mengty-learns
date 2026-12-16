package dev.minibank.lessons;

import static dev.minibank.money.Currency.USD;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import dev.minibank.BankTest;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLTransientConnectionException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import javax.sql.DataSource;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;

/** Each test proves one claim made on the SQL pages of the site, using real sessions. */
class SqlLessonsTest extends BankTest {
    @Autowired DataSource dataSource;

    private Connection session() throws SQLException {
        Connection c = dataSource.getConnection();
        c.setAutoCommit(false);
        return c;
    }

    private static BigDecimal read(Connection c, String sql, UUID id) throws SQLException {
        try (var st = c.prepareStatement(sql)) {
            st.setObject(1, id);
            try (ResultSet rs = st.executeQuery()) {
                rs.next();
                return rs.getBigDecimal(1);
            }
        }
    }

    private static int run(Connection c, String sql, Object... args) throws SQLException {
        try (var st = c.prepareStatement(sql)) {
            for (int i = 0; i < args.length; i++) st.setObject(i + 1, args[i]);
            return st.executeUpdate();
        }
    }

    private static String text(String name) throws Exception {
        return new ClassPathResource("queries/" + name).getContentAsString(StandardCharsets.UTF_8);
    }

    @Test
    void readThenWriteLosesAnUpdate() throws Exception {
        UUID id = account(customer("dara", "500"), "001", USD, "100.00");
        try (Connection a = session(); Connection b = session()) {
            BigDecimal seenByA = read(a, "SELECT balance FROM account WHERE id = ?", id);
            BigDecimal seenByB = read(b, "SELECT balance FROM account WHERE id = ?", id);
            run(a, "UPDATE account SET balance = ? WHERE id = ?", seenByA.subtract(new BigDecimal("80")), id);
            a.commit();
            run(b, "UPDATE account SET balance = ? WHERE id = ?", seenByB.subtract(new BigDecimal("50")), id);
            b.commit();
        }
        assertThat(balance(id)).isEqualByComparingTo("50.00");   // 130 left the account, 50 remains
    }

    @Test
    void oneConditionalUpdateIsSafe() throws Exception {
        UUID id = account(customer("dara", "500"), "001", USD, "100.00");
        String sql = "UPDATE account SET balance = balance - ? WHERE id = ? AND balance >= ?";
        try (Connection a = session(); Connection b = session()) {
            BigDecimal eighty = new BigDecimal("80"), fifty = new BigDecimal("50");
            assertThat(run(a, sql, eighty, id, eighty)).isEqualTo(1);
            var waiting = CompletableFuture.supplyAsync(() -> {
                try {
                    int rows = run(b, sql, fifty, id, fifty);
                    b.commit();
                    return rows;
                } catch (SQLException e) {
                    throw new IllegalStateException(e);
                }
            });
            Thread.sleep(300);
            assertThat(waiting).isNotDone();      // B waits for A's row lock
            a.commit();
            assertThat(waiting.get()).isZero();   // then re-checks the condition and changes nothing
        }
        assertThat(balance(id)).isEqualByComparingTo("20.00");
    }

    @Test
    void repeatableReadStopsTheSecondWriter() throws Exception {
        UUID id = account(customer("dara", "500"), "001", USD, "100.00");
        try (Connection a = session(); Connection b = session()) {
            b.setTransactionIsolation(Connection.TRANSACTION_REPEATABLE_READ);
            read(b, "SELECT balance FROM account WHERE id = ?", id);
            run(a, "UPDATE account SET balance = balance - 80 WHERE id = ?", id);
            a.commit();
            assertThatThrownBy(() -> run(b, "UPDATE account SET balance = balance - 10 WHERE id = ?", id))
                    .isInstanceOfSatisfying(SQLException.class, e -> assertThat(e.getSQLState()).isEqualTo("40001"));
            b.rollback();
        }
    }

    @Test
    void oppositeLockOrderDeadlocks() throws Exception {
        UUID customer = customer("dara", "500");
        UUID one = account(customer, "001", USD, "100.00");
        UUID two = account(customer, "002", USD, "100.00");
        String debit = "UPDATE account SET balance = balance - 1 WHERE id = ?";
        List<String> states = new ArrayList<>();
        try (Connection a = session(); Connection b = session()) {
            run(a, debit, one);
            run(b, debit, two);
            var second = CompletableFuture.runAsync(() -> {
                try {
                    run(a, debit, two);
                    a.commit();
                } catch (SQLException e) {
                    rollback(a);
                    throw new IllegalStateException(e.getSQLState());
                }
            });
            Thread.sleep(200);
            try {
                run(b, debit, one);
                b.commit();
            } catch (SQLException e) {
                states.add(e.getSQLState());
                b.rollback();
            }
            try {
                second.get();
            } catch (ExecutionException e) {
                states.add(e.getCause().getMessage());
            }
        }
        assertThat(states).containsExactly("40P01");   // PostgreSQL stops exactly one of the two
    }

    private static void rollback(Connection c) {
        try {
            c.rollback();
        } catch (SQLException e) {
            throw new IllegalStateException(e);
        }
    }

    @Test
    void theDatabaseRefusesABadBalance() {
        UUID id = account(customer("dara", "500"), "001", USD, "100.00");
        assertThatThrownBy(() -> jdbc.sql("UPDATE account SET balance = -1 WHERE id = ?").param(id).update())
                .hasMessageContaining("violates check constraint");
    }

    @Test
    void nullTraps() {
        assertThat(jdbc.sql("SELECT count(*) FROM (VALUES (1), (2)) t(x) WHERE x NOT IN (1, NULL)").query(Long.class).single()).isZero();
        assertThat(jdbc.sql("SELECT NULL = NULL").query(Boolean.class).optional()).isEmpty();
        assertThat(jdbc.sql("SELECT count(x) FROM (VALUES (1), (NULL)) t(x)").query(Long.class).single()).isEqualTo(1);
    }

    @Test
    void theTenQueries() throws Exception {
        jdbc.sql("TRUNCATE customer, account, ledger_entry RESTART IDENTITY CASCADE").update();
        jdbc.sql(text("seed.sql")).update();
        assertThat(rows("01.sql")).containsExactly("Dara Test|1145.00");
        assertThat(rows("02.sql")).containsExactly(
                "16|CREDIT|25.00|845.00", "13|DEBIT|40.00|820.00", "11|DEBIT|40.00|860.00",
                "9|DEBIT|100.00|900.00", "2|CREDIT|1000.00|1000.00");
        assertThat(rows("03.sql")).containsExactly("Mealea Test");
        assertThat(rows("04.sql")).containsExactly("2026-03-04|0", "2026-03-05|0", "2026-03-06|100.00",
                "2026-03-07|0", "2026-03-08|80.00", "2026-03-09|0", "2026-03-10|0");
        assertThat(rows("05.sql")).containsExactly("003-001|500.50|500.00");
        assertThat(rows("06.sql")).containsExactly("Dara Test|40.00");
        assertThat(rows("07.sql")).containsExactly("f0000000-0000-0000-0000-000000000003|f0000000-0000-0000-0000-000000000002");
        assertThat(rows("08.sql")).isEmpty();
        assertThat(rows("09.sql")).containsExactly("001-001|CREDIT|25.00", "001-002|CREDIT|300.00",
                "002-001|DEBIT|25.00", "003-001|CREDIT|500.00");
        assertThat(jdbc.sql(text("10.sql")).update()).isEqualTo(1);
    }

    private List<String> rows(String file) throws Exception {
        return jdbc.sql(text(file)).query((rs, n) -> {
            var cells = new ArrayList<String>();
            for (int i = 1; i <= rs.getMetaData().getColumnCount(); i++) cells.add(rs.getString(i));
            return String.join("|", cells);
        }).list();
    }

    private String plan(String sql) {
        return String.join("\n", jdbc.sql("EXPLAIN (ANALYZE, BUFFERS) " + sql).query(String.class).list());
    }

    @Test
    void anIndexChangesThePlan() {
        UUID busy = account(customer("dara", "500"), "001", USD, "1.00");
        UUID other = account(customer("sophea", "500"), "002", USD, "1.00");
        jdbc.sql("""
                INSERT INTO ledger_entry (posting_id, account_id, direction, amount, balance_after, created_at)
                SELECT gen_random_uuid(), CASE WHEN n % 100 = 0 THEN ?::uuid ELSE ?::uuid END, 'CREDIT', 1, 1, now()
                FROM generate_series(1, 200000) n
                """).params(busy, other).update();
        jdbc.sql("ANALYZE ledger_entry").update();
        String page = "SELECT * FROM ledger_entry WHERE account_id = '" + busy + "' ORDER BY id DESC LIMIT 20";

        String with = plan(page);
        String deep = plan(page.replace("LIMIT 20", "LIMIT 20 OFFSET 1900"));
        long cursor = jdbc.sql("SELECT id FROM ledger_entry WHERE account_id = ? ORDER BY id DESC OFFSET 1899 LIMIT 1").param(busy).query(Long.class).single();
        String keyset = plan(page.replace("ORDER BY", "AND id < " + cursor + " ORDER BY"));
        jdbc.sql("DROP INDEX ix_ledger_history").update();
        String without;
        try {
            without = plan("SELECT * FROM ledger_entry WHERE account_id = '" + busy + "' ORDER BY created_at DESC LIMIT 20");
        } finally {
            jdbc.sql("CREATE INDEX ix_ledger_history ON ledger_entry (account_id, id DESC)").update();
        }
        System.out.println("LESSON WITH INDEX\n" + with + "\nLESSON OFFSET\n" + deep + "\nLESSON KEYSET\n" + keyset + "\nLESSON WITHOUT\n" + without + "\nLESSON END");
        assertThat(with).contains("Index Scan using ix_ledger_history");
        assertThat(without).contains("Seq Scan");
    }

    @Test
    void aSlowTransactionEmptiesThePool() throws Exception {
        var config = new HikariConfig();
        config.setJdbcUrl(jdbcUrl());
        config.setUsername("test");
        config.setPassword("test");
        config.setMaximumPoolSize(2);
        config.setConnectionTimeout(500);
        try (var pool = new HikariDataSource(config); Connection a = pool.getConnection(); Connection b = pool.getConnection()) {
            assertThatThrownBy(pool::getConnection)
                    .isInstanceOf(SQLTransientConnectionException.class)
                    .hasMessageContaining("request timed out after")
                    .satisfies(e -> System.out.println("LESSON " + e.getMessage()));
        }
    }

    private String jdbcUrl() throws SQLException {
        try (Connection c = dataSource.getConnection()) {
            return c.getMetaData().getURL();
        }
    }
}
