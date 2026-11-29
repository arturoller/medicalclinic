package com.arturoller.medicalclinic.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "New user account")
public record CreateUserCommand(
        @Schema(description = "Unique email address", example = "jan.kowalski@example.com")
        @NotBlank @Email String email,
        @Schema(description = "Password, stored as a BCrypt hash", format = "password", example = "Secret123!")
        @NotBlank String password
) {
}
