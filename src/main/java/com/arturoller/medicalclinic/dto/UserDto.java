package com.arturoller.medicalclinic.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "User (the password is never returned)")
public record UserDto(
        @Schema(description = "User ID", example = "1")
        Long id,
        @Schema(example = "jan.kowalski@example.com")
        String email
) {
}
