package dev.minibank.account;

import dev.minibank.BusinessRuleException;
import dev.minibank.money.Currency;
import dev.minibank.money.Money;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Version;
import java.math.BigDecimal;
import java.util.UUID;

/** Holds the balance rules. There is no setBalance(): money only moves through debit and credit. */
@Entity
public class Account {
    public enum Status { ACTIVE, FROZEN, CLOSED }
    public enum Kind { CUSTOMER, INTERNAL }

    // updatable = false: Hibernate's UPDATE then writes only balance, status and version,
    // the only columns the app's database role may change.
    @Id
    private UUID id;
    @Column(name = "account_no", updatable = false)
    private String accountNo;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", updatable = false)
    private Customer owner;
    @Enumerated(EnumType.STRING)
    @Column(updatable = false)
    private Kind kind;
    @Enumerated(EnumType.STRING)
    @Column(updatable = false)
    private Currency currency;
    private BigDecimal balance;
    @Enumerated(EnumType.STRING)
    private Status status;
    @Version
    private long version;

    protected Account() {}   // for Hibernate

    public Account(UUID id, String accountNo, Currency currency) {
        this.id = id;
        this.accountNo = accountNo;
        this.kind = Kind.CUSTOMER;
        this.currency = currency;
        this.balance = BigDecimal.ZERO;
        this.status = Status.ACTIVE;
    }

    public void debit(Money amount) {
        requireUsable(amount);
        if (kind == Kind.CUSTOMER && amount.isGreaterThan(balance())) {
            throw new BusinessRuleException("insufficient-funds", "Insufficient funds");
        }
        balance = balance().minus(amount).amount();
    }

    public void credit(Money amount) {
        requireUsable(amount);
        balance = balance().plus(amount).amount();
    }

    public void freeze() {
        status = Status.FROZEN;
    }

    private void requireUsable(Money amount) {
        if (!amount.isPositive()) {
            throw new BusinessRuleException("invalid-amount", "Amount must be greater than zero");
        }
        if (status != Status.ACTIVE) {
            throw new BusinessRuleException("account-not-active", "Account is not active");
        }
        if (amount.currency() != currency) {
            throw new BusinessRuleException("currency-mismatch", "Account uses another currency");
        }
    }

    public UUID id() { return id; }
    public String accountNo() { return accountNo; }
    public Customer owner() { return owner; }
    public Money balance() { return new Money(balance, currency); }
    public Status status() { return status; }
}
