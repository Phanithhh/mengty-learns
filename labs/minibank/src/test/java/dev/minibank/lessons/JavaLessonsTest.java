package dev.minibank.lessons;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

/** Each test proves one claim made on the Java pages of the site. */
class JavaLessonsTest {

    @Test
    void doubleEqualsComparesReferencesForObjects() {
        String a = new String("USD");
        String b = new String("USD");
        assertThat(a == b).isFalse();
        assertThat(a.equals(b)).isTrue();

        Integer small1 = 127, small2 = 127;
        Integer big1 = 128, big2 = 128;
        assertThat(small1 == small2).isTrue();    // shared from a cache
        assertThat(big1.equals(big2)).isTrue();   // == here is not reliable
    }

    static void tryToReplace(StringBuilder text) { text = new StringBuilder("replaced"); }
    static void change(StringBuilder text) { text.append(" changed"); }

    @Test
    void javaCopiesTheReference() {
        StringBuilder text = new StringBuilder("original");
        tryToReplace(text);
        assertThat(text.toString()).isEqualTo("original");
        change(text);
        assertThat(text.toString()).isEqualTo("original changed");
    }

    @Test
    void stringsNeverChange() {
        String name = "dara";
        name.toUpperCase();
        assertThat(name).isEqualTo("dara");
    }

    @Test
    void doubleCannotHoldTenCents() {
        assertThat(0.1 + 0.2).isEqualTo(0.30000000000000004);
        assertThat(new BigDecimal(0.1).toString()).startsWith("0.1000000000000000055");
        assertThat(new BigDecimal("0.1").add(new BigDecimal("0.2"))).isEqualTo(new BigDecimal("0.3"));
    }

    @Test
    void bigDecimalEqualsLooksAtTheScaleToo() {
        BigDecimal a = new BigDecimal("10.0");
        BigDecimal b = new BigDecimal("10.00");
        assertThat(a.equals(b)).isFalse();
        assertThat(a.compareTo(b)).isZero();
    }

    @Test
    void divisionNeedsARoundingRule() {
        BigDecimal hundred = new BigDecimal("100.00");
        assertThatThrownBy(() -> hundred.divide(new BigDecimal("3"))).isInstanceOf(ArithmeticException.class);
        assertThat(hundred.divide(new BigDecimal("3"), 2, RoundingMode.HALF_EVEN)).isEqualTo(new BigDecimal("33.33"));
        assertThat(new BigDecimal("2.345").setScale(2, RoundingMode.HALF_EVEN)).isEqualTo(new BigDecimal("2.34"));
        assertThat(new BigDecimal("2.345").setScale(2, RoundingMode.HALF_UP)).isEqualTo(new BigDecimal("2.35"));
    }

    static final class MutableKey {
        String number;
        MutableKey(String number) { this.number = number; }
        @Override public boolean equals(Object o) { return o instanceof MutableKey k && k.number.equals(number); }
        @Override public int hashCode() { return Objects.hash(number); }
    }

    @Test
    void changingAKeyLosesTheEntry() {
        Map<MutableKey, String> owners = new HashMap<>();
        MutableKey key = new MutableKey("001");
        owners.put(key, "dara");
        key.number = "002";
        assertThat(owners.get(key)).isNull();
        assertThat(owners.get(new MutableKey("001"))).isNull();
        assertThat(owners).hasSize(1);          // still inside, but nobody can find it
    }

    static final class OnlyEquals {
        final String number;
        OnlyEquals(String number) { this.number = number; }
        @Override public boolean equals(Object o) { return o instanceof OnlyEquals k && k.number.equals(number); }
        // no hashCode(): breaks the contract
    }

    record AccountNumber(String value) {
        AccountNumber {
            if (!value.matches("\\d{3}-\\d{3}")) throw new IllegalArgumentException("bad account number");
        }
    }

    @Test
    void recordsKeepTheContractForYou() {
        assertThat(new OnlyEquals("1")).isEqualTo(new OnlyEquals("1"));
        assertThat(new OnlyEquals("1").hashCode()).isNotEqualTo(new OnlyEquals("1").hashCode());

        Set<AccountNumber> set = new HashSet<>();
        set.add(new AccountNumber("000-001"));
        set.add(new AccountNumber("000-001"));
        assertThat(set).hasSize(1);
        assertThatThrownBy(() -> new AccountNumber("abc")).hasMessage("bad account number");
    }

    static final class Connection implements AutoCloseable {
        final List<String> log;
        Connection(List<String> log) { this.log = log; log.add("open"); }
        @Override public void close() { log.add("close"); throw new IllegalStateException("close failed"); }
    }

    @Test
    void tryWithResourcesClosesAndKeepsTheFirstError() {
        List<String> log = new ArrayList<>();
        assertThatThrownBy(() -> {
            try (var connection = new Connection(log)) {
                log.add("work");
                throw new IllegalArgumentException("work failed");
            }
        }).hasMessage("work failed").hasSuppressedException(new IllegalStateException("close failed"));
        assertThat(log).containsExactly("open", "work", "close");
    }

    record Tx(String id, String account, BigDecimal amount, Instant at) {}

