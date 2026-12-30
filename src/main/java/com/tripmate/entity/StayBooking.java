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
import java.time.LocalDateTime;

@Entity
@Table(name = "stay_bookings", indexes = {
        @Index(name = "idx_stay_booking_user", columnList = "user_id"),
        @Index(name = "idx_stay_booking_accommodation", columnList = "accommodation_id"),
        @Index(name = "idx_stay_booking_code", columnList = "booking_code", unique = true)
})
public class StayBooking {
    public static final String STATUS_CONFIRMED = "CONFIRMED";
    public static final String STATUS_CANCELLED = "CANCELLED";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private AppUser user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "accommodation_id", nullable = false)
    private Accommodation accommodation;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "room_type_id", nullable = false)
    private RoomType roomType;

    @Column(name = "booking_code", nullable = false, length = 32, unique = true)
    private String bookingCode;

    @Column(nullable = false)
    private LocalDate checkIn;

    @Column(nullable = false)
    private LocalDate checkOut;

    @Column(nullable = false)
    private int nights;

    @Column(nullable = false)
    private int guests;

    @Column(nullable = false)
    private int roomsCount;

    @Column(nullable = false)
    private double pricePerNight;

    @Column(nullable = false)
    private double totalPrice;

    @Column(nullable = false, length = 120)
    private String guestName;

    @Column(length = 40)
    private String guestPhone;

    @Column(length = 600)
    private String specialRequests;

    @Column(nullable = false, length = 20)
    private String status = STATUS_CONFIRMED;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    protected StayBooking() { }

    public StayBooking(AppUser user, Accommodation accommodation, RoomType roomType, String bookingCode,
            LocalDate checkIn, LocalDate checkOut, int nights, int guests, int roomsCount, double pricePerNight,
            double totalPrice, String guestName, String guestPhone, String specialRequests) {
        this.user = user;
        this.accommodation = accommodation;
        this.roomType = roomType;
        this.bookingCode = bookingCode;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.nights = nights;
        this.guests = guests;
        this.roomsCount = roomsCount;
        this.pricePerNight = pricePerNight;
        this.totalPrice = totalPrice;
        this.guestName = guestName;
        this.guestPhone = guestPhone;
        this.specialRequests = specialRequests;
        this.status = STATUS_CONFIRMED;
    }

    public Long getId() { return id; }
    public AppUser getUser() { return user; }
    public Accommodation getAccommodation() { return accommodation; }
    public RoomType getRoomType() { return roomType; }
    public String getBookingCode() { return bookingCode; }
    public LocalDate getCheckIn() { return checkIn; }
    public LocalDate getCheckOut() { return checkOut; }
    public int getNights() { return nights; }
    public int getGuests() { return guests; }
    public int getRoomsCount() { return roomsCount; }
    public double getPricePerNight() { return pricePerNight; }
    public double getTotalPrice() { return totalPrice; }
    public String getGuestName() { return guestName; }
    public String getGuestPhone() { return guestPhone; }
    public String getSpecialRequests() { return specialRequests; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
