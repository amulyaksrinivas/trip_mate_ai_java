package com.tripmate.repository;

import com.tripmate.entity.AppUser;
import com.tripmate.entity.SavedDestination;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SavedDestinationRepository extends JpaRepository<SavedDestination, Long> {
    @EntityGraph(attributePaths = "destination")
    List<SavedDestination> findAllByUserOrderBySavedAtDesc(AppUser user);

    @EntityGraph(attributePaths = "destination")
    Optional<SavedDestination> findByUserAndDestinationId(AppUser user, Long destinationId);
}