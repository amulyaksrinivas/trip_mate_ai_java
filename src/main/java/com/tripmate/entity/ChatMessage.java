package com.tripmate.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "chat_history", indexes = @Index(name = "idx_chat_user", columnList = "user_id"))
public class ChatMessage {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private AppUser user;

    @Column(length = 80)
    private String sessionKey;

    @Column(nullable = false, length = 20)
    private String role;

    @Column(nullable = false, length = 4000)
    private String message;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    protected ChatMessage() {
    }

    public ChatMessage(AppUser user, String sessionKey, String role, String message) {
        this.user = user;
        this.sessionKey = sessionKey;
        this.role = role;
        this.message = message;
    }

    public Long getId() { return id; }
    public AppUser getUser() { return user; }
    public String getSessionKey() { return sessionKey; }
    public String getRole() { return role; }
    public String getMessage() { return message; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
