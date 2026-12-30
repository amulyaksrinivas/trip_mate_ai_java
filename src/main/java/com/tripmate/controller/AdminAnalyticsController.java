package com.tripmate.controller;

import com.tripmate.entity.PlatformSetting;
import com.tripmate.service.AdminAnalyticsService;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class AdminAnalyticsController {
    private final AdminAnalyticsService analytics;

    public AdminAnalyticsController(AdminAnalyticsService analytics) {
        this.analytics = analytics;
    }

    @GetMapping("/analytics/overview")
    public Map<String, Object> overview() {
        return analytics.overview();
    }

    @GetMapping("/analytics/reports")
    public Map<String, Object> reports() {
        return analytics.reports();
    }

    @GetMapping("/activities")
    public List<Map<String, Object>> activities() {
        return analytics.activities();
    }

    @GetMapping("/settings")
    public List<PlatformSetting> settings() {
        return analytics.listSettings();
    }

    @PutMapping("/settings/{key}")
    public PlatformSetting updateSetting(@PathVariable String key, @RequestBody Map<String, String> body) {
        return analytics.updateSetting(key, body.get("value"));
    }
}
