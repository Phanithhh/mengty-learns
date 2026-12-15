package dev.minibank.outbox;

import java.sql.Timestamp;
import java.time.Clock;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Component
public class Outbox {
    private final JdbcClient jdbc;
    private final Clock clock;

    public Outbox(JdbcClient jdbc, Clock clock) {
        this.jdbc = jdbc;
        this.clock = clock;
    }

    /** MANDATORY: an event without the business change it describes would be a lie. */
    @Transactional(propagation = Propagation.MANDATORY)
    public void add(String type, String payload) {
        jdbc.sql("INSERT INTO outbox_event (id, type, payload, created_at) VALUES (?, ?, ?, ?)")
                .params(UUID.randomUUID(), type, payload, Timestamp.from(clock.instant()))
                .update();
    }
}
