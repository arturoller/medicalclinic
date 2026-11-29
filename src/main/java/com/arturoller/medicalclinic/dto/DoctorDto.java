package com.arturoller.medicalclinic.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Doctor")
public record DoctorDto(
        @Schema(description = "Doctor ID", example = "1")
        Long id,
        @Schema(example = "Anna")
        String firstName,
        @Schema(example = "Nowak")
        String lastName,
        @Schema(example = "+48 600 100 200")
        String phoneNumber,
        @Schema(description = "ID of the linked user", example = "2")
        Long userId
) {
}
