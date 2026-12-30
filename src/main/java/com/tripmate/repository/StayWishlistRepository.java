package com.tripmate.repository;

import com.tripmate.entity.AppUser;
import com.tripmate.entity.StayWishlist;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StayWishlistRepository extends JpaRepository<StayWishlist, Long> {
    @EntityGraph(attributePaths = "accommodation")
    List<StayWishlist> findAllByUserOrderBySavedAtDesc(AppUser user);

    Optional<StayWishlist> findByUserAndAccommodationId(AppUser user, Long accommodationId);

    void deleteByAccommodationId(Long accommodationId);
}
