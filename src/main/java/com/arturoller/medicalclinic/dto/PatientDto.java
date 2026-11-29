package com.arturoller.medicalclinic.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;

@Schema(description = "Patient")
public record PatientDto(
        @Schema(description = "Patient ID", example = "1") Long id,
        @Schema(example = "Jan")
        String firstName,
        @Schema(example = "Kowalski")
        String lastName,
        @Schema(example = "+48 600 200 300")
        String phoneNumber,
        @Schema(description = "Date of birth", example = "1990-05-17")
        LocalDate birthday,
        @Schema(description = "ID of the linked user", example = "1")
        Long userId
) {
}
