package com.marketplace.notification.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

/**
 * Local mirror of the shared {@code ApiResponse<T>} envelope returned by
 * other services' REST endpoints. Declared locally to avoid a compile-time
 * dependency on the target service.
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ApiResponseWrapper<T> {
    private boolean success;
    private T data;
    private String message;
    private String errorCode;
}
