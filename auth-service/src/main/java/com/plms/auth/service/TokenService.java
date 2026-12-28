package com.plms.auth.service;

import com.plms.auth.domain.User;
import com.plms.common.security.JwtService;
import com.plms.common.security.SecurityProperties;
import io.jsonwebtoken.Jwts;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.List;

/** Issues signed access tokens and opaque refresh tokens. */
@Service
public class TokenService {

    private final JwtService jwtService;
    private final SecurityProperties props;
    private final SecureRandom random = new SecureRandom();

    public TokenService(JwtService jwtService, SecurityProperties props) {
        this.jwtService = jwtService;
        this.props = props;
    }

    public String createAccessToken(User user) {
        Instant now = Instant.now();
        return Jwts.builder()
                .subject(user.getId())
                .issuer(props.getIssuer())
                .audience().add(props.getAudience()).and()
                .claim("email", user.getEmail())
                .claim("roles", List.copyOf(user.getRoles()))
                .claim("type", "access")
                .issuedAt(java.util.Date.from(now))
                .expiration(java.util.Date.from(now.plusSeconds(props.getAccessTokenTtlSeconds())))
                .signWith(jwtService.key())
                .compact();
    }

    public String generateRefreshTokenRaw() {
        byte[] bytes = new byte[48];
        random.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    public String hash(String raw) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(raw.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(digest);
        } catch (Exception e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }

    public long accessTtl() { return props.getAccessTokenTtlSeconds(); }
    public long refreshTtl() { return props.getRefreshTokenTtlSeconds(); }
}
