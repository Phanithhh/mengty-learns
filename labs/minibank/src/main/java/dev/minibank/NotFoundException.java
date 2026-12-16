package dev.minibank;

/** Used both for "does not exist" and "exists, but it is not yours". The caller can't tell which. */
public class NotFoundException extends RuntimeException {
    public NotFoundException(String what) {
        super(what + " not found");
    }
}
