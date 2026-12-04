package com.taskflow.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Datos para crear o actualizar una tarea")
public record TaskRequestDTO(
        @Schema(description = "Título de la tarea", example = "Preparar informe",
                minLength = 3, maxLength = 100, requiredMode = Schema.RequiredMode.REQUIRED)
        String title,
        @Schema(description = "Descripción opcional de la tarea", example = "Revisar los avances del proyecto",
                maxLength = 500)
        String description) {
}
