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
@Table(name = "points_of_interest", indexes = {
        @Index(name = "idx_poi_destination", columnList = "destination_id"),
        @Index(name = "idx_poi_category", columnList = "category")
})
public class PointOfInterest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "destination_id", nullable = false)
    private Destination destination;

    @Column(nullable = false, length = 160)
    private String name;

    @Column(nullable = false, length = 40)
    private String category;

    @Column(length = 300)
    private String address;

    private Double latitude;

    private Double longitude;

    @Column(length = 800)
    private String description;

    @Column(length = 40)
    private String phone;

    protected PointOfInterest() {
    }

    public PointOfInterest(Destination destination, String name, String category, String address,
            Double latitude, Double longitude, String description, String phone) {
        this.destination = destination;
        this.name = name;
        this.category = category;
        this.address = address;
        this.latitude = latitude;
        this.longitude = longitude;
        this.description = description;
        this.phone = phone;
    }

    public Long getId() { return id; }
    public Destination getDestination() { return destination; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public String getAddress() { return address; }
    public Double getLatitude() { return latitude; }
    public Double getLongitude() { return longitude; }
    public String getDescription() { return description; }
    public String getPhone() { return phone; }
}
