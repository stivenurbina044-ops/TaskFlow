package com.taskflow.api.service;

import com.taskflow.api.model.Task;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Service
public class TaskService {
    private final List<Task> tasks = new ArrayList<>();
    private final int maxTasks;
    private long nextId = 1;

    public TaskService(@Value("${taskflow.max-tasks}") int maxTasks) {
        this.maxTasks = maxTasks;
        createTask("Preparar TaskFlow", "Levantar el proyecto");
        createTask("Consultar estadísticas", "Revisar tareas pendientes");
    }

    public synchronized List<Task> getAllTasks(Boolean completed, String title) {
        String search = title == null ? "" : title.strip().toLowerCase(Locale.ROOT);
        return tasks.stream()
                .filter(task -> completed == null || task.isCompleted() == completed)
                .filter(task -> task.getTitle().toLowerCase(Locale.ROOT).contains(search))
                .toList();
    }

    public synchronized Task createTask(String title, String description) {
        if (tasks.size() >= maxTasks) {
            throw new IllegalStateException("Se ha alcanzado el límite de tareas.");
        }
        Task task = new Task(nextId++, title, description);
        tasks.add(task);
        return task;
    }

    public synchronized Optional<Task> markAsCompleted(Long id) {
        return tasks.stream().filter(task -> task.getId().equals(id)).findFirst().map(task -> {
            task.setCompleted(true);
            return task;
        });
    }
}
