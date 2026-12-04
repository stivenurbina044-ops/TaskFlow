package com.taskflow.api.dto;

import com.taskflow.api.model.AccountRole;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Cuenta registrada")
public record RegisterResponseDTO(
        String username,
        @Schema(description = "Rol asignado a la cuenta", example = "USER") AccountRole role
) {
}
