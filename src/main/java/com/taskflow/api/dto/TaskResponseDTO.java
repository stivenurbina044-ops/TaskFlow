package com.taskflow.api.dto;

import java.time.LocalDateTime;
import com.taskflow.api.model.Task;

public record TaskResponseDTO(Long id, String title, String description, boolean completed, LocalDateTime createdAt) {
    public static TaskResponseDTO fromEntity(Task task) {
        return new TaskResponseDTO(task.getId(), task.getTitle(), task.getDescription(),
                task.isCompleted(), task.getCreatedAt());
    }
}
