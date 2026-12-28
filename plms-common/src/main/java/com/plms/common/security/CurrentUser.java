package com.plms.common.security;

import com.plms.common.exception.UnauthorizedException;
import org.springframework.security.core.context.SecurityContextHolder;

/** Convenience accessor for the authenticated subject inside controllers and services. */
public final class CurrentUser {
    private CurrentUser() {}

    public static AuthenticatedUser get() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof AuthenticatedUser u)) {
            throw new UnauthorizedException("No authenticated user in context");
        }
        return u;
    }

    public static String id() { return get().userId(); }

    public static boolean hasAnyRole(String... roles) {
        var u = get();
        for (String r : roles) if (u.hasRole(r)) return true;
        return false;
    }
}
