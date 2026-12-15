package dev.minibank.transfer;

import dev.minibank.money.Money;
import java.time.Instant;
import java.util.UUID;

/** replayed = true means this key was already used, and no new money moved. */
public record TransferReceipt(UUID id, Money amount, Instant createdAt, boolean replayed) {}
