package com.marketplace.catalog.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

/**
 * Local mirror of the shared {@code ApiResponse<T>} envelope used by
 * store-service. A generic wrapper keeps the catalog service compile-decoupled
 * from the concrete store-service classes.
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class StoreApiResponse<T> {
    private boolean success;
    private T data;
    private String message;
    private String errorCode;
}
