package com.bouali.todo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * SECURITY FIX #1: Password Encoding Configuration
 * This configuration provides a BCryptPasswordEncoder bean for secure password hashing.
 * 
 * WHAT WAS WRONG:
 * - Passwords were previously stored in plaintext in the database
 * - This violates OWASP security guidelines and puts user data at risk
 * 
 * WHAT WAS CHANGED:
 * - Created this configuration class to provide a BCryptPasswordEncoder bean
 * - This encoder uses strong bcrypt hashing algorithm with salt
 * 
 * WHY THIS IS BETTER:
 * - Passwords are now cryptographically hashed before storage
 * - Even if database is compromised, raw passwords are not exposed
 * - Follows industry best practices and security standards
 * - BCrypt automatically handles salt generation for each password
 */
@Configuration
public class SecurityConfig {

    /**
     * Creates a BCryptPasswordEncoder bean for application-wide password encoding.
     * Strength of 10 balances security and performance.
     * 
     * @return PasswordEncoder bean for password hashing
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        // BCrypt strength of 10 (default) provides good balance between security and performance
        // Higher values increase security but also increase CPU usage
        return new BCryptPasswordEncoder();
    }
}
