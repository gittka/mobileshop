package com.marketplace.common.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;

import javax.crypto.SecretKey;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.*;
import java.util.stream.Collectors;

@Component
@Slf4j
public class JwtTokenProvider {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.access-token-validity-minutes:15}")
    private long accessTokenValidityMinutes;

    @Value("${jwt.refresh-token-validity-days:7}")
    private long refreshTokenValidityDays;

    @Value("${jwt.issuer:marketplace}")
    private String issuer;

    @Getter
    private SecretKey key;

    @PostConstruct
    public void init() {
        byte[] keyBytes = Decoders.BASE64.decode(secret);
        this.key = Keys.hmacShaKeyFor(keyBytes);
    }

    public String generateAccessToken(Authentication authentication) {
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        JwtUserDetails jwtUser = (JwtUserDetails) userDetails;

        Date now = new Date();
        Date expiry = new Date(now.getTime() + accessTokenValidityMinutes * 60 * 1000);

        Map<String, Object> claims = new HashMap<>();
        claims.put("roles", jwtUser.getRoles());
        claims.put("permissions", jwtUser.getPermissions());
        if (jwtUser.getStoreId() != null) {
            claims.put("storeId", jwtUser.getStoreId().toString());
        }
        if (jwtUser.getUserId() != null) {
            claims.put("userId", jwtUser.getUserId().toString());
        }

        return Jwts.builder()
                .subject(jwtUser.getUsername())
                .issuer(issuer)
                .issuedAt(now)
                .expiration(expiry)
                .addClaims(claims)
                .signWith(key)
                .compact();
    }

    public String generateRefreshToken(String username) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + refreshTokenValidityDays * 24 * 60 * 60 * 1000);

        return Jwts.builder()
                .id(UUID.randomUUID().toString())
                .subject(username)
                .issuer(issuer)
                .issuedAt(now)
                .expiration(expiry)
                .signWith(key)
                .compact();
    }

    public boolean validateToken(String token) {
        try {
            Jwts.parser().verifyWith(key).build().parseSignedClaims(token);
            return true;
        } catch (SecurityException | MalformedJwtException ex) {
            log.debug("Invalid JWT signature: {}", ex.getMessage());
        } catch (ExpiredJwtException ex) {
            log.debug("Expired JWT token: {}", ex.getMessage());
        } catch (UnsupportedJwtException ex) {
            log.debug("Unsupported JWT token: {}", ex.getMessage());
        } catch (IllegalArgumentException ex) {
            log.debug("JWT claims string is empty: {}", ex.getMessage());
        }
        return false;
    }

    public Claims getClaims(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public String getUsername(String token) {
        return getClaims(token).getSubject();
    }

    public List<String> getRoles(String token) {
        Object roles = getClaims(token).get("roles");
        if (roles instanceof List) {
            return ((List<?>) roles).stream()
                    .map(Object::toString)
                    .collect(Collectors.toList());
        }
        return Collections.emptyList();
    }

    public List<String> getPermissions(String token) {
        Object permissions = getClaims(token).get("permissions");
        if (permissions instanceof List) {
            return ((List<?>) permissions).stream()
                    .map(Object::toString)
                    .collect(Collectors.toList());
        }
        return Collections.emptyList();
    }

    public UUID getStoreId(String token) {
        Object storeId = getClaims(token).get("storeId");
        if (storeId instanceof String) {
            return UUID.fromString((String) storeId);
        }
        return null;
    }

    public UUID getUserId(String token) {
        Object userId = getClaims(token).get("userId");
        if (userId instanceof String) {
            return UUID.fromString((String) userId);
        }
        return null;
    }

    public UsernamePasswordAuthenticationToken getAuthentication(String token) {
        Claims claims = getClaims(token);
        String username = claims.getSubject();

        List<GrantedAuthority> authorities = getRoles(token).stream()
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role))
                .collect(Collectors.toList());

        getPermissions(token).forEach(perm ->
                authorities.add(new SimpleGrantedAuthority("PERM_" + perm))
        );

        UserDetails userDetails = JwtUserDetails.builder()
                .username(username)
                .password("")
                .authorities(authorities)
                .roles(getRoles(token))
                .permissions(getPermissions(token))
                .storeId(getStoreId(token))
                .userId(getUserId(token))
                .enabled(true)
                .build();

        return new UsernamePasswordAuthenticationToken(userDetails, token, authorities);
    }

    public long getAccessTokenExpiration() {
        return accessTokenValidityMinutes * 60 * 1000;
    }

    public long getRefreshTokenExpiration() {
        return refreshTokenValidityDays * 24 * 60 * 60 * 1000;
    }
}