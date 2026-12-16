package dev.minibank.outbox;

import java.util.UUID;

/** Delivery is at least once, so a real receiver must ignore event ids it has already seen. */
public interface Notifier {
    void send(UUID eventId, String type, String payload);
}
