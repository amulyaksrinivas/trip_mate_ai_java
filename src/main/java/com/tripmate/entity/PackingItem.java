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
@Table(name = "packing_items", indexes = @Index(name = "idx_packing_item_checklist", columnList = "checklist_id"))
public class PackingItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "checklist_id", nullable = false)
    private PackingChecklist checklist;

    @Column(nullable = false, length = 200)
    private String label;

    @Column(length = 60)
    private String category;

    @Column(nullable = false)
    private boolean packed = false;

    @Column(nullable = false)
    private boolean custom = false;

    protected PackingItem() {
    }

    public PackingItem(PackingChecklist checklist, String label, String category, boolean packed, boolean custom) {
        this.checklist = checklist;
        this.label = label;
        this.category = category;
        this.packed = packed;
        this.custom = custom;
    }

    public Long getId() { return id; }
    public PackingChecklist getChecklist() { return checklist; }
    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }
    public String getCategory() { return category; }
    public boolean isPacked() { return packed; }
    public void setPacked(boolean packed) { this.packed = packed; }
    public boolean isCustom() { return custom; }
}
