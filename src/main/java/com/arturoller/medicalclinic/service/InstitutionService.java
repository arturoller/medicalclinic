package com.arturoller.medicalclinic.service;

import com.arturoller.medicalclinic.dto.CreateInstitutionCommand;
import com.arturoller.medicalclinic.dto.InstitutionDto;
import com.arturoller.medicalclinic.dto.PageDto;
import com.arturoller.medicalclinic.dto.UpdateInstitutionCommand;
import com.arturoller.medicalclinic.exception.InstitutionAlreadyAssignedException;
import com.arturoller.medicalclinic.exception.InstitutionNameAlreadyTakenException;
import com.arturoller.medicalclinic.exception.InstitutionNotFoundException;
import com.arturoller.medicalclinic.mapper.InstitutionMapper;
import com.arturoller.medicalclinic.model.Institution;
import com.arturoller.medicalclinic.repository.InstitutionRepository;
import com.arturoller.medicalclinic.repository.VisitRepository;
import com.arturoller.medicalclinic.util.SortValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class InstitutionService {
    private final InstitutionRepository institutionRepository;
    private final VisitRepository visitRepository;
    private final InstitutionMapper institutionMapper;

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("id", "name", "city");
    private final SortValidator sortValidator;

    @Transactional(readOnly = true)
    public PageDto<InstitutionDto> list(Pageable pageable) {
        sortValidator.validate(pageable.getSort(), ALLOWED_SORT_FIELDS);
        Page<InstitutionDto> content = institutionRepository.findAll(pageable)
                .map(institutionMapper::toDto);
        return PageDto.from(content);
    }

    @Transactional(readOnly = true)
    public InstitutionDto getById(Long institutionId) {
        return institutionMapper.toDto(findInstitutionById(institutionId));
    }

    @Transactional
    public InstitutionDto save(CreateInstitutionCommand command) {
        log.info("Saving institution: {}", command.name());
        if (institutionRepository.existsByNameIgnoreCase(command.name())) {
            throw new InstitutionNameAlreadyTakenException("Institution with this name already exists");
        }
        Institution institution = institutionMapper.toModel(command);
        institution = institutionRepository.save(institution);
        log.info("Institution saved: institutionId={}", institution.getId());
        return institutionMapper.toDto(institution);
    }

    @Transactional
    public InstitutionDto update(Long institutionId, UpdateInstitutionCommand command) {
        log.info("Updating institution: institutionId={}", institutionId);
        Institution institution = findInstitutionById(institutionId);
        if (!institution.getName().equalsIgnoreCase(command.name()) && institutionRepository.existsByNameIgnoreCase(command.name())) {
            throw new InstitutionNameAlreadyTakenException("Institution with this name already exists");
        }
        institution.update(command);
        institution = institutionRepository.save(institution);
        log.info("Institution updated: institutionId={}", institution.getId());
        return institutionMapper.toDto(institution);
    }

    @Transactional
    public void delete(Long institutionId) {
        log.info("Deleting institution: institutionId={}", institutionId);
        Institution institution = findInstitutionById(institutionId);
        if (!institution.getDoctors().isEmpty()) {
            throw new InstitutionAlreadyAssignedException("Institution is assigned to doctor: " + institutionId);
        }
        if (visitRepository.existsByInstitutionId(institutionId)) {
            throw new InstitutionAlreadyAssignedException("Institution has visits: " + institutionId);
        }
        institutionRepository.delete(institution);
        log.info("Institution deleted: institutionId={}", institution.getId());
    }

    private Institution findInstitutionById(Long institutionId) {
        return institutionRepository.findById(institutionId)
                .orElseThrow(() -> new InstitutionNotFoundException("Institution not found: " + institutionId));
    }
}
