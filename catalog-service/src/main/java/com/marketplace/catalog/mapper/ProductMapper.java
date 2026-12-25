package com.marketplace.catalog.mapper;

import com.marketplace.catalog.dto.*;
import com.marketplace.catalog.entity.*;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ProductMapper {

    @Mapping(target = "category", source = "category")
    @Mapping(target = "brand", source = "brand")
    @Mapping(target = "totalStock", expression = "java(calculateTotalStock(product))")
    ProductDto toDto(Product product);

    default Integer calculateTotalStock(Product product) {
        if (product.getVariants() == null) return 0;
        // NOTE: product.getVariants() must be JOIN FETCH'd in the repository query
        // to avoid lazy-loading N+1 risk. Ensure the calling JPA query uses
        // a FETCH join on variants.
        return product.getVariants().stream()
                .mapToInt(ProductVariant::getInventoryQuantity)
                .sum();
    }

    ProductVariantDto toVariantDto(ProductVariant variant);

    ProductImageDto toImageDto(ProductImage image);

    ProductAttributeDto toAttributeDto(ProductAttribute attribute);

    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    @Mapping(target = "slug", source = "slug")
    BrandSummaryDto toBrandSummaryDto(Brand brand);
}
