package com.marketplace.catalog.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.List;

/**
 * Local mirror of store-service's {@code PageResponse<T>} envelope — catalog
 * only needs {@code content} when resolving the caller's owned stores.
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class PageResponseView<T> {
    private List<T> content;
    private int page;
    private int size;
    private long totalElements;
    private int totalPages;
}
