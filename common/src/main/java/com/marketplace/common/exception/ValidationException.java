package com.marketplace.common.exception;

/**
 * Thrown when a request payload or argument fails a validation check.
 */
public class ValidationException extends MarketplaceException {

    public ValidationException(String message) {
        super(message, "VALIDATION_ERROR");
    }

    public ValidationException(String message, Object... args) {
        super(message, "VALIDATION_ERROR", args);
    }

    public ValidationException(String message, Throwable cause) {
        super(message, "VALIDATION_ERROR", cause);
    }
}
