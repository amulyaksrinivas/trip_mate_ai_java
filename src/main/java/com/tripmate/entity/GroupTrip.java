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
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "group_trips", indexes = {
        @Index(name = "idx_group_trip_owner", columnList = "owner_id"),
        @Index(name = "idx_group_trip_share", columnList = "share_code")
})
public class GroupTrip {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private AppUser owner;

    @Column(nullable = false, length = 140)
    private String name;

    @Column(nullable = false, length = 120)
    private String destination;

    private LocalDate startDate;

    private LocalDate endDate;

    @Column(nullable = false)
    private double totalBudget;

    @Column(nullable = false, length = 40)
    private String shareCode;

    @Column(length = 1200)
    private String notes;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    protected GroupTrip() {
    }

    public GroupTrip(AppUser owner, String name, String destination, LocalDate startDate, LocalDate endDate,
            double totalBudget, String shareCode, String notes) {
        this.owner = owner;
        this.name = name;
        this.destination = destination;
        this.startDate = startDate;
        this.endDate = endDate;
        this.totalBudget = totalBudget;
        this.shareCode = shareCode;
        this.notes = notes;
    }

    public Long getId() { return id; }
    public AppUser getOwner() { return owner; }
    public String getName() { return name; }
    public String getDestination() { return destination; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
    public double getTotalBudget() { return totalBudget; }
    public String getShareCode() { return shareCode; }
    public String getNotes() { return notes; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public void update(String name, String destination, LocalDate startDate, LocalDate endDate,
            double totalBudget, String notes) {
        this.name = name;
        this.destination = destination;
        this.startDate = startDate;
        this.endDate = endDate;
        this.totalBudget = totalBudget;
        this.notes = notes;
    }
}
