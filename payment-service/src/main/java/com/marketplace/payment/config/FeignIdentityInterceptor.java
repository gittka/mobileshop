package com.marketplace.payment.config;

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
 * Feign, using the same {@code X-User-*} header contract the API gateway
 * uses. Without this, cross-service calls would arrive anonymous and be
 * rejected by the downstream services' security filters (e.g. the order
 * service only returns an order to its owning customer).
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
