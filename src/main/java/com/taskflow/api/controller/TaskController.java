package com.taskflow.api.controller;

import java.net.URI;
import java.util.List;

import com.taskflow.api.dto.TaskRequestDTO;
import com.taskflow.api.dto.TaskResponseDTO;
import com.taskflow.api.exception.ResourceNotFoundException;
import com.taskflow.api.service.TaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/v1/tasks")
public class TaskController {
    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @Operation(summary = "Listar y buscar tareas")
    @GetMapping
    public ResponseEntity<List<TaskResponseDTO>> getAllTasks(
            @Parameter(description = "Filtra por estado de finalización")
            @RequestParam(required = false) Boolean completed,
            @Parameter(description = "Texto a buscar en el título", example = "informe")
            @RequestParam(required = false) String search,
            @Parameter(description = "Texto a buscar en el título cuando search está vacío o ausente")
            @RequestParam(required = false) String title) {
        String filter = search == null || search.isBlank() ? title : search;
        return ResponseEntity.ok(taskService.getAllTasks(completed, filter));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TaskResponseDTO> getTaskById(@PathVariable Long id) {
        return taskService.getTaskById(id).map(ResponseEntity::ok)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró la tarea con ID " + id));
    }

    @Operation(summary = "Crear una tarea")
    @PostMapping
    public ResponseEntity<TaskResponseDTO> createTask(@Valid @RequestBody TaskRequestDTO request) {
        TaskResponseDTO created = taskService.createTask(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequestUri()
                .pathSegment("{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TaskResponseDTO> updateTask(@PathVariable Long id, @Valid @RequestBody TaskRequestDTO request) {
        return taskService.updateTask(id, request).map(ResponseEntity::ok)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró la tarea con ID " + id));
    }

    @PatchMapping("/{id}/complete")
    public ResponseEntity<TaskResponseDTO> markAsCompleted(@PathVariable Long id) {
        return taskService.markAsCompleted(id).map(ResponseEntity::ok)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró la tarea con ID " + id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable Long id) {
        if (!taskService.deleteTask(id)) {
            throw new ResourceNotFoundException("No se encontró la tarea con ID " + id);
        }
        return ResponseEntity.noContent().build();
    }
}
