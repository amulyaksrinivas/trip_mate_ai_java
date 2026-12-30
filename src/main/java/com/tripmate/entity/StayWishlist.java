package com.tripmate.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDateTime;

@Entity
@Table(name = "stay_wishlists", uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "accommodation_id"}),
        indexes = @Index(name = "idx_stay_wishlist_user", columnList = "user_id"))
public class StayWishlist {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private AppUser user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "accommodation_id", nullable = false)
    private Accommodation accommodation;

    private LocalDateTime savedAt = LocalDateTime.now();

    protected StayWishlist() { }

    public StayWishlist(AppUser user, Accommodation accommodation) {
        this.user = user;
        this.accommodation = accommodation;
    }

    public Long getId() { return id; }
    public AppUser getUser() { return user; }
    public Accommodation getAccommodation() { return accommodation; }
    public LocalDateTime getSavedAt() { return savedAt; }
}
