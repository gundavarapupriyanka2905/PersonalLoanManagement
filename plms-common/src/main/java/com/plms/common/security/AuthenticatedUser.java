package com.plms.common.security;

import java.util.Set;

/** Principal placed in the SecurityContext after a valid access token is parsed. */
public record AuthenticatedUser(String userId, String email, Set<String> roles) {
    public boolean hasRole(String role) {
        return roles != null && roles.contains(role);
    }
}
