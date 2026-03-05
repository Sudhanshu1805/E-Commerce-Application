package com.sudhanshu.ecommerce.security;
import com.sudhanshu.ecommerce.config.JwtProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;


import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.Map;

@Service
public class JwtService {
    private final JwtProperties props;
    private final SecretKey key;

    public JwtService(JwtProperties props){
        this.props = props;
        this.key = Keys.hmacShaKeyFor(props.getSecret().getBytes(StandardCharsets.UTF_8));
    }

    public String generateAccessToken(String subject, String[] roles){
        Instant now = Instant.now();
        Instant exp = now.plus(Duration.parse(props.getAccessTokenTtl()));
        return Jwts.builder()
                .issuer(props.getIssuer())
                .subject(subject)
                .issuedAt(Date.from(now))
                .expiration(Date.from(exp))
                .claims(Map.of("roles",roles))
                .signWith(key, Jwts.SIG.HS512)
                .compact();
    }

    public Jws<Claims> parseAndValidate(String token) throws JwtException{
        return Jwts.parser()
                .requireIssuer(props.getIssuer())
                .verifyWith(key)
                .build()
                .parseSignedClaims(token);
    }
}