package com.tripmate.repository;

import com.tripmate.entity.Transportation;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransportationRepository extends JpaRepository<Transportation, Long> {
    @EntityGraph(attributePaths = "destination")
    List<Transportation> findAllByOrderByModeAsc();

    @EntityGraph(attributePaths = "destination")
    List<Transportation> findByDestinationIdOrderByEstimatedCostAsc(Long destinationId);

    void deleteByDestinationId(Long destinationId);
}
