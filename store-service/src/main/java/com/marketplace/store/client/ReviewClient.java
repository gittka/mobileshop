package com.marketplace.store.client;

import com.marketplace.store.client.dto.ApiResponseWrapper;
import com.marketplace.store.client.dto.ReviewStatsViewDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.UUID;

/**
 * Feign client for the review service, used to recompute the store's
 * denormalized rating after a review is created (Kafka event handler).
 */
@FeignClient(name = "review-service", url = "${review.service.url:http://review-service:8088}")
public interface ReviewClient {

    @GetMapping("/api/v1/reviews/store/{storeId}/stats")
    ApiResponseWrapper<ReviewStatsViewDto> getStoreStats(@PathVariable("storeId") UUID storeId);
}
