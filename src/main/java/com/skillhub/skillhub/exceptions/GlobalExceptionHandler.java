package com.skillhub.skillhub.exception;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.crossstore.ChangeSetPersister;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler(ChangeSetPersister.NotFoundException.class)
  public ResponseEntity<?> handleNotFound(ChangeSetPersister.NotFoundException ex) {
    return error(HttpStatus.NOT_FOUND, ex.getMessage());
  }

  @ExceptionHandler(DataIntegrityViolationException.class)
  public ResponseEntity<?> handleConflict(DataIntegrityViolationException ex) {
    return error(HttpStatus.CONFLICT, "Data integrity violation");
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<?> handleValidation(MethodArgumentNotValidException ex) {
    Map<String, String> errors = new HashMap<>();
    for (FieldError f : ex.getBindingResult().getFieldErrors()) {
      errors.put(f.getField(), f.getDefaultMessage());
    }
    Map<String, Object> body = Map.of(
            "timestamp", Instant.now(),
            "status", HttpStatus.BAD_REQUEST.value(),
            "error", "Validation Failed",
            "details", errors
    );
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<?> handleAny(Exception ex) {
    return error(HttpStatus.INTERNAL_SERVER_ERROR, "Internal error");
  }

  private ResponseEntity<?> error(HttpStatus status, String message) {
    Map<String,Object> body = Map.of(
            "timestamp", Instant.now(),
            "status", status.value(),
            "error", status.getReasonPhrase(),
            "message", message
    );
    return ResponseEntity.status(status).body(body);
  }
}

