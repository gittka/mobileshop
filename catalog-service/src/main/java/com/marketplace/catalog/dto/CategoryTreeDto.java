package com.marketplace.catalog.dto;

import lombok.*;
import java.io.Serializable;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CategoryTreeDto implements Serializable {

    private UUID id;
    private String name;
    private String slug;
    private String description;
    private UUID parentId;
    private String imageUrl;
    private Boolean isActive;
    private Integer sortOrder;
    private String metaTitle;
    private String metaDescription;

    @Builder.Default
    private List<CategoryTreeDto> children = List.of();
}