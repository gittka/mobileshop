package com.marketplace.catalog.client;

import com.marketplace.catalog.client.dto.PageResponseView;
import com.marketplace.catalog.client.dto.StoreApiResponse;
import com.marketplace.catalog.client.dto.StoreStaffView;
import com.marketplace.catalog.client.dto.StoreViewDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;
import java.util.UUID;

/**
 * Feign view of store-service, used by catalog to enforce product
 * store-ownership ("a seller must never manage products of another store").
 *
 * <p>The authenticated caller's identity is forwarded on every call by
 * {@code FeignIdentityInterceptor} (the shared {@code X-User-*} trust-header
 * contract). store-service re-verifies each call against the forwarded
 * headers, so these lookups can only ever be resolved for the genuine
 * caller.
 *
 * <p>Ownership model: a product belongs to a store; a caller may manage that
 * store's products when they are the store owner, when they are a store staff
 * member (resolved by {@link #myStaffPositions} against the forwarded user
 * id), or when they hold the {@code ADMIN} role.
 */
@FeignClient(name = "store-service", url = "${store.service.url:http://store-service:8083}")
public interface StoreClient {

    @GetMapping("/api/v1/stores/{storeId}")
    StoreApiResponse<StoreViewDto> getStore(@PathVariable("storeId") UUID storeId);

    /**
     * Returns the current caller's staff positions. Because the call is
     * forwarded with the verified {@code X-User-Id}, store-service resolves
     * only the genuine caller's memberships — catalog then checks whether the
     * target store is among them.
     */
    @GetMapping("/api/v1/stores/staff/my")
    StoreApiResponse<List<StoreStaffView>> myStaffPositions();

    /**
     * Returns the stores the current caller owns (store-service filters by
     * the forwarded, verified {@code X-User-Id}).
     */
    @GetMapping("/api/v1/stores/my")
    StoreApiResponse<PageResponseView<StoreViewDto>> myStores();
}
