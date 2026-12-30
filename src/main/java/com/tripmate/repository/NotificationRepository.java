package com.tripmate.repository;

import com.tripmate.entity.AppUser;
import com.tripmate.entity.Notification;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findAllByUserOrderByCreatedAtDesc(AppUser user);
    List<Notification> findByUserIdAndReadFalseOrderByCreatedAtDesc(Long userId);
    void deleteByUserId(Long userId);
}
