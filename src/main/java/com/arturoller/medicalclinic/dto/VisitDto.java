package com.arturoller.medicalclinic.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Visit")
public record VisitDto(
        @Schema(description = "Visit ID", example = "1")
        Long id,
        @Schema(description = "Doctor ID", example = "1")
        Long doctorId,
        @Schema(description = "Institution ID", example = "1")
        Long institutionId,
        @Schema(description = "ID of the patient who booked the visit; null for a free visit", example = "1", nullable = true)
        Long patientId,
        @Schema(description = "Start (server time)", example = "2030-01-15T09:00:00")
        LocalDateTime startTime,
        @Schema(description = "End (server time)", example = "2030-01-15T09:30:00")
        LocalDateTime endTime,
        @Schema(description = "true if the visit is free (nobody has booked it)", example = "false")
        boolean available
) {
}
