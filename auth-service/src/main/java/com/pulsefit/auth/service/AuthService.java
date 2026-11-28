package com.pulsefit.auth.service;

import com.pulsefit.auth.dto.AuthRequest;
import com.pulsefit.auth.dto.AuthResponse;
import com.pulsefit.auth.dto.RegisterRequest;
import com.pulsefit.auth.entity.UserCredential;
import com.pulsefit.auth.repository.UserCredentialRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthService {

    @Autowired
    private UserCredentialRepository repository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    public AuthResponse registerUser(RegisterRequest request) {
        if (repository.existsByUsername(request.getUsername())) {
            throw new IllegalArgumentException("Username already exists: " + request.getUsername());
        }
        if (repository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email already exists: " + request.getEmail());
        }

        String role = request.getRole() != null && !request.getRole().isBlank() ? request.getRole() : "ROLE_MEMBER";
        UserCredential credential = new UserCredential(
                request.getUsername(),
                request.getEmail(),
                passwordEncoder.encode(request.getPassword()),
                role,
                request.getFacilityId()
        );

        UserCredential saved = repository.save(credential);
        String token = jwtService.generateToken(saved.getUsername(), saved.getRole(), saved.getId(), saved.getFacilityId());

        return new AuthResponse(token, saved.getUsername(), saved.getRole(), saved.getId(), saved.getFacilityId(), "User registered successfully");
    }

    public AuthResponse authenticate(AuthRequest request) {
        Optional<UserCredential> userOpt = repository.findByUsername(request.getUsername());
        if (userOpt.isEmpty() || !passwordEncoder.matches(request.getPassword(), userOpt.get().getPassword())) {
            throw new IllegalArgumentException("Invalid username or password");
        }

        UserCredential user = userOpt.get();
        String token = jwtService.generateToken(user.getUsername(), user.getRole(), user.getId(), user.getFacilityId());

        return new AuthResponse(token, user.getUsername(), user.getRole(), user.getId(), user.getFacilityId(), "Authentication successful");
    }

    public boolean validateToken(String token) {
        try {
            jwtService.validateToken(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
