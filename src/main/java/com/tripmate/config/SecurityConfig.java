package com.tripmate.config;

import com.tripmate.repository.UserRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;

@Configuration
public class SecurityConfig {
    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/", "/index.html", "/login", "/register", "/stays", "/bookings",
                                "/admin/login", "/assets/**", "/favicon.ico", "/error", "/h2-console/**").permitAll()
                        .requestMatchers("/api/auth/register", "/api/auth/login", "/api/auth/user-login",
                                "/api/auth/admin-login", "/api/auth/logout", "/api/auth/me").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/destinations/**", "/api/compare", "/api/weather/**",
                                "/api/checklist/**", "/api/trips/shared/**", "/api/stays/**", "/api/transport/**",
                                "/api/discovery/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/readiness/packing", "/api/readiness/documents",
                                "/api/readiness/preparation", "/api/readiness/emergency", "/api/readiness/local-services",
                                "/api/readiness/safety", "/api/readiness/weather").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/plan", "/api/budget", "/api/budget/estimate",
                                "/api/chat").permitAll()
                        .requestMatchers("/admin/**", "/api/admin/**").hasRole("ADMIN")
                        .requestMatchers("/api/auth/profile", "/api/auth/password").hasAnyRole("USER", "ADMIN")
                        .requestMatchers("/api/dashboard", "/api/chat/history", "/api/expenses/**",
                                "/api/notifications/**", "/api/checklists/**", "/api/groups/**",
                                "/api/stay-wishlist/**", "/api/stays/*/reviews", "/api/stays/*/bookings",
                                "/api/bookings", "/api/bookings/**").hasRole("USER")
                        .requestMatchers("/user/**", "/api/trips", "/api/trips/**", "/api/wishlist/**").hasRole("USER")
                        .anyRequest().authenticated())
                .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()))
                .securityContext(context -> context.securityContextRepository(securityContextRepository()))
                .build();
    }

    @Bean
    UserDetailsService userDetailsService(UserRepository users) {
        return email -> users.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new UsernameNotFoundException("No account found for this email."));
    }

    @Bean
    PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }

    @Bean
    AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    @Bean
    SecurityContextRepository securityContextRepository() { return new HttpSessionSecurityContextRepository(); }
}
