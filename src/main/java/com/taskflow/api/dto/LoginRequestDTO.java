package com.taskflow.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Credenciales para inicio de sesión")
public record LoginRequestDTO(
        @NotBlank(message = "El nombre de usuario es obligatorio")
        @Size(max = 100)
        @Schema(example = "admin")
        String username,

        @NotBlank(message = "La contraseña es obligatoria")
        @Size(max = 72)
        @Schema(format = "password")
        String password
) {
}
