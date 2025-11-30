package com.travel.backend.config;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Global Exception Handler to centralize error handling, ensuring consistent
 * and clean responses for validation errors across all REST controllers.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Handles Jakarta/Spring validation errors (@Valid, @NotBlank, etc.).
     * Catches MethodArgumentNotValidException and returns a 400 Bad Request
     * with detailed field errors.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<List<Map<String, String>>> handleValidationExceptions(
            MethodArgumentNotValidException ex) {

        // Collect all field errors into a list of simplified objects
        List<Map<String, String>> errors = ex.getBindingResult().getAllErrors().stream()
                .map(error -> {
                    Map<String, String> errorMap = new HashMap<>();
                    // Get the field name for mapping on the frontend
                    String fieldName = (error instanceof FieldError) ? ((FieldError) error).getField() : error.getObjectName();

                    // Get the default error message defined in the DTO
                    String errorMessage = error.getDefaultMessage();

                    errorMap.put("field", fieldName);
                    errorMap.put("defaultMessage", errorMessage);
                    return errorMap;
                })
                .collect(Collectors.toList());

        // Return a 400 Bad Request response with the structured list of errors
        return new ResponseEntity<>(errors, HttpStatus.BAD_REQUEST);
    }
}