package com.tripmate.repository;

import com.tripmate.entity.AppUser;
import com.tripmate.entity.RecentlyViewed;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RecentlyViewedRepository extends JpaRepository<RecentlyViewed, Long> {
    @EntityGraph(attributePaths = "destination")
    List<RecentlyViewed> findAllByUserOrderByViewedAtDesc(AppUser user);

    Optional<RecentlyViewed> findByUserAndDestinationId(AppUser user, Long destinationId);

    void deleteByUserId(Long userId);

    void deleteByDestinationId(Long destinationId);
}
