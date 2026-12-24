package com.marketplace.common.config;

import com.marketplace.common.exception.GlobalExceptionHandler;
import com.marketplace.common.security.GatewayHeaderAuthenticationFilter;
import com.marketplace.common.security.JwtTokenProvider;
import com.marketplace.common.util.SlugGenerator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

/**
 * Auto-configuration that exposes the shared, framework-agnostic beans every
 * marketplace microservice relies on:
 *
 * <ul>
 *   <li>{@link GatewayHeaderAuthenticationFilter} – rebuilds the
 *       {@code JwtUserDetails} principal from the gateway-verified {@code X-User-*}
 *       headers (with an HMAC Bearer fallback for isolated dev/test).</li>
 *   <li>{@link GlobalExceptionHandler} – central {@code @RestControllerAdvice} that
 *       maps the shared {@code MarketplaceException} hierarchy onto HTTP status codes.</li>
 *   <li>{@link SlugGenerator} – deterministic, URL-safe slug generation.</li>
 * </ul>
 *
 * These live in {@code com.marketplace.common}, which is NOT scanned by any service's
 * application class, so they are registered here instead.
 */
@AutoConfiguration
@Import(GlobalExceptionHandler.class)
public class MarketplaceCommonAutoConfiguration {

    private static final String DEFAULT_SECRET =
            "bXktc2VjcmV0LWtleS1mb3ItbWFya2V0cGxhY2UtaWRlbnRpdHktc2VydmljZS1jaGFuZ2UtaW4tcHJvZHVjdGlvbg==";

    @Configuration(proxyBeanMethods = false)
    @ConditionalOnClass(name = "jakarta.servlet.Filter")
    @ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
    static class ServletFilterConfiguration {

        @Bean
        @ConditionalOnMissingBean
        public GatewayHeaderAuthenticationFilter gatewayHeaderAuthenticationFilter(
                @Value("${jwt.secret:}") String jwtSecret,
                @Value("${gateway.auth.bearer-fallback-enabled:true}") boolean bearerFallbackEnabled) {
            String secret = (jwtSecret == null || jwtSecret.isBlank()) ? DEFAULT_SECRET : jwtSecret;
            return new GatewayHeaderAuthenticationFilter(secret, bearerFallbackEnabled);
        }
    }

    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnProperty(prefix = "jwt", name = "secret")
    public JwtTokenProvider jwtTokenProvider() {
        return new JwtTokenProvider();
    }

    @Bean
    @ConditionalOnMissingBean
    public SlugGenerator slugGenerator() {
        return new SlugGenerator();
    }
}
