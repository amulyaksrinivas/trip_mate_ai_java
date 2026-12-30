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

@Entity
@Table(name = "itinerary_days", indexes = @Index(name = "idx_itinerary_day_trip", columnList = "trip_id"))
public class ItineraryDay {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "trip_id", nullable = false)
    private Trip trip;

    @Column(nullable = false)
    private int dayNumber;

    private LocalDate dayDate;

    @Column(length = 500)
    private String morning;

    @Column(length = 500)
    private String afternoon;

    @Column(length = 500)
    private String evening;

    @Column(length = 800)
    private String foodSuggestion;

    @Column(length = 800)
    private String travelTip;

    private double dailyCost;

    protected ItineraryDay() {
    }

    public ItineraryDay(Trip trip, int dayNumber, LocalDate dayDate, String morning, String afternoon,
            String evening, String foodSuggestion, String travelTip, double dailyCost) {
        this.trip = trip;
        this.dayNumber = dayNumber;
        this.dayDate = dayDate;
        this.morning = morning;
        this.afternoon = afternoon;
        this.evening = evening;
        this.foodSuggestion = foodSuggestion;
        this.travelTip = travelTip;
        this.dailyCost = dailyCost;
    }

    public Long getId() { return id; }
    public Trip getTrip() { return trip; }
    public int getDayNumber() { return dayNumber; }
    public LocalDate getDayDate() { return dayDate; }
    public String getMorning() { return morning; }
    public String getAfternoon() { return afternoon; }
    public String getEvening() { return evening; }
    public String getFoodSuggestion() { return foodSuggestion; }
    public String getTravelTip() { return travelTip; }
    public double getDailyCost() { return dailyCost; }
}
