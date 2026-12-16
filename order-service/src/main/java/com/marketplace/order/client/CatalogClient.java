package com.marketplace.order.client;

import com.marketplace.order.client.dto.CatalogProductViewDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.UUID;

/**
 * Feign client for the catalog service's public product API.
 *
 * <p>Contract is deserialized into local view DTOs
 * ({@link CatalogProductViewDto}) so the order service does not compile-couple
 * to the catalog service jar. Used for server-side price/stock recalculation.
 */
@FeignClient(name = "catalog-service", url = "${catalog.service.url:http://catalog-service:8084}")
public interface CatalogClient {

    @GetMapping("/api/v1/products/{id}")
    CatalogProductViewDto getProductById(@PathVariable("id") UUID id);
}
