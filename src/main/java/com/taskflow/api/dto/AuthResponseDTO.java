package com.taskflow.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Respuesta de autenticación con token JWT")
public record AuthResponseDTO(
        @Schema(description = "Token JWT firmado digitalmente") String token,
        @Schema(description = "Esquema de autorización", example = "Bearer") String tokenType
) {
    public AuthResponseDTO(String token) {
        this(token, "Bearer");
    }
}
