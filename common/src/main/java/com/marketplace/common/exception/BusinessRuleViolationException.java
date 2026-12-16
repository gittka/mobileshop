package com.marketplace.common.exception;

public class BusinessRuleViolationException extends MarketplaceException {
    public BusinessRuleViolationException(String message) {
        super(message, "BUSINESS_RULE_VIOLATION");
    }

    public BusinessRuleViolationException(String message, Object... args) {
        super(message, "BUSINESS_RULE_VIOLATION", args);
    }
}