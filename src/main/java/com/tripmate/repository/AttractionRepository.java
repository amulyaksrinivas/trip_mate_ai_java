package com.tripmate.repository;

import com.tripmate.entity.Attraction;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AttractionRepository extends JpaRepository<Attraction, Long> {
    @EntityGraph(attributePaths = "destination")
    List<Attraction> findAllByOrderByNameAsc();
    List<Attraction> findAllByDestinationIdOrderByNameAsc(Long destinationId);
}
