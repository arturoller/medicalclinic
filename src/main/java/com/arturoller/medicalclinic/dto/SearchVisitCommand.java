package com.arturoller.medicalclinic.dto;

import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.constraints.Positive;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

public record SearchVisitCommand(
        @Parameter(description = "Only visits of this doctor")
        @Positive Long doctorId,
        @Parameter(description = "Only visits at this institution")
        @Positive Long institutionId,
        @Parameter(description = "Range start (inclusive), defaults to now")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
        @Parameter(description = "Range end (exclusive), defaults to from + 30 days")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to
) {
}
