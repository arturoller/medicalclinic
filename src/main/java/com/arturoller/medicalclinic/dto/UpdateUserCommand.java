package com.arturoller.medicalclinic.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "User's new email address")
public record UpdateUserCommand(
        @Schema(description = "Unique email address", example = "jan.nowy@example.com")
        @NotBlank @Email String email
) {
}
