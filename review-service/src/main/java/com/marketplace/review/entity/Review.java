package com.marketplace.review.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

/**
 * A review of a product (optionally attached to the store that sold it).
 *
 * <p>Eligibility to publish is enforced by the service layer against the
 * order service: a customer may review a product only after a delivered
 * order containing it. One review per (customer, product) — republishing
 * replaces the earlier review instead of forking a thread.
 */
@Entity
@Table(name = "reviews",
        uniqueConstraints = @UniqueConstraint(name = "uq_reviews_customer_product",
                columnNames = {"customer_id", "product_id"}),
        indexes = {
                @Index(name = "idx_reviews_product_id", columnList = "product_id"),
                @Index(name = "idx_reviews_store_id", columnList = "store_id")
        })
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Review {

    @Id
    private UUID id;

    @Column(name = "customer_id", nullable = false)
    private UUID customerId;

    @Column(name = "product_id", nullable = false)
    private UUID productId;

    @Column(name = "store_id")
    private UUID storeId;

    /** Order the review is anchored to (proof of purchase). */
    @Column(name = "order_id")
    private UUID orderId;

    /** 1..5. */
    @Column(name = "rating", nullable = false)
    private int rating;

    @Column(length = 255)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String content;

    /** Publicly visible; flagged reviews are hidden from public listings until moderated. */
    @Column(name = "visible", nullable = false)
    private boolean visible;

    @Column(name = "flag_count", nullable = false)
    @Builder.Default
    private int flagCount = 0;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    protected void onCreate() {
        if (id == null) {
            id = UUID.randomUUID();
        }
        if (createdAt == null) {
            createdAt = Instant.now();
        }
        updatedAt = createdAt;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }
}
