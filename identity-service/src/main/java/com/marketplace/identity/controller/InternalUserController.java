package com.marketplace.identity.controller;

import com.marketplace.common.dto.ApiResponse;
import com.marketplace.common.exception.ForbiddenException;
import com.marketplace.common.exception.UnauthorizedException;
import com.marketplace.identity.dto.InternalUserDto;
import com.marketplace.identity.entity.User;
import com.marketplace.identity.repository.UserRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.MessageDigest;
import java.util.UUID;

/**
 * Service-to-service lookup endpoint, reachable only from within the
 * service network (it is NOT routed by the API gateway, whose routes are
 * limited to {@code /api/v1/**}).
 *
 * <p>Authorization is a shared secret token passed in the
 * {@code X-Internal-Service-Token} header, configured in BOTH services via
 * the {@code INTERNAL_SERVICE_TOKEN} environment variable. The check is
 * fail-closed: if this service has no token configured, every call is
 * rejected — an unconfigured endpoint must never silently expose user
 * data.
 */
@Slf4j
@RestController
@RequestMapping("/internal/users")
@RequiredArgsConstructor
@Tag(name = "Internal", description = "Service-to-service lookups (not exposed via the API gateway)")
public class InternalUserController {

    private final UserRepository userRepository;

    @Value("${app.internal-service-token:}")
    private String configuredToken;

    @PostConstruct
    void warnIfUnconfigured() {
        if (configuredToken == null || configuredToken.isBlank()) {
            log.warn("INTERNAL_SERVICE_TOKEN is not configured; the internal user-lookup " +
                    "endpoint will reject every request (fail-closed). Set the environment " +
                    "variable to enable it for the notification service.");
        }
    }

    @GetMapping("/{id}")
    @Operation(summary = "Resolve minimal user view (id, email, name) for a service call")
    public ResponseEntity<ApiResponse<InternalUserDto>> getUser(
            @PathVariable UUID id,
            @RequestHeader(value = "X-Internal-Service-Token", required = false) String providedToken) {
        assertServiceToken(providedToken);

        User user = userRepository.findById(id).orElse(null);
        if (user == null) {
            // Return an empty success with null data: callers distinguish
            // "unknown user" (skip e-mail fan-out) from transport errors.
            return ResponseEntity.ok(ApiResponse.success(null, "User not found"));
        }
        InternalUserDto dto = InternalUserDto.builder()
                .id(user.getId())
                // Only expose the address for active users; e-mails of
                // deactivated users must not be handed to other services.
                .email(user.isActive() ? user.getEmail() : null)
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .active(user.isActive())
                .emailVerified(user.isEmailVerified())
                .build();
        return ResponseEntity.ok(ApiResponse.success(dto));
    }

    private void assertServiceToken(String providedToken) {
        if (configuredToken == null || configuredToken.isBlank()) {
            throw new ForbiddenException("Internal service token is not configured on this service");
        }
        if (providedToken == null || !MessageDigest.isEqual(
                configuredToken.getBytes(java.nio.charset.StandardCharsets.UTF_8),
                providedToken.getBytes(java.nio.charset.StandardCharsets.UTF_8))) {
            throw new UnauthorizedException("Invalid internal service token");
        }
    }
}
