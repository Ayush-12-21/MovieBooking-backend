package com.movieticket.gateway.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "jwt")
public class JwtProperties {

    /** Base64-encoded HMAC secret, must match the one used by auth-service. */
    private String secret;

    /** Comma-separated Ant-style path patterns that do NOT require a JWT. */
    private String publicPaths = "/api/auth/register,/api/auth/login,/actuator/**";

    public String getSecret() { return secret; }
    public void setSecret(String secret) { this.secret = secret; }
    public String getPublicPaths() { return publicPaths; }
    public void setPublicPaths(String publicPaths) { this.publicPaths = publicPaths; }
}
