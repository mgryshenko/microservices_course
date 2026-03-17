package com.mgryshenko.songs.errors;

import com.mgryshenko.songs.errors.exceptions.InvalidCsvIdsLengthException;
import com.mgryshenko.songs.errors.exceptions.InvalidIdFormatException;
import com.mgryshenko.songs.models.ErrorDto;
import com.mgryshenko.songs.errors.exceptions.SongAlreadyExistsException;
import com.mgryshenko.songs.errors.exceptions.SongNotFoundException;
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

    @ExceptionHandler({
            InvalidIdFormatException.class,
            InvalidCsvIdsLengthException.class
    })
    public ResponseEntity<ErrorDto> badRequestException(Exception ex) {
        return buildError(ex.getMessage(), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(value = SongNotFoundException.class)
    public ResponseEntity<ErrorDto> notFoundException(Exception ex) {
        return buildError(ex.getMessage(), HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(value = SongAlreadyExistsException.class)
    public ResponseEntity<ErrorDto> conflictException(Exception ex) {
        return buildError(ex.getMessage(), HttpStatus.CONFLICT);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorDto> handleException(Exception ignored) {
        return buildError("An error occurred on the server", HttpStatus.INTERNAL_SERVER_ERROR);
    }

    private ResponseEntity<ErrorDto> buildError(String message, HttpStatus status) {
        ErrorDto error = new ErrorDto(message, null, String.valueOf(status.value()));
        return new ResponseEntity<>(error, status);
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
