package com.taskflow.api.controller;

import java.time.LocalDateTime;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/health")
public class HealthCheckController {

    @GetMapping
    public Map<String, Object> checkHealth() {
        return Map.of(
                "status", "UP",
                "service", "TaskFlow API",
                "timestamp", LocalDateTime.now()
        );
    }
    @GetMapping("/Mensaje")
    public String verMensaje(){
        return "TaskFlow API está en funcionamiento.";
    }
}
