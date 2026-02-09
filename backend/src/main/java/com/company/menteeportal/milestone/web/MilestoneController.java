package com.company.menteeportal.milestone.web;

import com.company.menteeportal.common.dto.ApiResponse;
import com.company.menteeportal.milestone.dto.CreateMilestoneRequest;
import com.company.menteeportal.milestone.dto.MilestoneDto;
import com.company.menteeportal.milestone.dto.UpdateMilestoneRequest;
import com.company.menteeportal.milestone.service.MilestoneService;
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
public class MilestoneController {

    private final MilestoneService milestoneService;

    // ========== Milestone CRUD ==========

    @GetMapping("/milestones/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<MilestoneDto>> getMilestoneById(@PathVariable UUID id) {
        MilestoneDto milestone = milestoneService.getMilestoneById(id);
        return ResponseEntity.ok(ApiResponse.success(milestone));
    }

    @PostMapping("/milestones")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    public ResponseEntity<ApiResponse<MilestoneDto>> createMilestone(
            @Valid @RequestBody CreateMilestoneRequest request
    ) {
        MilestoneDto milestone = milestoneService.createMilestone(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Milestone created successfully", milestone));
    }

    @PutMapping("/milestones/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    public ResponseEntity<ApiResponse<MilestoneDto>> updateMilestone(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateMilestoneRequest request
    ) {
        MilestoneDto milestone = milestoneService.updateMilestone(id, request);
        return ResponseEntity.ok(ApiResponse.success("Milestone updated successfully", milestone));
    }

    @PatchMapping("/milestones/{id}/complete")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'MENTOR')")
    public ResponseEntity<ApiResponse<MilestoneDto>> markMilestoneCompleted(@PathVariable UUID id) {
        MilestoneDto milestone = milestoneService.markMilestoneCompleted(id);
        return ResponseEntity.ok(ApiResponse.success("Milestone marked as completed", milestone));
    }

    @PatchMapping("/milestones/{id}/status")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'MENTOR')")
    public ResponseEntity<ApiResponse<MilestoneDto>> updateMilestoneStatus(
            @PathVariable UUID id,
            @RequestParam String status
    ) {
        MilestoneDto milestone = milestoneService.updateMilestoneStatus(id, status);
        return ResponseEntity.ok(ApiResponse.success("Milestone status updated", milestone));
    }

    @DeleteMapping("/milestones/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteMilestone(@PathVariable UUID id) {
        milestoneService.deleteMilestone(id);
        return ResponseEntity.ok(ApiResponse.success("Milestone deleted successfully"));
    }

    // ========== Program Milestones ==========

    @GetMapping("/programs/{programId}/milestones")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<MilestoneDto>>> getMilestonesByProgram(@PathVariable UUID programId) {
        List<MilestoneDto> milestones = milestoneService.getMilestonesByProgram(programId);
        return ResponseEntity.ok(ApiResponse.success(milestones));
    }

    @PostMapping("/programs/{programId}/milestones")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    public ResponseEntity<ApiResponse<MilestoneDto>> createMilestoneForProgram(
            @PathVariable UUID programId,
            @Valid @RequestBody CreateMilestoneRequest request
    ) {
        request.setProgramId(programId);
        MilestoneDto milestone = milestoneService.createMilestone(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Milestone created successfully", milestone));
    }

    @GetMapping("/programs/{programId}/milestones/keystone")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<MilestoneDto>>> getKeystoneMilestones(@PathVariable UUID programId) {
        List<MilestoneDto> milestones = milestoneService.getKeystoneMilestones(programId);
        return ResponseEntity.ok(ApiResponse.success(milestones));
    }

    // ========== Learning Journey Milestones ==========

    @GetMapping("/learning-journeys/{journeyId}/milestones")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<MilestoneDto>>> getMilestonesByLearningJourney(
            @PathVariable UUID journeyId
    ) {
        List<MilestoneDto> milestones = milestoneService.getMilestonesByLearningJourney(journeyId);
        return ResponseEntity.ok(ApiResponse.success(milestones));
    }
}
