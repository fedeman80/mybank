package com.mybank.acount.exceptions;

import com.mybank.acount.dto.ErrorResponseDTO;
import jakarta.validation.ConstraintViolationException;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.Map;
import org.jspecify.annotations.Nullable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

  @ExceptionHandler(RuntimeException.class)
  public ResponseEntity<ErrorResponseDTO> handleRunTimeException(
      RuntimeException ex, WebRequest request) {
    ErrorResponseDTO errorResponseDTO =
        new ErrorResponseDTO(
            request.getDescription(false),
            ex.getMessage(),
            HttpStatus.INTERNAL_SERVER_ERROR,
            LocalDateTime.now(ZoneId.of("UTC")));

    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponseDTO);
  }

  @ExceptionHandler(CustomerAlreadyExists.class)
  public ResponseEntity<ErrorResponseDTO> handleCustomerAlreadyExists(
      CustomerAlreadyExists ex, WebRequest request) {
    ErrorResponseDTO errorResponseDTO =
        new ErrorResponseDTO(
            request.getDescription(false),
            ex.getMessage(),
            HttpStatus.BAD_REQUEST,
            LocalDateTime.now(ZoneId.of("UTC")));

    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponseDTO);
  }

  @ExceptionHandler(ResourceNotFound.class)
  public ResponseEntity<ErrorResponseDTO> handleResourceNotFound(
      ResourceNotFound ex, WebRequest request) {
    ErrorResponseDTO errorResponseDTO =
        new ErrorResponseDTO(
            request.getDescription(false),
            ex.getMessage(),
            HttpStatus.NOT_FOUND,
            LocalDateTime.now(ZoneId.of("UTC")));

    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponseDTO);
  }

  @Override
  protected @Nullable ResponseEntity<Object> handleMethodArgumentNotValid(
      MethodArgumentNotValidException ex,
      HttpHeaders headers,
      HttpStatusCode status,
      WebRequest request) {
    Map<String, String> errors = new HashMap<>();
    ex.getBindingResult()
        .getAllErrors()
        .forEach(
            error -> {
              String fieldName = ((FieldError) error).getField();
              String errorMessage = error.getDefaultMessage();
              errors.put(fieldName, errorMessage);
            });
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errors);
  }

  @ExceptionHandler(ConstraintViolationException.class)
  public ResponseEntity<Map<String, String>> handleConstraintViolation(
      ConstraintViolationException ex) {
    Map<String, String> errors = new HashMap<>();
    ex.getConstraintViolations()
        .forEach(
            violation ->
                errors.put(violation.getPropertyPath().toString(), violation.getMessage()));
    return ResponseEntity.badRequest().body(errors);
  }
}
