package com.plms.common.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "plms.security.jwt")
public class SecurityProperties {

    /** HS256 signing secret shared across services for training. Override per environment. */
    private String secret = "change-me-in-env-at-least-32-bytes-long-secret-key-0123456789";
    private String issuer = "plms-auth";
    private String audience = "plms";
    /** Access token lifetime in seconds. */
    private long accessTokenTtlSeconds = 900;
    /** Refresh token lifetime in seconds. */
    private long refreshTokenTtlSeconds = 1209600;

    public String getSecret() { return secret; }
    public void setSecret(String secret) { this.secret = secret; }
    public String getIssuer() { return issuer; }
    public void setIssuer(String issuer) { this.issuer = issuer; }
    public String getAudience() { return audience; }
    public void setAudience(String audience) { this.audience = audience; }
    public long getAccessTokenTtlSeconds() { return accessTokenTtlSeconds; }
    public void setAccessTokenTtlSeconds(long v) { this.accessTokenTtlSeconds = v; }
    public long getRefreshTokenTtlSeconds() { return refreshTokenTtlSeconds; }
    public void setRefreshTokenTtlSeconds(long v) { this.refreshTokenTtlSeconds = v; }
}
