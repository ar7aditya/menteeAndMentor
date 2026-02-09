package com.company.menteeportal.user.web;

import com.company.menteeportal.common.dto.ApiResponse;
import com.company.menteeportal.common.dto.PagedResponse;
import com.company.menteeportal.common.enums.UserRole;
import com.company.menteeportal.user.dto.*;
import com.company.menteeportal.user.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    public ResponseEntity<ApiResponse<PagedResponse<UserDto>>> getAllUsers(
            @RequestParam(required = false) UserRole role,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        PagedResponse<UserDto> users;
        if (role != null) {
            users = userService.getUsersByRole(role, pageable);
        } else {
            users = userService.getAllUsers(pageable);
        }
        return ResponseEntity.ok(ApiResponse.success(users));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'MENTOR') or @userSecurityService.isCurrentUser(#id)")
    public ResponseEntity<ApiResponse<UserDto>> getUserById(@PathVariable UUID id) {
        UserDto user = userService.getUserById(id);
        return ResponseEntity.ok(ApiResponse.success(user));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    public ResponseEntity<ApiResponse<UserDto>> createUser(@Valid @RequestBody CreateUserRequest request) {
        UserDto user = userService.createUser(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("User created successfully", user));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN') or @userSecurityService.isCurrentUser(#id)")
    public ResponseEntity<ApiResponse<UserDto>> updateUser(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateUserRequest request
    ) {
        UserDto user = userService.updateUser(id, request);
        return ResponseEntity.ok(ApiResponse.success("User updated successfully", user));
    }

    @PatchMapping("/{id}/deactivate")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deactivateUser(@PathVariable UUID id) {
        userService.deactivateUser(id);
        return ResponseEntity.ok(ApiResponse.success("User deactivated successfully"));
    }

    @PatchMapping("/{id}/activate")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    public ResponseEntity<ApiResponse<Void>> activateUser(@PathVariable UUID id) {
        userService.activateUser(id);
        return ResponseEntity.ok(ApiResponse.success("User activated successfully"));
    }

    // ========== Mentor Endpoints ==========

    @GetMapping("/mentors")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    public ResponseEntity<ApiResponse<List<MentorDto>>> getAllMentors() {
        List<MentorDto> mentors = userService.getAllMentors();
        return ResponseEntity.ok(ApiResponse.success(mentors));
    }

    @GetMapping("/mentors/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'MENTOR', 'MENTEE')")
    public ResponseEntity<ApiResponse<MentorDto>> getMentorById(@PathVariable UUID id) {
        MentorDto mentor = userService.getMentorById(id);
        return ResponseEntity.ok(ApiResponse.success(mentor));
    }

    // ========== Mentee Endpoints ==========

    @GetMapping("/mentees")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'MENTOR')")
    public ResponseEntity<ApiResponse<List<MenteeDto>>> getAllMentees() {
        List<MenteeDto> mentees = userService.getAllMentees();
        return ResponseEntity.ok(ApiResponse.success(mentees));
    }

    @GetMapping("/mentees/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'MENTOR') or @userSecurityService.isCurrentUser(#id)")
    public ResponseEntity<ApiResponse<MenteeDto>> getMenteeById(@PathVariable UUID id) {
        MenteeDto mentee = userService.getMenteeById(id);
        return ResponseEntity.ok(ApiResponse.success(mentee));
    }
}
