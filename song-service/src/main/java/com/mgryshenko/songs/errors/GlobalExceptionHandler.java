package com.mgryshenko.songs.errors;

import com.mgryshenko.songs.errors.exceptions.ErrorDto;
import com.mgryshenko.songs.errors.exceptions.SongAlreadyExistsException;
import com.mgryshenko.songs.errors.exceptions.SongNotFoundException;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Path;
import org.springframework.context.support.DefaultMessageSourceResolvable;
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

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
                                                                  HttpHeaders headers,
                                                                  HttpStatusCode status,
                                                                  WebRequest request) {
        ErrorDto error = new ErrorDto(
                "Validation error",
                collectFieldErrors(ex),
                String.valueOf(status.value())
        );

        return new ResponseEntity<>(error, status);
    }

    @ExceptionHandler(value = ConstraintViolationException.class)
    public ResponseEntity<ErrorDto> handleValidationExceptions(ConstraintViolationException ex) {
        HttpStatus status = HttpStatus.BAD_REQUEST;
        ErrorDto error = new ErrorDto(
                "Validation error",
                collectFieldErrors(ex),
                String.valueOf(status.value())
        );

        return new ResponseEntity<>(error, status);
    }

    @ExceptionHandler(value = SongNotFoundException.class)
    public ResponseEntity<ErrorDto> notFoundException(Exception ex) {
        return simpleError(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(value = SongAlreadyExistsException.class)
    public ResponseEntity<ErrorDto> conflictException(Exception ex) {
        return simpleError(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorDto> handleException(Exception ignored) {
        return simpleError(HttpStatus.INTERNAL_SERVER_ERROR, "An error occurred on the server");
    }

    private ResponseEntity<ErrorDto> simpleError(HttpStatus status, String message) {
        ErrorDto error = new ErrorDto(message, null, String.valueOf(status.value()));
        return new ResponseEntity<>(error, status);
    }

    private Map<String, String> collectFieldErrors(ConstraintViolationException ex) {
        Map<String, String> fieldDetails = new HashMap<>();

        ex.getConstraintViolations().forEach(constraintViolation -> {
            String field = null;
            for (Path.Node node : constraintViolation.getPropertyPath()) {
                field = node.getName();
            }
            if (field != null) {
                fieldDetails.put(field, constraintViolation.getMessage());
            }
        });

        return fieldDetails;
    }

    private Map<String, String> collectFieldErrors(MethodArgumentNotValidException ex) {
        return ex.getBindingResult().getFieldErrors().stream()
                .filter(fieldError -> Objects.nonNull(fieldError.getDefaultMessage()))
                .collect(Collectors.toMap(
                        FieldError::getField,
                        DefaultMessageSourceResolvable::getDefaultMessage
                ));
    }
}
