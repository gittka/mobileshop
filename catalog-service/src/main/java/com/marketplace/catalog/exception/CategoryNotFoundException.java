package com.marketplace.catalog.exception;

import com.marketplace.common.exception.MarketplaceException;

public class CategoryNotFoundException extends MarketplaceException {

    public CategoryNotFoundException(String message) {
        super(message, "RESOURCE_NOT_FOUND");
    }

    public CategoryNotFoundException(String resource, Object value) {
        super(resource + " not found with value: " + value, "RESOURCE_NOT_FOUND");
    }
}
