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
@Table(name = "transportation", indexes = @Index(name = "idx_transportation_destination", columnList = "destination_id"))
public class Transportation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "destination_id", nullable = false)
    private Destination destination;

    @Column(nullable = false, length = 30)
    private String mode;

    @Column(nullable = false, length = 120)
    private String fromLocation;

    @Column(nullable = false, length = 120)
    private String toLocation;

    @Column(nullable = false)
    private double estimatedCost;

    @Column(nullable = false)
    private int durationMinutes;

    @Column(nullable = false)
    private double distanceKm;

    @Column(length = 500)
    private String notes;

    protected Transportation() {
    }

    public Transportation(Destination destination, String mode, String fromLocation, String toLocation,
            double estimatedCost, int durationMinutes, double distanceKm, String notes) {
        this.destination = destination;
        this.mode = mode;
        this.fromLocation = fromLocation;
        this.toLocation = toLocation;
        this.estimatedCost = estimatedCost;
        this.durationMinutes = durationMinutes;
        this.distanceKm = distanceKm;
        this.notes = notes;
    }

    public Long getId() { return id; }
    public Destination getDestination() { return destination; }
    public String getMode() { return mode; }
    public String getFromLocation() { return fromLocation; }
    public String getToLocation() { return toLocation; }
    public double getEstimatedCost() { return estimatedCost; }
    public int getDurationMinutes() { return durationMinutes; }
    public double getDistanceKm() { return distanceKm; }
    public String getNotes() { return notes; }

    public void update(Destination destination, String mode, String fromLocation, String toLocation,
            double estimatedCost, int durationMinutes, double distanceKm, String notes) {
        this.destination = destination;
        this.mode = mode;
        this.fromLocation = fromLocation;
        this.toLocation = toLocation;
        this.estimatedCost = estimatedCost;
        this.durationMinutes = durationMinutes;
        this.distanceKm = distanceKm;
        this.notes = notes;
    }
}
