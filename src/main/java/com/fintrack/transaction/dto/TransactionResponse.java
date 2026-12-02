package com.fintrack.transaction.dto;

import com.fintrack.common.enums.TransactionType;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public record TransactionResponse(
        Long id,
        String description,
        BigDecimal amount,
        TransactionType type,
        LocalDate date,
        Long accountId,
        String accountName,
        Long categoryId,
        String categoryName,
        Instant createdAt
) {
}
