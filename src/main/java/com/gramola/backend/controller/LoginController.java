package com.gramola.backend.controller;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class LoginController {

    @GetMapping("/login")
    public Map<String, Object> login(Authentication auth) {
        return Map.of(
            "message", "LOGIN_OK",
            "email", auth.getName()
        );
    }
}
