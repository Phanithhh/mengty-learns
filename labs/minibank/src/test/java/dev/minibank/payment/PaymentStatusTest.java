package dev.minibank.payment;

import static dev.minibank.payment.PaymentStatus.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class PaymentStatusTest {
    @Test
    void aTimeoutCanStillEndInSuccess() {
        assertThat(CREATED.moveTo(SENT).moveTo(UNKNOWN).moveTo(SUCCEEDED)).isEqualTo(SUCCEEDED);
    }

    @Test
    void anUnknownPaymentIsNeverSentAgain() {
        assertThatThrownBy(() -> UNKNOWN.moveTo(SENT)).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void finalStatesStayFinal() {
        assertThat(FAILED.next()).isEmpty();
        assertThat(REVERSED.next()).isEmpty();
        assertThatThrownBy(() -> FAILED.moveTo(SUCCEEDED)).isInstanceOf(IllegalStateException.class);
    }
}
