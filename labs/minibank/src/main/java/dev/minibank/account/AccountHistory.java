package dev.minibank.account;

import dev.minibank.NotFoundException;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AccountHistory {
    static final int MAX_PAGE_SIZE = 100;

    public record Entry(long id, String direction, BigDecimal amount, BigDecimal balanceAfter, Instant createdAt) {}
    public record Page(List<Entry> entries, Long nextCursor) {}

    private final AccountRepository accounts;
    private final JdbcClient jdbc;

    public AccountHistory(AccountRepository accounts, JdbcClient jdbc) {
        this.accounts = accounts;
        this.jdbc = jdbc;
    }

    /** Newest first. The cursor is the last id of the previous page. */
    @Transactional(readOnly = true)
    public Page read(UUID accountId, String subject, Long cursor, int requestedSize) {
        accounts.findOwnedId(accountId, subject).orElseThrow(() -> new NotFoundException("account"));
        int size = Math.clamp(requestedSize, 1, MAX_PAGE_SIZE);

        List<Entry> rows = jdbc.sql("""
                        SELECT id, direction, amount, balance_after, created_at
                        FROM ledger_entry
                        WHERE account_id = :account AND id < :cursor
                        ORDER BY id DESC
                        LIMIT :limit
                        """)
                .param("account", accountId)
                .param("cursor", cursor == null ? Long.MAX_VALUE : cursor)
                .param("limit", size + 1)                       // one extra row tells us if there is more
                .query((rs, n) -> new Entry(rs.getLong(1), rs.getString(2), rs.getBigDecimal(3),
                        rs.getBigDecimal(4), rs.getTimestamp(5).toInstant()))
                .list();

        boolean hasMore = rows.size() > size;
        List<Entry> page = hasMore ? rows.subList(0, size) : rows;
        return new Page(page, hasMore ? page.getLast().id() : null);
    }
}
