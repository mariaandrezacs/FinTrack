package com.fintrack.category.dto;

import com.fintrack.common.enums.TransactionType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CategoryRequest(
        @NotBlank(message = "Nome é obrigatório")
        @Size(max = 120, message = "Nome deve ter no máximo 120 caracteres")
        String name,

        @NotNull(message = "Tipo é obrigatório")
        TransactionType type,

        @NotNull(message = "ID do usuário é obrigatório")
        Long userId
) {
}
