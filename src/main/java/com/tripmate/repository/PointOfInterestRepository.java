package com.tripmate.repository;

import com.tripmate.entity.PointOfInterest;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PointOfInterestRepository extends JpaRepository<PointOfInterest, Long> {
    List<PointOfInterest> findByDestinationIdOrderByCategoryAscNameAsc(Long destinationId);
    List<PointOfInterest> findByDestinationIdAndCategoryIgnoreCaseOrderByNameAsc(Long destinationId, String category);
    void deleteByDestinationId(Long destinationId);
}
