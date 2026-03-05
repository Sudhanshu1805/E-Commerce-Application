package com.sudhanshu.ecommerce.auth.api;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/me")
public class MeController {

    @GetMapping
    public Map<String, Object> me(Authentication authentication) {
        // authentication.getName() → subject (we used email as the JWT subject)
        String email = authentication.getName();

        // Collect granted authorities, e.g., ["ROLE_USER", "ROLE_ADMIN"]
        Set<String> roles = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toSet());

        return Map.of(
                "email", email,
                "roles", roles
        );
    }
}