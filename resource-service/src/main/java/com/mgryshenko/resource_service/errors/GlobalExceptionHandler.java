package com.mgryshenko.resource_service.errors;

import com.mgryshenko.resource_service.errors.exceptions.FileMetadataException;
import com.mgryshenko.resource_service.errors.exceptions.FileReadingException;
import com.mgryshenko.resource_service.errors.exceptions.InvalidCsvIdsLengthException;
import com.mgryshenko.resource_service.errors.exceptions.InvalidIdFormatException;
import com.mgryshenko.resource_service.errors.exceptions.ResourceNotFoundException;
import com.mgryshenko.resource_service.models.ErrorDto;
import org.jspecify.annotations.Nullable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(value = {
            FileMetadataException.class,
            FileReadingException.class,
            InvalidIdFormatException.class,
            InvalidCsvIdsLengthException.class
    })
    public ResponseEntity<Object> badRequestException(Exception ex) {
        return buildError(ex.getMessage(), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(value = ResourceNotFoundException.class)
    public ResponseEntity<Object> notFoundException(Exception ex) {
        return buildError(ex.getMessage(), HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> handleException(Exception ignored) {
        return buildError("Internal Server Error", HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @Override
    protected @Nullable ResponseEntity<Object> handleHttpMediaTypeNotSupported(HttpMediaTypeNotSupportedException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        String message = String.format("Invalid file format: %s. Only MP3 files are allowed", ex.getContentType());
        return buildError(message, HttpStatus.BAD_REQUEST);
    }

    private ResponseEntity<Object> buildError(String message, HttpStatus status) {
        ErrorDto error = new ErrorDto(message, String.valueOf(status.value()));
        return new ResponseEntity<>(error, status);
    }
}
