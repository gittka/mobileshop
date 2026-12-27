package com.marketplace.gateway.filter;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Component
@Slf4j
public class JwtAuthenticationGatewayFilter extends
        org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory<JwtAuthenticationGatewayFilter.Config> {

    private final SecretKey key;

    public JwtAuthenticationGatewayFilter() {
        super(Config.class);
        String secret = System.getenv().getOrDefault("JWT_SECRET", "bXktc2VjcmV0LWtleS1mb3ItbWFya2V0cGxhY2UtaWRlbnRpdHktc2VydmljZS1jaGFuZ2UtaW4tcHJvZHVjdGlvbg==");
        this.key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
    }

    @Override
    public org.springframework.cloud.gateway.filter.GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            ServerHttpRequest request = exchange.getRequest();

            if (isPublicPath(exchange)) {
                return chain.filter(exchange);
            }

            String authHeader = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
            if (!StringUtils.hasText(authHeader) || !authHeader.startsWith("Bearer ")) {
                return unauthorized(exchange, "Missing or invalid Authorization header");
            }

            String token = authHeader.substring(7);

            try {
                Claims claims = Jwts.parser()
                        .verifyWith(key)
                        .build()
                        .parseSignedClaims(token)
                        .getPayload();

                // Prefer the numeric user id; fall back to the subject (legacy tokens carry the email).
                String userId = claims.get("userId", String.class);
                if (userId == null || userId.isBlank()) {
                    userId = claims.getSubject();
                }
                List<String> roles = claims.get("roles", List.class);
                List<String> permissions = claims.get("permissions", List.class);
                String storeId = claims.get("storeId", String.class);

                ServerHttpRequest mutatedRequest = request.mutate()
                        .header("X-User-Id", userId)
                        .header("X-User-Roles", roles != null ? String.join(",", roles) : "")
                        .header("X-User-Permissions", permissions != null ? String.join(",", permissions) : "")
                        .header("X-User-Store-Id", storeId != null ? storeId : "")
                        .build();

                return chain.filter(exchange.mutate().request(mutatedRequest).build());

            } catch (Exception e) {
                log.debug("JWT validation failed: {}", e.getMessage());
                return unauthorized(exchange, "Invalid or expired token");
            }
        };
    }

    /**
     * Public endpoints: the auth flow plus the read-only browsing resources
     * (catalog, stores, reviews) that the services expose anonymously.
     * Write endpoints are NOT whitelisted here — they still carry the Bearer
     * token and are authorized at the service level.
     */
    private boolean isPublicPath(ServerWebExchange exchange) {
        String path = exchange.getRequest().getPath().value();

        if (path.startsWith("/actuator/")
                || path.startsWith("/swagger-ui")
                || path.startsWith("/v3/api-docs")
                || path.equals("/error")
                || path.startsWith("/api/v1/auth/")) {
            return true;
        }

        if (exchange.getRequest().getMethod() == HttpMethod.GET) {
            // Resource roots without a trailing slash so the collection endpoint
            // itself (e.g. /api/v1/products) matches too — these mirror each
            // service's GET .../** permitAll rule.
            return path.startsWith("/api/v1/categories")
                    || path.startsWith("/api/v1/products")
                    || path.startsWith("/api/v1/brands")
                    || path.startsWith("/api/v1/collections")
                    || path.startsWith("/api/v1/stores")
                    || path.startsWith("/api/v1/reviews");
        }
        return false;
    }

    private Mono<Void> unauthorized(ServerWebExchange exchange, String message) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        response.getHeaders().add(HttpHeaders.CONTENT_TYPE, "application/json");
        String body = String.format("{\"success\":false,\"message\":\"%s\",\"errorCode\":\"UNAUTHORIZED\"}", message);
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        return response.writeWith(Mono.just(response.bufferFactory().wrap(bytes)));
    }

    @Data
    public static class Config {
    }
}
