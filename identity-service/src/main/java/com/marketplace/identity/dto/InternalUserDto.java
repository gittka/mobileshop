package com.marketplace.identity.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * Minimal, read-only view of a user exposed on the internal endpoint
 * ({@code /internal/users/{id}}). Used by other services (e.g. the
 * notification service) to resolve a recipient's e-mail address without
 * leaking the full profile. The e-mail address of a deactivated user is
 * intentionally not exposed: {@code isActive} false means the caller must
 * treat the user as having no valid contact address.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class InternalUserDto {
    private UUID id;
    private String email;
    private String firstName;
    private String lastName;
    private boolean active;
    private boolean emailVerified;
}
