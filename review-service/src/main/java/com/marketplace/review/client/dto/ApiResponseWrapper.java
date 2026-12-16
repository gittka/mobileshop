package com.marketplace.review.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

/**
 * Local mirror of the shared {@code ApiResponse<T>} envelope used by the
 * store and order services — avoids compile-coupling to the common DTOs when
 * only a subset of fields is needed.
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ApiResponseWrapper<T> {
    private boolean success;
    private T data;
    private String message;
    private String errorCode;
}
