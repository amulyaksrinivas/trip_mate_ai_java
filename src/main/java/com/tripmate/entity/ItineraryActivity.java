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

@Entity
@Table(name = "itinerary_activities", indexes = @Index(name = "idx_itinerary_activity_day", columnList = "itinerary_day_id"))
public class ItineraryActivity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "itinerary_day_id", nullable = false)
    private ItineraryDay day;

    @Column(nullable = false, length = 20)
    private String slot;

    @Column(nullable = false, length = 240)
    private String title;

    @Column(length = 600)
    private String description;

    @Column(nullable = false)
    private double estimatedCost;

    protected ItineraryActivity() {
    }

    public ItineraryActivity(ItineraryDay day, String slot, String title, String description, double estimatedCost) {
        this.day = day;
        this.slot = slot;
        this.title = title;
        this.description = description;
        this.estimatedCost = estimatedCost;
    }

    public Long getId() { return id; }
    public ItineraryDay getDay() { return day; }
    public String getSlot() { return slot; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public double getEstimatedCost() { return estimatedCost; }
}
