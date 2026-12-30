package com.tripmate.repository;

import com.tripmate.entity.AppUser;
import com.tripmate.entity.Expense;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {
    List<Expense> findAllByUserOrderByCreatedAtDesc(AppUser user);
    List<Expense> findByTripIdOrderByCreatedAtDesc(Long tripId);
    void deleteByTripId(Long tripId);
    void deleteByUserId(Long userId);
}
