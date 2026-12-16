package dev.minibank.account;

import static dev.minibank.money.Currency.KHR;
import static dev.minibank.money.Currency.USD;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.minibank.BusinessRuleException;
import dev.minibank.money.Money;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class AccountTest {
    private static Account accountWith(String balance) {
        Account account = new Account(UUID.randomUUID(), "000-001", USD);
        account.credit(Money.of(balance, USD));
        return account;
    }

    @Test
    void debitReducesTheBalance() {
        Account account = accountWith("100.00");
        account.debit(Money.of("30.25", USD));
        assertThat(account.balance()).isEqualTo(Money.of("69.75", USD));
    }

    @Test
    void theWholeBalanceCanBeSpent() {
        Account account = accountWith("100.00");
        account.debit(Money.of("100.00", USD));
        assertThat(account.balance()).isEqualTo(Money.zero(USD));
    }

    @Test
    void oneCentTooMuchIsRefusedAndChangesNothing() {
        Account account = accountWith("100.00");
        assertThatThrownBy(() -> account.debit(Money.of("100.01", USD)))
                .isInstanceOfSatisfying(BusinessRuleException.class,
                        e -> assertThat(e.code()).isEqualTo("insufficient-funds"));
        assertThat(account.balance()).isEqualTo(Money.of("100.00", USD));
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-5.00"})
    void zeroAndNegativeAmountsAreRefused(String amount) {
        assertThatThrownBy(() -> accountWith("100.00").debit(Money.of(amount, USD)))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void frozenAccountsAndOtherCurrenciesAreRefused() {
        Account account = accountWith("100.00");
        assertThatThrownBy(() -> account.debit(Money.of("4000", KHR))).hasMessageContaining("another currency");
        account.freeze();
        assertThatThrownBy(() -> account.debit(Money.of("1.00", USD))).hasMessageContaining("not active");
    }
}
