package com.arturoller.medicalclinic.service;

import com.arturoller.medicalclinic.dto.CreateVisitCommand;
import com.arturoller.medicalclinic.dto.PageDto;
import com.arturoller.medicalclinic.dto.SearchVisitCommand;
import com.arturoller.medicalclinic.dto.VisitDto;
import com.arturoller.medicalclinic.exception.*;
import com.arturoller.medicalclinic.mapper.VisitMapper;
import com.arturoller.medicalclinic.model.Doctor;
import com.arturoller.medicalclinic.model.Institution;
import com.arturoller.medicalclinic.model.Patient;
import com.arturoller.medicalclinic.model.Visit;
import com.arturoller.medicalclinic.repository.DoctorRepository;
import com.arturoller.medicalclinic.repository.InstitutionRepository;
import com.arturoller.medicalclinic.repository.PatientRepository;
import com.arturoller.medicalclinic.repository.VisitRepository;
import com.arturoller.medicalclinic.util.SortValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class VisitService {
    private static final int VISIT_GRANULARITY_MINUTES = 15;
    private static final Duration DEFAULT_SEARCH_RANGE = Duration.ofDays(30);

    private final VisitRepository visitRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final InstitutionRepository institutionRepository;
    private final VisitMapper visitMapper;
    private final Clock clock;

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("id", "startTime", "endTime");
    private final SortValidator sortValidator;

    @Transactional(readOnly = true)
    public PageDto<VisitDto> search(SearchVisitCommand query, Pageable pageable) {
        sortValidator.validate(pageable.getSort(), ALLOWED_SORT_FIELDS);
        LocalDateTime from = query.from() != null ? query.from() : LocalDateTime.now(clock);
        LocalDateTime to = query.to() != null ? query.to() : from.plus(DEFAULT_SEARCH_RANGE);
        Page<VisitDto> content = visitRepository.search(query.doctorId(), query.institutionId(), from, to, pageable)
                .map(visitMapper::toDto);
        return PageDto.from(content);
    }

    @Transactional(readOnly = true)
    public VisitDto getById(Long visitId) {
        return visitMapper.toDto(findVisitById(visitId));
    }

    @Transactional
    public VisitDto create(CreateVisitCommand command) {
        log.info("Creating visit: doctorId={}, institutionId={}", command.doctorId(), command.institutionId());
        validateTimes(command.startTime(), command.endTime());
        Doctor doctor = findDoctorById(command.doctorId());
        Institution institution = findInstitutionById(command.institutionId());
        if (!doctor.hasInstitution(institution)) {
            throw new InstitutionNotAssignedException("Institution " + institution.getId()
                    + " is not assigned to doctor " + doctor.getId());
        }
        if (visitRepository.doctorHasOverlappingVisit(command.doctorId(), command.startTime(), command.endTime())) {
            throw new VisitOverlapException("Doctor " + doctor.getId() + " already has a visit between "
                    + command.startTime() + " and " + command.endTime());
        }
        Visit visit = Visit.create(doctor, institution, command.startTime(), command.endTime());
        visit = visitRepository.save(visit);
        log.info("Visit created: visitId={}", visit.getId());
        return visitMapper.toDto(visit);
    }

    @Transactional
    public void delete(Long visitId) {
        log.info("Deleting visit: visitId={}", visitId);
        Visit visit = findVisitById(visitId);
        if (visit.getPatient() != null) {
            throw new PatientAlreadyAssignedException("Patient is assigned to visit: " + visit.getPatient().getId());
        }
        visitRepository.delete(visit);
        log.info("Visit deleted: visitId={}", visitId);
    }

    @Transactional
    public void bookPatient(Long visitId, Long patientId) {
        log.info("Booking visit: visitId={}, patientId={}", visitId, patientId);
        Visit visit = findVisitById(visitId);
        Patient patient = findPatientById(patientId);
        if (!visit.isAvailable()) {
            throw new VisitAlreadyBookedException("Visit " + visitId + " is already booked");
        }
        if (!visit.getStartTime().isAfter(LocalDateTime.now(clock))) {
            throw new VisitAlreadyStartedException("Visit " + visitId + " has already started");
        }
        if (visitRepository.patientHasOverlappingVisit(patient.getId(), visit.getStartTime(), visit.getEndTime())) {
            throw new VisitOverlapException("Patient " + patient.getId() + " has another visit at this time");
        }
        visit.book(patient);
        visitRepository.save(visit);
        log.info("Visit booked: visitId={}, patientId={}", visitId, patientId);
    }

    @Transactional
    public void cancelPatient(Long visitId, Long patientId) {
        log.info("Canceling visit: visitId={}, patientId={}", visitId, patientId);
        Visit visit = findVisitById(visitId);
        if (visit.isAvailable() || !visit.getPatient().getId().equals(patientId)) {
            throw new VisitNotBookedByPatientException("Visit " + visitId + " is not booked by patient " + patientId);
        }
        if (!visit.getStartTime().isAfter(LocalDateTime.now(clock))) {
            throw new VisitAlreadyStartedException("Visit " + visitId + " has already started");
        }
        visit.cancel();
        visitRepository.save(visit);
        log.info("Visit cancelled: visitId={}, patientId={}", visitId, patientId);
    }

    private void validateTimes(LocalDateTime startTime, LocalDateTime endTime) {
        if (!startTime.isBefore(endTime)) {
            throw new InvalidVisitTimeException("Visit start must be before end");
        }
        if (!startTime.isAfter(LocalDateTime.now(clock))) {
            throw new InvalidVisitTimeException("Visit must start in the future");
        }
        if (!isFullQuarter(startTime) || !isFullQuarter(endTime)) {
            throw new InvalidVisitTimeException("Visit must start and end at :00, :15, :30 or :45");
        }
    }

    private boolean isFullQuarter(LocalDateTime time) {
        return time.getMinute() % VISIT_GRANULARITY_MINUTES == 0
                && time.getSecond() == 0
                && time.getNano() == 0;
    }

    private Patient findPatientById(Long patientId) {
        return patientRepository.findById(patientId)
                .orElseThrow(() -> new PatientNotFoundException("Patient not found: " + patientId));
    }

    private Visit findVisitById(Long visitId) {
        return visitRepository.findById(visitId)
                .orElseThrow(() -> new VisitNotFoundException("Visit not found: " + visitId));
    }

    private Doctor findDoctorById(Long doctorId) {
        return doctorRepository.findById(doctorId)
                .orElseThrow(() -> new DoctorNotFoundException("Doctor not found: " + doctorId));
    }

    private Institution findInstitutionById(Long institutionId) {
        return institutionRepository.findById(institutionId)
                .orElseThrow(() -> new InstitutionNotFoundException("Institution not found: " + institutionId));
    }
}
