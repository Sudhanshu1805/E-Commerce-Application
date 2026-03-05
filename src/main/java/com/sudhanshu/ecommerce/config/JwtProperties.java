package com.sudhanshu.ecommerce.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "spring.security.jwt")
public class JwtProperties {
    private String issuer;
    private String accessTokenTtl;
    private String secret;
    private String refreshTokenTtl;

    public String getIssuer() {
        return issuer;
    }

    public void setIssuer(String issuer) {
        this.issuer = issuer;
    }

    public String getAccessTokenTtl() {
        return accessTokenTtl;
    }

    public void setAccessTokenTtl(String accessTokenTtl) {
        this.accessTokenTtl = accessTokenTtl;
    }

    public String getSecret() {
        return secret;
    }

    public String getRefreshTokenTtl() {
        return refreshTokenTtl;
    }

    public void setRefreshTokenTtl(String refreshTokenTtl) {
        this.refreshTokenTtl = refreshTokenTtl;
    }

    public void setSecret(String secret) {
        this.secret = secret;
    }
}
