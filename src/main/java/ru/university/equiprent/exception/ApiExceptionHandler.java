package ru.university.equiprent.exception;

import java.time.LocalDateTime;
import org.springframework.security.access.AccessDeniedException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.MethodArgumentNotValidException;
import jakarta.validation.ConstraintViolationException;
import org.springframework.web.context.request.WebRequest;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ErrorDetails> appExceptionHandler(ApiException e, WebRequest request) {
        log.warn("Application exception: {}", e.getMessage());
        ErrorDetails error = new ErrorDetails(
                LocalDateTime.now(),
                e.getStatus().value(),
                e.getStatus().getReasonPhrase(),
                e.getMessage(),
                request.getDescription(false)
        );
        return new ResponseEntity<>(error, e.getStatus());
    }
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorDetails> notFound(ResourceNotFoundException e, WebRequest request) {
        log.warn("Resource not found: {}", e.getMessage());
         
        ErrorDetails error = new ErrorDetails(LocalDateTime.now(), 404, "Not Found", e.getMessage(), request.getDescription(false));
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorDetails> badRequest(IllegalArgumentException e, WebRequest request) {
        log.warn("Invalid request: {}", e.getMessage());
        ErrorDetails error = new ErrorDetails(LocalDateTime.now(), 400, "Bad Request", e.getMessage(), request.getDescription(false));
        return ResponseEntity.badRequest().body(error);
    }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorDetails> validation(MethodArgumentNotValidException e, WebRequest request) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .findFirst().orElse("Ошибка проверки входных данных");
        log.warn("Validation error: {}", message);
        ErrorDetails error = new ErrorDetails(LocalDateTime.now(), 400, "Bad Request", message, request.getDescription(false));
        return ResponseEntity.badRequest().body(error);
    }
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorDetails> constraint(ConstraintViolationException e, WebRequest request) {
        log.warn("Constraint violation: {}", e.getMessage());
        ErrorDetails error = new ErrorDetails(LocalDateTime.now(), 400, "Bad Request", e.getMessage(), request.getDescription(false));
        return ResponseEntity.badRequest().body(error);
    }
    @ExceptionHandler(AccessDeniedException.class)
public ResponseEntity<ErrorDetails> accessDenied(
        AccessDeniedException e, WebRequest request) {
            log.warn("Access denied: {}", request.getDescription(false));

    ErrorDetails error = new ErrorDetails(
            LocalDateTime.now(),
            HttpStatus.FORBIDDEN.value(),
            HttpStatus.FORBIDDEN.getReasonPhrase(),
            "Недостаточно прав для выполнения операции",
            request.getDescription(false)
    );

    return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
}
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorDetails> globalExceptionHandler(Exception e, WebRequest request) {
        log.error("Unexpected application error", e);
        ErrorDetails error = new ErrorDetails(
                LocalDateTime.now(),
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase(),
                e.getMessage(),
                request.getDescription(false)
        );
        return new ResponseEntity<>(error, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
