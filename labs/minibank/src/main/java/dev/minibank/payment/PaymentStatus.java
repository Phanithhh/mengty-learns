package dev.minibank.payment;

import java.util.Set;

/**
 * States of a payment that leaves the bank. UNKNOWN is a real state:
 * a timeout means "no answer yet", not "it failed".
 */
public enum PaymentStatus {
    CREATED, SENT, UNKNOWN, SUCCEEDED, FAILED, REVERSED;

    public Set<PaymentStatus> next() {
        return switch (this) {
            case CREATED -> Set.of(SENT, FAILED);
            case SENT -> Set.of(SUCCEEDED, FAILED, UNKNOWN);
            case UNKNOWN -> Set.of(SUCCEEDED, FAILED);   // only a status check or reconciliation decides
            case SUCCEEDED -> Set.of(REVERSED);
            case FAILED, REVERSED -> Set.of();
        };
    }

    public PaymentStatus moveTo(PaymentStatus target) {
        if (!next().contains(target)) {
            throw new IllegalStateException("illegal change: " + this + " -> " + target);
        }
        return target;
    }
}
