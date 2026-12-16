package com.marketplace.catalog.config;

import com.marketplace.common.security.GatewayHeaderAuthenticationFilter;
import com.marketplace.common.security.JwtUserDetails;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Forwards the authenticated caller's identity to downstream services over
 * Feign, using the same {@code X-User-*} header contract the API gateway uses.
 * Without this, cross-service calls from catalog (e.g. store-ownership
 * checks against store-service) would arrive anonymous and be rejected by the
 * downstream service's security filter.
 *
 * <p>The principal is read from the {@code SecurityContextHolder}, which the
 * shared {@code GatewayHeaderAuthenticationFilter} has already populated from
 * the gateway-verified headers (or the isolated-dev Bearer fallback).
 */
@Component
public class FeignIdentityInterceptor implements RequestInterceptor {

    @Override
    public void apply(RequestTemplate template) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof JwtUserDetails principal)) {
            return;
        }
        template.header(GatewayHeaderAuthenticationFilter.HEADER_USER_ID,
                principal.getUserId() == null ? "" : principal.getUserId().toString());
        template.header(GatewayHeaderAuthenticationFilter.HEADER_USER_ROLES,
                join(principal.getRoles()));
        template.header(GatewayHeaderAuthenticationFilter.HEADER_USER_PERMISSIONS,
                join(principal.getPermissions()));
        template.header(GatewayHeaderAuthenticationFilter.HEADER_USER_STORE_ID,
                principal.getStoreId() == null ? "" : principal.getStoreId().toString());
    }

    private static String join(List<String> values) {
        if (values == null) {
            return "";
        }
        return values.stream().collect(Collectors.joining(","));
    }
}
