package com.marketplace.catalog.exception;

import com.marketplace.common.exception.MarketplaceException;

public class DuplicateCategorySlugException extends MarketplaceException {

    public DuplicateCategorySlugException(String message) {
        super(message, "BUSINESS_RULE_VIOLATION");
    }

    public static DuplicateCategorySlugException of(String slug) {
        return new DuplicateCategorySlugException("Category with slug '" + slug + "' already exists");
    }
}
