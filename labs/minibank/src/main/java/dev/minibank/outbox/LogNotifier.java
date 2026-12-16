package dev.minibank.outbox;

import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/** Stands in for an SMS or push provider. */
@Component
class LogNotifier implements Notifier {
    private static final Logger log = LoggerFactory.getLogger(LogNotifier.class);

    @Override
    public void send(UUID eventId, String type, String payload) {
        log.info("notify event={} type={}", eventId, type);
    }
}
