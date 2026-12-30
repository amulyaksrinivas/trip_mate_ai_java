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
@Table(name = "group_members", indexes = {
        @Index(name = "idx_group_member_trip", columnList = "group_trip_id"),
        @Index(name = "idx_group_member_user", columnList = "user_id")
})
public class GroupMember {
    public static final String ROLE_OWNER = "OWNER";
    public static final String ROLE_MEMBER = "MEMBER";
    public static final String STATUS_INVITED = "INVITED";
    public static final String STATUS_ACTIVE = "ACTIVE";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "group_trip_id", nullable = false)
    private GroupTrip groupTrip;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private AppUser user;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(length = 160)
    private String email;

    @Column(nullable = false, length = 20)
    private String role = ROLE_MEMBER;

    @Column(nullable = false, length = 20)
    private String status = STATUS_INVITED;

    @Column(nullable = false)
    private LocalDateTime joinedAt = LocalDateTime.now();

    protected GroupMember() {
    }

    public GroupMember(GroupTrip groupTrip, AppUser user, String name, String email, String role, String status) {
        this.groupTrip = groupTrip;
        this.user = user;
        this.name = name;
        this.email = email;
        this.role = role;
        this.status = status;
    }

    public Long getId() { return id; }
    public GroupTrip getGroupTrip() { return groupTrip; }
    public AppUser getUser() { return user; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getRole() { return role; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getJoinedAt() { return joinedAt; }
}
