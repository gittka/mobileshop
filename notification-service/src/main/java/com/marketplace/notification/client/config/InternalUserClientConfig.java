package com.marketplace.notification.client.config;

import feign.RequestInterceptor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;

/**
 * Feign-scoped configuration for {@code InternalUserClient} ONLY (classes in
 * the {@code configuration} attribute are not picked up as global beans).
 *
 * <p>Injects the shared {@code X-Internal-Service-Token} header on every call
 * to the identity service's {@code /internal/**} endpoints. The token comes
 * from {@code app.internal-service-token} ({@code INTERNAL_SERVICE_TOKEN}
 * environment variable) and must match the one configured on the identity
 * service; when it is empty no header is sent and the identity service
 * rejects the call (fail-closed). No secret is ever stored in source code.
 */
public class InternalUserClientConfig {

    @Value("${app.internal-service-token:}")
    private String internalServiceToken;

    @Bean
    public RequestInterceptor internalServiceTokenInterceptor() {
        return template -> {
            if (template.path().startsWith("/internal/")
                    && internalServiceToken != null
                    && !internalServiceToken.isBlank()) {
                template.header("X-Internal-Service-Token", internalServiceToken);
            }
        };
    }
}
