package com.tripmate.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDateTime;

@Entity
@Table(name = "saved_destinations", uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "destination_id"}))
public class SavedDestination {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private AppUser user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "destination_id", nullable = false)
    private Destination destination;

    private LocalDateTime savedAt = LocalDateTime.now();

    protected SavedDestination() { }
    public SavedDestination(AppUser user, Destination destination) {
        this.user = user;
        this.destination = destination;
    }
    public Long getId() { return id; }
    public AppUser getUser() { return user; }
    public Destination getDestination() { return destination; }
    public LocalDateTime getSavedAt() { return savedAt; }
}