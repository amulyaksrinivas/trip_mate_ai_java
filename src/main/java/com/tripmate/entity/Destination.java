package com.tripmate.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "destinations")
public class Destination {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = false, length = 100)
    private String region;

    @Column(nullable = false, length = 80)
    private String country = "India";

    @Column(nullable = false, length = 40)
    private String category;

    @Column(nullable = false, length = 1200)
    private String description;

    @Column(nullable = false, length = 500)
    private String imageUrl;

    @Column(nullable = false, length = 100)
    private String bestTime;

    @Column(nullable = false)
    private int estimatedCost;

    @Column(nullable = false)
    private double rating;

    @Column(nullable = false)
    private boolean hiddenGem;

    @Column(nullable = false, length = 800)
    private String attractions;

    protected Destination() { }

    public Destination(String name, String region, String category, String description, String imageUrl,
            String bestTime, int estimatedCost, double rating, boolean hiddenGem, String attractions) {
        this.name = name;
        this.region = region;
        this.category = category;
        this.description = description;
        this.imageUrl = imageUrl;
        this.bestTime = bestTime;
        this.estimatedCost = estimatedCost;
        this.rating = rating;
        this.hiddenGem = hiddenGem;
        this.attractions = attractions;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getRegion() { return region; }
    public String getCountry() { return country; }
    public String getCategory() { return category; }
    public String getDescription() { return description; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public String getBestTime() { return bestTime; }
    public int getEstimatedCost() { return estimatedCost; }
    public double getRating() { return rating; }
    public boolean isHiddenGem() { return hiddenGem; }
    public String getAttractions() { return attractions; }

    public void update(String name, String region, String category, String description, String imageUrl,
            String bestTime, int estimatedCost, double rating, boolean hiddenGem, String attractions) {
        this.name = name;
        this.region = region;
        this.category = category;
        this.description = description;
        this.imageUrl = imageUrl;
        this.bestTime = bestTime;
        this.estimatedCost = estimatedCost;
        this.rating = rating;
        this.hiddenGem = hiddenGem;
        this.attractions = attractions;
    }
}