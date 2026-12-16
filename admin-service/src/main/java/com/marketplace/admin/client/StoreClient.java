package com.marketplace.admin.client;

import com.marketplace.admin.client.dto.ApiResponseWrapper;
import com.marketplace.admin.client.dto.PageResponseWrapper;
import com.marketplace.admin.client.dto.StoreViewDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.UUID;

/**
 * Feign view of store-service's admin moderation endpoints. The caller's
 * verified principal is forwarded by {@code TrustHeaderFeignInterceptor};
 * store-service re-applies its own {@code ADMIN} guard on the forwarded
 * header, so the approval action is only ever performed for a genuine
 * administrator.
 */
@FeignClient(name = "store-service", url = "${store.service.url:http://store-service:8083}")
public interface StoreClient {

    @GetMapping("/api/v1/stores/admin/all")
    ApiResponseWrapper<PageResponseWrapper<StoreViewDto>> allStores(
            @RequestParam("page") int page,
            @RequestParam("size") int size);

    @GetMapping("/api/v1/stores/admin/status/{status}")
    ApiResponseWrapper<PageResponseWrapper<StoreViewDto>> storesByStatus(
            @PathVariable("status") String status,
            @RequestParam("page") int page,
            @RequestParam("size") int size);

    @PostMapping("/api/v1/stores/admin/{storeId}/approve")
    ApiResponseWrapper<StoreViewDto> approveStore(@PathVariable("storeId") UUID storeId);

    @PostMapping("/api/v1/stores/admin/{storeId}/reject")
    ApiResponseWrapper<StoreViewDto> rejectStore(@PathVariable("storeId") UUID storeId,
                                                 @RequestParam("reason") String reason);

    @PostMapping("/api/v1/stores/admin/{storeId}/suspend")
    ApiResponseWrapper<StoreViewDto> suspendStore(@PathVariable("storeId") UUID storeId);

    @PostMapping("/api/v1/stores/admin/{storeId}/activate")
    ApiResponseWrapper<StoreViewDto> activateStore(@PathVariable("storeId") UUID storeId);
}
