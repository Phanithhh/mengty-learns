package dev.minibank.transfer;

public class StepUpRequiredException extends RuntimeException {
    private final String requiredAcr;

    public StepUpRequiredException(String requiredAcr) {
        super("This amount needs a stronger login");
        this.requiredAcr = requiredAcr;
    }

    public String requiredAcr() {
        return requiredAcr;
    }
}
