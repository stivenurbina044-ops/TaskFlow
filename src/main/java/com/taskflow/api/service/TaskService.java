package com.taskflow.api.service;

import com.taskflow.api.model.Task;
import com.taskflow.api.dto.TaskRequestDTO;
import com.taskflow.api.dto.TaskResponseDTO;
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
    public Optional<TaskResponseDTO> getTaskById(Long id) {
        return taskRepository.findById(id).map(TaskResponseDTO::fromEntity);
    }

    @Transactional(readOnly = true)
    public List<TaskResponseDTO> getAllTasks(Boolean completed, String title) {
        return filterTasks(completed, title).stream().map(TaskResponseDTO::fromEntity).toList();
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
    public TaskResponseDTO createTask(TaskRequestDTO request) {
        return TaskResponseDTO.fromEntity(taskRepository.save(new Task(request.title(), request.description())));
    }

    @Transactional
    public Optional<TaskResponseDTO> updateTask(Long id, TaskRequestDTO request) {
        return taskRepository.findById(id).map(task -> {
            task.setTitle(request.title());
            task.setDescription(request.description());
            return TaskResponseDTO.fromEntity(task);
        });
    }

    @Transactional
    public boolean deleteTask(Long id) {
        return taskRepository.deleteByTaskId(id) > 0;
    }

    @Transactional
    public Optional<TaskResponseDTO> markAsCompleted(Long id) {
        return taskRepository.findById(id).map(task -> {
            task.setCompleted(true);
            return TaskResponseDTO.fromEntity(task);
        });
    }
}
