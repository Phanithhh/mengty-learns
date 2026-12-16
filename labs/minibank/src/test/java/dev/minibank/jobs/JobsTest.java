package dev.minibank.jobs;

import static dev.minibank.money.Currency.USD;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.minibank.BankTest;
import dev.minibank.outbox.Notifier;
import dev.minibank.outbox.Outbox;
import dev.minibank.outbox.OutboxRelay;
import dev.minibank.reconciliation.Reconciliation;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.transaction.IllegalTransactionStateException;
import org.springframework.transaction.support.TransactionTemplate;

@Import(JobsTest.FakeNotifier.class)
class JobsTest extends BankTest {
    static final List<UUID> sent = new ArrayList<>();
    static boolean providerDown;

    @TestConfiguration
    static class FakeNotifier {
        @Bean
        @Primary
        Notifier notifier() {
            return (id, type, payload) -> {
                if (providerDown) throw new IllegalStateException("provider down");
                sent.add(id);
            };
        }
    }

    @Autowired Reconciliation reconciliation;
    @Autowired Outbox outbox;
    @Autowired OutboxRelay relay;
    @Autowired TransactionTemplate tx;

    @BeforeEach
    void reset() {
        sent.clear();
        providerDown = false;
    }

    @Test
    void aPlantedDifferenceIsFound() {
        UUID account = account(customer("dara", "500"), "001", USD, "100.00");
        assertThat(reconciliation.accountsThatDisagree()).isEmpty();

        jdbc.sql("UPDATE account SET balance = balance + 0.01 WHERE id = ?").param(account).update();

        assertThat(reconciliation.accountsThatDisagree()).singleElement().satisfies(m -> {
            assertThat(m.accountNo()).isEqualTo("001");
            assertThat(m.stored()).isEqualByComparingTo("100.01");
            assertThat(m.fromLedger()).isEqualByComparingTo("100.00");
        });
    }

    @Test
    void aPostingWithOnlyOneSideIsFound() {
        UUID account = account(customer("dara", "500"), "001", USD, "100.00");
        UUID broken = UUID.randomUUID();
        jdbc.sql("INSERT INTO ledger_entry (posting_id, account_id, direction, amount, balance_after, created_at) VALUES (?, ?, 'CREDIT', 5, 105, now())")
                .params(broken, account).update();
        assertThat(reconciliation.unbalancedPostings()).containsExactly(broken);
    }

    @Test
    void aFailedSendIsTriedAgainAndASuccessIsNotRepeated() {
        tx.executeWithoutResult(s -> outbox.add("TransferPosted", "t1"));

        providerDown = true;
        assertThatThrownBy(relay::publishNext).hasMessage("provider down");
        providerDown = false;

        assertThat(relay.publishNext()).isTrue();
        assertThat(relay.publishNext()).isFalse();
        assertThat(sent).hasSize(1);
    }

    @Test
    void anEventNeedsABusinessTransaction() {
        assertThatThrownBy(() -> outbox.add("TransferPosted", "t1")).isInstanceOf(IllegalTransactionStateException.class);
    }

    @Test
    void historyCannotBeChanged() {
        account(customer("dara", "500"), "001", USD, "100.00");
        assertThatThrownBy(() -> jdbc.sql("UPDATE ledger_entry SET amount = 1").update()).hasMessageContaining("append-only");
        assertThatThrownBy(() -> jdbc.sql("DELETE FROM ledger_entry").update()).hasMessageContaining("append-only");
    }

    @Test
    void theAppRoleHasNoRightToChangeHistory() {
        assertThatThrownBy(() -> tx.executeWithoutResult(s -> {
            jdbc.sql("SET LOCAL ROLE minibank_app").update();
            jdbc.sql("DELETE FROM audit_event").update();
        })).hasRootCauseMessage("ERROR: permission denied for table audit_event");
    }
}
