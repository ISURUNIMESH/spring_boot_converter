package com.example.converterplatform.temperature.controller;

import com.example.converterplatform.common.exception.UnauthorizedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthenticationController {

    @GetMapping("/me")
    public Map<String, Object> me(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()
                || !(authentication.getPrincipal() instanceof OAuth2User user)) {
            throw new UnauthorizedException("Not authenticated");
        }

        return Map.of(
                "authenticated", true,
                "name", safeString(user.getAttribute("name")),
                "email", safeString(user.getAttribute("email")),
                "picture", safeString(user.getAttribute("picture"))
        );
    }

    private String safeString(Object value) {
        return value == null ? "" : String.valueOf(value);
    }
}
