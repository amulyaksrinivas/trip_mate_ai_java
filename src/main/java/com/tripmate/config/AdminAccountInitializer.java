package com.tripmate.config;

import com.tripmate.entity.AppUser;
import com.tripmate.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AdminAccountInitializer {
    @Bean
    CommandLineRunner initializeAdmin(UserRepository users, PasswordEncoder passwordEncoder,
            @Value("${TRIPMATE_ADMIN_EMAIL:}") String email,
            @Value("${TRIPMATE_ADMIN_PASSWORD:}") String password,
            @Value("${TRIPMATE_ADMIN_NAME:TripMate Administrator}") String name) {
        return args -> {
            if (email == null || email.isBlank() || password == null || password.isBlank()) {
                return;
            }
            String normalizedEmail = email.trim().toLowerCase();
            var existing = users.findByEmailIgnoreCase(normalizedEmail);
            if (existing.isPresent()) {
                AppUser admin = existing.get();
                admin.setRole("ROLE_ADMIN");
                admin.setAccountStatus(true);
                admin.setPassword(passwordEncoder.encode(password));
                admin.setName(name.trim());
                users.save(admin);
                return;
            }
            users.save(new AppUser(name.trim(), normalizedEmail,
                    passwordEncoder.encode(password), "ROLE_ADMIN", true));
        };
    }
}
