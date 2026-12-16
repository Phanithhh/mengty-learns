package dev.minibank.transfer;

import static dev.minibank.money.Currency.KHR;
import static dev.minibank.money.Currency.USD;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.minibank.BankTest;
import dev.minibank.BusinessRuleException;
import dev.minibank.Parallel;
import dev.minibank.money.Currency;
import dev.minibank.money.Money;
import dev.minibank.reconciliation.Reconciliation;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.support.TransactionTemplate;

class TransferServiceTest extends BankTest {
    private static final Caller DARA = new Caller("dara", "low");
    private static final Caller SOPHEA = new Caller("sophea", "low");

    @Autowired TransferUseCase transfers;
    @Autowired Reconciliation reconciliation;
    @Autowired TransactionTemplate tx;

    private static TransferCommand command(String key, UUID from, String to, String amount, Currency currency) {
        return new TransferCommand(key, from, to, Money.of(amount, currency));
    }

    @Test
    void movesMoneyAndWritesEveryRecord() {
        UUID from = account(customer("dara", "500"), "001", USD, "100.00");
        UUID to = account(customer("sophea", "500"), "002", USD, "0");
        long entriesBefore = count("ledger_entry");

        transfers.execute(command("k1", from, "002", "25.50", USD), DARA);

        assertThat(balance(from)).isEqualByComparingTo("74.50");
        assertThat(balance(to)).isEqualByComparingTo("25.50");
        assertThat(count("ledger_entry") - entriesBefore).isEqualTo(2);
        assertThat(count("audit_event")).isEqualTo(1);
        assertThat(count("outbox_event")).isEqualTo(1);
        assertThat(reconciliation.accountsThatDisagree()).isEmpty();
        assertThat(reconciliation.unbalancedPostings()).isEmpty();
    }

    @Test
    void worksWithTheRestrictedDatabaseRole() {
        UUID from = account(customer("dara", "500"), "001", USD, "100.00");
        account(customer("sophea", "500"), "002", USD, "0");
        tx.executeWithoutResult(s -> {
            jdbc.sql("SET LOCAL ROLE minibank_app").update();   // the role the app uses in production
            transfers.execute(command("k1", from, "002", "10.00", USD), DARA);
        });
        assertThat(balance(from)).isEqualByComparingTo("90.00");
    }

    @Test
    void refusedTransferChangesNothingButLeavesAnAuditRecord() {
        UUID from = account(customer("dara", "500"), "001", USD, "10.00");
        account(customer("sophea", "500"), "002", USD, "0");

        assertThatThrownBy(() -> transfers.execute(command("k1", from, "002", "10.01", USD), DARA))
                .hasMessage("Insufficient funds");

        assertThat(balance(from)).isEqualByComparingTo("10.00");
        assertThat(count("transfer")).isZero();
        assertThat(count("outbox_event")).isZero();
        assertThat(jdbc.sql("SELECT outcome || ':' || detail FROM audit_event").query(String.class).single())
                .isEqualTo("REJECTED:insufficient-funds");
    }

    @Test
    void oneHundredParallelTransfersNeverOverdraw() throws Exception {
        UUID from = account(customer("dara", "5000"), "001", USD, "500.00");
        UUID to = account(customer("sophea", "5000"), "002", USD, "0");

        List<Callable<TransferReceipt>> tasks = IntStream.range(0, 100)
                .<Callable<TransferReceipt>>mapToObj(i ->
                        () -> transfers.execute(command("key-" + i, from, "002", "10.00", USD), DARA))
                .toList();
        List<Object> results = Parallel.run(tasks);

        assertThat(results).filteredOn(r -> r instanceof TransferReceipt).hasSize(50);
        assertThat(results).filteredOn(r -> r instanceof BusinessRuleException).hasSize(50);
        assertThat(balance(from)).isEqualByComparingTo("0.00");
        assertThat(balance(to)).isEqualByComparingTo("500.00");
        assertThat(reconciliation.accountsThatDisagree()).isEmpty();
        assertThat(reconciliation.unbalancedPostings()).isEmpty();
    }

