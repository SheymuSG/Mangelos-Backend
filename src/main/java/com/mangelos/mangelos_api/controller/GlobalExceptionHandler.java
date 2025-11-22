package com.mangelos.mangelos_api.controller;

import org.springframework.dao.DataIntegrityViolationException; 
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError; 
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler; 
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.HashMap;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        
        Map<String, String> errors = new HashMap<>();
        
        ex.getBindingResult().getFieldErrors().forEach(error -> {
            String fieldName = error.getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });
        
        
        logger.warn("Validation errors: " + errors); 
        return new ResponseEntity<>(errors, HttpStatus.BAD_REQUEST);
    }

    
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Object> handleDataIntegrityViolation(
            DataIntegrityViolationException ex, WebRequest request) {
        
        String mostSpecificCauseMessage = ex.getMostSpecificCause().getMessage();
        Map<String, String> error = new HashMap<>();
        
        
        if (mostSpecificCauseMessage.contains("Duplicate entry")) {
             if (mostSpecificCauseMessage.contains("'users.email'")) { 
                 error.put("email", "El email ya está registrado.");
             } else {
                 
                 error.put("databaseError", "Violación de restricción de unicidad.");
             }
             logger.warn("Data integrity violation: " + mostSpecificCauseMessage);
             return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST); 
        }

        
        logger.error("Unexpected data integrity violation", ex);
        error.put("databaseError", "Error de integridad de datos inesperado.");
        return new ResponseEntity<>(error, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> handleAllOtherExceptions(Exception ex, WebRequest request) {
        Map<String, String> error = new HashMap<>();
        error.put("error", "Ha ocurrido un error inesperado en el servidor.");
        logger.error("Unexpected server error", ex); 
        return new ResponseEntity<>(error, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}