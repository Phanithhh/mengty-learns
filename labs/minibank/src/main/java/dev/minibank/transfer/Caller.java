package dev.minibank.transfer;

/** Who is asking, taken from the verified token and never from the request body. */
public record Caller(String subject, String acr) {}
