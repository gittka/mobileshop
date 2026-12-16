package com.marketplace.review.client;

import com.marketplace.review.client.dto.ApiResponseWrapper;
import com.marketplace.review.client.dto.StoreViewDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.UUID;

/**
 * Feign client for the store service's public lookup, used to enrich review
 * listings with the store name.
 */
@FeignClient(name = "store-service", url = "${store.service.url:http://store-service:8083}")
public interface StoreClient {

    @GetMapping("/api/v1/stores/{id}")
    ApiResponseWrapper<StoreViewDto> getStoreById(@PathVariable("id") UUID id);
}
