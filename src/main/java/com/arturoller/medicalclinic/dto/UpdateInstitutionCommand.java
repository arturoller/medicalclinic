package com.arturoller.medicalclinic.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "New institution data – overwrites all existing values. The name must be unique.")
public record UpdateInstitutionCommand(
        @Schema(example = "Central Clinic")
        @NotBlank String name,
        @Schema(example = "Warszawa")
        @NotBlank String city,
        @Schema(description = "Postal code", example = "00-001")
        @NotBlank String postCode,
        @Schema(example = "Marszałkowska")
        @NotBlank String street,
        @Schema(description = "Building number, may contain a letter", example = "10A")
        @NotBlank String buildingNumber
) {
}
