package dev.minibank.lessons;

import static dev.minibank.money.Currency.USD;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.minibank.BankTest;
import dev.minibank.account.Account;
import dev.minibank.account.AccountRepository;
import dev.minibank.money.Money;
import dev.minibank.transfer.TransferService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import java.io.IOException;
import java.util.List;
import java.util.UUID;
import org.hibernate.LazyInitializationException;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionTemplate;

/** Each test proves one claim made on the Spring pages of the site. */
@Import({SpringLessonsTest.Demo.class, SpringLessonsTest.Inner.class})
@TestPropertySource(properties = "spring.jpa.properties.hibernate.generate_statistics=true")
class SpringLessonsTest extends BankTest {

    static class Inner {
        private final JdbcClient jdbc;
        Inner(JdbcClient jdbc) { this.jdbc = jdbc; }

        @Transactional(propagation = Propagation.REQUIRES_NEW)
        public void ownTransaction() { note(jdbc, "requires-new"); }
    }

    static class Demo {
        private final JdbcClient jdbc;
        private final Inner inner;
        Demo(JdbcClient jdbc, Inner inner) { this.jdbc = jdbc; this.inner = inner; }

        public boolean callsItself() { return hasTransaction(); }

        @Transactional
        public boolean hasTransaction() { return TransactionSynchronizationManager.isActualTransactionActive(); }

        @Transactional
        public void checked() throws IOException { note(jdbc, "checked"); throw new IOException("file"); }

        @Transactional(rollbackFor = Exception.class)
        public void checkedWithRule() throws IOException { note(jdbc, "rule"); throw new IOException("file"); }

        @Transactional
        public void unchecked() { note(jdbc, "unchecked"); throw new IllegalStateException("bug"); }

        @Transactional
        public void outerFails() { inner.ownTransaction(); note(jdbc, "outer"); throw new IllegalStateException("bug"); }
    }

    static void note(JdbcClient jdbc, String what) {
        jdbc.sql("INSERT INTO audit_event (occurred_at, actor, action, target, outcome, detail) VALUES (now(), 'demo', ?, '-', 'SUCCESS', '-')")
                .param(what).update();
    }

    @Autowired Demo demo;
    @Autowired TransferService transfers;
    @Autowired AccountRepository accounts;
    @Autowired EntityManager em;
    @Autowired EntityManagerFactory emf;
    @Autowired TransactionTemplate tx;
    private UUID id;

    @BeforeEach
    void data() {
        id = account(customer("dara", "500"), "001", USD, "100.00");
    }

    private List<String> saved() {
        return jdbc.sql("SELECT action FROM audit_event ORDER BY id").query(String.class).list();
    }

    @Test
    void theInjectedBeanIsAProxy() {
        assertThat(AopUtils.isAopProxy(transfers)).isTrue();
        assertThat(AopUtils.getTargetClass(transfers)).isEqualTo(TransferService.class);
    }

    @Test
    void callingYourselfSkipsTheProxy() {
        assertThat(demo.hasTransaction()).isTrue();
        assertThat(demo.callsItself()).isFalse();
    }

    @Test
    void checkedExceptionsCommitByDefault() {
        assertThatThrownBy(demo::checked).isInstanceOf(IOException.class);
        assertThatThrownBy(demo::checkedWithRule).isInstanceOf(IOException.class);
        assertThatThrownBy(demo::unchecked).isInstanceOf(IllegalStateException.class);
        assertThat(saved()).containsExactly("checked");
    }

    @Test
    void requiresNewSurvivesTheOuterRollback() {
        assertThatThrownBy(demo::outerFails).isInstanceOf(IllegalStateException.class);
        assertThat(saved()).containsExactly("requires-new");
    }

    @Test
    void aManagedEntityIsSavedWithoutCallingSave() {
        tx.executeWithoutResult(s -> accounts.findById(id).orElseThrow().credit(Money.of("5.00", USD)));
        assertThat(balance(id)).isEqualByComparingTo("105.00");
    }

    /** Commits a change on another connection, as a second request would. */
    private void anotherRequestRuns(String sql) {
        try {
            Thread.ofVirtual().start(() -> jdbc.sql(sql).param(id).update()).join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        }
    }

    @Test
    void aLockQueryKeepsTheOldCopyAlreadyInMemory() {
        tx.executeWithoutResult(s -> {
            accounts.findById(id).orElseThrow();                                          // 1. load: 100.00
            anotherRequestRuns("UPDATE account SET balance = 0 WHERE id = ?");                    // 2. another request commits
            Account locked = accounts.lockAllInIdOrder(List.of(id)).getFirst();           // 3. SELECT ... FOR UPDATE
            assertThat(locked.balance()).isEqualTo(Money.of("100.00", USD));              // 4. still the old balance

            em.refresh(locked);                                                           // 5. reload
            assertThat(locked.balance()).isEqualTo(Money.of("0.00", USD));
        });
    }

    @Test
    void lockingFirstReadsTheFreshBalance() {
        tx.executeWithoutResult(s -> {
            accounts.findOwnedId(id, "dara").orElseThrow();                               // an id, not an entity
            anotherRequestRuns("UPDATE account SET balance = 0 WHERE id = ?");
            assertThat(accounts.lockAllInIdOrder(List.of(id)).getFirst().balance()).isEqualTo(Money.of("0.00", USD));
        });
    }

    @Test
    void aVersionColumnTurnsTheSilentBugIntoAnError() {
        assertThatThrownBy(() -> tx.executeWithoutResult(s -> {
            accounts.findById(id).orElseThrow();
            anotherRequestRuns("UPDATE account SET balance = 0, version = version + 1 WHERE id = ?");
            accounts.lockAllInIdOrder(List.of(id)).getFirst().debit(Money.of("60.00", USD));
        })).isInstanceOf(ObjectOptimisticLockingFailureException.class);
        assertThat(balance(id)).isEqualByComparingTo("0.00");
    }

    @Test
    void readingOwnersOneByOneIsNPlusOne() {
        for (int i = 2; i <= 5; i++) account(customer("c" + i, "500"), "00" + i, USD, "1.00");
        jdbc.sql("DELETE FROM account WHERE kind = 'INTERNAL' AND id NOT IN (SELECT account_id FROM ledger_entry)").update();
        Statistics stats = emf.unwrap(SessionFactory.class).getStatistics();

        stats.clear();
        tx.executeWithoutResult(s -> accounts.findAll().stream()
                .filter(a -> a.owner() != null).forEach(a -> a.owner().fullName()));
        assertThat(stats.getPrepareStatementCount()).isEqualTo(1 + 5);

        stats.clear();
        tx.executeWithoutResult(s -> accounts.findAllWithOwner().forEach(a -> a.owner().fullName()));
        assertThat(stats.getPrepareStatementCount()).isEqualTo(1);
    }

    @Test
    void lazyDataNeedsAnOpenPersistenceContext() {
        Account account = accounts.findById(id).orElseThrow();    // the transaction ends with the call
        assertThatThrownBy(() -> account.owner().fullName()).isInstanceOf(LazyInitializationException.class);
    }
}
