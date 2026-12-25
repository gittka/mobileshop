package com.marketplace.review.service;

import com.marketplace.common.event.ReviewApprovedEvent;
import com.marketplace.common.event.ReviewCreatedEvent;
import com.marketplace.common.exception.BusinessRuleViolationException;
import com.marketplace.common.exception.ForbiddenException;
import com.marketplace.common.exception.ResourceNotFoundException;
import com.marketplace.common.security.JwtUserDetails;
import com.marketplace.review.client.CatalogClient;
import com.marketplace.review.client.OrderClient;
import com.marketplace.review.client.StoreClient;
import com.marketplace.review.client.dto.ApiResponseWrapper;
import com.marketplace.review.client.dto.CatalogProductViewDto;
import com.marketplace.review.client.dto.StoreViewDto;
import com.marketplace.review.dto.CreateReviewRequest;
import com.marketplace.review.dto.ProductReviewStatsDto;
import com.marketplace.review.dto.ReviewDto;
import com.marketplace.review.entity.Review;
import com.marketplace.review.repository.ReviewRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Review lifecycle with strict proof-of-purchase:
 *
 * <ul>
 *   <li>a customer may review a product only after a DELIVERED order of
 *       theirs that contains it (checked against the order service);</li>
 *   <li>one review per (customer, product) — republishing replaces the
 *       earlier review;</li>
 *   <li>a seller may only moderate reviews of their own store.</li>
 * </ul>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final OrderClient orderClient;
    private final CatalogClient catalogClient;
    private final StoreClient storeClient;
    private final ReviewEventPublisher eventPublisher;

    @Transactional
    public ReviewDto createReview(JwtUserDetails customer, CreateReviewRequest request) {
        UUID customerId = customer.getUserId();
        if (customerId == null) {
            throw new ForbiddenException("Authenticated principal has no user identity");
        }

        // Product must exist and belong to the claimed store.
        CatalogProductViewDto product;
        try {
            product = catalogClient.getProductById(request.getProductId());
        } catch (RuntimeException e) {
            throw new ResourceNotFoundException("Product", request.getProductId().toString());
        }
        if (product == null) {
            throw new ResourceNotFoundException("Product", request.getProductId().toString());
        }
        if (!request.getStoreId().equals(product.getStoreId())) {
            throw new BusinessRuleViolationException(
                    "Product does not belong to the requested store: " + request.getStoreId());
        }

        // Proof of purchase: order service answers strictly yes/no.
        boolean eligible = checkPurchase(customer, request);
        if (!eligible) {
            throw new BusinessRuleViolationException(
                    "You can review this product only after a delivered order that contains it");
        }

        boolean flagged = request.getFlagReason() != null && !request.getFlagReason().isBlank();

        Review existing = reviewRepository
                .findByCustomerIdAndProductId(customerId, request.getProductId())
                .orElse(null);

        Review review;
        boolean replaced;
        if (existing != null) {
            review = existing;
            replaced = true;
            review.setRating(request.getRating());
            review.setTitle(request.getTitle());
            review.setContent(request.getContent().trim());
            review.setOrderId(request.getOrderId());
            review.setVisible(!flagged);
            review.setFlagCount(0);
        } else {
            review = Review.builder()
                    .id(UUID.randomUUID())
                    .customerId(customerId)
                    .productId(request.getProductId())
                    .storeId(request.getStoreId())
                    .orderId(request.getOrderId())
                    .rating(request.getRating())
                    .title(request.getTitle())
                    .content(request.getContent().trim())
                    .visible(!flagged)
                    .flagCount(0)
                    .build();
            replaced = false;
        }
        review = reviewRepository.save(review);

        eventPublisher.publishReviewCreated(ReviewCreatedEvent.builder()
                .reviewId(review.getId())
                .reviewerId(customerId)
                .storeId(review.getStoreId())
                .productId(review.getProductId())
                .orderId(review.getOrderId())
                .rating(review.getRating())
                .title(review.getTitle())
                .flagged(flagged)
                .occurredAt(Instant.now())
                .build());

        if (replaced) {
            log.info("Customer {} replaced existing review for product {}", customerId, request.getProductId());
        }
        return toDto(review, product.getName());
    }

    private boolean checkPurchase(JwtUserDetails customer, CreateReviewRequest request) {
        try {
            ApiResponseWrapper<Boolean> response = orderClient.isReviewEligible(
                    customer.getUserId(), request.getProductId(), request.getOrderId());
            return response != null && response.isSuccess() && Boolean.TRUE.equals(response.getData());
        } catch (RuntimeException e) {
            log.warn("Order-service eligibility check failed for product {} (order {}): {}",
                    request.getProductId(), request.getOrderId(), e.getMessage());
            return false;
        }
    }

    @Transactional(readOnly = true)
    public Page<ReviewDto> getReviewsForProduct(UUID productId, Pageable pageable) {
        return reviewRepository.findByProductIdAndVisible(productId, true, pageable)
                .map(this::toDto)
                .map(dto -> enrich(dto));
    }

    @Transactional(readOnly = true)
    public Page<ReviewDto> getReviewsForStore(UUID storeId, Pageable pageable) {
        return reviewRepository.findByStoreIdAndVisible(storeId, true, pageable)
                .map(this::toDto)
                .map(this::enrich);
    }

    @Transactional(readOnly = true)
    public Page<ReviewDto> getCustomerReviews(UUID customerId, Pageable pageable) {
        if (customerId == null) {
            throw new ForbiddenException("Authenticated principal has no user identity");
        }
        return reviewRepository.findByCustomerId(customerId, pageable)
                .map(this::toDto)
                .map(this::enrich);
    }

    @Transactional(readOnly = true)
    public ProductReviewStatsDto getProductStats(UUID productId) {
        BigDecimal average = reviewRepository.averageRatingForProduct(productId);
        long count = reviewRepository.visibleCountForProduct(productId);
        List<Review> all = reviewRepository.findVisibleByProductId(productId);
        int[] distribution = new int[5];
        for (Review r : all) {
            int idx = r.getRating() - 1;
            if (idx >= 0 && idx < 5) {
                distribution[idx]++;
            }
        }
        return ProductReviewStatsDto.builder()
                .productId(productId)
                .reviewCount(count)
                .averageRating(average == null ? BigDecimal.ZERO : average.setScale(2, RoundingMode.HALF_UP))
                .ratingDistribution(distribution)
                .build();
    }

    @Transactional(readOnly = true)
    public ProductReviewStatsDto getStoreStats(UUID storeId) {
        BigDecimal average = reviewRepository.averageRatingForStore(storeId);
        long count = reviewRepository.visibleCountForStore(storeId);
        return ProductReviewStatsDto.builder()
                .reviewCount(count)
                .averageRating(average == null ? BigDecimal.ZERO : average.setScale(2, RoundingMode.HALF_UP))
                .build();
    }

    /**
     * Seller-side moderation: hide/show a review, or raise the flag counter.
     * A seller may only act on reviews of their own store.
     */
    @Transactional
    public ReviewDto moderateReview(JwtUserDetails seller, UUID reviewId, boolean visible, boolean addFlag) {
        if (seller.getStoreId() == null) {
            throw new ForbiddenException("Authenticated user has no associated store");
        }
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Review", reviewId.toString()));
        if (!review.getStoreId().equals(seller.getStoreId())) {
            throw new ForbiddenException("Review does not belong to the authenticated user's store");
        }
        review.setVisible(visible);
        if (addFlag) {
            review.setFlagCount(review.getFlagCount() + 1);
        }
        review = reviewRepository.save(review);

        if (review.isVisible()) {
            eventPublisher.publishReviewApproved(ReviewApprovedEvent.builder()
                    .reviewId(review.getId())
                    .reviewerId(review.getCustomerId())
                    .storeId(review.getStoreId())
                    .productId(review.getProductId())
                    .rating(review.getRating())
                    .occurredAt(Instant.now())
                    .build());
        }
        return toDto(review, null);
    }

    private ReviewDto enrich(ReviewDto dto) {
        if (dto.getProductId() != null) {
            try {
                CatalogProductViewDto product = catalogClient.getProductById(dto.getProductId());
                dto.setProductName(product == null ? null : product.getName());
            } catch (RuntimeException e) {
                log.debug("Could not enrich product name for review {}: {}", dto.getId(), e.getMessage());
            }
        }
        if (dto.getStoreId() != null) {
            try {
                ApiResponseWrapper<StoreViewDto> storeResponse = storeClient.getStoreById(dto.getStoreId());
                StoreViewDto store = storeResponse == null ? null : storeResponse.getData();
                dto.setStoreName(store == null ? null : store.getName());
            } catch (RuntimeException e) {
                log.debug("Could not enrich store name for review {}: {}", dto.getId(), e.getMessage());
            }
        }
        return dto;
    }

    private ReviewDto toDto(Review r) {
        return toDto(r, null);
    }

    private ReviewDto toDto(Review r, String productName) {
        return ReviewDto.builder()
                .id(r.getId())
                .customerId(r.getCustomerId())
                .productId(r.getProductId())
                .storeId(r.getStoreId())
                .orderId(r.getOrderId())
                .rating(r.getRating())
                .title(r.getTitle())
                .content(r.getContent())
                .visible(r.isVisible())
                .flagCount(r.getFlagCount())
                .createdAt(r.getCreatedAt())
                .updatedAt(r.getUpdatedAt())
                .productName(productName)
                .build();
    }
}
