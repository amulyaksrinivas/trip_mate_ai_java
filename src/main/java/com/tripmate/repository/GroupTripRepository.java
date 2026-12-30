package com.tripmate.repository;

import com.tripmate.entity.AppUser;
import com.tripmate.entity.GroupTrip;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GroupTripRepository extends JpaRepository<GroupTrip, Long> {
    List<GroupTrip> findAllByOwnerOrderByCreatedAtDesc(AppUser owner);
    Optional<GroupTrip> findByShareCode(String shareCode);
}
