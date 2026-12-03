package com.arturoller.medicalclinic.controller;

import com.arturoller.medicalclinic.dto.*;
import com.arturoller.medicalclinic.service.DoctorService;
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

@Tag(name = "Doctors", description = "Managing doctors and their assignments to patients and institutions")
@RestController
@RequestMapping("/doctors")
@RequiredArgsConstructor
public class DoctorController {
    private final DoctorService doctorService;

    @Operation(summary = "List doctors",
            description = "Returns doctors stored in the system. Sort fields: `id`, `firstName`, `lastName`.")
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public PageDto<DoctorDto> list(@ParameterObject @PageableDefault Pageable pageable) {
        return doctorService.list(pageable);
    }

    @Operation(summary = "Get doctor by ID")
    @GetMapping("/{doctorId}")
    @ResponseStatus(HttpStatus.OK)
    public DoctorDto getById(@Parameter(description = "Doctor ID", example = "1") @PathVariable Long doctorId) {
        return doctorService.getById(doctorId);
    }

    @Operation(summary = "Update doctor",
            description = "Overwrites first name, last name and phone number. All fields are required.")
    @PutMapping("/{doctorId}")
    @ResponseStatus(HttpStatus.OK)
    public DoctorDto update(@Parameter(description = "Doctor ID", example = "1") @PathVariable Long doctorId,
                            @Valid @RequestBody UpdateDoctorCommand command) {
        return doctorService.update(doctorId, command);
    }

    @Operation(summary = "Delete doctor",
            description = "A doctor can be deleted only when they have no assigned patients, institutions or visits.")
    @DeleteMapping("/{doctorId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@Parameter(description = "Doctor ID", example = "1") @PathVariable Long doctorId) {
        doctorService.delete(doctorId);
    }

    @Operation(summary = "Create doctor",
            description = "Creates a doctor linked to an existing user (`userId`). A user can be only one doctor.")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DoctorDto create(@Valid @RequestBody CreateDoctorCommand command) {
        return doctorService.save(command);
    }

    @Operation(summary = "List doctor's patients",
            description = "Returns patients assigned to the doctor. Sort fields: `id`, `firstName`, `lastName`, `birthday`.")
    @GetMapping("/{doctorId}/patients")
    @ResponseStatus(HttpStatus.OK)
    public PageDto<PatientDto> getPatients(@Parameter(description = "Doctor ID", example = "1") @PathVariable Long doctorId,
                                        @ParameterObject @PageableDefault Pageable pageable) {
        return doctorService.getPatients(doctorId, pageable);
    }

    @Operation(summary = "Assign patient to doctor")
    @PostMapping("/{doctorId}/patients/{patientId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void assignPatient(@Parameter(description = "Doctor ID", example = "1") @PathVariable Long doctorId,
                              @Parameter(description = "Patient ID", example = "1") @PathVariable Long patientId) {
        doctorService.assignPatient(doctorId, patientId);
    }

    @Operation(summary = "Unassign patient from doctor",
            description = "Removes only the assignment – the doctor and the patient stay in the system.")
    @DeleteMapping("/{doctorId}/patients/{patientId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unassignPatient(@Parameter(description = "Doctor ID", example = "1") @PathVariable Long doctorId,
                                @Parameter(description = "Patient ID", example = "1") @PathVariable Long patientId) {
        doctorService.unassignPatient(doctorId, patientId);
    }

    @Operation(summary = "List doctor's institutions",
            description = "Returns institutions where the doctor works. Sort fields: `id`, `name`, `city`.")
    @GetMapping("/{doctorId}/institutions")
    @ResponseStatus(HttpStatus.OK)
    public PageDto<InstitutionDto> getInstitutions(@Parameter(description = "Doctor ID", example = "1") @PathVariable Long doctorId,
                                                @ParameterObject @PageableDefault Pageable pageable) {
        return doctorService.getInstitutions(doctorId, pageable);
    }

    @Operation(summary = "Assign doctor to institution")
    @PostMapping("/{doctorId}/institutions/{institutionId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void assignInstitution(@Parameter(description = "Doctor ID", example = "1") @PathVariable Long doctorId,
                                  @Parameter(description = "Institution ID", example = "1") @PathVariable Long institutionId) {
        doctorService.assignInstitution(doctorId, institutionId);
    }

    @Operation(summary = "Unassign doctor from institution",
            description = "Removes only the assignment – the doctor and the institution stay in the system.")
    @DeleteMapping("/{doctorId}/institutions/{institutionId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unassignInstitution(@Parameter(description = "Doctor ID", example = "1") @PathVariable Long doctorId,
                                    @Parameter(description = "Institution ID", example = "1") @PathVariable Long institutionId) {
        doctorService.unassignInstitution(doctorId, institutionId);
    }
}
