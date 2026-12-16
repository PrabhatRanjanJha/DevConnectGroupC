package com.devconnect.DevConnect.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.Instant;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErrorResponseDTO {

    private final int status;
    private final String error;
    private final String message;
    private final String path;
    private final Instant timestamp;
    private final Map<String, String> errors;
    private final String correlationId;

    public ErrorResponseDTO(int status, String error, String message, String path) {
        this(status, error, message, path, null);
    }

    public ErrorResponseDTO(
            int status,
            String error,
            String message,
            String path,
            Map<String, String> errors
    ) {
        this.status = status;
        this.error = error;
        this.message = message;
        this.path = path;
        this.timestamp = Instant.now();
        this.errors = errors == null
            ? null
            : Collections.unmodifiableMap(new LinkedHashMap<>(errors));
        this.correlationId = UUID.randomUUID().toString();
    }

    public int getStatus() {
        return status;
    }

    public String getError() {
        return error;
    }

    public String getMessage() {
        return message;
    }

    public String getPath() {
        return path;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public Map<String, String> getErrors() {
        return errors;
    }

    public String getCorrelationId() {
        return correlationId;
    }
}
