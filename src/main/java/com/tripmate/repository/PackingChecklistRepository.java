package com.tripmate.repository;

import com.tripmate.entity.AppUser;
import com.tripmate.entity.PackingChecklist;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PackingChecklistRepository extends JpaRepository<PackingChecklist, Long> {
    List<PackingChecklist> findAllByUserOrderByCreatedAtDesc(AppUser user);
    void deleteByUserId(Long userId);
}
