package com.marketplace.catalog.repository.elasticsearch;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Document(indexName = "products")
@Setting(settingPath = "elasticsearch/product-settings.json")
@Mapping(mappingPath = "elasticsearch/product-mappings.json")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductDocument {

    @Id
    private String id;

    @Field(type = FieldType.Keyword)
    private String storeId;

    @Field(type = FieldType.Keyword)
    private String categoryId;

    @Field(type = FieldType.Keyword)
    private String brandId;

    @Field(type = FieldType.Text, analyzer = "standard", searchAnalyzer = "standard")
    private String name;

    @Field(type = FieldType.Text, analyzer = "standard", searchAnalyzer = "standard")
    private String description;

    @Field(type = FieldType.Text, analyzer = "standard", searchAnalyzer = "standard")
    private String shortDescription;

    @Field(type = FieldType.Keyword)
    private String sku;

    @Field(type = FieldType.Keyword)
    private String slug;

    @Field(type = FieldType.Keyword)
    private String status;

    @Field(type = FieldType.Keyword)
    private String visibility;

    @Field(type = FieldType.Double)
    private BigDecimal basePrice;

    @Field(type = FieldType.Keyword)
    private String currency;

    @Field(type = FieldType.Boolean)
    private Boolean requiresShipping;

    @Field(type = FieldType.Boolean)
    private Boolean trackInventory;

    @Field(type = FieldType.Integer)
    private Integer totalInventory;

    @Field(type = FieldType.Nested)
    private List<VariantDocument> variants;

    @Field(type = FieldType.Nested)
    private List<AttributeDocument> attributes;

    @Field(type = FieldType.Date)
    private Instant publishedAt;

    @Field(type = FieldType.Date)
    private Instant createdAt;

    @Field(type = FieldType.Date)
    private Instant updatedAt;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class VariantDocument {
        @Field(type = FieldType.Keyword)
        private String id;

        @Field(type = FieldType.Keyword)
        private String sku;

        @Field(type = FieldType.Text)
        private String name;

        @Field(type = FieldType.Double)
        private BigDecimal price;

        @Field(type = FieldType.Integer)
        private Integer inventoryQuantity;

        @Field(type = FieldType.Keyword)
        private String status;

        @Field(type = FieldType.Nested)
        private List<AttributeDocument> attributes;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class AttributeDocument {
        @Field(type = FieldType.Keyword)
        private String name;

        @Field(type = FieldType.Text)
        private String value;

        @Field(type = FieldType.Keyword)
        private String attributeType;

        @Field(type = FieldType.Boolean)
        private Boolean isFilterable;
    }
}