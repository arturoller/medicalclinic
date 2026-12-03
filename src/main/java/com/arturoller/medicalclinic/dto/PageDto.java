package com.arturoller.medicalclinic.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.data.domain.Page;
import java.util.List;

@Schema(description = "Page of results")
public record PageDto<T>(
        @Schema(description = "Items on this page")
        List<T> content,
        @Schema(description = "Page number (from 0)", example = "0")
        int pageNumber,
        @Schema(description = "Page size", example = "10")
        int pageSize,
        @Schema(description = "Total number of elements", example = "42")
        long totalElements,
        @Schema(description = "Total number of pages", example = "5")
        int totalPages,
        @Schema(description = "Whether there is a next page", example = "true")
        boolean hasNext,
        @Schema(description = "Whether this is the last page", example = "false")
        boolean isLast
) {
    public static <T> PageDto<T> from(Page<T> page) {
        return new PageDto(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.hasNext(),
                page.isLast()
        );
    }
}
