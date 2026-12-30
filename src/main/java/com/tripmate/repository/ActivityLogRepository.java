package com.tripmate.repository;

import com.tripmate.entity.ActivityLog;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ActivityLogRepository extends JpaRepository<ActivityLog, Long> {
    List<ActivityLog> findAllByOrderByCreatedAtDesc();
    List<ActivityLog> findTop20ByOrderByCreatedAtDesc();
}
