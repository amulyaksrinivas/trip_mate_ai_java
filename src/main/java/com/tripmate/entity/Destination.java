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

    @Column
    private Double latitude;

    @Column
    private Double longitude;

    @Column(length = 400)
    private String tags;

    @Column(nullable = false, columnDefinition = "integer default 3")
    private int idealDays = 3;

    @Column(nullable = false, columnDefinition = "integer default 50")
    private int popularity = 50;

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
    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }
    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }
    public String getTags() { return tags; }
    public void setTags(String tags) { this.tags = tags; }
    public int getIdealDays() { return idealDays; }
    public void setIdealDays(int idealDays) { this.idealDays = idealDays; }
    public int getPopularity() { return popularity; }
    public void setPopularity(int popularity) { this.popularity = popularity; }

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
