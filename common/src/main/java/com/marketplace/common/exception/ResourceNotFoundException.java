package com.marketplace.common.exception;

public class ResourceNotFoundException extends MarketplaceException {
    public ResourceNotFoundException(String message) {
        super(message, "RESOURCE_NOT_FOUND");
    }

    public ResourceNotFoundException(String resource, Object id) {
        super(String.format("%s not found with id: %s", resource, id),
                "RESOURCE_NOT_FOUND", resource, id);
    }

    public ResourceNotFoundException(String resource, String field, Object value) {
        super(String.format("%s not found with %s: %s", resource, field, value),
                "RESOURCE_NOT_FOUND", resource, field, value);
    }
}