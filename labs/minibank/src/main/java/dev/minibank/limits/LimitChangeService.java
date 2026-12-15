package dev.minibank.limits;

import dev.minibank.BusinessRuleException;
import dev.minibank.NotFoundException;
import dev.minibank.audit.AuditLog;
import dev.minibank.money.Money;
import java.math.BigDecimal;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Maker-checker: one person asks, a different person decides. */
@Service
public class LimitChangeService {
    private record Change(UUID customerId, String currency, BigDecimal newLimit, String status, String requestedBy) {}

    private final JdbcClient jdbc;
    private final AuditLog audit;

    public LimitChangeService(JdbcClient jdbc, AuditLog audit) {
        this.jdbc = jdbc;
        this.audit = audit;
    }

    @PreAuthorize("hasRole('LIMIT_MAKER')")
    @Transactional
    public UUID request(UUID customerId, Money newLimit, String maker) {
        boolean exists = jdbc.sql("SELECT EXISTS (SELECT 1 FROM customer WHERE id = ?)").param(customerId)
                .query(Boolean.class).single();
        if (!exists) throw new NotFoundException("customer");

        UUID id = UUID.randomUUID();
        jdbc.sql("""
                INSERT INTO limit_change (id, customer_id, currency, new_limit, status, requested_by)
                VALUES (?, ?, ?, ?, 'PENDING', ?)
                """)
                .params(id, customerId, newLimit.currency().name(), newLimit.amount(), maker).update();
        audit.record(maker, "LIMIT_CHANGE_REQUEST", id.toString(), AuditLog.Outcome.SUCCESS, "pending");
        return id;
    }

    @PreAuthorize("hasRole('LIMIT_CHECKER')")
    @Transactional
    public void approve(UUID id, String checker) {
        Change change = jdbc.sql("""
                        SELECT customer_id, currency, new_limit, status, requested_by
                        FROM limit_change WHERE id = ? FOR UPDATE
                        """).param(id)
                .query(Change.class).optional().orElseThrow(() -> new NotFoundException("limit change"));

        if (change.requestedBy().equals(checker)) {
            throw new BusinessRuleException("same-person", "You can't approve your own request");
        }
        if (!change.status().equals("PENDING")) {
            throw new BusinessRuleException("already-decided", "This request was already decided");
        }
        jdbc.sql("UPDATE limit_change SET status = 'APPROVED', decided_by = ? WHERE id = ?").params(checker, id).update();
        jdbc.sql("""
                INSERT INTO customer_limit (customer_id, currency, daily_limit) VALUES (?, ?, ?)
                ON CONFLICT (customer_id, currency) DO UPDATE SET daily_limit = EXCLUDED.daily_limit
                """).params(change.customerId(), change.currency(), change.newLimit()).update();
        audit.record(checker, "LIMIT_CHANGE_APPROVE", id.toString(), AuditLog.Outcome.SUCCESS, "approved");
    }
}
