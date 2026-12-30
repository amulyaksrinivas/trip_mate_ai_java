package com.tripmate.repository;

import com.tripmate.entity.AppUser;
import com.tripmate.entity.ChatMessage;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {
    List<ChatMessage> findAllByUserOrderByCreatedAtDesc(AppUser user);
    List<ChatMessage> findAllBySessionKeyOrderByCreatedAtAsc(String sessionKey);
    void deleteByUserId(Long userId);
}
