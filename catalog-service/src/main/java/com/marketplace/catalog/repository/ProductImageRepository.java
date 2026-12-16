package com.marketplace.catalog.repository;

import com.marketplace.catalog.entity.ProductImage;
import com.marketplace.catalog.entity.ProductVariant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ProductImageRepository extends JpaRepository<ProductImage, UUID> {

    List<ProductImage> findByProductIdOrderByPositionAsc(UUID productId);

    Optional<ProductImage> findByProductIdAndIsMainTrue(UUID productId);

    List<ProductImage> findByVariantIdOrderByPositionAsc(UUID variantId);

    void deleteByProductId(UUID productId);

    void deleteByVariantId(UUID variantId);
}