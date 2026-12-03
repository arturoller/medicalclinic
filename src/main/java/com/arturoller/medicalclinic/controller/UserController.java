package com.arturoller.medicalclinic.controller;

import com.arturoller.medicalclinic.dto.*;
import com.arturoller.medicalclinic.service.UserService;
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

@Tag(name = "Users", description = "User accounts that patients and doctors are assigned to")
@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;

    @Operation(summary = "List users",
            description = "Returns users stored in the system. Sort fields: `id`, `email`.")
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public PageDto<UserDto> list(@ParameterObject @PageableDefault Pageable pageable) {
        return userService.list(pageable);
    }

    @Operation(summary = "Get user by ID")
    @GetMapping("/{userId}")
    @ResponseStatus(HttpStatus.OK)
    public UserDto getById(@Parameter(description = "User ID", example = "1") @PathVariable Long userId) {
        return userService.getById(userId);
    }

    @Operation(summary = "Change user email",
            description = "The email must be valid and unique.")
    @PatchMapping("/{userId}")
    @ResponseStatus(HttpStatus.OK)
    public UserDto update(@Parameter(description = "User ID", example = "1") @PathVariable Long userId,
                          @Valid @RequestBody UpdateUserCommand command) {
        return userService.update(userId, command);
    }

    @Operation(summary = "Change password",
            description = "Requires the current password. The new password must be different from the current one.")
    @PatchMapping("/{userId}/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changePassword(@Parameter(description = "User ID", example = "1") @PathVariable Long userId,
                               @Valid @RequestBody ChangePasswordUserCommand command) {
        userService.changePassword(userId, command);
    }

    @Operation(summary = "Delete user",
            description = "A user assigned to a patient or a doctor cannot be deleted.")
    @DeleteMapping("/{userId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@Parameter(description = "User ID", example = "1") @PathVariable Long userId) {
        userService.delete(userId);
    }

    @Operation(summary = "Create user",
            description = "The password is stored as a BCrypt hash and is never returned. The email must be unique.")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserDto create(@Valid @RequestBody CreateUserCommand command) {
        return userService.create(command);
    }
}
