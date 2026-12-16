package com.marketplace.notification.client;

import com.marketplace.notification.client.dto.ApiResponseWrapper;
import com.marketplace.notification.client.dto.StoreViewDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.UUID;

/**
 * Reads the public store lookup endpoint (permitAll on the store service,
 * no user-context headers required) to resolve which user owns a store —
 * needed to address seller-side notifications.
 */
@FeignClient(
        name = "store-service",
        url = "${store.service.url:http://store-service:8083}"
)
public interface StoreClient {

    @GetMapping("/api/v1/stores/{storeId}")
    ApiResponseWrapper<StoreViewDto> getStore(@PathVariable("storeId") UUID storeId);
}
