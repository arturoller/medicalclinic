package com.arturoller.medicalclinic.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDateTime;

@Schema(description = "New visit. Start and end on a full quarter hour (:00/:15/:30/:45), start in the future.")
public record CreateVisitCommand(
        @Schema(description = "Doctor ID", example = "1")
        @NotNull @Positive Long doctorId,
        @Schema(description = "ID of the institution where the doctor works", example = "1")
        @NotNull @Positive Long institutionId,
        @Schema(description = "Start (server time)", example = "2030-01-15T09:00:00")
        @NotNull LocalDateTime startTime,
        @Schema(description = "End, later than the start", example = "2030-01-15T09:30:00")
        @NotNull LocalDateTime endTime
) {
}
