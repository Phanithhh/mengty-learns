package dev.minibank;

import dev.minibank.outbox.OutboxRelay;
import dev.minibank.reconciliation.Reconciliation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** @Scheduled runs on every instance. Both jobs are safe to run twice. */
@Component
@ConditionalOnProperty(name = "minibank.jobs.enabled", havingValue = "true")
class BackgroundJobs {
    private static final Logger log = LoggerFactory.getLogger(BackgroundJobs.class);

    private final OutboxRelay relay;
    private final Reconciliation reconciliation;

    BackgroundJobs(OutboxRelay relay, Reconciliation reconciliation) {
        this.relay = relay;
        this.reconciliation = reconciliation;
    }

    @Scheduled(fixedDelay = 1000)
    void publishEvents() {
        while (relay.publishNext()) { /* one transaction per event */ }
    }

    @Scheduled(cron = "0 0 1 * * *")
    void reconcile() {
        var mismatches = reconciliation.accountsThatDisagree();
        var unbalanced = reconciliation.unbalancedPostings();
        if (mismatches.isEmpty() && unbalanced.isEmpty()) {
            log.info("reconciliation ok");
        } else {
            log.error("reconciliation FAILED accounts={} postings={}", mismatches.size(), unbalanced.size());
        }
    }
}
