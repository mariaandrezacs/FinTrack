package com.fintrack.budget.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record BudgetResponse(
        Long id,
        BigDecimal monthlyLimit,
        LocalDate referenceMonth,
        Long categoryId,
        String categoryName,
        Long userId
) {
}
