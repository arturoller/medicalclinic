package com.arturoller.medicalclinic.controller;

import com.arturoller.medicalclinic.dto.*;
import com.arturoller.medicalclinic.service.InstitutionService;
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

@Tag(name = "Institutions", description = "Managing medical institutions")
@RestController
@RequestMapping("/institutions")
@RequiredArgsConstructor
public class InstitutionController {
    private final InstitutionService institutionService;

    @Operation(summary = "List institutions",
            description = "Returns institutions stored in the system. Sort fields: `id`, `name`, `city`.")
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public PageDto<InstitutionDto> list(@ParameterObject @PageableDefault Pageable pageable) {
        return institutionService.list(pageable);
    }

    @Operation(summary = "Get institution by ID")
    @GetMapping("/{institutionId}")
    @ResponseStatus(HttpStatus.OK)
    public InstitutionDto getById(@Parameter(description = "Institution ID", example = "1") @PathVariable Long institutionId) {
        return institutionService.getById(institutionId);
    }

    @Operation(summary = "Update institution",
            description = "Overwrites name and address. All fields are required, the name must be unique.")
    @PutMapping("/{institutionId}")
    @ResponseStatus(HttpStatus.OK)
    public InstitutionDto update(@Parameter(description = "Institution ID", example = "1") @PathVariable Long institutionId,
                                 @Valid @RequestBody UpdateInstitutionCommand command) {
        return institutionService.update(institutionId, command);
    }

    @Operation(summary = "Delete institution",
            description = "An institution can be deleted only when it has no assigned doctors or visits.")
    @DeleteMapping("/{institutionId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@Parameter(description = "Institution ID", example = "1") @PathVariable Long institutionId) {
        institutionService.delete(institutionId);
    }

    @Operation(summary = "Create institution",
            description = "Creates a new institution. All fields are required, the name must be unique.")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public InstitutionDto create(@Valid @RequestBody CreateInstitutionCommand command) {
        return institutionService.save(command);
    }
}
