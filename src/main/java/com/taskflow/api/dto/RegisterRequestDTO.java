package com.taskflow.api.dto;

import com.taskflow.api.model.AccountRole;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Datos para crear una cuenta")
public record RegisterRequestDTO(
        @NotBlank(message = "El nombre de usuario es obligatorio")
        @Size(max = 100)
        String username,

        @NotBlank(message = "La contraseña es obligatoria")
        @Size(min = 8, max = 72, message = "La contraseña debe tener entre 8 y 72 caracteres")
        @Schema(format = "password")
        String password,

        @Schema(description = "Rol de la cuenta", defaultValue = "USER", example = "USER")
        AccountRole role
) {
    public RegisterRequestDTO {
        if (role == null) {
            role = AccountRole.USER;
        }
    }
}
