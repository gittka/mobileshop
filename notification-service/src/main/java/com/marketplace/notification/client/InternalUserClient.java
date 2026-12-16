package com.marketplace.notification.client;

import com.marketplace.notification.client.config.InternalUserClientConfig;
import com.marketplace.notification.client.dto.ApiResponseWrapper;
import com.marketplace.notification.client.dto.InternalUserViewDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.UUID;

/**
 * Resolves a recipient's contact address from the identity service's
 * internal endpoint. The shared service token header is added by
 * {@link InternalUserClientConfig} (Feign-scoped, not a global bean).
 */
@FeignClient(
        name = "identity-service",
        url = "${identity.service.url:http://identity-service:8081}",
        configuration = InternalUserClientConfig.class
)
public interface InternalUserClient {

    @GetMapping("/internal/users/{id}")
    ApiResponseWrapper<InternalUserViewDto> getUser(@PathVariable("id") UUID id);
}
