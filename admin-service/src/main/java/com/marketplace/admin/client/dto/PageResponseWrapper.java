package com.marketplace.admin.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.List;

/**
 * Local mirror of the shared {@code PageResponse<T>} envelope returned by
 * downstream paged endpoints.
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class PageResponseWrapper<T> {
    private List<T> content;
    private int page;
    private int size;
    private long totalElements;
    private int totalPages;
    private boolean first;
    private boolean last;
}
