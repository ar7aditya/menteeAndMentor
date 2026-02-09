package com.company.menteeportal.mapping.web;

import com.company.menteeportal.common.dto.ApiResponse;
import com.company.menteeportal.mapping.dto.CreateMappingRequest;
import com.company.menteeportal.mapping.dto.MentorMappingDto;
import com.company.menteeportal.mapping.dto.UpdateMappingRequest;
import com.company.menteeportal.mapping.service.MentorMenteeMappingService;
import com.company.menteeportal.user.dto.MenteeDto;
import com.company.menteeportal.user.dto.MentorDto;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping
@RequiredArgsConstructor
public class MentorMenteeMappingController {

    private final MentorMenteeMappingService mappingService;

    // ========== Program-based mapping endpoints ==========

    @GetMapping("/programs/{programId}/mappings")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    public ResponseEntity<ApiResponse<List<MentorMappingDto>>> getMappingsByProgram(
            @PathVariable UUID programId,
            @RequestParam(required = false) Boolean activeOnly
    ) {
        List<MentorMappingDto> mappings;
        if (Boolean.TRUE.equals(activeOnly)) {
            mappings = mappingService.getActiveMappingsByProgram(programId);
        } else {
            mappings = mappingService.getMappingsByProgram(programId);
        }
        return ResponseEntity.ok(ApiResponse.success(mappings));
    }

    @PostMapping("/programs/{programId}/mappings")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    public ResponseEntity<ApiResponse<MentorMappingDto>> createMapping(
            @PathVariable UUID programId,
            @Valid @RequestBody CreateMappingRequest request
    ) {
        // Override programId from path
        request.setProgramId(programId);
        MentorMappingDto mapping = mappingService.createMapping(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Mapping created successfully", mapping));
    }

    // ========== Mapping CRUD endpoints ==========

    @GetMapping("/mappings/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    public ResponseEntity<ApiResponse<MentorMappingDto>> getMappingById(@PathVariable UUID id) {
        MentorMappingDto mapping = mappingService.getMappingById(id);
        return ResponseEntity.ok(ApiResponse.success(mapping));
    }

    @PutMapping("/mappings/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    public ResponseEntity<ApiResponse<MentorMappingDto>> updateMapping(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateMappingRequest request
    ) {
        MentorMappingDto mapping = mappingService.updateMapping(id, request);
        return ResponseEntity.ok(ApiResponse.success("Mapping updated successfully", mapping));
    }

    @DeleteMapping("/mappings/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteMapping(@PathVariable UUID id) {
        mappingService.deleteMapping(id);
        return ResponseEntity.ok(ApiResponse.success("Mapping deleted successfully"));
    }

    @PatchMapping("/mappings/{id}/deactivate")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deactivateMapping(@PathVariable UUID id) {
        mappingService.deactivateMapping(id);
        return ResponseEntity.ok(ApiResponse.success("Mapping deactivated successfully"));
    }

    // ========== Mentor-based endpoints ==========

    @GetMapping("/mentors/{mentorId}/mentees")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN') or @mappingSecurityService.isMentor(#mentorId)")
    public ResponseEntity<ApiResponse<List<MenteeDto>>> getMenteesByMentor(@PathVariable UUID mentorId) {
        List<MenteeDto> mentees = mappingService.getMenteesByMentor(mentorId);
        return ResponseEntity.ok(ApiResponse.success(mentees));
    }

    @GetMapping("/mentors/{mentorId}/mappings")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN') or @mappingSecurityService.isMentor(#mentorId)")
    public ResponseEntity<ApiResponse<List<MentorMappingDto>>> getMappingsByMentor(@PathVariable UUID mentorId) {
        List<MentorMappingDto> mappings = mappingService.getMappingsByMentor(mentorId);
        return ResponseEntity.ok(ApiResponse.success(mappings));
    }

    @GetMapping("/mentors/with-mentees")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    public ResponseEntity<ApiResponse<List<MentorDto>>> getMentorsWithMentees() {
        List<MentorDto> mentors = mappingService.getMentorsWithMentees();
        return ResponseEntity.ok(ApiResponse.success(mentors));
    }

    // ========== Mentee-based endpoints ==========

    @GetMapping("/mentees/{menteeId}/mentor")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'MENTOR') or @userSecurityService.isCurrentUser(#menteeId)")
    public ResponseEntity<ApiResponse<MentorDto>> getMentorByMentee(@PathVariable UUID menteeId) {
        MentorDto mentor = mappingService.getMentorByMentee(menteeId);
        return ResponseEntity.ok(ApiResponse.success(mentor));
    }

    @GetMapping("/mentees/{menteeId}/mappings")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'MENTOR') or @userSecurityService.isCurrentUser(#menteeId)")
    public ResponseEntity<ApiResponse<List<MentorMappingDto>>> getMappingsByMentee(@PathVariable UUID menteeId) {
        List<MentorMappingDto> mappings = mappingService.getMappingsByMentee(menteeId);
        return ResponseEntity.ok(ApiResponse.success(mappings));
    }
}
