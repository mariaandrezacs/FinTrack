package com.fintrack.goal.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record GoalRequest(
        @NotBlank(message = "Nome é obrigatório")
        @Size(max = 120, message = "Nome deve ter no máximo 120 caracteres")
        String name,

        @NotNull(message = "Valor alvo é obrigatório")
        @DecimalMin(value = "0.01", message = "Valor alvo deve ser maior que zero")
        BigDecimal targetAmount,

        LocalDate deadline,

        @NotNull(message = "ID do usuário é obrigatório")
        Long userId
) {
}
