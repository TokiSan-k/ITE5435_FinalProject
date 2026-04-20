package com.ksantoki.identityservice.config;

import com.ksantoki.identityservice.service.AuthService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class IdentityDataBootstrap implements ApplicationRunner {

    private final AuthService authService;

    @Value("${app.admin.bootstrap.enabled:true}")
    private boolean adminBootstrapEnabled;

    @Value("${app.admin.username:admin}")
    private String adminUsername;

    @Value("${app.admin.password:admin}")
    private String adminPassword;

    @Value("${app.admin.email:admin@localhost}")
    private String adminEmail;

    public IdentityDataBootstrap(AuthService authService) {
        this.authService = authService;
    }

    @Override
    public void run(ApplicationArguments args) {
        authService.seedRoles();
        authService.ensureBootstrapAdmin(adminBootstrapEnabled, adminUsername, adminPassword, adminEmail);
    }
}
