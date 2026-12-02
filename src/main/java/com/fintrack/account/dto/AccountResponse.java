package com.fintrack.account.dto;

import com.fintrack.account.enums.AccountType;

import java.math.BigDecimal;
import java.time.Instant;

public record AccountResponse(
        Long id,
        String name,
        AccountType type,
        BigDecimal initialBalance,
        BigDecimal currentBalance,
        Long userId,
        Instant createdAt
) {
}
