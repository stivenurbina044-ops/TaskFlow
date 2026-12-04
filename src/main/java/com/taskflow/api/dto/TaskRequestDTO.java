package com.taskflow.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Datos para crear o actualizar una tarea")
public record TaskRequestDTO(
        @NotBlank(message = "El título de la tarea no puede estar vacío")
        @Size(min = 3, max = 100, message = "El título de la tarea debe tener entre 3 y 100 caracteres")
        @Schema(description = "Título de la tarea", example = "Preparar informe",
                minLength = 3, maxLength = 100, requiredMode = Schema.RequiredMode.REQUIRED)
        String title,
        @Size(max = 500, message = "La descripción no puede superar los 500 caracteres")
        @Schema(description = "Descripción opcional de la tarea", example = "Revisar los avances del proyecto",
                maxLength = 500)
        String description) {
}
