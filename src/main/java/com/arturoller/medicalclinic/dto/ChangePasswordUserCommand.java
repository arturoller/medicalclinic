package com.arturoller.medicalclinic.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Password change – requires the current password")
public record ChangePasswordUserCommand(
        @Schema(description = "Current password", format = "password", example = "Secret123!")
        @NotBlank String currentPassword,
        @Schema(description = "New password, different from the current one", format = "password", example = "NewSecret456!")
        @NotBlank String newPassword
) {
}
