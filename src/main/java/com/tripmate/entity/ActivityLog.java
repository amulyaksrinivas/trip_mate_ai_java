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
@Table(name = "activity_logs", indexes = @Index(name = "idx_activity_created", columnList = "created_at"))
public class ActivityLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private AppUser user;

    @Column(length = 120)
    private String actorName;

    @Column(nullable = false, length = 80)
    private String action;

    @Column(length = 600)
    private String detail;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    protected ActivityLog() {
    }

    public ActivityLog(AppUser user, String actorName, String action, String detail) {
        this.user = user;
        this.actorName = actorName;
        this.action = action;
        this.detail = detail;
    }

    public Long getId() { return id; }
    public AppUser getUser() { return user; }
    public String getActorName() { return actorName; }
    public String getAction() { return action; }
    public String getDetail() { return detail; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
