package com.accessrevocation.service;

import com.accessrevocation.dto.AuthResponse;
import com.accessrevocation.dto.LoginRequest;
import com.accessrevocation.dto.RegisterRequest;
import com.accessrevocation.entity.User;
import com.accessrevocation.enums.AccessStatus;
import com.accessrevocation.enums.Role;
import com.accessrevocation.repository.UserRepository;
import com.accessrevocation.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtService jwtService;

    public AuthService(UserRepository users, PasswordEncoder encoder, JwtService jwtService) {
        this.users = users;
        this.encoder = encoder;
        this.jwtService = jwtService;
    }

    public AuthResponse register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase();
        if (users.existsByEmailIgnoreCase(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email is already registered.");
        }
        // Public registration always creates USER. Client cannot choose ADMIN.
        User user = new User(request.name().trim(), email, encoder.encode(request.password()), Role.USER);
        users.save(user);
        return response(user);
    }

    public AuthResponse login(LoginRequest request) {
        User user = users.findByEmailIgnoreCase(request.email().trim())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password."));
        if (!encoder.matches(request.password(), user.getPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password.");
        }
        if (user.getAccessStatus() != AccessStatus.ACTIVE) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Your access has been revoked. Contact an administrator.");
        }
        return response(user);
    }

    private AuthResponse response(User user) {
        String token = jwtService.generateToken(user.getId(), user.getEmail(), user.getRole().name());
        return new AuthResponse(token, "Bearer", user.getId(), user.getName(),
                user.getEmail(), user.getRole(), user.getAccessStatus());
    }
}
