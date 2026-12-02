package com.fintrack.budget.repository;

import com.fintrack.budget.entity.Budget;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface BudgetRepository extends JpaRepository<Budget, Long> {

    List<Budget> findByUserId(Long userId);

    List<Budget> findByUserIdAndReferenceMonth(Long userId, LocalDate referenceMonth);

    Optional<Budget> findByCategoryIdAndReferenceMonth(Long categoryId, LocalDate referenceMonth);
}
