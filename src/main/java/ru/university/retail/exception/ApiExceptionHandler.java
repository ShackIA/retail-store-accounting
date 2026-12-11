package ru.university.retail.exception;

import java.time.Instant;
import java.util.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice
@Slf4j
public class ApiExceptionHandler {
  @ExceptionHandler(NotFoundException.class)
  ResponseEntity<?> notFound(NotFoundException e) {
    return ResponseEntity.status(404)
        .body(Map.of("timestamp", Instant.now(), "error", "Not found", "message", e.getMessage()));
  }

  @ExceptionHandler(IllegalArgumentException.class)
  ResponseEntity<?> bad(IllegalArgumentException e) {
    return ResponseEntity.badRequest()
        .body(
            Map.of("timestamp", Instant.now(), "error", "Bad request", "message", e.getMessage()));
  }

  @ExceptionHandler(AuthenticationException.class)
  ResponseEntity<?> unauthorized(AuthenticationException e) {
    return ResponseEntity.status(401)
        .body(
            Map.of(
                "timestamp",
                Instant.now(),
                "error",
                "Unauthorized",
                "message",
                "Invalid username or password"));
  }

  @ExceptionHandler(AccessDeniedException.class)
  ResponseEntity<?> forbidden(AccessDeniedException e) {
    return ResponseEntity.status(403)
        .body(
            Map.of(
                "timestamp",
                Instant.now(),
                "error",
                "Forbidden",
                "message",
                "Insufficient permissions"));
  }

  @ExceptionHandler(ResponseStatusException.class)
  ResponseEntity<?> status(ResponseStatusException e) {
    return ResponseEntity.status(e.getStatusCode())
        .body(
            Map.of(
                "timestamp",
                Instant.now(),
                "error",
                e.getReason() == null ? "Request failed" : e.getReason()));
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  ResponseEntity<?> invalid(MethodArgumentNotValidException e) {
    Map<String, String> errors = new LinkedHashMap<>();
    e.getBindingResult()
        .getFieldErrors()
        .forEach(x -> errors.put(x.getField(), x.getDefaultMessage()));
    return ResponseEntity.badRequest()
        .body(Map.of("timestamp", Instant.now(), "error", "Validation failed", "fields", errors));
  }

  @ExceptionHandler(Exception.class)
  ResponseEntity<?> other(Exception e) {
    log.error("Unhandled API error", e);
    return ResponseEntity.status(500)
        .body(
            Map.of(
                "timestamp",
                Instant.now(),
                "error",
                "Internal server error",
                "message",
                "Request could not be completed"));
  }
}
