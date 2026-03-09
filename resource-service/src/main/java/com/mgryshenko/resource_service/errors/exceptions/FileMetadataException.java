package com.mgryshenko.resource_service.errors.exceptions;

import java.util.List;

public class FileMetadataException extends RuntimeException {

    private static final String WRONG_CONTENT_TYPE = "File metadata has wrong 'Content-Type'='%s' instead of '%s'";
    private static final String WRONG_DURATION_FORMAT = "Cannot parse field '%s'. Expected seconds (as a floating-point number)";
    private static final String MISSING_KEYS_MESSAGE = "File metadata should contains next keys: ";

    public FileMetadataException(String message) {
        super(message);
    }

    public static FileMetadataException withMissingKeys(List<String> missingKeys) {
        return new FileMetadataException(MISSING_KEYS_MESSAGE + String.join(", ", missingKeys));
    }

    public static FileMetadataException withWrongType(String wrongContentType, String requiredContentType) {
        return new FileMetadataException(WRONG_CONTENT_TYPE.formatted(wrongContentType, requiredContentType));
    }

    public static FileMetadataException withWrongDuration(String durationKey) {
        return new FileMetadataException(WRONG_DURATION_FORMAT.formatted(durationKey));
    }
}
