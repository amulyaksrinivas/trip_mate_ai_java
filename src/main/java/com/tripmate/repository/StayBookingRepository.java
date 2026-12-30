package com.tripmate.repository;

import com.tripmate.entity.AppUser;
import com.tripmate.entity.StayBooking;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StayBookingRepository extends JpaRepository<StayBooking, Long> {
    @EntityGraph(attributePaths = {"accommodation", "accommodation.destination", "roomType"})
    List<StayBooking> findAllByUserOrderByCreatedAtDesc(AppUser user);

    @EntityGraph(attributePaths = {"user", "accommodation", "accommodation.destination", "roomType"})
    List<StayBooking> findAllByOrderByCreatedAtDesc();

    @EntityGraph(attributePaths = {"accommodation", "accommodation.destination", "roomType"})
    Optional<StayBooking> findByIdAndUser(Long id, AppUser user);

    void deleteByAccommodationId(Long accommodationId);
    void deleteByRoomTypeId(Long roomTypeId);
    long countByStatus(String status);
}
