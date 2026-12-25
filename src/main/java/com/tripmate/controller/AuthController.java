package com.tripmate.controller;

import com.tripmate.entity.AppUser;
import com.tripmate.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository securityContextRepository;

    public AuthController(UserRepository users, PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager, SecurityContextRepository securityContextRepository) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.securityContextRepository = securityContextRepository;
    }

    @PostMapping("/register")
    public Map<String, Object> register(@Valid @RequestBody RegisterRequest request,
            HttpServletRequest httpRequest, HttpServletResponse httpResponse) {
        if (!request.password().equals(request.confirmPassword())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password mismatch.");
        }
        if (users.existsByEmailIgnoreCase(request.email())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "An account already exists for this email.");
        }
        AppUser user = users.save(new AppUser(request.name().trim(), request.email().trim(),
                passwordEncoder.encode(request.password()), "ROLE_USER", true));
        signIn(user.getEmail(), request.password(), httpRequest, httpResponse);
        return profile(user);
    }

    @PostMapping("/login")
    public Map<String, Object> login(@Valid @RequestBody LoginRequest request,
            HttpServletRequest httpRequest, HttpServletResponse httpResponse) {
        Authentication authentication = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(request.email().trim().toLowerCase(), request.password()));
        AppUser user = (AppUser) authentication.getPrincipal();
        saveAuthentication(authentication, httpRequest, httpResponse);
        return profile(user);
    }

    @PostMapping("/user-login")
    public Map<String, Object> userLogin(@Valid @RequestBody LoginRequest request,
            HttpServletRequest httpRequest, HttpServletResponse httpResponse) {
        return loginAs(request, "ROLE_USER", httpRequest, httpResponse);
    }

    @PostMapping("/admin-login")
    public Map<String, Object> adminLogin(@Valid @RequestBody LoginRequest request,
            HttpServletRequest httpRequest, HttpServletResponse httpResponse) {
        return loginAs(request, "ROLE_ADMIN", httpRequest, httpResponse);
    }

    private Map<String, Object> loginAs(LoginRequest request, String requiredRole,
            HttpServletRequest httpRequest, HttpServletResponse httpResponse) {
        Authentication authentication = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(request.email().trim().toLowerCase(), request.password()));
        AppUser user = (AppUser) authentication.getPrincipal();
        if (!requiredRole.equals(user.getRole())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    requiredRole.equals("ROLE_ADMIN") ? "Use the User login for this account." : "Use the Admin login for this account.");
        }
        if (!user.isAccountStatus()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "This account has been disabled.");
        }
        saveAuthentication(authentication, httpRequest, httpResponse);
        return profile(user);
    }

    @PostMapping("/logout")
    public Map<String, String> logout(HttpServletRequest request, HttpServletResponse response, Authentication authentication) {
        new SecurityContextLogoutHandler().logout(request, response, authentication);
        return Map.of("message", "You have been signed out.");
    }

    @GetMapping("/me")
    public Map<String, Object> me(Authentication authentication) {
        if (authentication == null || !(authentication.getPrincipal() instanceof AppUser user)) {
            return Map.of("authenticated", false);
        }
        return profile(user);
    }

    @PatchMapping("/profile")
    public Map<String, Object> updateProfile(@Valid @RequestBody ProfileRequest request, Authentication authentication) {
        AppUser user = (AppUser) authentication.getPrincipal();
        user.setName(request.name().trim());
        return profile(users.save(user));
    }

    @PostMapping("/password")
    public Map<String, String> changePassword(@Valid @RequestBody ChangePasswordRequest request, Authentication authentication) {
        if (!request.newPassword().equals(request.confirmPassword())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password mismatch.");
        }
        AppUser user = (AppUser) authentication.getPrincipal();
        if (!passwordEncoder.matches(request.currentPassword(), user.getPassword())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Current password is incorrect.");
        }
        user.setPassword(passwordEncoder.encode(request.newPassword()));
        users.save(user);
        return Map.of("message", "Password changed successfully.");
    }

    private void signIn(String email, String password, HttpServletRequest request, HttpServletResponse response) {
        Authentication authentication = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(email, password));
        saveAuthentication(authentication, request, response);
    }

    private void saveAuthentication(Authentication authentication, HttpServletRequest request, HttpServletResponse response) {
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        securityContextRepository.saveContext(context, request, response);
    }

    private Map<String, Object> profile(AppUser user) {
        String redirect = "ROLE_ADMIN".equals(user.getRole()) ? "/admin/dashboard" : "/user/dashboard";
        return Map.of("authenticated", true, "id", user.getId(), "name", user.getName(), "email", user.getEmail(),
                "role", user.getRole(), "accountStatus", user.isAccountStatus(), "redirect", redirect);
    }

    public record RegisterRequest(@NotBlank @Size(max = 100) String name,
            @NotBlank @Email @Size(max = 160) String email,
            @NotBlank @Size(min = 8, max = 72) String password,
            @NotBlank @Size(min = 8, max = 72) String confirmPassword) { }
    public record LoginRequest(@NotBlank @Email String email, @NotBlank String password) { }
    public record ProfileRequest(@NotBlank @Size(max = 100) String name) { }
    public record ChangePasswordRequest(@NotBlank String currentPassword,
            @NotBlank @Size(min = 8, max = 72) String newPassword,
            @NotBlank @Size(min = 8, max = 72) String confirmPassword) { }
}