    @Test
    void transfersInOppositeDirectionsNeverDeadlock() throws Exception {
        UUID a = account(customer("dara", "5000"), "001", USD, "1000.00");
        UUID b = account(customer("sophea", "5000"), "002", USD, "1000.00");

        List<Callable<TransferReceipt>> tasks = IntStream.range(0, 60)
                .<Callable<TransferReceipt>>mapToObj(i -> i % 2 == 0
                        ? () -> transfers.execute(command("a" + i, a, "002", "1.00", USD), DARA)
                        : () -> transfers.execute(command("b" + i, b, "001", "1.00", USD), SOPHEA))
                .toList();

        assertThat(Parallel.run(tasks)).allMatch(r -> r instanceof TransferReceipt);
        assertThat(balance(a)).isEqualByComparingTo("1000.00");
        assertThat(balance(b)).isEqualByComparingTo("1000.00");
    }

    @Test
    void manyCustomersCanPayOneAccountAtOnce() throws Exception {
        UUID shop = account(customer("sophea", "500"), "002", USD, "0");
        List<Callable<TransferReceipt>> tasks = IntStream.range(0, 40).<Callable<TransferReceipt>>mapToObj(i -> {
            UUID from = account(customer("c" + i, "500"), "C" + i, USD, "10.00");
            return () -> transfers.execute(command("k", from, "002", "10.00", USD), new Caller("c" + i, "low"));
        }).toList();

        assertThat(Parallel.run(tasks)).allMatch(r -> r instanceof TransferReceipt);
        assertThat(balance(shop)).isEqualByComparingTo("400.00");
        assertThat(reconciliation.accountsThatDisagree()).isEmpty();
    }

    @Test
    void sameKeySentTenTimesAtOnceMovesMoneyOnce() throws Exception {
        UUID from = account(customer("dara", "500"), "001", USD, "100.00");
        account(customer("sophea", "500"), "002", USD, "0");
        Callable<TransferReceipt> send = () -> transfers.execute(command("same", from, "002", "25.00", USD), DARA);

        List<Object> results = Parallel.run(IntStream.range(0, 10).mapToObj(i -> send).toList());

        assertThat(results).allMatch(r -> r instanceof TransferReceipt);
        assertThat(results.stream().map(r -> ((TransferReceipt) r).id()).distinct()).hasSize(1);
        assertThat(results).filteredOn(r -> !((TransferReceipt) r).replayed()).hasSize(1);
        assertThat(results.stream().map(r -> ((TransferReceipt) r).createdAt()).distinct()).hasSize(1);
        assertThat(balance(from)).isEqualByComparingTo("75.00");
    }

    @Test
    void sameKeyWithAnotherAmountIsRefused() {
        UUID from = account(customer("dara", "500"), "001", USD, "100.00");
        account(customer("sophea", "500"), "002", USD, "0");
        transfers.execute(command("k1", from, "002", "25.00", USD), DARA);

        assertThatThrownBy(() -> transfers.execute(command("k1", from, "002", "99.00", USD), DARA))
                .isInstanceOfSatisfying(BusinessRuleException.class,
                        e -> assertThat(e.code()).isEqualTo("idempotency-key-reused"));
    }

    @Test
    void dailyLimitCoversAllAccountsOfOneCustomer() throws Exception {
        UUID dara = customer("dara", "100.00");
        UUID first = account(dara, "001", USD, "100.00");
        UUID second = account(dara, "003", USD, "100.00");
        account(customer("sophea", "500"), "002", USD, "0");

        List<Object> results = Parallel.run(List.of(
                () -> transfers.execute(command("k1", first, "002", "80.00", USD), DARA),
                () -> transfers.execute(command("k2", second, "002", "80.00", USD), DARA)));

        assertThat(results).filteredOn(r -> r instanceof TransferReceipt).hasSize(1);
        assertThat(results).filteredOn(r -> r instanceof BusinessRuleException e && e.code().equals("daily-limit-exceeded")).hasSize(1);
    }

    @Test
    void rielMovesInWholeUnits() {
        UUID from = account(customer("dara", "500"), "001", KHR, "40000");
        UUID to = account(customer("sophea", "500"), "002", KHR, "0");
        transfers.execute(command("k1", from, "002", "15000", KHR), DARA);
        assertThat(balance(to)).isEqualByComparingTo("15000");
    }

    @Test
    void largeAmountNeedsAStrongerLogin() {
        UUID from = account(customer("dara", "5000"), "001", USD, "3000.00");
        account(customer("sophea", "500"), "002", USD, "0");
        TransferCommand large = command("k1", from, "002", "1000.01", USD);

        assertThatThrownBy(() -> transfers.execute(large, DARA)).isInstanceOf(StepUpRequiredException.class);
        assertThat(transfers.execute(large, new Caller("dara", "high")).replayed()).isFalse();
    }
}
