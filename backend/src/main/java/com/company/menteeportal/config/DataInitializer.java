package com.company.menteeportal.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Initializes data on startup for development.
 * Uses raw JDBC to avoid entity loading issues.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final JdbcTemplate jdbcTemplate;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        log.info("Running data initializer...");
        
        // Encode password using the actual PasswordEncoder
        String encodedPassword = passwordEncoder.encode("admin123");
        log.info("Generated BCrypt hash for 'admin123'");
        
        // Update all users with the correct password using raw JDBC
        int updated = jdbcTemplate.update(
            "UPDATE users SET password_hash = ?", 
            encodedPassword
        );
        
        log.info("Updated {} user(s) with password: admin123", updated);
    }
}
