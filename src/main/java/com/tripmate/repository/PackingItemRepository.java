package com.tripmate.repository;

import com.tripmate.entity.PackingItem;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PackingItemRepository extends JpaRepository<PackingItem, Long> {
    List<PackingItem> findByChecklistIdOrderByIdAsc(Long checklistId);
    void deleteByChecklistId(Long checklistId);
}
