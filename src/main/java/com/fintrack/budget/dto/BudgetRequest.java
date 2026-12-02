package com.fintrack.budget.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public record BudgetRequest(
        @NotNull(message = "Limite mensal é obrigatório")
        @DecimalMin(value = "0.0", message = "Limite mensal não pode ser negativo")
        BigDecimal monthlyLimit,

        @NotNull(message = "Mês de referência é obrigatório")
        LocalDate referenceMonth,

        @NotNull(message = "ID da categoria é obrigatório")
        Long categoryId,

        @NotNull(message = "ID do usuário é obrigatório")
        Long userId
) {
}
