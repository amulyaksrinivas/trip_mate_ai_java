package com.tripmate.repository;

import com.tripmate.entity.AppUser;
import com.tripmate.entity.Trip;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TripRepository extends JpaRepository<Trip, Long> {
    @EntityGraph(attributePaths = "owner")
    List<Trip> findAllWithOwnerByOrderByCreatedAtDesc();
    List<Trip> findAllByOwnerOrderByCreatedAtDesc(AppUser owner);
    Optional<Trip> findByShareCode(String shareCode);
    Optional<Trip> findByIdAndOwner(Long id, AppUser owner);
}