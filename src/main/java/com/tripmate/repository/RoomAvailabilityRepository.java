package com.tripmate.repository;

import com.tripmate.entity.RoomAvailability;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoomAvailabilityRepository extends JpaRepository<RoomAvailability, Long> {
    List<RoomAvailability> findByRoomTypeIdAndStayDateBetween(Long roomTypeId, LocalDate from, LocalDate to);
    Optional<RoomAvailability> findByRoomTypeIdAndStayDate(Long roomTypeId, LocalDate stayDate);
    void deleteByRoomTypeId(Long roomTypeId);
}
