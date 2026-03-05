package com.sudhanshu.ecommerce.auth.service;


import com.sudhanshu.ecommerce.auth.api.AuthDtos.LoginRequest;
import com.sudhanshu.ecommerce.auth.api.AuthDtos.RefreshRequest;
import com.sudhanshu.ecommerce.auth.api.AuthDtos.RegisterRequest;
import com.sudhanshu.ecommerce.auth.api.AuthDtos.TokenResponse;
import com.sudhanshu.ecommerce.auth.domain.RefreshToken;
import com.sudhanshu.ecommerce.auth.domain.Role;
import com.sudhanshu.ecommerce.auth.domain.User;
import com.sudhanshu.ecommerce.auth.repository.RefreshTokenRepository;
import com.sudhanshu.ecommerce.auth.repository.RoleRepository;
import com.sudhanshu.ecommerce.auth.repository.UserRepository;
import com.sudhanshu.ecommerce.config.JwtProperties;
import com.sudhanshu.ecommerce.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.security.SecureRandom;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.Base64;


@Service
public class AuthService {

    private final UserRepository users;
    private final RoleRepository roles;
    private final RefreshTokenRepository refreshTokens;
    private final PasswordEncoder encoder;
    private final AuthenticationManager authManager;
    private final JwtService jwtService;
    private final JwtProperties jwtProps;
    private final SecureRandom secureRandom = new SecureRandom();

    public AuthService(UserRepository users,
                       RoleRepository roles,
                       RefreshTokenRepository refreshTokens,
                       PasswordEncoder encoder,
                       AuthenticationManager authManager,
                       JwtService jwtService,
                       JwtProperties jwtProps){
        this.users = users;
        this.roles = roles;
        this.refreshTokens = refreshTokens;
        this.encoder = encoder;
        this.authManager = authManager;
        this.jwtService = jwtService;
        this.jwtProps = jwtProps;
    }


    private String normalizeEmail(String email) {
        return email == null ? null : email.trim().toLowerCase();
    }

    private String generateSecureToken(){
        byte[] bytes = new byte[48];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    @Transactional
    public void register(RegisterRequest req){
        String email = normalizeEmail(req.email());
        if (users.existsByEmailIgnoreCase(email)){
            throw new IllegalArgumentException("email already registered");
        }

        User u = new User();
        u.setEmail(email);
        u.setPasswordHash(encoder.encode(req.password()));
        u.setFirstName(req.firstName());
        u.setLastName(req.lastName());


        Role roleUser = roles.findByNameIgnoreCase("ROLE_USER")
                .orElseThrow(() -> new IllegalStateException("ROLE_USER not seeded"));
        u.getRoles().add(roleUser);

        users.save(u);
    }

    @Transactional
    public TokenResponse login(LoginRequest req){
        authManager.authenticate(new UsernamePasswordAuthenticationToken(req.email(), req.password()));
        User u = users.findByEmailIgnoreCase(req.email()).orElseThrow(() -> new IllegalStateException("User not found after authentication"));
        String[] roleNames = u.getRoles().stream().map(Role::getName).toArray(String[]::new);
        String accessToken = jwtService.generateAccessToken(u.getEmail(), roleNames);
        String rawRefreshSecret = generateSecureToken();
        String hash = encoder.encode(rawRefreshSecret);
        OffsetDateTime expiresAt = OffsetDateTime.now().plus(Duration.parse(jwtProps.getRefreshTokenTtl()));
        RefreshToken rt = new RefreshToken();
        rt.setUser(u);
        rt.setTokenHash(hash);
        rt.setExpiresAt(expiresAt);
        refreshTokens.save(rt);

        String refreshToken = rt.getId().toString() + "." +rawRefreshSecret;
        long expiresInSecond = Duration.parse(jwtProps.getAccessTokenTtl()).toSeconds();
        return new TokenResponse(accessToken,refreshToken,"Bearer",expiresInSecond);
    }

    @Transactional
    public TokenResponse refresh(RefreshRequest req) {
        String[] parts = req.refreshToken().split("\\.", 2);
        if (parts.length != 2) {
            throw new IllegalArgumentException("Malformed refresh token");
        }

        var tokenId = java.util.UUID.fromString(parts[0]);
        var raw = parts[1];

        RefreshToken dbToken = refreshTokens.findById(tokenId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid refresh token"));

        if (!dbToken.isActive()) {
            throw new IllegalArgumentException("Refresh token expired or revoked");
        }

        if (!encoder.matches(raw, dbToken.getTokenHash())) {
            throw new IllegalArgumentException("Invalid refresh token");
        }


        dbToken.setRevokedAt(OffsetDateTime.now());

        User u = dbToken.getUser();
        String[] roleNames = u.getRoles().stream().map(Role::getName).toArray(String[]::new);
        String newAccess = jwtService.generateAccessToken(u.getEmail(), roleNames);

        String newRawRefresh = generateSecureToken();
        String newHash = encoder.encode(newRawRefresh);
        RefreshToken newDbToken = new RefreshToken();
        newDbToken.setUser(u);
        newDbToken.setTokenHash(newHash);
        newDbToken.setExpiresAt(OffsetDateTime.now().plus(Duration.parse(jwtProps.getRefreshTokenTtl())));
        refreshTokens.save(newDbToken);

        String newRefresh = newDbToken.getId().toString() + "." + newRawRefresh;
        long expiresInSeconds = Duration.parse(jwtProps.getAccessTokenTtl()).toSeconds();

        return new TokenResponse(newAccess, newRefresh, "Bearer", expiresInSeconds);
    }

    @Transactional
    public void logout(RefreshRequest req) {
        String[] parts = req.refreshToken().split("\\.", 2);
        if (parts.length != 2) return;

        var tokenId = java.util.UUID.fromString(parts[0]);
        var raw = parts[1];

        refreshTokens.findById(tokenId).ifPresent(dbToken -> {
            if (dbToken.getRevokedAt() == null && encoder.matches(raw, dbToken.getTokenHash())) {
                dbToken.setRevokedAt(OffsetDateTime.now());
            }
        });
    }



}
