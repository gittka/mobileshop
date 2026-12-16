package com.marketplace.review.service;

import com.marketplace.common.exception.BusinessRuleViolationException;
import com.marketplace.common.exception.ForbiddenException;
import com.marketplace.common.exception.ResourceNotFoundException;
import com.marketplace.common.security.JwtUserDetails;
import com.marketplace.review.client.CatalogClient;
import com.marketplace.review.client.OrderClient;
import com.marketplace.review.client.StoreClient;
import com.marketplace.review.client.dto.ApiResponseWrapper;
import com.marketplace.review.client.dto.CatalogProductViewDto;
import com.marketplace.review.dto.CreateReviewRequest;
import com.marketplace.review.dto.ReviewDto;
import com.marketplace.review.entity.Review;
import com.marketplace.review.repository.ReviewRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReviewServiceTest {

    private static final UUID CUSTOMER1 = UUID.fromString("33333333-3333-3333-3333-333333333333");
    private static final UUID SELLER1 = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID STORE1 = UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa");
    private static final UUID P1 = UUID.fromString("b0000000-0000-0000-0000-000000000001");
    private static final UUID ORDER1 = UUID.fromString("f0000000-0000-0000-0000-000000000001");
    private static final UUID REVIEW1 = UUID.fromString("01000000-0000-0000-0000-000000000001");

    @Mock
    private ReviewRepository reviewRepository;
    @Mock
    private OrderClient orderClient;
    @Mock
    private CatalogClient catalogClient;
    @Mock
    private StoreClient storeClient;
    @Mock
    private ReviewEventPublisher eventPublisher;

    private ReviewService service;

    @BeforeEach
    void setUp() {
        service = new ReviewService(reviewRepository, orderClient, catalogClient, storeClient, eventPublisher);
    }

    private static JwtUserDetails customer(UUID id) {
        return JwtUserDetails.builder().userId(id).build();
    }

    private static CreateReviewRequest request(UUID product, UUID store, UUID order, Integer rating, String flagReason) {
        CreateReviewRequest req = new CreateReviewRequest();
        req.setProductId(product);
        req.setStoreId(store);
        req.setOrderId(order);
        req.setRating(rating);
        req.setTitle("title");
        req.setContent("great product  ");
        req.setFlagReason(flagReason);
        return req;
    }

    private static CatalogProductViewDto product(UUID id, UUID store, String name) {
        CatalogProductViewDto p = new CatalogProductViewDto();
        p.setId(id);
        p.setStoreId(store);
        p.setName(name);
        return p;
    }

    private static ApiResponseWrapper<Boolean> eligible(boolean value) {
        ApiResponseWrapper<Boolean> wrapper = new ApiResponseWrapper<>();
        wrapper.setSuccess(true);
        wrapper.setData(value);
        return wrapper;
    }

    @Test
    void createReview_newReviewWhenEligibleAndNoExisting() {
        when(catalogClient.getProductById(P1)).thenReturn(product(P1, STORE1, "Fromage de chèvre affiné"));
        when(orderClient.isReviewEligible(CUSTOMER1, P1, ORDER1)).thenReturn(eligible(true));
        when(reviewRepository.findByCustomerIdAndProductId(CUSTOMER1, P1)).thenReturn(Optional.empty());
        when(reviewRepository.save(any(Review.class))).thenAnswer(inv -> inv.getArgument(0));

        ReviewDto dto = service.createReview(customer(CUSTOMER1), request(P1, STORE1, ORDER1, 5, null));

        assertThat(dto.getCustomerId()).isEqualTo(CUSTOMER1);
        assertThat(dto.getProductId()).isEqualTo(P1);
        assertThat(dto.isVisible()).isTrue();
        assertThat(dto.getContent()).isEqualTo("great product"); // trimmed
        assertThat(dto.getProductName()).isEqualTo("Fromage de chèvre affiné");
        verify(eventPublisher).publishReviewCreated(any());
    }

    @Test
    void createReview_flaggedContentIsHidden() {
        when(catalogClient.getProductById(P1)).thenReturn(product(P1, STORE1, "Fromage"));
        when(orderClient.isReviewEligible(CUSTOMER1, P1, ORDER1)).thenReturn(eligible(true));
        when(reviewRepository.findByCustomerIdAndProductId(CUSTOMER1, P1)).thenReturn(Optional.empty());
        when(reviewRepository.save(any(Review.class))).thenAnswer(inv -> inv.getArgument(0));

        ReviewDto dto = service.createReview(customer(CUSTOMER1), request(P1, STORE1, ORDER1, 1, "spam"));
        assertThat(dto.isVisible()).isFalse();
    }

    @Test
    void createReview_replacesExistingReview() {
        Review existing = Review.builder()
                .id(REVIEW1)
                .customerId(CUSTOMER1)
                .productId(P1)
                .storeId(STORE1)
                .rating(2)
                .content("old")
                .visible(true)
                .build();
        when(catalogClient.getProductById(P1)).thenReturn(product(P1, STORE1, "Fromage"));
        when(orderClient.isReviewEligible(CUSTOMER1, P1, ORDER1)).thenReturn(eligible(true));
        when(reviewRepository.findByCustomerIdAndProductId(CUSTOMER1, P1)).thenReturn(Optional.of(existing));
        when(reviewRepository.save(any(Review.class))).thenAnswer(inv -> inv.getArgument(0));

        ReviewDto dto = service.createReview(customer(CUSTOMER1), request(P1, STORE1, ORDER1, 4, null));
        assertThat(dto.getId()).isEqualTo(REVIEW1);
        assertThat(dto.getRating()).isEqualTo(4);
        assertThat(dto.getContent()).isEqualTo("great product");
    }

    @Test
    void createReview_rejectsWhenNotEligible() {
        when(catalogClient.getProductById(P1)).thenReturn(product(P1, STORE1, "Fromage"));
        when(orderClient.isReviewEligible(CUSTOMER1, P1, ORDER1)).thenReturn(eligible(false));

        assertThatThrownBy(() -> service.createReview(customer(CUSTOMER1), request(P1, STORE1, ORDER1, 5, null)))
                .isInstanceOf(BusinessRuleViolationException.class)
                .hasMessageContaining("delivered order");
        verify(reviewRepository, never()).save(any());
    }

    @Test
    void createReview_rejectsProductOfWrongStore() {
        when(catalogClient.getProductById(P1)).thenReturn(product(P1, UUID.randomUUID(), "Fromage"));

        assertThatThrownBy(() -> service.createReview(customer(CUSTOMER1), request(P1, STORE1, ORDER1, 5, null)))
                .isInstanceOf(BusinessRuleViolationException.class)
                .hasMessageContaining("does not belong");
    }

    @Test
    void createReview_missingProductThrowsNotFound() {
        when(catalogClient.getProductById(P1)).thenReturn(null);

        assertThatThrownBy(() -> service.createReview(customer(CUSTOMER1), request(P1, STORE1, ORDER1, 5, null)))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void createReview_eligibilityCheckFailureMeansNotEligible() {
        when(catalogClient.getProductById(P1)).thenReturn(product(P1, STORE1, "Fromage"));
        when(orderClient.isReviewEligible(CUSTOMER1, P1, ORDER1))
                .thenThrow(new RuntimeException("order service down"));

        assertThatThrownBy(() -> service.createReview(customer(CUSTOMER1), request(P1, STORE1, ORDER1, 5, null)))
                .isInstanceOf(BusinessRuleViolationException.class);
    }

    @Test
    void moderateReview_blocksSellerWithoutStore() {
        JwtUserDetails seller = JwtUserDetails.builder().userId(SELLER1).build();
        assertThatThrownBy(() -> service.moderateReview(seller, REVIEW1, true, false))
                .isInstanceOf(ForbiddenException.class)
                .hasMessageContaining("no associated store");
    }

    @Test
    void moderateReview_blocksForeignStore() {
        JwtUserDetails seller = JwtUserDetails.builder().userId(SELLER1).storeId(UUID.randomUUID()).build();
        when(reviewRepository.findById(REVIEW1)).thenReturn(Optional.of(
                Review.builder().id(REVIEW1).storeId(STORE1).build()));

        assertThatThrownBy(() -> service.moderateReview(seller, REVIEW1, false, true))
                .isInstanceOf(ForbiddenException.class)
                .hasMessageContaining("does not belong");
    }

    @Test
    void moderateReview_ownsStoreHidesAndFlags() {
        JwtUserDetails seller = JwtUserDetails.builder().userId(SELLER1).storeId(STORE1).build();
        Review review = Review.builder()
                .id(REVIEW1)
                .customerId(CUSTOMER1)
                .storeId(STORE1)
                .productId(P1)
                .rating(1)
                .visible(true)
                .flagCount(0)
                .build();
        when(reviewRepository.findById(REVIEW1)).thenReturn(Optional.of(review));
        when(reviewRepository.save(any(Review.class))).thenAnswer(inv -> inv.getArgument(0));

        ReviewDto dto = service.moderateReview(seller, REVIEW1, false, true);
        assertThat(dto.isVisible()).isFalse();
        assertThat(dto.getFlagCount()).isEqualTo(1);
        verify(eventPublisher, never()).publishReviewApproved(any());
    }

    @Test
    void moderateReview_shownAgainPublishesApproved() {
        JwtUserDetails seller = JwtUserDetails.builder().userId(SELLER1).storeId(STORE1).build();
        Review review = Review.builder()
                .id(REVIEW1)
                .customerId(CUSTOMER1)
                .storeId(STORE1)
                .productId(P1)
                .rating(4)
                .visible(false)
                .flagCount(1)
                .build();
        when(reviewRepository.findById(REVIEW1)).thenReturn(Optional.of(review));
        when(reviewRepository.save(any(Review.class))).thenAnswer(inv -> inv.getArgument(0));

        service.moderateReview(seller, REVIEW1, true, false);
        verify(eventPublisher).publishReviewApproved(any());
    }

    @Test
    void moderateReview_missingReviewThrowsNotFound() {
        JwtUserDetails seller = JwtUserDetails.builder().userId(SELLER1).storeId(STORE1).build();
        when(reviewRepository.findById(REVIEW1)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.moderateReview(seller, REVIEW1, true, false))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
