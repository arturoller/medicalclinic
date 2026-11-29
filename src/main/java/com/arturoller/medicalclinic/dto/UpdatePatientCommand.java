package com.arturoller.medicalclinic.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

@Schema(description = "New patient data – overwrites all existing values")
public record UpdatePatientCommand(
        @Schema(example = "Jan")
        @NotBlank String firstName,
        @Schema(example = "Kowalski")
        @NotBlank String lastName,
        @Schema(example = "+48 600 200 300")
        @NotBlank String phoneNumber,
        @Schema(description = "Date of birth", example = "1990-05-17")
        @NotNull LocalDate birthday
) {
}
