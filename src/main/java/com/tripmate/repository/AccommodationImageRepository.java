package com.tripmate.repository;

import com.tripmate.entity.AccommodationImage;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccommodationImageRepository extends JpaRepository<AccommodationImage, Long> {
    List<AccommodationImage> findByAccommodationIdOrderBySortOrderAsc(Long accommodationId);
    void deleteByAccommodationId(Long accommodationId);
}
