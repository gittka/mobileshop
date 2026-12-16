package com.marketplace.catalog.repository;

import com.marketplace.catalog.entity.ProductAttribute;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ProductAttributeRepository extends JpaRepository<ProductAttribute, UUID> {

    List<ProductAttribute> findByProductIdOrderByPositionAsc(UUID productId);

    List<ProductAttribute> findByProductIdAndIsFilterableTrue(UUID productId);

    List<ProductAttribute> findByProductIdAndIsVisibleTrue(UUID productId);

    void deleteByProductId(UUID productId);
}