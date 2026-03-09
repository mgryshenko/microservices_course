package com.mgryshenko.resource_service.errors.exceptions;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorDto(String errorMessage, Map<String, String> details, String errorCode) {}
