package com.taskflow.api.service;

import com.taskflow.api.dto.TaskRequestDTO;
import com.taskflow.api.dto.TaskResponseDTO;
import com.taskflow.api.exception.TaskLimitReachedException;
import com.taskflow.api.model.Task;
import com.taskflow.api.repository.TaskRepository;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

@Service
public class TaskService {
    private static final Sort BY_ID = Sort.by("id");

    private final TransactionTemplate transactions;
    private final TaskRepository taskRepository;
    private final int maxTasks;

    public TaskService(TaskRepository taskRepository, TransactionTemplate transactions,
                       @Value("${taskflow.max-tasks}") int maxTasks) {
        this.transactions = transactions;
        this.taskRepository = taskRepository;
        this.maxTasks = maxTasks;
    }

    @Transactional(readOnly = true)
    public Optional<TaskResponseDTO> getTaskById(Long id) {
        return taskRepository.findById(id).map(TaskResponseDTO::fromEntity);
    }

    @Transactional(readOnly = true)
    public List<TaskResponseDTO> getAllTasks(Boolean completed, String title) {
        return filterTasks(completed, title).stream()
                .map(TaskResponseDTO::fromEntity)
                .toList();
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

    public synchronized TaskResponseDTO createTask(TaskRequestDTO request) {
        // Commit before releasing the lock so the next request sees the updated count.
        return transactions.execute(status -> {
            if (taskRepository.count() >= maxTasks) {
                throw new TaskLimitReachedException("Se ha alcanzado el límite de tareas en el sistema.");
            }

            Task task = new Task(request.title().strip(), request.description());
            return TaskResponseDTO.fromEntity(taskRepository.save(task));
        });
    }

    @Transactional
    public Optional<TaskResponseDTO> updateTask(Long id, TaskRequestDTO request) {
        return taskRepository.findById(id).map(task -> {
            task.setTitle(request.title().strip());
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
