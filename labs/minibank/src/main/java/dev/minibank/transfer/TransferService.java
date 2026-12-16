package dev.minibank.transfer;

import dev.minibank.BusinessRuleException;
import dev.minibank.NotFoundException;
import dev.minibank.account.Account;
import dev.minibank.account.AccountRepository;
import dev.minibank.audit.AuditLog;
import dev.minibank.money.Currency;
import dev.minibank.money.Money;
import dev.minibank.outbox.Outbox;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TransferService {
    static final ZoneId BANK_ZONE = ZoneId.of("Asia/Phnom_Penh");

    private final AccountRepository accounts;
    private final StepUpPolicy stepUp;
    private final AuditLog audit;
    private final Outbox outbox;
    private final JdbcClient jdbc;
    private final Clock clock;

    public TransferService(AccountRepository accounts, StepUpPolicy stepUp, AuditLog audit,
                           Outbox outbox, JdbcClient jdbc, Clock clock) {
        this.accounts = accounts;
        this.stepUp = stepUp;
        this.audit = audit;
        this.outbox = outbox;
        this.jdbc = jdbc;
        this.clock = clock;
    }

    /** Everything here commits together or not at all. Nothing slow or remote happens inside. */
    @Transactional
    public TransferReceipt transfer(TransferCommand cmd, Caller caller) {
        // 1. Lock the customer first. Requests from one customer now run one at a time,
        //    which protects both the idempotency check and the daily limit.
        UUID customerId = lockCustomer(caller.subject());

        // 2. Seen this key before? Return the first result.
        Optional<TransferReceipt> earlier = findEarlier(customerId, cmd);
        if (earlier.isPresent()) return earlier.get();

        // 3. Who and what: ids only, so no old balance gets loaded.
        UUID fromId = accounts.findOwnedId(cmd.fromAccountId(), caller.subject())
                .orElseThrow(() -> new NotFoundException("account"));
        UUID toId = accounts.findIdByAccountNo(cmd.toAccountNo())
                .orElseThrow(() -> new NotFoundException("account"));
        if (fromId.equals(toId)) {
            throw new BusinessRuleException("same-account", "Choose two different accounts");
        }
        stepUp.check(cmd.amount(), caller);
        checkDailyLimit(customerId, cmd.amount());

        // 4. Lock both accounts in id order, then use the fresh balances.
        List<Account> locked = accounts.lockAllInIdOrder(List.of(fromId, toId));
        Account from = pick(locked, fromId);
        Account to = pick(locked, toId);
        from.debit(cmd.amount());
        to.credit(cmd.amount());

        // 5. Record the transfer, both ledger entries, the audit event and the notification.
        UUID transferId = UUID.randomUUID();
        Instant now = clock.instant().truncatedTo(ChronoUnit.MICROS);   // what PostgreSQL stores
        insertTransfer(transferId, customerId, cmd, fromId, toId, now);
        insertEntry(transferId, from, "DEBIT", cmd.amount(), now);
        insertEntry(transferId, to, "CREDIT", cmd.amount(), now);
        audit.record(caller.subject(), "TRANSFER", transferId.toString(), AuditLog.Outcome.SUCCESS, "posted");
        outbox.add("TransferPosted", transferId.toString());
        return new TransferReceipt(transferId, cmd.amount(), now, false);
    }

    @Transactional(readOnly = true)
    public TransferReceipt find(UUID id, String subject) {
        return jdbc.sql("""
                        SELECT t.id, t.amount, t.currency, t.created_at
                        FROM transfer t JOIN customer c ON c.id = t.requested_by
                        WHERE t.id = :id AND c.subject = :subject
                        """)
                .param("id", id).param("subject", subject)
                .query((rs, n) -> new TransferReceipt(rs.getObject(1, UUID.class),
                        new Money(rs.getBigDecimal(2), Currency.valueOf(rs.getString(3))),
                        rs.getTimestamp(4).toInstant(), false))
                .optional().orElseThrow(() -> new NotFoundException("transfer"));
    }

    private UUID lockCustomer(String subject) {
        return jdbc.sql("SELECT id FROM customer WHERE subject = ? FOR UPDATE").param(subject)
                .query(UUID.class).optional().orElseThrow(() -> new NotFoundException("customer"));
    }

    private Optional<TransferReceipt> findEarlier(UUID customerId, TransferCommand cmd) {
        return jdbc.sql("""
                        SELECT id, created_at, request_hash FROM transfer
                        WHERE requested_by = ? AND idempotency_key = ?
                        """)
                .params(customerId, cmd.idempotencyKey())
                .query((rs, n) -> {
                    if (!rs.getString(3).equals(cmd.requestHash())) {
                        throw new BusinessRuleException("idempotency-key-reused",
                                "This Idempotency-Key was used for a different request");
                    }
                    return new TransferReceipt(rs.getObject(1, UUID.class), cmd.amount(),
                            rs.getTimestamp(2).toInstant(), true);
                }).optional();
    }

    private void checkDailyLimit(UUID customerId, Money amount) {
        Instant startOfDay = LocalDate.now(clock.withZone(BANK_ZONE)).atStartOfDay(BANK_ZONE).toInstant();
        BigDecimal usedToday = jdbc.sql("""
                        SELECT COALESCE(SUM(amount), 0) FROM transfer
                        WHERE requested_by = ? AND currency = ? AND created_at >= ?
                        """)
                .params(customerId, amount.currency().name(), Timestamp.from(startOfDay))
                .query(BigDecimal.class).single();
        BigDecimal limit = jdbc.sql("SELECT daily_limit FROM customer_limit WHERE customer_id = ? AND currency = ?")
                .params(customerId, amount.currency().name())
                .query(BigDecimal.class).optional().orElse(BigDecimal.ZERO);   // no limit set: refuse
        if (usedToday.add(amount.amount()).compareTo(limit) > 0) {
            throw new BusinessRuleException("daily-limit-exceeded", "Daily transfer limit exceeded");
        }
    }

    private void insertTransfer(UUID id, UUID customerId, TransferCommand cmd, UUID from, UUID to, Instant now) {
        jdbc.sql("""
                INSERT INTO transfer (id, requested_by, idempotency_key, request_hash,
                                      from_account_id, to_account_id, amount, currency, created_at)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """)
                .params(id, customerId, cmd.idempotencyKey(), cmd.requestHash(), from, to,
                        cmd.amount().amount(), cmd.amount().currency().name(), Timestamp.from(now))
                .update();
    }

    private void insertEntry(UUID postingId, Account account, String direction, Money amount, Instant now) {
        jdbc.sql("""
                INSERT INTO ledger_entry (posting_id, account_id, direction, amount, balance_after, created_at)
                VALUES (?, ?, ?, ?, ?, ?)
                """)
                .params(postingId, account.id(), direction, amount.amount(), account.balance().amount(), Timestamp.from(now))
                .update();
    }

    private static Account pick(List<Account> accounts, UUID id) {
        return accounts.stream().filter(a -> a.id().equals(id)).findFirst()
                .orElseThrow(() -> new NotFoundException("account"));
    }
}
