package dev.minibank.limits;

import static dev.minibank.money.Currency.USD;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.minibank.BankTest;
import dev.minibank.money.Money;
import java.math.BigDecimal;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.test.context.support.WithMockUser;

class LimitChangeTest extends BankTest {
    @Autowired LimitChangeService limits;

    private BigDecimal limitOf(UUID customer) {
        return jdbc.sql("SELECT daily_limit FROM customer_limit WHERE customer_id = ? AND currency = 'USD'")
                .param(customer).query(BigDecimal.class).single();
    }

    @Test
    @WithMockUser(roles = {"LIMIT_MAKER", "LIMIT_CHECKER"})   // even someone holding both roles
    void nobodyApprovesTheirOwnRequest() {
        UUID dara = customer("dara", "500");
        UUID change = limits.request(dara, Money.of("900", USD), "mary");

        assertThatThrownBy(() -> limits.approve(change, "mary")).hasMessageContaining("your own request");
        assertThat(limitOf(dara)).isEqualByComparingTo("500");

        limits.approve(change, "chan");
        assertThat(limitOf(dara)).isEqualByComparingTo("900");
        assertThatThrownBy(() -> limits.approve(change, "chan")).hasMessageContaining("already decided");
    }

    @Test
    @WithMockUser(roles = "LIMIT_MAKER")
    void aMakerCannotCallApprove() {
        assertThatThrownBy(() -> limits.approve(UUID.randomUUID(), "mary")).isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void theDatabaseAlsoRefusesSelfApproval() {
        UUID dara = customer("dara", "500");
        assertThatThrownBy(() -> jdbc.sql("""
                INSERT INTO limit_change (id, customer_id, currency, new_limit, status, requested_by, decided_by)
                VALUES (?, ?, 'USD', 900, 'APPROVED', 'mary', 'mary')
                """).params(UUID.randomUUID(), dara).update())
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
