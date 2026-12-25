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
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "trips")
public class Trip {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private AppUser owner;

    @Column(nullable = false, length = 120)
    private String destination;

    @Column(nullable = false)
    private int durationDays;

    @Column(nullable = false)
    private int travelers;

    @Column(nullable = false)
    private double budget;

    @Column(nullable = false)
    private double estimatedCost;

    private LocalDate startDate;

    @Column(nullable = false, length = 40)
    private String shareCode;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String itineraryJson;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    protected Trip() { }

    public Trip(AppUser owner, String destination, int durationDays, int travelers, double budget,
            double estimatedCost, LocalDate startDate, String shareCode, String itineraryJson) {
        this.owner = owner;
        this.destination = destination;
        this.durationDays = durationDays;
        this.travelers = travelers;
        this.budget = budget;
        this.estimatedCost = estimatedCost;
        this.startDate = startDate;
        this.shareCode = shareCode;
        this.itineraryJson = itineraryJson;
    }

    public Long getId() { return id; }
    public AppUser getOwner() { return owner; }
    public String getDestination() { return destination; }
    public int getDurationDays() { return durationDays; }
    public int getTravelers() { return travelers; }
    public double getBudget() { return budget; }
    public double getEstimatedCost() { return estimatedCost; }
    public LocalDate getStartDate() { return startDate; }
    public String getShareCode() { return shareCode; }
    public String getItineraryJson() { return itineraryJson; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void update(String destination, int durationDays, int travelers, double budget,
            double estimatedCost, LocalDate startDate, String itineraryJson) {
        this.destination = destination;
        this.durationDays = durationDays;
        this.travelers = travelers;
        this.budget = budget;
        this.estimatedCost = estimatedCost;
        this.startDate = startDate;
        this.itineraryJson = itineraryJson;
    }
}