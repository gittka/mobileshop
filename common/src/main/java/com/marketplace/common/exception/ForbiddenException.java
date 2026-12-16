package com.marketplace.common.exception;

public class ForbiddenException extends MarketplaceException {
    public ForbiddenException(String message) {
        super(message, "FORBIDDEN");
    }

    public ForbiddenException() {
        super("Access denied", "FORBIDDEN");
    }
}