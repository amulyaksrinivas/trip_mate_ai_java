package com.tripmate.service;

import com.tripmate.entity.AppUser;
import com.tripmate.entity.Notification;
import com.tripmate.repository.NotificationRepository;
import jakarta.transaction.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class NotificationService {
    private final NotificationRepository notifications;

    public NotificationService(NotificationRepository notifications) {
        this.notifications = notifications;
    }

    public List<Map<String, Object>> list(AppUser user) {
        return notifications.findAllByUserOrderByCreatedAtDesc(user).stream().map(this::summary).toList();
    }

    public long unreadCount(AppUser user) {
        return notifications.findByUserIdAndReadFalseOrderByCreatedAtDesc(user.getId()).size();
    }

    @Transactional
    public Map<String, Object> create(AppUser user, ReminderRequest request) {
        if (request.title() == null || request.title().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Reminder title is required.");
        }
        LocalDateTime remindAt = request.remindAt();
        if (remindAt == null && request.remindDate() != null) {
            remindAt = request.remindDate().atTime(9, 0);
        }
        Notification saved = notifications.save(new Notification(user, request.title().trim(),
                request.message() == null ? "" : request.message().trim(),
                request.type() == null ? "REMINDER" : request.type().trim().toUpperCase(),
                remindAt));
        return summary(saved);
    }

    @Transactional
    public Map<String, Object> setRead(AppUser user, long id, boolean read) {
        Notification notification = notifications.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Reminder not found."));
        if (!notification.getUser().getId().equals(user.getId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Reminder not found.");
        }
        notification.setRead(read);
        return summary(notifications.save(notification));
    }

    @Transactional
    public void delete(AppUser user, long id) {
        Notification notification = notifications.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Reminder not found."));
        if (!notification.getUser().getId().equals(user.getId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Reminder not found.");
        }
        notifications.delete(notification);
    }

    public Map<String, Object> summary(Notification notification) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("id", notification.getId());
        row.put("title", notification.getTitle());
        row.put("message", notification.getMessage());
        row.put("type", notification.getType());
        row.put("remindAt", notification.getRemindAt());
        row.put("read", notification.isRead());
        row.put("createdAt", notification.getCreatedAt());
        return row;
    }

    public record ReminderRequest(String title, String message, String type, LocalDateTime remindAt,
            LocalDate remindDate) { }
}
