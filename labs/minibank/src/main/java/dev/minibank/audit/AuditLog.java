package dev.minibank.audit;

import java.sql.Timestamp;
import java.time.Clock;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class AuditLog {
    public enum Outcome { SUCCESS, REJECTED }

    private final JdbcClient jdbc;
    private final Clock clock;

    public AuditLog(JdbcClient jdbc, Clock clock) {
        this.jdbc = jdbc;
        this.clock = clock;
    }

    /** Joins the caller's transaction, or runs in its own when there is none. Never pass secrets or tokens. */
    @Transactional
    public void record(String actor, String action, String target, Outcome outcome, String detail) {
        jdbc.sql("""
                INSERT INTO audit_event (occurred_at, actor, action, target, outcome, detail)
                VALUES (?, ?, ?, ?, ?, ?)
                """)
                .params(Timestamp.from(clock.instant()), actor, action, target, outcome.name(), detail)
                .update();
    }
}
