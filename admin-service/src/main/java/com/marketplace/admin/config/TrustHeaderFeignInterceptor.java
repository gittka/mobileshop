package com.marketplace.admin.config;

import feign.RequestInterceptor;
import feign.RequestTemplate;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * Forwards the gateway-verified caller principal to downstream Feign calls.
 *
 * <p>The API gateway verifies the access token once and forwards the caller as
 * {@code X-User-*} trust headers (see {@code com.marketplace.common.security.GatewayHeaderAuthenticationFilter}).
 * Those headers are the single source of trust for a caller's roles, so an
 * admin moderation action must be replayed on the downstream call unchanged:
 * store-service re-checks its own {@code ADMIN} guard against the forwarded
 * header rather than being told who to act as. Registering this as a
 * {@code @Component} makes it a global Feign interceptor, applied to every
 * outbound call from this service.
 *
 * <p>On background threads without an active servlet request the headers are
 * absent and nothing is forwarded — which is exactly the right behaviour,
 * because a genuine admin action always originates from a verified HTTP
 * request that passed through the gateway.
 */
@Component
public class TrustHeaderFeignInterceptor implements RequestInterceptor {

    @Override
    public void apply(RequestTemplate template) {
        RequestAttributes attrs = RequestContextHolder.getRequestAttributes();
        if (!(attrs instanceof ServletRequestAttributes)) {
            return;
        }
        HttpServletRequest request = ((ServletRequestAttributes) attrs).getRequest();
        forward(template, request, "X-User-Id");
        forward(template, request, "X-User-Roles");
        forward(template, request, "X-User-Permissions");
        forward(template, request, "X-User-Store-Id");
    }

    private void forward(RequestTemplate template, HttpServletRequest request, String header) {
        String value = request.getHeader(header);
        if (value != null && !value.isBlank()) {
            template.header(header, value);
        }
    }
}
