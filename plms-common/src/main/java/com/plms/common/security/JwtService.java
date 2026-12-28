package com.plms.common.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Set;

/** Validates access tokens and extracts the authenticated subject. Shared by every service. */
public class JwtService {

    private final SecretKey key;
    private final SecurityProperties props;

    public JwtService(SecurityProperties props) {
        this.props = props;
        this.key = Keys.hmacShaKeyFor(props.getSecret().getBytes(StandardCharsets.UTF_8));
    }

    public SecretKey key() { return key; }

    public AuthenticatedUser parse(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(key)
                .requireIssuer(props.getIssuer())
                .requireAudience(props.getAudience())
                .build()
                .parseSignedClaims(token)
                .getPayload();

        String type = claims.get("type", String.class);
        if (type != null && !"access".equals(type)) {
            throw new IllegalArgumentException("Not an access token");
        }
        @SuppressWarnings("unchecked")
        List<String> roleList = claims.get("roles", List.class);
        Set<String> roles = roleList == null ? Set.of() : Set.copyOf(roleList);
        return new AuthenticatedUser(claims.getSubject(), claims.get("email", String.class), roles);
    }
}
