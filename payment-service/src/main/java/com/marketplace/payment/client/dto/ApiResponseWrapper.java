package com.marketplace.payment.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

/**
 * Local mirror of the shared {@code ApiResponse<T>} envelope, so this service
 * never compile-couples to another service's jars.
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ApiResponseWrapper<T> {
    private boolean success;
    private T data;
    private String message;
    private String errorCode;
}
