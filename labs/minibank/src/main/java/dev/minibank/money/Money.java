package dev.minibank.money;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** An immutable amount in one currency. Two equal amounts are equal objects. */
public record Money(BigDecimal amount, Currency currency) implements Comparable<Money> {

    public Money {
        Objects.requireNonNull(amount, "amount");
        Objects.requireNonNull(currency, "currency");
        try {
            // Normalise 10, 10.0 and 10.00 to one form. Refuse to round silently.
            amount = amount.setScale(currency.scale(), RoundingMode.UNNECESSARY);
        } catch (ArithmeticException tooPrecise) {
            throw new InvalidAmountException(
                    currency + " allows " + currency.scale() + " decimals: " + amount, tooPrecise);
        }
    }

    public static Money of(String amount, Currency currency) {
        return new Money(new BigDecimal(amount), currency);
    }

    public static Money zero(Currency currency) {
        return new Money(BigDecimal.ZERO, currency);
    }

    public Money plus(Money other) {
        requireSameCurrency(other);
        return new Money(amount.add(other.amount), currency);
    }

    public Money minus(Money other) {
        requireSameCurrency(other);
        return new Money(amount.subtract(other.amount), currency);
    }

    public boolean isPositive() {
        return amount.signum() > 0;
    }

    public boolean isGreaterThan(Money other) {
        return compareTo(other) > 0;
    }

    /** Splits without losing a cent: the first parts take the remainder. */
    public List<Money> split(int parts) {
        if (parts < 1) throw new IllegalArgumentException("parts must be at least 1");
        if (amount.signum() < 0) throw new IllegalArgumentException("cannot split a negative amount");
        BigDecimal unit = BigDecimal.ONE.movePointLeft(currency.scale());
        BigDecimal base = amount.divide(BigDecimal.valueOf(parts), currency.scale(), RoundingMode.DOWN);
        int leftover = amount.subtract(base.multiply(BigDecimal.valueOf(parts))).divide(unit).intValueExact();

        List<Money> result = new ArrayList<>(parts);
        for (int i = 0; i < parts; i++) {
            result.add(new Money(i < leftover ? base.add(unit) : base, currency));
        }
        return List.copyOf(result);
    }

    @Override
    public int compareTo(Money other) {
        requireSameCurrency(other);
        return amount.compareTo(other.amount);
    }

    private void requireSameCurrency(Money other) {
        if (currency != other.currency) {
            throw new IllegalArgumentException("currency mismatch: " + currency + " and " + other.currency);
        }
    }
}
