package com.tripmate.repository;

import com.tripmate.entity.ExpenseContribution;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExpenseContributionRepository extends JpaRepository<ExpenseContribution, Long> {
    List<ExpenseContribution> findByGroupTripIdOrderByPaidAtDesc(Long groupTripId);
}
