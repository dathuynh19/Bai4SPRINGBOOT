package com.example.huynhducdatb4.controllers;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/me")
public class AuthInfoController {

    @GetMapping("/roles")
    public Map<String, Object> getRoles(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return Map.of("authenticated", false);
        }
        List<String> roles = authentication.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());
        return Map.of(
                "authenticated", true,
                "username", authentication.getName(),
                "roles", roles
        );
    }
}

// Public endpoint for debugging (no role required)
@RestController
@RequestMapping("/debug")
class DebugController {
    @GetMapping("/me/roles")
    public Map<String, Object> getAuthDebug(Authentication authentication) {
        if (authentication == null) {
            return Map.of("authenticated", false, "message", "No authentication found");
        }
        List<String> roles = authentication.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());
        return Map.of(
                "authenticated", authentication.isAuthenticated(),
                "username", authentication.getName(),
                "roles", roles,
                "principal_type", authentication.getPrincipal().getClass().getSimpleName()
        );
    }
}
