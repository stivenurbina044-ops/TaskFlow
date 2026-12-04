package com.taskflow.api.service;

import com.taskflow.api.model.Task;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Service
public class TaskService {
    private final EntityManager entityManager;

    public TaskService(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Transactional(readOnly = true)
    public List<Task> getAllTasks(Boolean completed, String title) {
        String search = title == null ? "" : title.strip().toLowerCase(Locale.ROOT);
        return entityManager.createQuery("select task from Task task order by task.id", Task.class)
                .getResultList().stream()
                .filter(task -> completed == null || task.isCompleted() == completed)
                .filter(task -> task.getTitle().toLowerCase(Locale.ROOT).contains(search))
                .toList();
    }

    @Transactional
    public Task createTask(String title, String description) {
        Task task = new Task(title, description);
        entityManager.persist(task);
        return task;
    }

    @Transactional
    public Optional<Task> markAsCompleted(Long id) {
        return Optional.ofNullable(entityManager.find(Task.class, id)).map(task -> {
            task.setCompleted(true);
            return task;
        });
    }
}
