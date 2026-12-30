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
@Table(name = "packing_checklists", indexes = @Index(name = "idx_checklist_user", columnList = "user_id"))
public class PackingChecklist {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private AppUser user;

    @Column(nullable = false, length = 140)
    private String name;

    @Column(nullable = false, length = 40)
    private String checklistType = "PACKING";

    @Column(length = 80)
    private String destinationType = "general";

    @Column(length = 120)
    private String destinationName;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    protected PackingChecklist() {
    }

    public PackingChecklist(AppUser user, String name, String checklistType, String destinationType, String destinationName) {
        this.user = user;
        this.name = name;
        this.checklistType = checklistType;
        this.destinationType = destinationType;
        this.destinationName = destinationName;
    }

    public Long getId() { return id; }
    public AppUser getUser() { return user; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getChecklistType() { return checklistType; }
    public String getDestinationType() { return destinationType; }
    public String getDestinationName() { return destinationName; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
