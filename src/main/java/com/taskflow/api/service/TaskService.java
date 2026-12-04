package com.taskflow.api.service;

import com.taskflow.api.model.Task;
import com.taskflow.api.repository.TaskRepository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TaskService {
    private static final Sort BY_ID = Sort.by("id");

    private final TaskRepository taskRepository;

    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    @Transactional(readOnly = true)
    public Optional<Task> getTaskById(Long id) {
        return taskRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public List<Task> getAllTasks(Boolean completed, String title) {
        return filterTasks(completed, title);
    }

    private List<Task> filterTasks(Boolean completed, String title) {
        if (title == null || title.isBlank()) {
            return completed == null ? taskRepository.findAll(BY_ID) : taskRepository.findByCompleted(completed, BY_ID);
        }

        String search = title.strip();
        return completed == null
                ? taskRepository.findByTitleContainingIgnoreCase(search, BY_ID)
                : taskRepository.findByCompletedAndTitleContainingIgnoreCase(completed, search, BY_ID);
    }

    @Transactional
    public Task createTask(String title, String description) {
        return taskRepository.save(new Task(title, description));
    }

    @Transactional
    public Optional<Task> updateTask(Long id, String title, String description) {
        return taskRepository.findById(id).map(task -> {
            task.setTitle(title);
            task.setDescription(description);
            return task;
        });
    }

    @Transactional
    public boolean deleteTask(Long id) {
        return taskRepository.deleteByTaskId(id) > 0;
    }

    @Transactional
    public Optional<Task> markAsCompleted(Long id) {
        return taskRepository.findById(id).map(task -> {
            task.setCompleted(true);
            return task;
        });
    }
}
