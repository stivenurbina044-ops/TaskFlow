package com.taskflow.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Datos para crear una categoría de tareas")
public record CategoryRequestDTO(
        @Schema(description = "Nombre único de la categoría", example = "Trabajo",
                minLength = 1, maxLength = 50, requiredMode = Schema.RequiredMode.REQUIRED)
        String name,
        @Schema(description = "Descripción opcional de la categoría", example = "Proyectos laborales", maxLength = 255)
        String description) {
}
