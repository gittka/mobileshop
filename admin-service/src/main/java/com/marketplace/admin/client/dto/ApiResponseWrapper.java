package com.marketplace.admin.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

/**
 * Local mirror of the shared {@code ApiResponse<T>} envelope. Downstream
 * services all wrap their payloads in this shape; a local copy keeps this
 * service compile-decoupled from the concrete downstream classes.
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ApiResponseWrapper<T> {
    private boolean success;
    private T data;
    private String message;
    private String errorCode;
}
