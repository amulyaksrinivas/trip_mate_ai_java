package com.tripmate.repository;

import com.tripmate.entity.Destination;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DestinationRepository extends JpaRepository<Destination, Long> {
    List<Destination> findByNameContainingIgnoreCaseOrRegionContainingIgnoreCase(String name, String region);
    List<Destination> findByCategoryIgnoreCase(String category);
}