package com.tripmate.repository;

import com.tripmate.entity.AppUser;
import com.tripmate.entity.Review;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    @EntityGraph(attributePaths = {"user", "destination"})
    List<Review> findAllByOrderByCreatedAtDesc();
    List<Review> findAllByDestinationIdAndVisibleTrueOrderByCreatedAtDesc(Long destinationId);
    Optional<Review> findByUserAndDestinationId(AppUser user, Long destinationId);
    List<Review> findAllByAccommodationIdAndVisibleTrueOrderByCreatedAtDesc(Long accommodationId);
    Optional<Review> findByUserAndAccommodationId(AppUser user, Long accommodationId);
    void deleteByAccommodationId(Long accommodationId);
}
