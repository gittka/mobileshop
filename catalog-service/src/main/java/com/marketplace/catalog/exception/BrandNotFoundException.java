package com.marketplace.catalog.exception;

import com.marketplace.common.exception.MarketplaceException;

public class BrandNotFoundException extends MarketplaceException {

    public BrandNotFoundException(String message) {
        super(message, "RESOURCE_NOT_FOUND");
    }

    public BrandNotFoundException(String resource, Object value) {
        super(resource + " not found with value: " + value, "RESOURCE_NOT_FOUND");
    }
}
