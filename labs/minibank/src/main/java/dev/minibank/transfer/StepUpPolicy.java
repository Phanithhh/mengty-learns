package dev.minibank.transfer;

import dev.minibank.money.Currency;
import dev.minibank.money.Money;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/** Typed and validated config. A missing threshold stops the app at startup, not at the first transfer. */
@Validated
@ConfigurationProperties("minibank.step-up")
public record StepUpPolicy(@NotNull BigDecimal usdOver, @NotNull BigDecimal khrOver, @NotBlank String requiredAcr) {

    void check(Money amount, Caller caller) {
        Money threshold = new Money(amount.currency() == Currency.USD ? usdOver : khrOver, amount.currency());
        if (amount.isGreaterThan(threshold) && !requiredAcr.equals(caller.acr())) {
            throw new StepUpRequiredException(requiredAcr);
        }
    }
}
