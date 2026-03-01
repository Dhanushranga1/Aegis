package com.aegis.exception;

/**
 * Exception thrown when a requested resource (shadow API, pending spec, etc.) does not exist.
 * Results in a 404 Not Found response via the {@link GlobalExceptionHandler}.
 *
 * @author Aegis Development Team
 * @since 1.0.0
 */
public class ResourceNotFoundException extends RuntimeException {

    /**
     * Constructs a new resource-not-found exception.
     *
     * @param message description identifying the missing resource
     */
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
