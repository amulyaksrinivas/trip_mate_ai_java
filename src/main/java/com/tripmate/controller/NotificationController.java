package com.tripmate.controller;

import com.tripmate.entity.AppUser;
import com.tripmate.service.NotificationService;
import java.util.List;
import java.util.Map;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    private final NotificationService notifications;

    public NotificationController(NotificationService notifications) {
        this.notifications = notifications;
    }

    @GetMapping
    public List<Map<String, Object>> list(Authentication authentication) {
        return notifications.list((AppUser) authentication.getPrincipal());
    }

    @GetMapping("/unread-count")
    public Map<String, Object> unreadCount(Authentication authentication) {
        return Map.of("unread", notifications.unreadCount((AppUser) authentication.getPrincipal()));
    }

    @PostMapping
    public Map<String, Object> create(@RequestBody NotificationService.ReminderRequest request,
            Authentication authentication) {
        return notifications.create((AppUser) authentication.getPrincipal(), request);
    }

    @PatchMapping("/{id}/read")
    public Map<String, Object> setRead(@PathVariable long id, @RequestBody Map<String, Boolean> body,
            Authentication authentication) {
        boolean read = body.get("read") == null || body.get("read");
        return notifications.setRead((AppUser) authentication.getPrincipal(), id, read);
    }

    @DeleteMapping("/{id}")
    public Map<String, String> delete(@PathVariable long id, Authentication authentication) {
        notifications.delete((AppUser) authentication.getPrincipal(), id);
        return Map.of("message", "Reminder deleted.");
    }
}

