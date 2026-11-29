package com.arturoller.medicalclinic.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.http.HttpStatus;

@Schema(description = "Uniform error format returned by all endpoints")
public record ErrorMessageDto(
        @Schema(description = "Error description", example = "User not found: 42")
        String message,
        @Schema(description = "HTTP status (name)", example = "NOT_FOUND", implementation = String.class)
        HttpStatus status
) {
}
