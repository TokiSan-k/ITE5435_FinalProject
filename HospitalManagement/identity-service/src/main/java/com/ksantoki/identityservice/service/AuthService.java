package com.ksantoki.identityservice.service;

import com.ksantoki.identityservice.dto.AuthResponse;
import com.ksantoki.identityservice.dto.LoginRequest;
import com.ksantoki.identityservice.dto.RegisterRequest;
import com.ksantoki.identityservice.model.Role;
import com.ksantoki.identityservice.model.User;
import com.ksantoki.identityservice.repository.RoleRepository;
import com.ksantoki.identityservice.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;

    public AuthService(
            UserRepository userRepository,
            RoleRepository roleRepository,
            org.springframework.security.crypto.password.PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public void seedRoles() {
        List<String> roles = List.of("ADMIN", "DOCTOR", "PATIENT");
        for (String roleName : roles) {
            roleRepository.findByRoleName(roleName).orElseGet(() -> {
                Role role = new Role();
                role.setRoleName(roleName);
                return roleRepository.save(role);
            });
        }
    }

    public AuthResponse registerPatient(RegisterRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Username already exists");
        }
        if (userRepository.existsByEmail(request.email())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already exists");
        }
        Role role = roleRepository.findByRoleName("PATIENT")
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Role not found"));

        User user = new User();
        user.setUsername(request.username());
        user.setEmail(request.email());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole(role);
        User saved = userRepository.save(user);
        return new AuthResponse(saved.getUserId(), saved.getUsername(), role.getRoleName(), "Patient registered");
    }

    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByUsername(request.username())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));
        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
        }
        return new AuthResponse(user.getUserId(), user.getUsername(), user.getRole().getRoleName(), "Login success");
    }

    public void ensureBootstrapAdmin(boolean enabled, String username, String password, String email) {
        if (!enabled || username == null || username.isBlank()) {
            return;
        }
        if (userRepository.existsByUsername(username)) {
            return;
        }
        createUser(username, password, email, "ADMIN");
    }

    public AuthResponse createUser(String username, String password, String email, String roleName) {
        if (userRepository.existsByUsername(username)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Username already exists");
        }
        if (userRepository.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already exists");
        }
        Role role = roleRepository.findByRoleName(roleName)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Role not found"));
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setEmail(email);
        user.setRole(role);
        User saved = userRepository.save(user);
        return new AuthResponse(saved.getUserId(), saved.getUsername(), role.getRoleName(), "User created");
    }
}
