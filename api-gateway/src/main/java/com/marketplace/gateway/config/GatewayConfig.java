package com.marketplace.gateway.config;

import com.marketplace.gateway.filter.JwtAuthenticationGatewayFilter;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsWebFilter;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
public class GatewayConfig {

    private final JwtAuthenticationGatewayFilter jwtAuthenticationGatewayFilter;
    private final Environment environment;

    public GatewayConfig(JwtAuthenticationGatewayFilter jwtAuthenticationGatewayFilter,
                         Environment environment) {
        this.jwtAuthenticationGatewayFilter = jwtAuthenticationGatewayFilter;
        this.environment = environment;
    }

    /** Downstream base URL; overridable for local (non-Docker) development. */
    private String serviceUrl(String property, String defaultValue) {
        return environment.getProperty(property, defaultValue);
    }

    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()
                // Identity Service
                .route("identity-service", r -> r
                        .path("/api/v1/auth/**", "/api/v1/users/**")
                        .filters(f -> f
                                .filter(jwtAuthenticationGatewayFilter.apply(new JwtAuthenticationGatewayFilter.Config())))
                        .uri(serviceUrl("identity.service.url", "http://identity-service:8081")))

                // User Service
                .route("user-service", r -> r
                        .path("/api/v1/users/me/**", "/api/v1/addresses/**", "/api/v1/preferences/**")
                        .filters(f -> f
                                .filter(jwtAuthenticationGatewayFilter.apply(new JwtAuthenticationGatewayFilter.Config())))
                        .uri(serviceUrl("user.service.url", "http://user-service:8082")))

                // Store Service
                .route("service-store", r -> r
                        .path("/api/v1/stores/**")
                        .filters(f -> f
                                .filter(jwtAuthenticationGatewayFilter.apply(new JwtAuthenticationGatewayFilter.Config())))
                        .uri(serviceUrl("store.service.url", "http://store-service:8083")))

                // Catalog Service
                .route("catalog-service", r -> r
                        .path("/api/v1/categories/**", "/api/v1/products/**")
                        .filters(f -> f
                                .filter(jwtAuthenticationGatewayFilter.apply(new JwtAuthenticationGatewayFilter.Config())))
                        .uri(serviceUrl("catalog.service.url", "http://catalog-service:8084")))

                // Order Service
                .route("order-service", r -> r
                        .path("/api/v1/cart/**", "/api/v1/orders/**", "/api/v1/seller/orders/**")
                        .filters(f -> f
                                .filter(jwtAuthenticationGatewayFilter.apply(new JwtAuthenticationGatewayFilter.Config())))
                        .uri(serviceUrl("order.service.url", "http://order-service:8085")))

                // Payment Service
                .route("payment-service", r -> r
                        .path("/api/v1/payments/**")
                        .filters(f -> f
                                .filter(jwtAuthenticationGatewayFilter.apply(new JwtAuthenticationGatewayFilter.Config())))
                        .uri(serviceUrl("payment.service.url", "http://payment-service:8086")))

                // Messaging Service
                .route("messaging-service", r -> r
                        .path("/api/v1/conversations/**", "/api/v1/messages/**", "/api/v1/seller/conversations/**")
                        .filters(f -> f
                                .filter(jwtAuthenticationGatewayFilter.apply(new JwtAuthenticationGatewayFilter.Config())))
                        .uri(serviceUrl("messaging.service.url", "http://messaging-service:8087")))

                // Messaging Service — real-time STOMP/SockJS transport.
                // WebSocket upgrade is passed through without the JWT header
                // filter: clients authenticate the socket handshake with the
                // access token, which the messaging service verifies.
                .route("messaging-service-ws", r -> r
                        .path("/ws/**")
                        .uri(serviceUrl("messaging.ws.url", "ws://messaging-service:8087")))

                // Review Service
                .route("review-service", r -> r
                        .path("/api/v1/reviews/**", "/api/v1/seller/reviews/**")
                        .filters(f -> f
                                .filter(jwtAuthenticationGatewayFilter.apply(new JwtAuthenticationGatewayFilter.Config())))
                        .uri(serviceUrl("review.service.url", "http://review-service:8088")))

                // Notification Service
                .route("notification-service", r -> r
                        .path("/api/v1/notifications/**")
                        .filters(f -> f
                                .filter(jwtAuthenticationGatewayFilter.apply(new JwtAuthenticationGatewayFilter.Config())))
                        .uri(serviceUrl("notification.service.url", "http://notification-service:8089")))

                // Notification Service — real-time STOMP/SockJS fan-out.
                // Dedicated /notifications/ws prefix so it does not collide
                // with the messaging service's /ws route. Read-only: the
                // socket only delivers the caller's own notifications.
                .route("notification-service-ws", r -> r
                        .path("/notifications/ws/**")
                        .uri(serviceUrl("notification.ws.url", "ws://notification-service:8089")))

                // Admin Service
                .route("admin-service", r -> r
                        .path("/api/v1/admin/**")
                        .filters(f -> f
                                .filter(jwtAuthenticationGatewayFilter.apply(new JwtAuthenticationGatewayFilter.Config())))
                        .uri(serviceUrl("admin.service.url", "http://admin-service:8090")))

                // Actuator and health endpoints (no auth)
                .route("actuator", r -> r
                        .path("/actuator/**", "/health/**")
                        .uri(serviceUrl("identity.service.url", "http://identity-service:8081")))

                .build();
    }

    @Bean
    public CorsWebFilter corsWebFilter() {
        CorsConfiguration corsConfig = new CorsConfiguration();
        corsConfig.setAllowedOrigins(List.of("http://localhost:4200", "http://localhost:8080"));
        corsConfig.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS", "HEAD"));
        corsConfig.setAllowedHeaders(List.of("*"));
        corsConfig.setAllowCredentials(true);
        corsConfig.setMaxAge(3600L);
        corsConfig.setExposedHeaders(List.of(HttpHeaders.AUTHORIZATION, HttpHeaders.CONTENT_TYPE));

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", corsConfig);
        return new CorsWebFilter(source);
    }
}