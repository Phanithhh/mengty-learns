package dev.minibank.web;

import dev.minibank.account.Account;
import dev.minibank.account.AccountHistory;
import dev.minibank.account.AccountRepository;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/accounts")
class AccountController {
    /** Amounts are strings, so no client parses money as a floating-point number. */
    record AccountView(UUID id, String accountNo, String currency, String balance, String status) {
        static AccountView of(Account a) {
            return new AccountView(a.id(), a.accountNo(), a.balance().currency().name(),
                    a.balance().amount().toPlainString(), a.status().name());
        }
    }

    record EntryView(long id, String direction, String amount, String balanceAfter, Instant createdAt) {
        static EntryView of(AccountHistory.Entry e) {
            return new EntryView(e.id(), e.direction(), e.amount().toPlainString(),
                    e.balanceAfter().toPlainString(), e.createdAt());
        }
    }

    record HistoryView(List<EntryView> entries, Long nextCursor) {}

    private final AccountRepository accounts;
    private final AccountHistory history;

    AccountController(AccountRepository accounts, AccountHistory history) {
        this.accounts = accounts;
        this.history = history;
    }

    @GetMapping
    List<AccountView> mine(@AuthenticationPrincipal Jwt token) {
        return accounts.findOwned(token.getSubject()).stream().map(AccountView::of).toList();
    }

    @GetMapping("/{id}/transactions")
    HistoryView transactions(@PathVariable UUID id, @RequestParam(required = false) Long cursor,
                             @RequestParam(defaultValue = "20") int size,
                             @AuthenticationPrincipal Jwt token) {
        var page = history.read(id, token.getSubject(), cursor, size);
        return new HistoryView(page.entries().stream().map(EntryView::of).toList(), page.nextCursor());
    }
}
