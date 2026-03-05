package com.example.bibliotheque.config;

import com.example.bibliotheque.models.Administrator;
import com.example.bibliotheque.models.Role;
import com.example.bibliotheque.repositories.AdministratorRepository;
import com.example.bibliotheque.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {
    private final UserRepository userRepository;
    private final AdministratorRepository administratorRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        String adminEmail = "admin@biblio.local";
        if (!userRepository.existsByEmail(adminEmail)) {
            Administrator admin = Administrator.builder()
                    .firstName("System")
                    .lastName("Admin")
                    .email(adminEmail)
                    .password(passwordEncoder.encode("admin123"))
                    .role(Role.ADMIN)
                    .accessLevel("FULL")
                    .department("Library")
                    .employeeId("EMP-ADMIN-001")
                    .build();
            administratorRepository.save(admin);
        }
    }
}

