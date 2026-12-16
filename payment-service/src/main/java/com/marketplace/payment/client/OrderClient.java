package com.marketplace.payment.client;

import com.marketplace.payment.client.dto.ApiResponseWrapper;
import com.marketplace.payment.client.dto.OrderViewDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.UUID;

/**
 * Feign client for the order service. Payment amounts are never trusted from
 * the request: each referenced order is re-fetched here and the payment total
 * is recomputed from the order service's authoritative totals (which the
 * order service itself recomputes from catalog reference data).
 */
@FeignClient(name = "order-service", url = "${order.service.url:http://order-service:8085}")
public interface OrderClient {

    @GetMapping("/api/v1/orders/{orderId}")
    ApiResponseWrapper<OrderViewDto> getOrder(@PathVariable("orderId") UUID orderId);
}
