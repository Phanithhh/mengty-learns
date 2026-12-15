package dev.minibank.reconciliation;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;

/** Proves the stored balances against the ledger. It reports differences and never repairs them. */
@Service
public class Reconciliation {
    public record Mismatch(String accountNo, BigDecimal stored, BigDecimal fromLedger) {}

    private final JdbcClient jdbc;

    public Reconciliation(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    /** One statement, so both sides come from the same snapshot even while transfers run. */
    public List<Mismatch> accountsThatDisagree() {
        return jdbc.sql("""
                SELECT a.account_no, a.balance AS stored, COALESCE(l.total, 0) AS from_ledger
                FROM account a
                LEFT JOIN (
                  SELECT account_id, SUM(CASE direction WHEN 'CREDIT' THEN amount ELSE -amount END) AS total
                  FROM ledger_entry GROUP BY account_id
                ) l ON l.account_id = a.id
                WHERE a.balance <> COALESCE(l.total, 0)
                ORDER BY a.account_no
                """).query(Mismatch.class).list();
    }

    public List<UUID> unbalancedPostings() {
        return jdbc.sql("""
                SELECT posting_id FROM ledger_entry
                GROUP BY posting_id
                HAVING SUM(CASE direction WHEN 'CREDIT' THEN amount ELSE -amount END) <> 0
                """).query(UUID.class).list();
    }
}
