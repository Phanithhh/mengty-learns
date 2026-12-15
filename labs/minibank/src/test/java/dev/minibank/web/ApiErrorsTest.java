package dev.minibank.web;

import static dev.minibank.money.Currency.USD;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import dev.minibank.BankTest;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

class ApiErrorsTest extends BankTest {
    @Autowired MockMvc mvc;
    private UUID from;

    @BeforeEach
    void data() {
        from = account(customer("dara", "5000"), "001", USD, "2000.00");
        account(customer("sophea", "500"), "002", USD, "0");
    }

    private ResultActions send(String amount, String currency) throws Exception {
        return mvc.perform(post("/api/v1/transfers").header("Idempotency-Key", "k1")
                .with(jwt().jwt(j -> j.subject("dara")).authorities(new SimpleGrantedAuthority("ROLE_CUSTOMER")))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"fromAccountId":"%s","toAccountNo":"002","amount":"%s","currency":"%s"}""".formatted(from, amount, currency)));
    }

    @Test
    void badFormatIs400AndNamesTheField() throws Exception {
        send("ten", "USD").andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.errors[0].field").value("amount"));
    }

    @Test
    void tooManyDecimalsForRielIs400() throws Exception {
        send("10.5", "KHR").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.type").value("urn:minibank:problem:invalid-amount"));
    }

    @Test
    void brokenBusinessRuleIs422() throws Exception {
        jdbc.sql("UPDATE account SET status = 'FROZEN' WHERE id = ?").param(from).update();
        send("5.00", "USD").andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.type").value("urn:minibank:problem:account-not-active"));
    }

    @Test
    void stepUpIs401WithAChallenge() throws Exception {
        send("1500.00", "USD").andExpect(status().isUnauthorized())
                .andExpect(header().string("WWW-Authenticate", containsString("insufficient_user_authentication")));
    }

    @Test
    void historyPagesWithACursorAndRespectsTheMaximum() throws Exception {
        for (int i = 0; i < 3; i++) {
            mvc.perform(post("/api/v1/transfers").header("Idempotency-Key", "h" + i)
                    .with(jwt().jwt(j -> j.subject("dara")).authorities(new SimpleGrantedAuthority("ROLE_CUSTOMER")))
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                            {"fromAccountId":"%s","toAccountNo":"002","amount":"1.00","currency":"USD"}""".formatted(from)))
                    .andExpect(status().isCreated());
        }
        mvc.perform(get("/api/v1/accounts/{id}/transactions?size=2", from)
                        .with(jwt().jwt(j -> j.subject("dara")).authorities(new SimpleGrantedAuthority("ROLE_CUSTOMER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.entries.length()").value(2))
                .andExpect(jsonPath("$.entries[0].balanceAfter").value("1997.00"))
                .andExpect(jsonPath("$.nextCursor").isNumber());
    }
}
