package com.tripmate.repository;

import com.tripmate.entity.EmergencyContact;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmergencyContactRepository extends JpaRepository<EmergencyContact, Long> {
    List<EmergencyContact> findByDestinationIdOrderByCategoryAsc(Long destinationId);
    void deleteByDestinationId(Long destinationId);
}
