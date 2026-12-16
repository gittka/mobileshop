package com.marketplace.catalog.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductAttributeDto {
    private UUID id;
    private String name;
    private String value;
    private String attributeType;
    private Boolean isFilterable;
    private Boolean isVisible;
}
