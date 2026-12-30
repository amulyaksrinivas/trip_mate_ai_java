package com.tripmate.repository;

import com.tripmate.entity.RoomType;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoomTypeRepository extends JpaRepository<RoomType, Long> {
    List<RoomType> findByAccommodationIdOrderByPricePerNightAsc(Long accommodationId);
    List<RoomType> findByAccommodationId(Long accommodationId);
    void deleteByAccommodationId(Long accommodationId);
}
