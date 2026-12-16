package com.marketplace.common.exception;

import lombok.Getter;

@Getter
public abstract class MarketplaceException extends RuntimeException {
    private final String errorCode;
    private final Object[] args;

    protected MarketplaceException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
        this.args = new Object[]{};
    }

    protected MarketplaceException(String message, String errorCode, Object... args) {
        super(message);
        this.errorCode = errorCode;
        this.args = args;
    }

    protected MarketplaceException(String message, String errorCode, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
        this.args = new Object[]{};
    }
}