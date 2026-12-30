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
@Table(name = "expenses", indexes = {
        @Index(name = "idx_expense_trip", columnList = "trip_id"),
        @Index(name = "idx_expense_user", columnList = "user_id")
})
public class Expense {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "trip_id")
    private Trip trip;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private AppUser user;

    @Column(nullable = false, length = 40)
    private String category;

    @Column(length = 300)
    private String description;

    @Column(nullable = false)
    private double amount;

    @Column(nullable = false, length = 20)
    private String expenseType = "ESTIMATED";

    private LocalDate expenseDate;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    protected Expense() {
    }

    public Expense(Trip trip, AppUser user, String category, String description, double amount,
            String expenseType, LocalDate expenseDate) {
        this.trip = trip;
        this.user = user;
        this.category = category;
        this.description = description;
        this.amount = amount;
        this.expenseType = expenseType;
        this.expenseDate = expenseDate;
    }

    public Long getId() { return id; }
    public Trip getTrip() { return trip; }
    public AppUser getUser() { return user; }
    public String getCategory() { return category; }
    public String getDescription() { return description; }
    public double getAmount() { return amount; }
    public String getExpenseType() { return expenseType; }
    public LocalDate getExpenseDate() { return expenseDate; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public void update(String category, String description, double amount, String expenseType, LocalDate expenseDate) {
        this.category = category;
        this.description = description;
        this.amount = amount;
        this.expenseType = expenseType;
        this.expenseDate = expenseDate;
    }
}
