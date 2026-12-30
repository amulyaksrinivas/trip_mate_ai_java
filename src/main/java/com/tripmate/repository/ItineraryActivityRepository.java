package com.tripmate.repository;

import com.tripmate.entity.ItineraryActivity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ItineraryActivityRepository extends JpaRepository<ItineraryActivity, Long> {
    List<ItineraryActivity> findByDayIdOrderByIdAsc(Long dayId);
    void deleteByDayTripId(Long tripId);
}
