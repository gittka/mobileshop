package com.marketplace.common.exception;

public class UnauthorizedException extends MarketplaceException {
    public UnauthorizedException(String message) {
        super(message, "UNAUTHORIZED");
    }

    public UnauthorizedException() {
        super("Unauthorized access", "UNAUTHORIZED");
    }
}