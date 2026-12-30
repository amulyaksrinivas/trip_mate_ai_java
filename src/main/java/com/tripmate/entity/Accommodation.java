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
import java.time.LocalDateTime;

@Entity
@Table(name = "accommodations", indexes = {
        @Index(name = "idx_accommodation_destination", columnList = "destination_id"),
        @Index(name = "idx_accommodation_type", columnList = "type"),
        @Index(name = "idx_accommodation_status", columnList = "status")
})
public class Accommodation {
    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_APPROVED = "APPROVED";
    public static final String STATUS_REJECTED = "REJECTED";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "destination_id", nullable = false)
    private Destination destination;

    @Column(nullable = false, length = 160)
    private String name;

    @Column(nullable = false, length = 40)
    private String type;

    @Column(nullable = false, length = 2000)
    private String description;

    @Column(nullable = false, length = 400)
    private String address;

    @Column(length = 120)
    private String locality;

    private Double latitude;

    private Double longitude;

    @Column(nullable = false)
    private double pricePerNight;

    @Column(nullable = false)
    private double starRating;

    @Column(nullable = false)
    private double guestRating;

    @Column(nullable = false)
    private int reviewCount = 0;

    @Column(length = 1200)
    private String amenities;

    @Column(length = 20)
    private String checkInTime = "14:00";

    @Column(length = 20)
    private String checkOutTime = "11:00";

    @Column(length = 600)
    private String cancellationPolicy;

    @Column(length = 40)
    private String contactPhone;

    @Column(length = 160)
    private String contactEmail;

    @Column(nullable = false, length = 20)
    private String status = STATUS_PENDING;

    @Column(nullable = false)
    private boolean featured = false;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    protected Accommodation() { }

    public Accommodation(Destination destination, String name, String type, String description, String address,
            String locality, Double latitude, Double longitude, double pricePerNight, double starRating,
            double guestRating, String amenities, String checkInTime, String checkOutTime,
            String cancellationPolicy, String contactPhone, String contactEmail, String status, boolean featured) {
        this.destination = destination;
        this.name = name;
        this.type = type;
        this.description = description;
        this.address = address;
        this.locality = locality;
        this.latitude = latitude;
        this.longitude = longitude;
        this.pricePerNight = pricePerNight;
        this.starRating = starRating;
        this.guestRating = guestRating;
        this.amenities = amenities;
        this.checkInTime = checkInTime;
        this.checkOutTime = checkOutTime;
        this.cancellationPolicy = cancellationPolicy;
        this.contactPhone = contactPhone;
        this.contactEmail = contactEmail;
        this.status = status;
        this.featured = featured;
    }

    public Long getId() { return id; }
    public Destination getDestination() { return destination; }
    public String getName() { return name; }
    public String getType() { return type; }
    public String getDescription() { return description; }
    public String getAddress() { return address; }
    public String getLocality() { return locality; }
    public Double getLatitude() { return latitude; }
    public Double getLongitude() { return longitude; }
    public double getPricePerNight() { return pricePerNight; }
    public double getStarRating() { return starRating; }
    public double getGuestRating() { return guestRating; }
    public void setGuestRating(double guestRating) { this.guestRating = guestRating; }
    public void setStarRating(double starRating) { this.starRating = starRating; }
    public int getReviewCount() { return reviewCount; }
    public void setReviewCount(int reviewCount) { this.reviewCount = reviewCount; }
    public String getAmenities() { return amenities; }
    public String getCheckInTime() { return checkInTime; }
    public String getCheckOutTime() { return checkOutTime; }
    public String getCancellationPolicy() { return cancellationPolicy; }
    public String getContactPhone() { return contactPhone; }
    public String getContactEmail() { return contactEmail; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public boolean isFeatured() { return featured; }
    public void setFeatured(boolean featured) { this.featured = featured; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setPricePerNight(double pricePerNight) { this.pricePerNight = pricePerNight; }

    public void update(Destination destination, String name, String type, String description, String address,
            String locality, Double latitude, Double longitude, double pricePerNight, double starRating,
            double guestRating, String amenities, String checkInTime, String checkOutTime,
            String cancellationPolicy, String contactPhone, String contactEmail, boolean featured) {
        this.destination = destination;
        this.name = name;
        this.type = type;
        this.description = description;
        this.address = address;
        this.locality = locality;
        this.latitude = latitude;
        this.longitude = longitude;
        this.pricePerNight = pricePerNight;
        this.starRating = starRating;
        this.guestRating = guestRating;
        this.amenities = amenities;
        this.checkInTime = checkInTime;
        this.checkOutTime = checkOutTime;
        this.cancellationPolicy = cancellationPolicy;
        this.contactPhone = contactPhone;
        this.contactEmail = contactEmail;
        this.featured = featured;
    }
}
