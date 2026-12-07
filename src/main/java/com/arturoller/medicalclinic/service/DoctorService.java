package com.arturoller.medicalclinic.service;

import com.arturoller.medicalclinic.dto.*;
import com.arturoller.medicalclinic.exception.*;
import com.arturoller.medicalclinic.mapper.DoctorMapper;
import com.arturoller.medicalclinic.mapper.InstitutionMapper;
import com.arturoller.medicalclinic.mapper.PatientMapper;
import com.arturoller.medicalclinic.model.Doctor;
import com.arturoller.medicalclinic.model.Institution;
import com.arturoller.medicalclinic.model.Patient;
import com.arturoller.medicalclinic.model.User;
import com.arturoller.medicalclinic.repository.*;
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
public class DoctorService {
    private final UserRepository userRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final InstitutionRepository institutionRepository;
    private final VisitRepository visitRepository;
    private final DoctorMapper doctorMapper;
    private final PatientMapper patientMapper;
    private final InstitutionMapper institutionMapper;

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("id", "firstName", "lastName");
    private static final Set<String> PATIENT_SORT_FIELDS = Set.of("id", "firstName", "lastName", "birthday");
    private static final Set<String> INSTITUTION_SORT_FIELDS = Set.of("id", "name", "city");
    private final SortValidator sortValidator;

    @Transactional(readOnly = true)
    public PageDto<DoctorDto> list(Pageable pageable) {
        sortValidator.validate(pageable.getSort(), ALLOWED_SORT_FIELDS);
        Page<DoctorDto> content = doctorRepository.findAll(pageable)
                .map(doctorMapper::toDto);
        return PageDto.from(content);
    }

    @Transactional(readOnly = true)
    public DoctorDto getById(Long doctorId) {
        return doctorMapper.toDto(findDoctorById(doctorId));
    }

    @Transactional
    public DoctorDto save(CreateDoctorCommand command) {
        log.info("Creating doctor");
        User user = findUserById(command.userId());
        if (doctorRepository.existsByUserId(command.userId())) {
            throw new UserAlreadyAssignedException("User already assigned to another doctor: " + command.userId());
        }
        Doctor doctor = doctorMapper.toModel(command);
        doctor.setUser(user);
        doctor = doctorRepository.save(doctor);
        log.info("Doctor created: doctorId={}", doctor.getId());
        return doctorMapper.toDto(doctor);
    }

    @Transactional
    public DoctorDto update(Long doctorId, UpdateDoctorCommand command) {
        log.info("Updating doctor: doctorId={}", doctorId);
        Doctor doctor = findDoctorById(doctorId);
        doctor.update(command);
        doctor = doctorRepository.save(doctor);
        log.info("Doctor updated: doctorId={}", doctor.getId());
        return doctorMapper.toDto(doctor);
    }

    @Transactional
    public void delete(Long doctorId) {
        log.info("Deleting doctor: doctorId={}", doctorId);
        Doctor doctor = findDoctorById(doctorId);
        if (!doctor.getPatients().isEmpty()) {
            throw new DoctorAlreadyAssignedException("Doctor is assigned to patient: " + doctorId);
        }
        if (!doctor.getInstitutions().isEmpty()) {
            throw new DoctorAlreadyAssignedException("Doctor is assigned to institution: " + doctorId);
        }
        if (visitRepository.existsByDoctorId(doctorId)) {
            throw new DoctorAlreadyAssignedException("Doctor has visits: " + doctorId);
        }
        doctorRepository.delete(doctor);
        log.info("Doctor deleted: doctorId={}", doctorId);
    }

    @Transactional
    public void assignPatient(Long doctorId, Long patientId) {
        log.info("Assigning doctor to patient: doctorId={}, patientId={}", doctorId, patientId);
        Doctor doctor = findDoctorById(doctorId);
        Patient patient = findPatientById(patientId);
        if (doctor.hasPatient(patient)) {
            throw new PatientAlreadyAssignedException("Patient " + patientId + " is already assigned to doctor " + doctorId);
        }
        doctor.assignPatient(patient);
        doctorRepository.save(doctor);
        log.info("Doctor assigned to patient: doctorId={}, patientId={}", doctorId, patientId);
    }

    @Transactional
    public void unassignPatient(Long doctorId, Long patientId) {
        log.info("Unassigning doctor from patient: doctorId={}, patientId={}", doctorId, patientId);
        Doctor doctor = findDoctorById(doctorId);
        Patient patient = findPatientById(patientId);
        if (!doctor.hasPatient(patient)) {
            throw new PatientNotAssignedException("Patient " + patientId + " is not assigned to doctor " + doctorId);
        }
        doctor.unassignPatient(patient);
        doctorRepository.save(doctor);
        log.info("Doctor unassigned from patient: doctorId={}, patientId={}", doctorId, patientId);
    }

    @Transactional(readOnly = true)
    public PageDto<PatientDto> getPatients(Long doctorId, Pageable pageable) {
        sortValidator.validate(pageable.getSort(), PATIENT_SORT_FIELDS);
        ensureDoctorExists(doctorId);
        Page<PatientDto> content = patientRepository.findAllByDoctors_Id(doctorId, pageable)
                .map(patientMapper::toDto);
        return PageDto.from(content);
    }

    @Transactional
    public void assignInstitution(Long doctorId, Long institutionId) {
        log.info("Assigning institution to doctor: doctorId={}, institutionId={}", doctorId, institutionId);
        Doctor doctor = findDoctorById(doctorId);
        Institution institution = findInstitutionById(institutionId);
        if (doctor.hasInstitution(institution)) {
            throw new InstitutionAlreadyAssignedException("Institution " + institutionId + " is already assigned to doctor " + doctorId);
        }
        doctor.assignInstitution(institution);
        doctorRepository.save(doctor);
        log.info("Doctor assigned to institution: doctorId={}, institutionId={}", doctorId, institutionId);
    }

    @Transactional
    public void unassignInstitution(Long doctorId, Long institutionId) {
        log.info("Unassigning institution from doctor: doctorId={}, institutionId={}", doctorId, institutionId);
        Doctor doctor = findDoctorById(doctorId);
        Institution institution = findInstitutionById(institutionId);
        if (!doctor.hasInstitution(institution)) {
            throw new InstitutionNotAssignedException("Institution " + institutionId + " is not assigned to doctor " + doctorId);
        }
        doctor.unassignInstitution(institution);
        doctorRepository.save(doctor);
        log.info("Unassigned doctor from institution: doctorId={}, institutionId={}", doctorId, institutionId);
    }

    @Transactional(readOnly = true)
    public PageDto<InstitutionDto> getInstitutions(Long doctorId, Pageable pageable) {
        sortValidator.validate(pageable.getSort(), INSTITUTION_SORT_FIELDS);
        ensureDoctorExists(doctorId);
        Page<InstitutionDto> content = institutionRepository.findAllByDoctors_Id(doctorId, pageable)
                .map(institutionMapper::toDto);
        return PageDto.from(content);
    }

    private void ensureDoctorExists(Long doctorId) {
        if (!doctorRepository.existsById(doctorId)) {
            throw new DoctorNotFoundException("Doctor not found: " + doctorId);
        }
    }

    private User findUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found: " + userId));
    }

    private Patient findPatientById(Long patientId) {
        return patientRepository.findById(patientId)
                .orElseThrow(() -> new PatientNotFoundException("Patient not found: " + patientId));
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
