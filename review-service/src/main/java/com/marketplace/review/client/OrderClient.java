package com.marketplace.review.client;

import com.marketplace.review.client.dto.ApiResponseWrapper;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.UUID;

/**
 * Feign client for the order service. The review-eligibility endpoint is the
 * strict proof-of-purchase check: it answers only "yes, a delivered order of
 * this customer containing this product exists (optionally this specific one)"
 * and never exposes order details to a non-owner.
 */
@FeignClient(name = "order-service", url = "${order.service.url:http://order-service:8085}")
public interface OrderClient {

    @GetMapping("/api/v1/orders/eligible/review")
    ApiResponseWrapper<Boolean> isReviewEligible(
            @RequestParam("customerId") UUID customerId,
            @RequestParam("productId") UUID productId,
            @RequestParam(value = "orderId", required = false) UUID orderId);
}
