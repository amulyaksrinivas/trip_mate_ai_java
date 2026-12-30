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
@Table(name = "expense_contributions", indexes = {
        @Index(name = "idx_contribution_trip", columnList = "group_trip_id"),
        @Index(name = "idx_contribution_member", columnList = "member_id")
})
public class ExpenseContribution {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "group_trip_id", nullable = false)
    private GroupTrip groupTrip;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "member_id", nullable = false)
    private GroupMember member;

    @Column(nullable = false)
    private double amount;

    @Column(length = 300)
    private String note;

    @Column(nullable = false)
    private LocalDateTime paidAt = LocalDateTime.now();

    protected ExpenseContribution() {
    }

    public ExpenseContribution(GroupTrip groupTrip, GroupMember member, double amount, String note) {
        this.groupTrip = groupTrip;
        this.member = member;
        this.amount = amount;
        this.note = note;
    }

    public Long getId() { return id; }
    public GroupTrip getGroupTrip() { return groupTrip; }
    public GroupMember getMember() { return member; }
    public double getAmount() { return amount; }
    public String getNote() { return note; }
    public LocalDateTime getPaidAt() { return paidAt; }
}
