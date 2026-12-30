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
@Table(name = "room_types", indexes = {
        @Index(name = "idx_room_type_accommodation", columnList = "accommodation_id")
})
public class RoomType {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "accommodation_id", nullable = false)
    private Accommodation accommodation;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = false)
    private int maxOccupancy;

    @Column(nullable = false)
    private int totalRooms;

    @Column(nullable = false)
    private int availableRooms;

    @Column(nullable = false)
    private double pricePerNight;

    @Column(length = 1200)
    private String facilities;

    @Column(length = 60)
    private String bedType;

    private Integer sizeSqm;

    protected RoomType() { }

    public RoomType(Accommodation accommodation, String name, int maxOccupancy, int totalRooms, int availableRooms,
            double pricePerNight, String facilities, String bedType, Integer sizeSqm) {
        this.accommodation = accommodation;
        this.name = name;
        this.maxOccupancy = maxOccupancy;
        this.totalRooms = totalRooms;
        this.availableRooms = availableRooms;
        this.pricePerNight = pricePerNight;
        this.facilities = facilities;
        this.bedType = bedType;
        this.sizeSqm = sizeSqm;
    }

    public Long getId() { return id; }
    public Accommodation getAccommodation() { return accommodation; }
    public String getName() { return name; }
    public int getMaxOccupancy() { return maxOccupancy; }
    public int getTotalRooms() { return totalRooms; }
    public int getAvailableRooms() { return availableRooms; }
    public void setAvailableRooms(int availableRooms) { this.availableRooms = availableRooms; }
    public double getPricePerNight() { return pricePerNight; }
    public void setPricePerNight(double pricePerNight) { this.pricePerNight = pricePerNight; }
    public String getFacilities() { return facilities; }
    public String getBedType() { return bedType; }
    public Integer getSizeSqm() { return sizeSqm; }

    public void update(String name, int maxOccupancy, int totalRooms, int availableRooms, double pricePerNight,
            String facilities, String bedType, Integer sizeSqm) {
        this.name = name;
        this.maxOccupancy = maxOccupancy;
        this.totalRooms = totalRooms;
        this.availableRooms = availableRooms;
        this.pricePerNight = pricePerNight;
        this.facilities = facilities;
        this.bedType = bedType;
        this.sizeSqm = sizeSqm;
    }
}
