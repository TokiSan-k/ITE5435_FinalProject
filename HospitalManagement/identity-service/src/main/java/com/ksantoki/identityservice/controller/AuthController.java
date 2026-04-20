package com.ksantoki.identityservice.controller;

import com.ksantoki.identityservice.dto.AuthResponse;
import com.ksantoki.identityservice.dto.LoginRequest;
import com.ksantoki.identityservice.dto.RegisterRequest;
import com.ksantoki.identityservice.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/api/auth/register")
    public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.registerPatient(request);
    }

    @PostMapping("/api/auth/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/api/users/create")
    public AuthResponse createUser(
            @RequestParam String username,
            @RequestParam String password,
            @RequestParam String email,
            @RequestParam String role
    ) {
        return authService.createUser(username, password, email, role);
    }

    @GetMapping("/api/health")
    public String health() {
        return "identity-service up";
    }
}