    static final Instant T0 = Instant.parse("2026-01-05T03:00:00Z");
    static final List<Tx> TXS = List.of(
            new Tx("t1", "A", new BigDecimal("10.00"), T0),
            new Tx("t2", "B", new BigDecimal("5.50"), T0.plusSeconds(30)),
            new Tx("t3", "A", new BigDecimal("10.00"), T0.plusSeconds(120)),
            new Tx("t4", "A", new BigDecimal("10.00"), T0.plusSeconds(3600)));

    static Map<String, BigDecimal> totalsWithLoop(List<Tx> txs) {
        Map<String, BigDecimal> totals = new HashMap<>();
        for (Tx tx : txs) {
            totals.merge(tx.account(), tx.amount(), BigDecimal::add);
        }
        return totals;
    }

    static Map<String, BigDecimal> totalsWithStream(List<Tx> txs) {
        return txs.stream().collect(Collectors.groupingBy(Tx::account,
                Collectors.reducing(BigDecimal.ZERO, Tx::amount, BigDecimal::add)));
    }

    /** Same account and amount within five minutes. One pass, input sorted by time. */
    static List<Tx> possibleDuplicates(List<Tx> sortedByTime) {
        record Key(String account, BigDecimal amount) {}
        Map<Key, Instant> lastSeen = new HashMap<>();
        List<Tx> found = new ArrayList<>();
        for (Tx tx : sortedByTime) {
            Instant previous = lastSeen.put(new Key(tx.account(), tx.amount().stripTrailingZeros()), tx.at());
            if (previous != null && Duration.between(previous, tx.at()).compareTo(Duration.ofMinutes(5)) <= 0) {
                found.add(tx);
            }
        }
        return found;
    }

    @Test
    void writtenTestExercises() {
        Map<String, BigDecimal> expected = Map.of("A", new BigDecimal("30.00"), "B", new BigDecimal("5.50"));
        assertThat(totalsWithLoop(TXS)).isEqualTo(expected);
        assertThat(totalsWithStream(TXS)).isEqualTo(expected);
        assertThat(possibleDuplicates(TXS)).extracting(Tx::id).containsExactly("t3");
    }

    @Test
    void genericTypesAreErased() {
        assertThat(new ArrayList<String>().getClass()).isSameAs(new ArrayList<Integer>().getClass());
    }

    @Test
    void streamsAreLazyAndSingleUse() {
        List<String> looked = new ArrayList<>();
        Optional<Tx> first = TXS.stream().peek(t -> looked.add(t.id())).filter(t -> t.account().equals("B")).findFirst();
        assertThat(first).isPresent();
        assertThat(looked).containsExactly("t1", "t2");

        var stream = TXS.stream();
        stream.toList();
        assertThatThrownBy(stream::toList).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void orElseAlwaysRunsItsArgument() {
        AtomicInteger calls = new AtomicInteger();
        Optional.of("found").orElse(String.valueOf(calls.incrementAndGet()));
        assertThat(calls).hasValue(1);
        Optional.of("found").orElseGet(() -> String.valueOf(calls.incrementAndGet()));
        assertThat(calls).hasValue(1);
    }

    int plain;

    @Test
    void atomicCountersLoseNothing() {
        AtomicInteger atomic = new AtomicInteger();
        var perAccount = new ConcurrentHashMap<String, Integer>();
        try (var pool = Executors.newFixedThreadPool(8)) {
            for (int i = 0; i < 100_000; i++) {
                pool.submit(() -> {
                    plain++;                                    // read, add, write: three steps
                    atomic.incrementAndGet();                   // one step
                    perAccount.merge("A", 1, Integer::sum);     // one step per key
                });
            }
        }
        System.out.println("LESSON plain counter reached " + plain + " of 100000");
        assertThat(plain).isLessThanOrEqualTo(100_000);
        assertThat(atomic).hasValue(100_000);
        assertThat(perAccount).containsEntry("A", 100_000);
    }

    @Test
    void virtualThreadsMakeWaitingCheap() {
        Instant start = Instant.now();
        try (var pool = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 0; i < 10_000; i++) {
                pool.submit(() -> { Thread.sleep(100); return null; });
            }
        }
        Duration took = Duration.between(start, Instant.now());
        System.out.println("LESSON 10000 sleeping virtual threads took " + took.toMillis() + " ms");
        assertThat(took).isLessThan(Duration.ofSeconds(20));    // one after another: 1,000 seconds
    }

    sealed interface PaymentResult permits Paid, Refused, NoAnswer {}
    record Paid(String reference) implements PaymentResult {}
    record Refused(String reason) implements PaymentResult {}
    record NoAnswer() implements PaymentResult {}

    static String describe(PaymentResult result) {
        return switch (result) {
            case Paid(String reference) -> "paid " + reference;
            case Refused(String reason) -> "refused: " + reason;
            case NoAnswer() -> "unknown, check later";
        };
    }

    @Test
    void sealedTypesMakeTheCompilerCheckEveryCase() {
        assertThat(describe(new Paid("r1"))).isEqualTo("paid r1");
        assertThat(describe(new NoAnswer())).isEqualTo("unknown, check later");
    }
}
