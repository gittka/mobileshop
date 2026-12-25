package com.marketplace.common.security;

import lombok.extern.slf4j.Slf4j;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimNames;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Component
@Slf4j
public class JwtAuthenticationConverter implements Converter<Jwt, AbstractAuthenticationToken> {

    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        Collection<GrantedAuthority> authorities = extractAuthorities(jwt);

        JwtUserDetails userDetails = JwtUserDetails.builder()
                .username(jwt.getSubject())
                .password("")
                .authorities(authorities)
                .roles(extractRoles(jwt))
                .permissions(extractPermissions(jwt))
                .storeId(extractStoreId(jwt))
                .userId(extractUserId(jwt))
                .build();

        return new org.springframework.security.authentication.UsernamePasswordAuthenticationToken(
                userDetails, jwt, authorities);
    }

    private Collection<GrantedAuthority> extractAuthorities(Jwt jwt) {
        // Extract roles
        List<String> roles = extractRoles(jwt);
        List<GrantedAuthority> roleAuthorities = roles.stream()
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role))
                .collect(Collectors.toList());

        // Extract permissions
        List<String> permissions = extractPermissions(jwt);
        List<GrantedAuthority> permissionAuthorities = permissions.stream()
                .map(perm -> new SimpleGrantedAuthority("PERM_" + perm))
                .collect(Collectors.toList());

        return Stream.concat(roleAuthorities.stream(), permissionAuthorities.stream())
                .collect(Collectors.toList());
    }

    private List<String> extractRoles(Jwt jwt) {
        Object rolesClaim = jwt.getClaim("roles");
        if (rolesClaim instanceof List) {
            return ((List<?>) rolesClaim).stream()
                    .map(Object::toString)
                    .collect(Collectors.toList());
        }
        // Fallback to realm_access or resource_access
        Map<String, Object> realmAccess = jwt.getClaim("realm_access");
        if (realmAccess != null) {
            Object roles = realmAccess.get("roles");
            if (roles instanceof List) {
                return ((List<?>) roles).stream()
                        .map(Object::toString)
                        .collect(Collectors.toList());
            }
        }
        return List.of();
    }

    private List<String> extractPermissions(Jwt jwt) {
        Object permissionsClaim = jwt.getClaim("permissions");
        if (permissionsClaim instanceof List) {
            return ((List<?>) permissionsClaim).stream()
                    .map(Object::toString)
                    .collect(Collectors.toList());
        }
        // Fallback to scope
        String scope = jwt.getClaim("scope");
        if (scope != null) {
            return List.of(scope.split(" "));
        }
        return List.of();
    }

    private UUID extractStoreId(Jwt jwt) {
        Object storeIdClaim = jwt.getClaim("storeId");
        if (storeIdClaim instanceof String) {
            return UUID.fromString((String) storeIdClaim);
        }
        Object storeIdClaim2 = jwt.getClaim("store_id");
        if (storeIdClaim2 instanceof String) {
            return UUID.fromString((String) storeIdClaim2);
        }
        return null;
    }

    private UUID extractUserId(Jwt jwt) {
        Object userIdClaim = jwt.getClaim("userId");
        if (userIdClaim instanceof String) {
            return UUID.fromString((String) userIdClaim);
        }
        Object userIdClaim2 = jwt.getClaim("user_id");
        if (userIdClaim2 instanceof String) {
            return UUID.fromString((String) userIdClaim2);
        }
        // Fallback to subject if it's a UUID
        try {
            return UUID.fromString(jwt.getSubject());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}