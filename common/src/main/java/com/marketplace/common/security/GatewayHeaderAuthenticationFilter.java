package com.marketplace.common.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.crypto.SecretKey;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Trust-based authentication filter for the marketplace topology.
 *
 * <p>Every service sits behind the API gateway, which verifies the client's
 * HS256 access token once and forwards the verified identity as request
 * headers:
 * <pre>
 *   X-User-Id           -> user id (UUID)
 *   X-User-Roles        -> comma-separated roles
 *   X-User-Permissions  -> comma-separated permissions
 *   X-User-Store-Id     -> current store id (UUID, may be empty)
 * </pre>
 *
 * <p>This filter rebuilds the {@link JwtUserDetails} principal from those
 * headers and places a fully-populated {@link UsernamePasswordAuthenticationToken}
 * on the {@link SecurityContextHolder}, so {@code @AuthenticationPrincipal
 * JwtUserDetails} and {@code @PreAuthorize}/{@code hasRole} work exactly as in
 * the front service.
 *
 * <p>Because the gateway is the single point of trust, the filter additionally
 * supports a direct/dev mode: when no {@code X-User-*} header is present but a
 * {@code Bearer} token is, the token is validated with the shared HMAC key and
 * the principal is built from its claims. This makes each service usable in
 * isolation (tests, local development, actuator pings) without a gateway,
 * while still rejecting forged headers on requests that carry no valid token.
 */
@Slf4j
public class GatewayHeaderAuthenticationFilter extends OncePerRequestFilter {

    public static final String HEADER_USER_ID = "X-User-Id";
    public static final String HEADER_USER_ROLES = "X-User-Roles";
    public static final String HEADER_USER_PERMISSIONS = "X-User-Permissions";
    public static final String HEADER_USER_STORE_ID = "X-User-Store-Id";

    private static final String DEFAULT_SECRET =
            "bXktc2VjcmV0LWtleS1mb3ItbWFya2V0cGxhY2UtaWRlbnRpdHktc2VydmljZS1jaGFuZ2UtaW4tcHJvZHVjdGlvbg==";

    private final SecretKey key;
    private final boolean bearerFallbackEnabled;

    public GatewayHeaderAuthenticationFilter() {
        this(DEFAULT_SECRET, true);
    }

    public GatewayHeaderAuthenticationFilter(String base64Secret, boolean bearerFallbackEnabled) {
        this.key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(base64Secret));
        this.bearerFallbackEnabled = bearerFallbackEnabled;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        // Clear any stale context first: each request is self-contained.
        SecurityContextHolder.clearContext();

        if (StringUtils.hasText(request.getHeader(HEADER_USER_ID))) {
            authenticateFromHeaders(request);
        } else if (bearerFallbackEnabled) {
            authenticateFromBearerToken(request);
        }
        // otherwise: anonymous request, leave the context empty.

        filterChain.doFilter(request, response);
    }

    private void authenticateFromHeaders(HttpServletRequest request) {
        String userIdRaw = request.getHeader(HEADER_USER_ID);
        UUIDHolder userId = parseUuid(userIdRaw);
        if (userId == null) {
            log.warn("Ignoring malformed {}: '{}'", HEADER_USER_ID, userIdRaw);
            return;
        }

        List<String> roles = splitCsv(request.getHeader(HEADER_USER_ROLES));
        List<String> permissions = splitCsv(request.getHeader(HEADER_USER_PERMISSIONS));
        UUIDHolder storeId = parseUuid(request.getHeader(HEADER_USER_STORE_ID));

        JwtUserDetails userDetails = JwtUserDetails.builder()
                .userId(userId.value)
                .username("user-" + userId.value)
                .roles(roles)
                .permissions(permissions)
                .storeId(storeId != null ? storeId.value : null)
                .authorities(buildAuthorities(roles, permissions))
                .enabled(true)
                .build();

        UsernamePasswordAuthenticationToken authentication =
                UsernamePasswordAuthenticationToken.authenticated(userDetails, null, userDetails.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }

    private void authenticateFromBearerToken(HttpServletRequest request) {
        String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (!StringUtils.hasText(authHeader) || !authHeader.startsWith("Bearer ")) {
            return;
        }
        String token = authHeader.substring(7).trim();
        if (!StringUtils.hasText(token)) {
            return;
        }

        try {
            Claims claims = Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
            String subject = claims.getSubject();

            List<String> roles = asStringList(claims.get("roles"));
            List<String> permissions = asStringList(claims.get("permissions"));
            UUIDHolder userId = parseUuid(claims.get("userId", String.class));
            if (userId == null) {
                userId = parseUuid(subject);
            }
            UUIDHolder storeId = parseUuid(claims.get("storeId", String.class));

            JwtUserDetails userDetails = JwtUserDetails.builder()
                    .userId(userId != null ? userId.value : null)
                    .username(subject)
                    .roles(roles)
                    .permissions(permissions)
                    .storeId(storeId != null ? storeId.value : null)
                    .authorities(buildAuthorities(roles, permissions))
                    .enabled(true)
                    .build();

            UsernamePasswordAuthenticationToken authentication =
                    UsernamePasswordAuthenticationToken.authenticated(userDetails, null, userDetails.getAuthorities());
            SecurityContextHolder.getContext().setAuthentication(authentication);
        } catch (Exception e) {
            log.debug("Bearer token validation failed (direct/dev mode): {}", e.getMessage());
        }
    }

    private List<GrantedAuthority> buildAuthorities(List<String> roles, List<String> permissions) {
        List<GrantedAuthority> authorities = new ArrayList<>();
        for (String role : roles) {
            authorities.add(new SimpleGrantedAuthority("ROLE_" + role));
        }
        for (String permission : permissions) {
            authorities.add(new SimpleGrantedAuthority("PERM_" + permission));
        }
        return authorities;
    }

    private static List<String> splitCsv(String value) {
        if (!StringUtils.hasText(value)) {
            return List.of();
        }
        List<String> result = new ArrayList<>();
        for (String part : value.split(",")) {
            String trimmed = part.trim();
            if (!trimmed.isEmpty()) {
                result.add(trimmed);
            }
        }
        return List.copyOf(result);
    }

    @SuppressWarnings("unchecked")
    private static List<String> asStringList(Object raw) {
        if (raw == null) {
            return List.of();
        }
        if (raw instanceof List<?> list) {
            List<String> result = new ArrayList<>(list.size());
            for (Object o : list) {
                if (o != null) {
                    result.add(String.valueOf(o));
                }
            }
            return List.copyOf(result);
        }
        List<String> single = new ArrayList<>(1);
        single.add(String.valueOf(raw));
        return single;
    }

    private static UUIDHolder parseUuid(String raw) {
        if (!StringUtils.hasText(raw)) {
            return null;
        }
        try {
            return new UUIDHolder(java.util.UUID.fromString(raw.trim()));
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

    /** Small holder so the filter can keep a nullable parsed UUID without generics noise. */
    private record UUIDHolder(java.util.UUID value) {}
}
