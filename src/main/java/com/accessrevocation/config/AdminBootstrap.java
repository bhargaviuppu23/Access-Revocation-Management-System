
package com.accessrevocation.config;

import com.accessrevocation.entity.User;
import com.accessrevocation.enums.Role;
import com.accessrevocation.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class AdminBootstrap implements CommandLineRunner {

    private final UserRepository users;
    private final PasswordEncoder encoder;

    @Value("${app.bootstrap-admin.email:}")
    private String adminEmail;

    @Value("${app.bootstrap-admin.password:}")
    private String adminPassword;

    @Value("${app.bootstrap-admin.password-reset:}")
    private String resetPassword;

    @Value("${app.bootstrap-admin.name:System Administrator}")
    private String adminName;

    public AdminBootstrap(UserRepository users, PasswordEncoder encoder) {
        this.users = users;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {

        if (adminEmail == null || adminEmail.isBlank()) {
            return;
        }

        String normalizedEmail = adminEmail.trim().toLowerCase();

        // Temporarily reset an existing ADMIN password.
        if (resetPassword != null && !resetPassword.isBlank()) {

            if (resetPassword.length() < 12) {
                throw new IllegalStateException(
                        "ADMIN_PASSWORD_RESET must contain at least 12 characters."
                );
            }

            User existingAdmin = users.findByEmailIgnoreCase(normalizedEmail)
                    .orElseThrow(() -> new IllegalStateException(
                            "Admin account not found. Check ADMIN_EMAIL."
                    ));

            if (existingAdmin.getRole() != Role.ADMIN) {
                throw new IllegalStateException(
                        "The specified account is not an ADMIN account."
                );
            }

            existingAdmin.setPassword(encoder.encode(resetPassword));
            existingAdmin.setUpdatedAt(Instant.now());
            users.save(existingAdmin);

            System.out.println("Existing ADMIN password reset successfully.");
            return;
        }

        // Create the first administrator if one does not exist.
        if (adminPassword == null || adminPassword.length() < 12) {
            return;
        }

        if (!users.existsByEmailIgnoreCase(normalizedEmail)) {
            users.save(new User(
                    adminName,
                    normalizedEmail,
                    encoder.encode(adminPassword),
                    Role.ADMIN
            ));

            System.out.println("Initial ADMIN account created.");
        }
    }
}
