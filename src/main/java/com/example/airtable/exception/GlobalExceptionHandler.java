package com.example.airtable.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ExternalIdAlreadyExistsException.class)
    public Mono<Map<String, Object>> handleExternalIdExists(ExternalIdAlreadyExistsException ex) {
        return Mono.just(
                Map.of(
                        "error", ex.getMessage(),
                        "status", HttpStatus.CONFLICT.value()
                )
        );
    }

    @ExceptionHandler(InvalidTaskDataException.class)
    public ResponseEntity<Map<String, Object>> handleInvalidData(InvalidTaskDataException ex) {
        Map<String, Object> body = new HashMap<>();
        body.put("error", "Invalid task data");
        body.put("message", ex.getMessage());
        body.put("timestamp", Instant.now().toString());

        return ResponseEntity.badRequest().body(body);
    }

}
