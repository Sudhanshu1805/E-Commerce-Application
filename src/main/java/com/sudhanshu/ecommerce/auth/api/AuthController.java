package com.sudhanshu.ecommerce.auth.api;

import com.sudhanshu.ecommerce.auth.api.AuthDtos.LoginRequest;
import com.sudhanshu.ecommerce.auth.api.AuthDtos.RefreshRequest;
import com.sudhanshu.ecommerce.auth.api.AuthDtos.RegisterRequest;
import com.sudhanshu.ecommerce.auth.api.AuthDtos.TokenResponse;
import com.sudhanshu.ecommerce.auth.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    private final AuthService auth;

    public AuthController(AuthService auth){
        this.auth = auth;
    }

    @PostMapping("/register")
    public ResponseEntity<Void> register(@Valid @RequestBody RegisterRequest req){
        auth.register(req);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }
    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@Valid @RequestBody LoginRequest req){
        return ResponseEntity.ok(auth.login(req));
    }

    @PutMapping("/refresh")
    public ResponseEntity<TokenResponse> refresh(@Valid @RequestBody RefreshRequest req){
        return ResponseEntity.ok(auth.refresh(req));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@Valid @RequestBody RefreshRequest req){
        auth.logout(req);
        return ResponseEntity.noContent().build();
    }
}
