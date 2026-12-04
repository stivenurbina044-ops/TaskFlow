package com.taskflow.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Datos para crear una categoría de tareas")
public record CategoryRequestDTO(
        @NotBlank(message = "El nombre de la categoría no puede estar vacío")
        @Size(min = 1, max = 50, message = "El nombre de la categoría debe tener entre 1 y 50 caracteres")
        @Schema(description = "Nombre único de la categoría", example = "Trabajo",
                minLength = 1, maxLength = 50, requiredMode = Schema.RequiredMode.REQUIRED)
        String name,
        @Size(max = 255, message = "La descripción no puede superar los 255 caracteres")
        @Schema(description = "Descripción opcional de la categoría", example = "Proyectos laborales", maxLength = 255)
        String description) {
}
