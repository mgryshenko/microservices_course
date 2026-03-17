package com.mgryshenko.resource_service.models;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorDto(String errorMessage, String errorCode) {}
