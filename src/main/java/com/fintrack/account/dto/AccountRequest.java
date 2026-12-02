package com.fintrack.account.dto;

import com.fintrack.account.enums.AccountType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record AccountRequest(
        @NotBlank(message = "Nome é obrigatório")
        @Size(max = 120, message = "Nome deve ter no máximo 120 caracteres")
        String name,

        @NotNull(message = "Tipo é obrigatório")
        AccountType type,

        @NotNull(message = "Saldo inicial é obrigatório")
        @DecimalMin(value = "0.0", message = "Saldo inicial não pode ser negativo")
        BigDecimal initialBalance,

        @NotNull(message = "ID do usuário é obrigatório")
        Long userId
) {
}
