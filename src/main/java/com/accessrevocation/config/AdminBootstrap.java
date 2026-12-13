package com.accessrevocation.config;

import com.accessrevocation.entity.User;
import com.accessrevocation.enums.Role;
import com.accessrevocation.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AdminBootstrap implements CommandLineRunner {
    private final UserRepository users;
    private final PasswordEncoder encoder;

    @Value("${app.bootstrap-admin.email:}")
    private String adminEmail;

    @Value("${app.bootstrap-admin.password:}")
    private String adminPassword;

    @Value("${app.bootstrap-admin.name:System Administrator}")
    private String adminName;

    public AdminBootstrap(UserRepository users, PasswordEncoder encoder) {
        this.users = users;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        // An admin is created only when both environment variables are supplied.
        if (adminEmail == null || adminEmail.isBlank()
                || adminPassword == null || adminPassword.length() < 12) {
            return;
        }

        String normalizedEmail = adminEmail.trim().toLowerCase();
        if (!users.existsByEmailIgnoreCase(normalizedEmail)) {
            users.save(new User(adminName, normalizedEmail,
                    encoder.encode(adminPassword), Role.ADMIN));
            System.out.println("Initial ADMIN account created: " + normalizedEmail);
        }
    }
}
