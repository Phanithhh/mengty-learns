package dev.minibank.money;

/** The amount does not fit the currency, for example 0.5 riel. */
public class InvalidAmountException extends IllegalArgumentException {
    InvalidAmountException(String message, Throwable cause) {
        super(message, cause);
    }
}
