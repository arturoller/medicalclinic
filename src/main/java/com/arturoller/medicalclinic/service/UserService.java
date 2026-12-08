package com.arturoller.medicalclinic.service;

import com.arturoller.medicalclinic.dto.*;
import com.arturoller.medicalclinic.exception.*;
import com.arturoller.medicalclinic.mapper.UserMapper;
import com.arturoller.medicalclinic.model.User;
import com.arturoller.medicalclinic.repository.DoctorRepository;
import com.arturoller.medicalclinic.repository.PatientRepository;
import com.arturoller.medicalclinic.repository.UserRepository;
import com.arturoller.medicalclinic.util.SortValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("id", "email");
    private final SortValidator sortValidator;

    @Transactional(readOnly = true)
    public PageDto<UserDto> list(Pageable pageable) {
        sortValidator.validate(pageable.getSort(), ALLOWED_SORT_FIELDS);
        Page<UserDto> content = userRepository.findAll(pageable)
                .map(userMapper::toDto);
        return PageDto.from(content);
    }

    @Transactional(readOnly = true)
    public UserDto getById(Long userId) {
        return userMapper.toDto(findById(userId));
    }

    @Transactional
    public UserDto create(CreateUserCommand command) {
        log.info("Creating user: {}", command.email());
        if (userRepository.existsByEmail(command.email())) {
            throw new EmailAlreadyTakenException("Email already exists: " + command.email());
        }
        User user = userRepository.save(userMapper.toModel(command));
        log.info("User created: userId={}", user.getId());
        return userMapper.toDto(user);
    }

    @Transactional
    public UserDto update(Long userId, UpdateUserCommand command) {
        log.info("Updating user: userId={}", userId);
        User user = findById(userId);
        if (!user.getEmail().equals(command.email()) && userRepository.existsByEmail(command.email())) {
            throw new EmailAlreadyTakenException("Email already exists: " + command.email());
        }
        user.update(command);
        user = userRepository.save(user);
        log.info("User updated: userId={}", user.getId());
        return userMapper.toDto(user);
    }

    @Transactional
    public void changePassword(Long userId, ChangePasswordUserCommand command) {
        log.info("Changing password for user: userId={}", userId);
        User user = findById(userId);
        if (!passwordEncoder.matches(command.currentPassword(), user.getPasswordHash())) {
            throw new UserCurrentPasswordDoesNotMatchException("Current password is incorrect");
        }
        if (passwordEncoder.matches(command.newPassword(), user.getPasswordHash())) {
            throw new UserNewPasswordIsTheSameException("New password must be different from the current one");
        }
        user.changePassword(passwordEncoder.encode(command.newPassword()));
        userRepository.save(user);
        log.info("User password changed: userId={}", user.getId());
    }

    @Transactional
    public void delete(Long userId) {
        log.info("Deleting user: userId={}", userId);
        User user = findById(userId);
        if (patientRepository.existsByUserId(userId)) {
            throw new UserAlreadyAssignedException("User is assigned to a patient: " + userId);
        }
        if (doctorRepository.existsByUserId(userId)) {
            throw new UserAlreadyAssignedException("User is assigned to a doctor: " + userId);
        }
        userRepository.delete(user);
        log.info("User deleted: userId={}", userId);
    }

    private User findById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found: " + userId));
    }
}
