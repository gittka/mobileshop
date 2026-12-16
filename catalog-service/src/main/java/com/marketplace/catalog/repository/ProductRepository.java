package com.marketplace.catalog.repository;

import com.marketplace.catalog.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ProductRepository extends JpaRepository<Product, UUID>, JpaSpecificationExecutor<Product> {

    Optional<Product> findBySku(String sku);

    Optional<Product> findBySlug(String slug);

    List<Product> findByStoreId(UUID storeId);

    List<Product> findByStoreIdAndStatus(UUID storeId, Product.ProductStatus status);

    Page<Product> findByStoreIdAndStatus(UUID storeId, Product.ProductStatus status, Pageable pageable);

    List<Product> findByCategoryId(UUID categoryId);

    Page<Product> findByCategoryId(UUID categoryId, Pageable pageable);

    List<Product> findByBrandId(UUID brandId);

    Page<Product> findByBrandId(UUID brandId, Pageable pageable);

    List<Product> findByStatus(Product.ProductStatus status);

    Page<Product> findByStatus(Product.ProductStatus status, Pageable pageable);

    List<Product> findByStoreIdAndCategoryId(UUID storeId, UUID categoryId);

    Page<Product> findByStoreIdAndCategoryId(UUID storeId, UUID categoryId, Pageable pageable);

    boolean existsBySku(String sku);

    boolean existsBySkuAndIdNot(String sku, UUID id);

    boolean existsBySlug(String slug);

    boolean existsBySlugAndIdNot(String slug, UUID id);

    @Query("SELECT p FROM Product p WHERE p.status = 'ACTIVE' AND p.visibility IN ('VISIBLE', 'SEARCH_ONLY') AND " +
           "(p.name ILIKE %:search% OR p.description ILIKE %:search% OR p.shortDescription ILIKE %:search% OR p.sku ILIKE %:search%) " +
           "ORDER BY p.createdAt DESC")
    Page<Product> searchActiveProducts(@Param("search") String search, Pageable pageable);

    @Query("SELECT p FROM Product p WHERE p.status = 'ACTIVE' AND p.visibility IN ('VISIBLE', 'CATALOG_ONLY', 'SEARCH_ONLY') " +
           "AND p.category.id = :categoryId ORDER BY p.createdAt DESC")
    Page<Product> findActiveByCategoryId(@Param("categoryId") UUID categoryId, Pageable pageable);

    @Query("SELECT p FROM Product p WHERE p.status = 'ACTIVE' AND p.visibility IN ('VISIBLE', 'CATALOG_ONLY', 'SEARCH_ONLY') " +
           "AND p.brand.id = :brandId ORDER BY p.createdAt DESC")
    Page<Product> findActiveByBrandId(@Param("brandId") UUID brandId, Pageable pageable);

    @Query("SELECT p FROM Product p WHERE p.status = 'ACTIVE' AND p.visibility IN ('VISIBLE', 'SEARCH_ONLY') " +
           "AND p.storeId = :storeId ORDER BY p.createdAt DESC")
    Page<Product> findActiveByStoreId(@Param("storeId") UUID storeId, Pageable pageable);

    @Query("SELECT p FROM Product p WHERE p.status = 'ACTIVE' AND p.visibility IN ('VISIBLE', 'SEARCH_ONLY') " +
           "AND p.basePrice BETWEEN :minPrice AND :maxPrice ORDER BY p.basePrice ASC")
    Page<Product> findActiveByPriceRange(@Param("minPrice") java.math.BigDecimal minPrice,
                                          @Param("maxPrice") java.math.BigDecimal maxPrice,
                                          Pageable pageable);

    @Query("SELECT COUNT(p) FROM Product p WHERE p.storeId = :storeId AND p.status = 'ACTIVE'")
    long countActiveByStoreId(@Param("storeId") UUID storeId);

    @Query(value = "SELECT COUNT(DISTINCT p.id) FROM products p " +
           "WHERE p.store_id = :storeId AND p.status = 'ACTIVE' AND p.track_inventory = true " +
           "AND NOT EXISTS (SELECT 1 FROM product_variants v " +
           "WHERE v.product_id = p.id AND v.status = 'ACTIVE' AND v.inventory_quantity > 0)", nativeQuery = true)
    long countOutOfStockByStoreId(@Param("storeId") UUID storeId);

    @Query(value = "SELECT COUNT(DISTINCT p.id) FROM products p " +
           "WHERE p.store_id = :storeId AND p.status = 'ACTIVE' AND p.track_inventory = true " +
           "AND EXISTS (SELECT 1 FROM product_variants v " +
           "WHERE v.product_id = p.id AND v.status = 'ACTIVE' " +
           "AND v.inventory_quantity > 0 AND v.inventory_quantity <= COALESCE(v.low_stock_threshold, 0))", nativeQuery = true)
    long countLowStockByStoreId(@Param("storeId") UUID storeId);
}