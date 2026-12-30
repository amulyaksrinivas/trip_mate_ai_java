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
@Table(name = "emergency_contacts", indexes = @Index(name = "idx_emergency_destination", columnList = "destination_id"))
public class EmergencyContact {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "destination_id", nullable = false)
    private Destination destination;

    @Column(nullable = false, length = 40)
    private String category;

    @Column(nullable = false, length = 160)
    private String name;

    @Column(length = 40)
    private String phone;

    @Column(length = 300)
    private String address;

    @Column(length = 300)
    private String notes;

    protected EmergencyContact() {
    }

    public EmergencyContact(Destination destination, String category, String name, String phone,
            String address, String notes) {
        this.destination = destination;
        this.category = category;
        this.name = name;
        this.phone = phone;
        this.address = address;
        this.notes = notes;
    }

    public Long getId() { return id; }
    public Destination getDestination() { return destination; }
    public String getCategory() { return category; }
    public String getName() { return name; }
    public String getPhone() { return phone; }
    public String getAddress() { return address; }
    public String getNotes() { return notes; }
}
