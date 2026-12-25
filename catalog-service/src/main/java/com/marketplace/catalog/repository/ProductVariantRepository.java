package com.marketplace.catalog.repository;

import com.marketplace.catalog.entity.ProductVariant;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ProductVariantRepository extends JpaRepository<ProductVariant, UUID> {

    Optional<ProductVariant> findBySku(String sku);

    Optional<ProductVariant> findByBarcode(String barcode);

    List<ProductVariant> findByProductId(UUID productId);

    List<ProductVariant> findByProductIdAndStatus(UUID productId, ProductVariant.VariantStatus status);

    Page<ProductVariant> findByProductIdAndStatus(UUID productId, ProductVariant.VariantStatus status, Pageable pageable);

    Optional<ProductVariant> findByProductIdAndIsDefaultTrue(UUID productId);

    List<ProductVariant> findByProductIdOrderByPositionAsc(UUID productId);

    boolean existsBySku(String sku);

    boolean existsBySkuAndIdNot(String sku, UUID id);

    boolean existsByBarcode(String barcode);

    boolean existsByBarcodeAndIdNot(String barcode, UUID id);

    @Query("SELECT v FROM ProductVariant v WHERE v.product.id = :productId AND v.status = 'ACTIVE' AND v.inventoryQuantity <= v.lowStockThreshold")
    List<ProductVariant> findLowStockVariants(@Param("productId") UUID productId);

    @Query("SELECT v FROM ProductVariant v WHERE v.product.id = :productId AND v.status = 'ACTIVE' AND v.inventoryQuantity <= 0")
    List<ProductVariant> findOutOfStockVariants(@Param("productId") UUID productId);

    @Query("SELECT SUM(v.inventoryQuantity) FROM ProductVariant v WHERE v.product.id = :productId AND v.status = 'ACTIVE'")
    Integer getTotalInventoryByProductId(@Param("productId") UUID productId);
}