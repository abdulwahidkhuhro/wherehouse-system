package com.inverntory.authservice.dto;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Stream;

/**
 * Data extracted from a validated access token.
 * Immutable: no setters, and the sets are copied so callers can't modify them.
 */
public record AccessTokenClaims(
        UUID userId,
        Set<String> roles,
        Set<String> permissions
) {

    // Compact constructor: runs before the fields are assigned
    public AccessTokenClaims {
        roles = roles == null ? Set.of() : Set.copyOf(roles);
        permissions = permissions == null ? Set.of() : Set.copyOf(permissions);
    }

    /** Roles (ROLE_MANAGER) and permissions (STOCK_VIEW) combined into Spring authorities. */
    public List<GrantedAuthority> toAuthorities() {
        return Stream.concat(roles.stream(), permissions.stream())
                .<GrantedAuthority>map(SimpleGrantedAuthority::new)
                .toList();
    }
}