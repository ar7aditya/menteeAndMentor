package com.company.menteeportal.journey.web;

import com.company.menteeportal.common.dto.ApiResponse;
import com.company.menteeportal.journey.dto.CreateLearningJourneyRequest;
import com.company.menteeportal.journey.dto.LearningJourneyDto;
import com.company.menteeportal.journey.dto.UpdateLearningJourneyRequest;
import com.company.menteeportal.journey.service.LearningJourneyService;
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
public class LearningJourneyController {

    private final LearningJourneyService journeyService;

    // ========== Journey CRUD ==========

    @GetMapping("/learning-journeys/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<LearningJourneyDto>> getJourneyById(
            @PathVariable UUID id,
            @RequestParam(defaultValue = "false") boolean includeTasks,
            @RequestParam(defaultValue = "false") boolean includeMilestones
    ) {
        LearningJourneyDto journey = journeyService.getJourneyById(id, includeTasks, includeMilestones);
        return ResponseEntity.ok(ApiResponse.success(journey));
    }

    @PostMapping("/learning-journeys")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    public ResponseEntity<ApiResponse<LearningJourneyDto>> createJourney(
            @Valid @RequestBody CreateLearningJourneyRequest request
    ) {
        LearningJourneyDto journey = journeyService.createJourney(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Learning journey created successfully", journey));
    }

    @PutMapping("/learning-journeys/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'MENTOR')")
    public ResponseEntity<ApiResponse<LearningJourneyDto>> updateJourney(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateLearningJourneyRequest request
    ) {
        LearningJourneyDto journey = journeyService.updateJourney(id, request);
        return ResponseEntity.ok(ApiResponse.success("Learning journey updated successfully", journey));
    }

    @PostMapping("/learning-journeys/{id}/recalculate")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'MENTOR')")
    public ResponseEntity<ApiResponse<LearningJourneyDto>> recalculateProgress(@PathVariable UUID id) {
        LearningJourneyDto journey = journeyService.recalculateProgress(id);
        return ResponseEntity.ok(ApiResponse.success("Progress recalculated successfully", journey));
    }

    @DeleteMapping("/learning-journeys/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteJourney(@PathVariable UUID id) {
        journeyService.deleteJourney(id);
        return ResponseEntity.ok(ApiResponse.success("Learning journey deleted successfully"));
    }

    // ========== Mentee Journey ==========

    @GetMapping("/mentees/{menteeId}/learning-journey")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'MENTOR') or @userSecurityService.isCurrentUser(#menteeId)")
    public ResponseEntity<ApiResponse<LearningJourneyDto>> getJourneyByMentee(
            @PathVariable UUID menteeId,
            @RequestParam(defaultValue = "false") boolean includeTasks,
            @RequestParam(defaultValue = "false") boolean includeMilestones
    ) {
        LearningJourneyDto journey = journeyService.getJourneyByMentee(menteeId, includeTasks, includeMilestones);
        return ResponseEntity.ok(ApiResponse.success(journey));
    }

    // ========== Program Journeys ==========

    @GetMapping("/programs/{programId}/learning-journeys")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'MENTOR')")
    public ResponseEntity<ApiResponse<List<LearningJourneyDto>>> getJourneysByProgram(@PathVariable UUID programId) {
        List<LearningJourneyDto> journeys = journeyService.getJourneysByProgram(programId);
        return ResponseEntity.ok(ApiResponse.success(journeys));
    }
}
