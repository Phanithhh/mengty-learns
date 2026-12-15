package dev.minibank.money;

import static dev.minibank.money.Currency.KHR;
import static dev.minibank.money.Currency.USD;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import org.junit.jupiter.api.Test;

class MoneyTest {
    @Test
    void sameAmountIsEqualWhateverTheNotation() {
        assertThat(Money.of("10", USD)).isEqualTo(Money.of("10.00", USD));
    }

    @Test
    void refusesMoreDecimalsThanTheCurrencyAllows() {
        assertThatThrownBy(() -> Money.of("10.005", USD)).isInstanceOf(InvalidAmountException.class);
        assertThatThrownBy(() -> Money.of("100.5", KHR)).isInstanceOf(InvalidAmountException.class);
    }

    @Test
    void refusesToMixCurrencies() {
        assertThatThrownBy(() -> Money.of("1", USD).plus(Money.of("4000", KHR)))
                .hasMessageContaining("currency mismatch");
    }

    @Test
    void splitsOneHundredDollarsInThreeWithoutLosingACent() {
        List<Money> parts = Money.of("100.00", USD).split(3);

        assertThat(parts).containsExactly(Money.of("33.34", USD), Money.of("33.33", USD), Money.of("33.33", USD));
        assertThat(parts.stream().reduce(Money.zero(USD), Money::plus)).isEqualTo(Money.of("100.00", USD));
    }

    @Test
    void splitsRielInWholeUnits() {
        assertThat(Money.of("1000", KHR).split(3))
                .containsExactly(Money.of("334", KHR), Money.of("333", KHR), Money.of("333", KHR));
    }
}
