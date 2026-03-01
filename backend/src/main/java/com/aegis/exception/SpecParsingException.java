package com.aegis.exception;

/**
 * Exception thrown when an uploaded OpenAPI specification cannot be parsed.
 *
 * <p>This may occur if the file is malformed, uses an unsupported OpenAPI version,
 * or contains structural errors that prevent the swagger-parser library from
 * extracting endpoint definitions.</p>
 *
 * @author Aegis Development Team
 * @since 1.0.0
 */
public class SpecParsingException extends RuntimeException {

    /**
     * Constructs a new spec parsing exception with the given message.
     *
     * @param message description of the parsing failure
     */
    public SpecParsingException(String message) {
        super(message);
    }

    /**
     * Constructs a new spec parsing exception with the given message and cause.
     *
     * @param message description of the parsing failure
     * @param cause   the underlying exception
     */
    public SpecParsingException(String message, Throwable cause) {
        super(message, cause);
    }
}
