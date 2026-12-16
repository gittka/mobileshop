package com.marketplace.catalog.repository.elasticsearch;

import com.marketplace.catalog.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ProductDocumentRepository extends ElasticsearchRepository<ProductDocument, String> {

    Optional<ProductDocument> findBySku(String sku);

    Optional<ProductDocument> findBySlug(String slug);

    Page<ProductDocument> findByStoreId(String storeId, Pageable pageable);

    Page<ProductDocument> findByCategoryId(String categoryId, Pageable pageable);

    Page<ProductDocument> findByBrandId(String brandId, Pageable pageable);

    Page<ProductDocument> findByStatusAndVisibilityIn(String status, List<String> visibility, Pageable pageable);

    Page<ProductDocument> findByStoreIdAndStatusAndVisibilityIn(String storeId, String status, List<String> visibility, Pageable pageable);

    Page<ProductDocument> findByCategoryIdAndStatusAndVisibilityIn(String categoryId, String status, List<String> visibility, Pageable pageable);

    Page<ProductDocument> findByBasePriceBetween(java.math.BigDecimal minPrice, java.math.BigDecimal maxPrice, Pageable pageable);

    List<ProductDocument> findByStatus(String status);
}