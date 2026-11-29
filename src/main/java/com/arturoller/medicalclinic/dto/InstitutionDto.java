package com.arturoller.medicalclinic.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Medical institution")
public record InstitutionDto(
        @Schema(description = "Institution ID", example = "1")
        Long id,
        @Schema(example = "Central Clinic")
        String name,
        @Schema(example = "Warszawa")
        String city,
        @Schema(description = "Postal code", example = "00-001")
        String postCode,
        @Schema(example = "Marszałkowska")
        String street,
        @Schema(example = "10A")
        String buildingNumber
) {
}
