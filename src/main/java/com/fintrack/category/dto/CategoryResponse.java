package com.fintrack.category.dto;

import com.fintrack.common.enums.TransactionType;

public record CategoryResponse(
        Long id,
        String name,
        TransactionType type,
        Long userId
) {
}
