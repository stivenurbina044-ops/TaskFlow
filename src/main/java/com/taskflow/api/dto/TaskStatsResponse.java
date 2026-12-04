package com.taskflow.api.dto;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class TaskStatsResponse {
    private final int total;
    private final int completed;
    private final int pending;
    private final String environment;
    private final LocalDateTime generatedAt;

    public TaskStatsResponse(int total, int completed, int pending, String environment) {
        this(total, completed, pending, environment, LocalDateTime.now());
    }

    public TaskStatsResponse(int total, int completed, int pending, String environment, LocalDateTime generatedAt) {
        this.total = total;
        this.completed = completed;
        this.pending = pending;
        this.environment = environment;
        this.generatedAt = generatedAt;
    }
}
