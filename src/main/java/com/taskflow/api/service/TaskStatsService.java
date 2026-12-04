package com.taskflow.api.service;

import com.taskflow.api.dto.TaskStatsResponse;
import com.taskflow.api.model.Task;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class TaskStatsService {

    private final TaskService taskService;
    private final String environment;

    public TaskStatsService(
            TaskService taskService,
            @Value("${taskflow.environment:Desconocido}") String environment
    ) {
        this.taskService = taskService;
        this.environment = environment;
    }

    public TaskStatsResponse calculateStats() {
        List<Task> tasks = taskService.getAllTasks(null, null);
        int total = tasks.size();
        int completed = (int) tasks.stream().filter(Task::isCompleted).count();
        int pending = total - completed;

        return new TaskStatsResponse(total, completed, pending, this.environment);
    }
}
