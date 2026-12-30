package com.tripmate.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "platform_settings")
public class PlatformSetting {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String settingKey;

    @Column(nullable = false, length = 2000)
    private String settingValue;

    @Column(length = 400)
    private String description;

    @Column(nullable = false)
    private LocalDateTime updatedAt = LocalDateTime.now();

    protected PlatformSetting() {
    }

    public PlatformSetting(String settingKey, String settingValue, String description) {
        this.settingKey = settingKey;
        this.settingValue = settingValue;
        this.description = description;
    }

    public Long getId() { return id; }
    public String getSettingKey() { return settingKey; }
    public String getSettingValue() { return settingValue; }
    public void setSettingValue(String settingValue) { this.settingValue = settingValue; this.updatedAt = LocalDateTime.now(); }
    public String getDescription() { return description; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
