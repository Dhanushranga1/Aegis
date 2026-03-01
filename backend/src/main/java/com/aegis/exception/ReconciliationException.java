package com.aegis.exception;

/**
 * Exception thrown when the reconciliation engine encounters an unrecoverable error
 * while processing a traffic log against API specifications.
 *
 * @author Aegis Development Team
 * @since 1.0.0
 */
public class ReconciliationException extends RuntimeException {

    /**
     * Constructs a new reconciliation exception with the given message.
     *
     * @param message description of the failure
     */
    public ReconciliationException(String message) {
        super(message);
    }

    /**
     * Constructs a new reconciliation exception with the given message and cause.
     *
     * @param message description of the failure
     * @param cause   the underlying exception that triggered this failure
     */
    public ReconciliationException(String message, Throwable cause) {
        super(message, cause);
    }
}
