package dev.minibank.web;

import static dev.minibank.money.Currency.USD;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import dev.minibank.BankTest;
import dev.minibank.security.SecurityConfig;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/** Every endpoint, for every kind of caller. Add a row for each new endpoint. */
class AccessMatrixTest extends BankTest {
    @Autowired MockMvc mvc;
    private UUID daraAccount;
    private UUID daraCustomer;
    private UUID daraTransfer;

    @BeforeEach
    void data() throws Exception {
        daraCustomer = customer("dara", "500");
        daraAccount = account(daraCustomer, "001", USD, "100.00");
        account(customer("sophea", "500"), "002", USD, "0");
        mvc.perform(request("TRANSFER").with(jwt().jwt(j -> j.subject("dara")
                .claim("realm_access", Map.of("roles", List.of("CUSTOMER")))).authorities(SecurityConfig::realmRoles)));
        daraTransfer = jdbc.sql("SELECT id FROM transfer").query(UUID.class).single();
    }

    @ParameterizedTest(name = "{0} as {1} ({2}) -> {3}")
    @CsvSource({
            // endpoint,     caller, role,          expected
            "ACCOUNTS,       dara,   CUSTOMER,      200",
            "ACCOUNTS,       mary,   LIMIT_MAKER,   403",
            "ACCOUNTS,       -,      -,             401",
            "HISTORY,        dara,   CUSTOMER,      200",
            "HISTORY,        sophea, CUSTOMER,      404",   // someone else's account: same answer as "no such account"
            "HISTORY,        mary,   LIMIT_CHECKER, 403",
            "HISTORY,        -,      -,             401",
            "TRANSFER,       dara,   CUSTOMER,      201",
            "TRANSFER,       sophea, CUSTOMER,      404",   // spending from someone else's account
            "TRANSFER,       mary,   LIMIT_MAKER,   403",
            "TRANSFER,       -,      -,             401",
            "RECEIPT,        dara,   CUSTOMER,      200",
            "RECEIPT,        sophea, CUSTOMER,      404",
            "RECEIPT,        -,      -,             401",
            "LIMIT_REQUEST,  mary,   LIMIT_MAKER,   202",
            "LIMIT_REQUEST,  chan,   LIMIT_CHECKER, 403",
            "LIMIT_REQUEST,  dara,   CUSTOMER,      403",
            "LIMIT_REQUEST,  -,      -,             401",
            "LIMIT_APPROVE,  mary,   LIMIT_MAKER,   403",
            "LIMIT_APPROVE,  dara,   CUSTOMER,      403",
            "LIMIT_APPROVE,  chan,   LIMIT_CHECKER, 404",   // allowed in, but this id does not exist
            "LIMIT_APPROVE,  -,      -,             401",
            "UNLISTED,       dara,   CUSTOMER,      403",   // deny by default
            "HEALTH,         -,      -,             200",
    })
    void matrix(String endpoint, String caller, String role, int expected) throws Exception {
        MockHttpServletRequestBuilder request = request(endpoint);
        if (!caller.equals("-")) {
            request.with(jwt().jwt(j -> j.subject(caller).claim("realm_access", Map.of("roles", List.of(role))))
                    .authorities(SecurityConfig::realmRoles));
        }
        assertThat(mvc.perform(request).andReturn().getResponse().getStatus()).isEqualTo(expected);
    }

    private MockHttpServletRequestBuilder request(String endpoint) {
        return switch (endpoint) {
            case "ACCOUNTS" -> get("/api/v1/accounts");
            case "HISTORY" -> get("/api/v1/accounts/{id}/transactions", daraAccount);
            case "TRANSFER" -> post("/api/v1/transfers").header("Idempotency-Key", UUID.randomUUID().toString())
                    .contentType(MediaType.APPLICATION_JSON).content("""
                            {"fromAccountId":"%s","toAccountNo":"002","amount":"5.00","currency":"USD"}""".formatted(daraAccount));
            case "RECEIPT" -> get("/api/v1/transfers/{id}", daraTransfer);
            case "LIMIT_REQUEST" -> post("/api/v1/limit-changes").contentType(MediaType.APPLICATION_JSON).content("""
                    {"customerId":"%s","newLimit":"900.00","currency":"USD"}""".formatted(daraCustomer));
            case "LIMIT_APPROVE" -> post("/api/v1/limit-changes/{id}/approve", UUID.randomUUID());
            case "UNLISTED" -> get("/api/v1/something-new");
            case "HEALTH" -> get("/actuator/health/liveness");
            default -> throw new IllegalArgumentException(endpoint);
        };
    }
}
