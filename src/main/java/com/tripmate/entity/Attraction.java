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

@Entity
@Table(name = "attractions")
public class Attraction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "destination_id", nullable = false)
    private Destination destination;

    @Column(nullable = false, length = 160)
    private String name;

    @Column(nullable = false, length = 1200)
    private String description;

    @Column(length = 500)
    private String imageUrl;

    @Column(nullable = false)
    private double entryFee;

    @Column(length = 160)
    private String location;

    @Column(nullable = false)
    private int estimatedMinutes;

    protected Attraction() { }

    public Attraction(Destination destination, String name, String description, String imageUrl,
            double entryFee, String location, int estimatedMinutes) {
        this.destination = destination;
        this.name = name;
        this.description = description;
        this.imageUrl = imageUrl;
        this.entryFee = entryFee;
        this.location = location;
        this.estimatedMinutes = estimatedMinutes;
    }

    public Long getId() { return id; }
    public Destination getDestination() { return destination; }
    public String getName() { return name; }
    public void update(Destination destination, String name, String description, String imageUrl,
            double entryFee, String location, int estimatedMinutes) {
        this.destination = destination;
        this.name = name;
        this.description = description;
        this.imageUrl = imageUrl;
        this.entryFee = entryFee;
        this.location = location;
        this.estimatedMinutes = estimatedMinutes;
    }
    public String getDescription() { return description; }
    public String getImageUrl() { return imageUrl; }
    public double getEntryFee() { return entryFee; }
    public String getLocation() { return location; }
    public int getEstimatedMinutes() { return estimatedMinutes; }
}
