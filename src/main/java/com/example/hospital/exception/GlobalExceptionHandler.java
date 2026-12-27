package com.example.hospital.exception;

import com.example.hospital.dto.ApiError;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiError> handleNotFound(ResourceNotFoundException exception) {
        return createError(HttpStatus.NOT_FOUND, exception.getMessage());
    }

    @ExceptionHandler(DuplicateAppointmentException.class)
    public ResponseEntity<ApiError> handleDuplicate(DuplicateAppointmentException exception) {
        return createError(HttpStatus.CONFLICT, exception.getMessage());
    }

    @ExceptionHandler(InvalidAppointmentException.class)
    public ResponseEntity<ApiError> handleInvalidAppointment(InvalidAppointmentException exception) {
        return createError(HttpStatus.BAD_REQUEST, exception.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidation(MethodArgumentNotValidException exception) {
        String message = exception.getBindingResult().getFieldErrors().stream()
            .map(error -> error.getField() + ": " + error.getDefaultMessage())
            .collect(Collectors.joining("; "));
        return createError(HttpStatus.BAD_REQUEST, message);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> handleUnreadableRequest(HttpMessageNotReadableException exception) {
        return createError(
            HttpStatus.BAD_REQUEST,
            "Invalid request body. Use dates in YYYY-MM-DD format and times in HH:mm:ss format."
        );
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiError> handleTypeMismatch(MethodArgumentTypeMismatchException exception) {
        return createError(HttpStatus.BAD_REQUEST, "Invalid value for " + exception.getName() + ".");
    }

    private ResponseEntity<ApiError> createError(HttpStatus status, String message) {
        ApiError error = new ApiError(
            LocalDateTime.now(), status.value(), status.getReasonPhrase(), message
        );
        return ResponseEntity.status(status).body(error);
    }
}
