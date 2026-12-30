package com.tripmate.controller;

import com.tripmate.entity.AppUser;
import com.tripmate.service.AssistantService;
import com.tripmate.service.DashboardService;
import java.util.List;
import java.util.Map;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class DashboardController {
    private final DashboardService dashboard;
    private final AssistantService assistant;

    public DashboardController(DashboardService dashboard, AssistantService assistant) {
        this.dashboard = dashboard;
        this.assistant = assistant;
    }

    @GetMapping("/dashboard")
    public Map<String, Object> dashboard(Authentication authentication) {
        return dashboard.dashboard((AppUser) authentication.getPrincipal());
    }

    @GetMapping("/chat/history")
    public List<Map<String, Object>> chatHistory(Authentication authentication) {
        return assistant.history((AppUser) authentication.getPrincipal());
    }
}
