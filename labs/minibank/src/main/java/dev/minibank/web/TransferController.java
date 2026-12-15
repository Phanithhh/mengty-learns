package dev.minibank.web;

import dev.minibank.money.Currency;
import dev.minibank.money.Money;
import dev.minibank.transfer.Caller;
import dev.minibank.transfer.TransferCommand;
import dev.minibank.transfer.TransferReceipt;
import dev.minibank.transfer.TransferService;
import dev.minibank.transfer.TransferUseCase;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.net.URI;
import java.time.Instant;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/transfers")
class TransferController {
    record TransferRequest(
            @NotNull UUID fromAccountId,
            @NotBlank @Size(max = 34) String toAccountNo,
            @NotNull @Pattern(regexp = "\\d{1,15}(\\.\\d{1,2})?", message = "must be a plain decimal such as 25.00") String amount,
            @NotNull Currency currency) {}

    record TransferView(UUID transferId, String status, String amount, String currency, Instant postedAt) {
        static TransferView of(TransferReceipt r) {
            return new TransferView(r.id(), "POSTED", r.amount().amount().toPlainString(),
                    r.amount().currency().name(), r.createdAt());
        }
    }

    private final TransferUseCase useCase;
    private final TransferService transfers;

    TransferController(TransferUseCase useCase, TransferService transfers) {
        this.useCase = useCase;
        this.transfers = transfers;
    }

    @PostMapping
    ResponseEntity<TransferView> create(
            @RequestHeader("Idempotency-Key") @NotBlank @Size(max = 100) String key,
            @Valid @RequestBody TransferRequest body,
            @AuthenticationPrincipal Jwt token) {
        var command = new TransferCommand(key, body.fromAccountId(), body.toAccountNo(),
                Money.of(body.amount(), body.currency()));
        var caller = new Caller(token.getSubject(), token.getClaimAsString("acr"));

        TransferReceipt receipt = useCase.execute(command, caller);
        return ResponseEntity.created(URI.create("/api/v1/transfers/" + receipt.id())).body(TransferView.of(receipt));
    }

    @GetMapping("/{id}")
    TransferView find(@PathVariable UUID id, @AuthenticationPrincipal Jwt token) {
        return TransferView.of(transfers.find(id, token.getSubject()));
    }
}
