package dev.minibank.web;

import dev.minibank.limits.LimitChangeService;
import dev.minibank.money.Currency;
import dev.minibank.money.Money;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/limit-changes")
class LimitChangeController {
    record LimitChangeRequest(@NotNull UUID customerId,
                              @NotNull @Pattern(regexp = "\\d{1,15}(\\.\\d{1,2})?") String newLimit,
                              @NotNull Currency currency) {}

    private final LimitChangeService limits;

    LimitChangeController(LimitChangeService limits) {
        this.limits = limits;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    Map<String, UUID> request(@Valid @RequestBody LimitChangeRequest body, @AuthenticationPrincipal Jwt token) {
        return Map.of("id", limits.request(body.customerId(), Money.of(body.newLimit(), body.currency()), token.getSubject()));
    }

    @PostMapping("/{id}/approve")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void approve(@PathVariable UUID id, @AuthenticationPrincipal Jwt token) {
        limits.approve(id, token.getSubject());
    }
}
