package com.pulsefit.auth.config;

import com.pulsefit.auth.entity.UserCredential;
import com.pulsefit.auth.repository.UserCredentialRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserCredentialRepository repository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (repository.count() == 0) {
            repository.save(new UserCredential(
                    "admin",
                    "admin@pulsefit.com",
                    passwordEncoder.encode("admin123"),
                    "ROLE_ADMIN",
                    "ALL"
            ));

            repository.save(new UserCredential(
                    "staff_downtown",
                    "staff@downtown.pulsefit.com",
                    passwordEncoder.encode("staff123"),
                    "ROLE_STAFF",
                    "FAC-DOWNTOWN"
            ));

            repository.save(new UserCredential(
                    "john_doe",
                    "john@example.com",
                    passwordEncoder.encode("john123"),
                    "ROLE_MEMBER",
                    "FAC-DOWNTOWN"
            ));

            repository.save(new UserCredential(
                    "jane_smith",
                    "jane@example.com",
                    passwordEncoder.encode("jane123"),
                    "ROLE_MEMBER",
                    "FAC-UPTOWN"
            ));
        }
    }
}
