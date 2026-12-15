package dev.minibank.transfer;

import dev.minibank.BusinessRuleException;
import dev.minibank.NotFoundException;
import dev.minibank.audit.AuditLog;
import org.springframework.stereotype.Service;

/**
 * Deliberately not transactional. When a transfer is refused, its transaction has already
 * rolled back by the time we get here, so the audit record commits on its own.
 */
@Service
public class TransferUseCase {
    private final TransferService transfers;
    private final AuditLog audit;

    public TransferUseCase(TransferService transfers, AuditLog audit) {
        this.transfers = transfers;
        this.audit = audit;
    }

    public TransferReceipt execute(TransferCommand cmd, Caller caller) {
        try {
            return transfers.transfer(cmd, caller);
        } catch (BusinessRuleException refused) {
            reject(cmd, caller, refused.code());
            throw refused;
        } catch (StepUpRequiredException refused) {
            reject(cmd, caller, "step-up-required");
            throw refused;
        } catch (NotFoundException refused) {
            reject(cmd, caller, "not-found");
            throw refused;
        }
    }

    private void reject(TransferCommand cmd, Caller caller, String reason) {
        audit.record(caller.subject(), "TRANSFER", cmd.fromAccountId().toString(), AuditLog.Outcome.REJECTED, reason);
    }
}
