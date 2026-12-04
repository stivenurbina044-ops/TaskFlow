package com.taskflow.api.exception;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

import com.taskflow.api.dto.ErrorResponseDTO;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {
    private static final Logger LOGGER = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    private static final String INTERNAL_ERROR_MESSAGE = "Ocurrió un error inesperado en el sistema.";

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErrorResponseDTO> handleBadCredentials(
            BadCredentialsException exception, HttpServletRequest request) {
        return response(HttpStatus.UNAUTHORIZED, "No autorizado", "Usuario o contraseña incorrectos.", request);
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponseDTO> handleResourceNotFound(
            ResourceNotFoundException exception, HttpServletRequest request) {
        return response(HttpStatus.NOT_FOUND, "Recurso no encontrado", exception.getMessage(), request);
    }

    @ExceptionHandler({DuplicateResourceException.class, TaskLimitReachedException.class})
    public ResponseEntity<ErrorResponseDTO> handleConflict(RuntimeException exception, HttpServletRequest request) {
        return response(HttpStatus.CONFLICT, "Conflicto", exception.getMessage(), request);
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException exception,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        Map<String, String> errors = new LinkedHashMap<>();
        for (FieldError fieldError : exception.getBindingResult().getFieldErrors()) {
            errors.merge(fieldError.getField(), fieldError.getDefaultMessage(),
                    (first, second) -> first + ". " + second);
        }

        ErrorResponseDTO body = new ErrorResponseDTO(status.value(), "Error de validación",
                "Uno o más campos contienen valores inválidos.", path(request), LocalDateTime.now(), errors);
        return super.handleExceptionInternal(exception, body, headers, status, request);
    }

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception exception, Object body,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        HttpStatus knownStatus = HttpStatus.resolve(status.value());
        String error = knownStatus == null ? "Error HTTP" : knownStatus.getReasonPhrase();
        String message = switch (status.value()) {
            case 400 -> "La solicitud contiene datos inválidos.";
            case 404 -> "No se encontró el recurso solicitado.";
            default -> status.is5xxServerError() ? INTERNAL_ERROR_MESSAGE : error;
        };
        if (status.is5xxServerError()) {
            LOGGER.error("Error al procesar {}", path(request), exception);
        }

        ErrorResponseDTO errorBody = new ErrorResponseDTO(status.value(), error, message, path(request));
        return super.handleExceptionInternal(exception, errorBody, headers, status, request);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponseDTO> handleUnexpectedException(Exception exception, HttpServletRequest request) {
        LOGGER.error("Error al procesar {}", request.getRequestURI(), exception);
        return response(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno del servidor", INTERNAL_ERROR_MESSAGE, request);
    }

    private ResponseEntity<ErrorResponseDTO> response(HttpStatus status, String error, String message,
            HttpServletRequest request) {
        return ResponseEntity.status(status)
                .body(new ErrorResponseDTO(status.value(), error, message, request.getRequestURI()));
    }

    private String path(WebRequest request) {
        return ((ServletWebRequest) request).getRequest().getRequestURI();
    }
}
