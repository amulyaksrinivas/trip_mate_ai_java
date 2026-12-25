package com.tripmate.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

@Entity
@Table(name = "users")
public class AppUser implements UserDetails {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, unique = true, length = 160)
    private String email;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(nullable = true, length = 20)
    private String role = "ROLE_USER";

    @Column(nullable = true)
    private Boolean accountStatus = true;

    protected AppUser() { }

    public AppUser(String name, String email, String password) {
        this(name, email, password, "ROLE_USER", true);
    }

    public AppUser(String name, String email, String password, String role, boolean accountStatus) {
        this.name = name;
        this.email = email.trim().toLowerCase();
        this.password = password;
        this.role = role;
        this.accountStatus = accountStatus;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public String getRole() { return role == null || role.isBlank() ? "ROLE_USER" : role; }
    public void setRole(String role) { this.role = role; }
    public boolean isAccountStatus() { return accountStatus == null || accountStatus; }
    public void setAccountStatus(boolean accountStatus) { this.accountStatus = accountStatus; }
    public void setPassword(String password) { this.password = password; }
    @Override public String getPassword() { return password; }
    @Override public String getUsername() { return email; }
    @Override public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority(getRole()));
    }
    @Override public boolean isAccountNonExpired() { return true; }
    @Override public boolean isAccountNonLocked() { return isAccountStatus(); }
    @Override public boolean isCredentialsNonExpired() { return true; }
    @Override public boolean isEnabled() { return isAccountStatus(); }
}