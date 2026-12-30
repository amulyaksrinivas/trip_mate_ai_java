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
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDate;

@Entity
@Table(name = "room_availability", uniqueConstraints = @UniqueConstraint(columnNames = {"room_type_id", "stay_date"}),
        indexes = @Index(name = "idx_room_availability_date", columnList = "stay_date"))
public class RoomAvailability {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "room_type_id", nullable = false)
    private RoomType roomType;

    @Column(name = "stay_date", nullable = false)
    private LocalDate stayDate;

    @Column(nullable = false)
    private int availableRooms;

    protected RoomAvailability() { }

    public RoomAvailability(RoomType roomType, LocalDate stayDate, int availableRooms) {
        this.roomType = roomType;
        this.stayDate = stayDate;
        this.availableRooms = availableRooms;
    }

    public Long getId() { return id; }
    public RoomType getRoomType() { return roomType; }
    public LocalDate getStayDate() { return stayDate; }
    public int getAvailableRooms() { return availableRooms; }
    public void setAvailableRooms(int availableRooms) { this.availableRooms = availableRooms; }
}
