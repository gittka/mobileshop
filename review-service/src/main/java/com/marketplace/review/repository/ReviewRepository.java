package com.marketplace.review.repository;

import com.marketplace.review.entity.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ReviewRepository extends JpaRepository<Review, UUID> {

    Optional<Review> findByCustomerIdAndProductId(UUID customerId, UUID productId);

    Page<Review> findByProductIdAndVisible(UUID productId, boolean visible, Pageable pageable);

    Page<Review> findByStoreIdAndVisible(UUID storeId, boolean visible, Pageable pageable);

    Page<Review> findByCustomerId(UUID customerId, Pageable pageable);

    @Query("SELECT r FROM Review r WHERE r.productId = :productId AND r.visible = true")
    List<Review> findVisibleByProductId(@Param("productId") UUID productId);

    @Query("""
            SELECT AVG(r.rating)
            FROM Review r
            WHERE r.productId = :productId AND r.visible = true
            """)
    @Param("productId")
    BigDecimal averageRatingForProduct(UUID productId);

    @Query("""
            SELECT COUNT(r)
            FROM Review r
            WHERE r.productId = :productId AND r.visible = true
            """)
    @Param("productId")
    long visibleCountForProduct(UUID productId);

    @Query("""
            SELECT AVG(r.rating)
            FROM Review r
            WHERE r.storeId = :storeId AND r.visible = true
            """)
    @Param("storeId")
    BigDecimal averageRatingForStore(UUID storeId);

    @Query("""
            SELECT COUNT(r)
            FROM Review r
            WHERE r.storeId = :storeId AND r.visible = true
            """)
    @Param("storeId")
    long visibleCountForStore(UUID storeId);
}
