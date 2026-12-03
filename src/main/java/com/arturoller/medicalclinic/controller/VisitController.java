package com.arturoller.medicalclinic.controller;

import com.arturoller.medicalclinic.dto.CreateVisitCommand;
import com.arturoller.medicalclinic.dto.PageDto;
import com.arturoller.medicalclinic.dto.SearchVisitCommand;
import com.arturoller.medicalclinic.dto.VisitDto;
import com.arturoller.medicalclinic.service.VisitService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Visits", description = "Visit slots: creating, searching, booking and cancelling")
@RestController
@RequestMapping("/visits")
@RequiredArgsConstructor
public class VisitController {
    private final VisitService visitService;

    @Operation(summary = "Search visits",
            description = "All filters are optional. Without `from`/`to` returns visits from now for the next 30 days. "
                    + "Sorted by `startTime` by default. Sort fields: `id`, `startTime`, `endTime`. "
                    + "No results means an empty page, not 404.")
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public PageDto<VisitDto> search(@Valid @ParameterObject SearchVisitCommand query,
                                    @ParameterObject @PageableDefault(sort = "startTime") Pageable pageable) {
        return visitService.search(query, pageable);
    }

    @Operation(summary = "Get visit by ID")
    @GetMapping("/{visitId}")
    @ResponseStatus(HttpStatus.OK)
    public VisitDto getById(@Parameter(description = "Visit ID", example = "1") @PathVariable Long visitId) {
        return visitService.getById(visitId);
    }

    @Operation(summary = "Delete visit",
            description = "Only a visit that nobody has booked can be deleted.")
    @DeleteMapping("/{visitId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@Parameter(description = "Visit ID", example = "1") @PathVariable Long visitId) {
        visitService.delete(visitId);
    }

    @Operation(summary = "Create visit",
            description = "The start must be before the end and in the future, and both times must fall on :00, :15, :30 or :45. "
                    + "The doctor must work at the given institution.")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VisitDto create(@Valid @RequestBody CreateVisitCommand command) {
        return visitService.create(command);
    }

    @Operation(summary = "Book visit",
            description = "Assigns the patient to a free visit that has not started yet.")
    @PostMapping("/{visitId}/book/{patientId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void bookPatient(@Parameter(description = "Visit ID", example = "1") @PathVariable Long visitId,
                            @Parameter(description = "Patient ID", example = "1") @PathVariable Long patientId) {
        visitService.bookPatient(visitId, patientId);
    }

    @Operation(summary = "Cancel booking",
            description = "Frees the visit booked by this patient, as long as it has not started yet.")
    @DeleteMapping("/{visitId}/cancel/{patientId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancelPatient(@Parameter(description = "Visit ID", example = "1") @PathVariable Long visitId,
                              @Parameter(description = "Patient ID", example = "1") @PathVariable Long patientId) {
        visitService.cancelPatient(visitId, patientId);
    }
}
