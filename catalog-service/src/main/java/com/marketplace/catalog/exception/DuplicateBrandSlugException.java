package com.marketplace.catalog.exception;

import com.marketplace.common.exception.MarketplaceException;

public class DuplicateBrandSlugException extends MarketplaceException {

    public DuplicateBrandSlugException(String message) {
        super(message, "BUSINESS_RULE_VIOLATION");
    }

    public static DuplicateBrandSlugException of(String slug) {
        return new DuplicateBrandSlugException("Brand with slug '" + slug + "' already exists");
    }
}
