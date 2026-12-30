package com.tripmate.entity;

import jakarta.persistence.Column;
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
@Table(name = "reviews", uniqueConstraints = {
        @UniqueConstraint(name = "uq_review_user_destination", columnNames = {"user_id", "destination_id"}),
        @UniqueConstraint(name = "uq_review_user_accommodation", columnNames = {"user_id", "accommodation_id"})
})
public class Review {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private AppUser user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "destination_id")
    private Destination destination;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "accommodation_id")
    private Accommodation accommodation;

    @Column(nullable = false)
    private int rating;

    @Column(nullable = false, length = 1200)
    private String comment;

    @Column(nullable = false)
    private boolean visible = true;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    protected Review() { }

    public Review(AppUser user, Destination destination, int rating, String comment) {
        this.user = user;
        this.destination = destination;
        this.rating = rating;
        this.comment = comment;
    }

    public Review(AppUser user, Accommodation accommodation, int rating, String comment) {
        this.user = user;
        this.accommodation = accommodation;
        this.rating = rating;
        this.comment = comment;
    }

    public Long getId() { return id; }
    public AppUser getUser() { return user; }
    public Destination getDestination() { return destination; }
    public Accommodation getAccommodation() { return accommodation; }
    public int getRating() { return rating; }
    public String getComment() { return comment; }
    public boolean isVisible() { return visible; }
    public void setVisible(boolean visible) { this.visible = visible; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
