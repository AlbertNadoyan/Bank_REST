package com.example.bankcards.controller.admin;

import com.example.bankcards.dto.user.UserRequestDto;
import com.example.bankcards.dto.user.UserResponseDto;
import com.example.bankcards.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/admin/users")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Users Admin", description = "User management for administrators")
public class UserAdminController {

    private final UserService userService;

    @PostMapping
    @Operation(summary = "Create a user", description = "Registers a new user")
    public ResponseEntity<UserResponseDto> createUser(@RequestBody @Valid UserRequestDto requestDto) {
        log.info("Admin creating user: {}", requestDto.getUsername());
        UserResponseDto user = userService.createUser(requestDto);
        log.info("User created successfully: id={}", user.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(user);
    }

    @GetMapping
    @Operation(summary = "Get all users", description = "Retrieves a list of all users")
    public ResponseEntity<List<UserResponseDto>> getAllUsers() {
        log.info("Admin requesting list of all users");
        List<UserResponseDto> users = userService.getAllUsers();
        log.info("Returned {} users", users.size());
        return ResponseEntity.ok(users);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get user by ID", description = "Retrieves user details by UUID")
    public ResponseEntity<UserResponseDto> getUserById(@PathVariable("id") UUID id) {
        log.info("Admin requested user by ID: {}", id);
        UserResponseDto user = userService.getUserById(id);
        log.info("User found: id={}, username={}", user.getId(), user.getUsername());
        return ResponseEntity.ok(user);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update user", description = "Updates user information by ID")
    public ResponseEntity<UserResponseDto> updateUser(@PathVariable("id") UUID id, @RequestBody @Valid UserRequestDto dto) {
        log.info("Admin updating user: id={}, newUsername={}", id, dto.getUsername());
        UserResponseDto updatedUser = userService.updateUser(id, dto);
        log.info("User updated: id={}", updatedUser.getId());
        return ResponseEntity.ok(updatedUser);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete user", description = "Deletes a user by ID")
    public ResponseEntity<Void> deleteUser(@PathVariable("id") UUID id) {
        log.info("Admin deleting user with id={}", id);
        userService.deleteUserById(id);
        log.info("User deleted: id={}", id);
        return ResponseEntity.noContent().build();
    }
}
