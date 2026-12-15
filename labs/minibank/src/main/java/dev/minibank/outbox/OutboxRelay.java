package dev.minibank.outbox;

import java.sql.Timestamp;
import java.time.Clock;
import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class OutboxRelay {
    private record Event(UUID id, String type, String payload) {}

    private final JdbcClient jdbc;
    private final Notifier notifier;
    private final Clock clock;

    public OutboxRelay(JdbcClient jdbc, Notifier notifier, Clock clock) {
        this.jdbc = jdbc;
        this.notifier = notifier;
        this.clock = clock;
    }

    /**
     * Sends one waiting event. SKIP LOCKED lets several app instances share the work.
     * If sending fails, the transaction rolls back and the event stays in the queue.
     * If we crash after sending but before commit, the event is sent again.
     */
    @Transactional
    public boolean publishNext() {
        List<Event> next = jdbc.sql("""
                        SELECT id, type, payload FROM outbox_event
                        WHERE published_at IS NULL
                        ORDER BY created_at
                        LIMIT 1
                        FOR UPDATE SKIP LOCKED
                        """)
                .query(Event.class).list();
        if (next.isEmpty()) return false;

        Event event = next.getFirst();
        notifier.send(event.id(), event.type(), event.payload());
        jdbc.sql("UPDATE outbox_event SET published_at = ? WHERE id = ?")
                .params(Timestamp.from(clock.instant()), event.id())
                .update();
        return true;
    }
}
