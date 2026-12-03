package com.arturoller.medicalclinic.controller;

import com.arturoller.medicalclinic.dto.CreatePatientCommand;
import com.arturoller.medicalclinic.dto.PageDto;
import com.arturoller.medicalclinic.dto.PatientDto;
import com.arturoller.medicalclinic.dto.UpdatePatientCommand;
import com.arturoller.medicalclinic.service.PatientService;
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

@Tag(name = "Patients", description = "Managing patients")
@RestController
@RequestMapping("/patients")
@RequiredArgsConstructor
public class PatientController {
    private final PatientService patientService;

    @Operation(summary = "List patients",
            description = "Returns patients stored in the system. Sort fields: `id`, `firstName`, `lastName`, `birthday`.")
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public PageDto<PatientDto> list(@ParameterObject @PageableDefault Pageable pageable) {
        return patientService.list(pageable);
    }

    @Operation(summary = "Get patient by ID")
    @GetMapping("/{patientId}")
    @ResponseStatus(HttpStatus.OK)
    public PatientDto getById(@Parameter(description = "Patient ID", example = "1") @PathVariable Long patientId) {
        return patientService.getById(patientId);
    }

    @Operation(summary = "Update patient",
            description = "Overwrites first name, last name, phone number and date of birth. All fields are required.")
    @PutMapping("/{patientId}")
    @ResponseStatus(HttpStatus.OK)
    public PatientDto update(@Parameter(description = "Patient ID", example = "1") @PathVariable Long patientId,
                             @Valid @RequestBody UpdatePatientCommand command) {
        return patientService.update(patientId, command);
    }

    @Operation(summary = "Delete patient",
            description = "A patient can be deleted only when they are not assigned to a doctor and have no visits.")
    @DeleteMapping("/{patientId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@Parameter(description = "Patient ID", example = "1") @PathVariable Long patientId) {
        patientService.delete(patientId);
    }

    @Operation(summary = "Create patient",
            description = "Creates a patient for an existing user (`userId`). A user can have only one patient.")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PatientDto create(@Valid @RequestBody CreatePatientCommand command) {
        return patientService.create(command);
    }
}
