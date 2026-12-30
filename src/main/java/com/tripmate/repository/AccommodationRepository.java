package com.tripmate.repository;

import com.tripmate.entity.Accommodation;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccommodationRepository extends JpaRepository<Accommodation, Long> {
    @EntityGraph(attributePaths = "destination")
    List<Accommodation> findAllByOrderByCreatedAtDesc();

    @EntityGraph(attributePaths = "destination")
    List<Accommodation> findByStatusOrderByGuestRatingDesc(String status);

    @EntityGraph(attributePaths = "destination")
    List<Accommodation> findByDestinationIdAndStatusOrderByGuestRatingDesc(Long destinationId, String status);

    @EntityGraph(attributePaths = "destination")
    List<Accommodation> findByDestinationIdOrderByCreatedAtDesc(Long destinationId);

    long countByStatus(String status);
}
