package dev.minibank.transfer;

import dev.minibank.money.Money;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.UUID;

public record TransferCommand(String idempotencyKey, UUID fromAccountId, String toAccountNo, Money amount) {

    /** Same request, same hash. Money already normalised 25.0 and 25.00. */
    String requestHash() {
        String canonical = fromAccountId + "|" + toAccountNo + "|" + amount.amount().toPlainString() + "|" + amount.currency();
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(canonical.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Every Java platform must support SHA-256", e);
        }
    }
}
