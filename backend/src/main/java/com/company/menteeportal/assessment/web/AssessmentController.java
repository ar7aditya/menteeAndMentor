package com.company.menteeportal.assessment.web;

import com.company.menteeportal.assessment.dto.AssessmentDto;
import com.company.menteeportal.assessment.dto.CreateAssessmentRequest;
import com.company.menteeportal.assessment.dto.UpdateAssessmentRequest;
import com.company.menteeportal.assessment.service.AssessmentService;
import com.company.menteeportal.common.dto.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping
@RequiredArgsConstructor
public class AssessmentController {

    private final AssessmentService assessmentService;

    // ========== Assessment CRUD ==========

    @GetMapping("/assessments/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<AssessmentDto>> getAssessmentById(@PathVariable UUID id) {
        AssessmentDto assessment = assessmentService.getAssessmentById(id);
        return ResponseEntity.ok(ApiResponse.success(assessment));
    }

    @PostMapping("/assessments")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'MENTOR')")
    public ResponseEntity<ApiResponse<AssessmentDto>> createAssessment(
            @Valid @RequestBody CreateAssessmentRequest request
    ) {
        AssessmentDto assessment = assessmentService.createAssessment(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Assessment created successfully", assessment));
    }

    @PutMapping("/assessments/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'MENTOR')")
    public ResponseEntity<ApiResponse<AssessmentDto>> updateAssessment(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateAssessmentRequest request
    ) {
        AssessmentDto assessment = assessmentService.updateAssessment(id, request);
        return ResponseEntity.ok(ApiResponse.success("Assessment updated successfully", assessment));
    }

    @PostMapping("/assessments/{id}/submit")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'MENTOR')")
    public ResponseEntity<ApiResponse<AssessmentDto>> submitAssessment(@PathVariable UUID id) {
        AssessmentDto assessment = assessmentService.submitAssessment(id);
        return ResponseEntity.ok(ApiResponse.success("Assessment submitted successfully", assessment));
    }

    @PostMapping("/assessments/{id}/approve")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    public ResponseEntity<ApiResponse<AssessmentDto>> approveAssessment(@PathVariable UUID id) {
        AssessmentDto assessment = assessmentService.approveAssessment(id);
        return ResponseEntity.ok(ApiResponse.success("Assessment approved successfully", assessment));
    }

    @PostMapping("/assessments/{id}/acknowledge")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<AssessmentDto>> acknowledgeAssessment(
            @PathVariable UUID id,
            @RequestBody(required = false) Map<String, String> body
    ) {
        String comments = body != null ? body.get("menteeComments") : null;
        AssessmentDto assessment = assessmentService.acknowledgeAssessment(id, comments);
        return ResponseEntity.ok(ApiResponse.success("Assessment acknowledged successfully", assessment));
    }

    @DeleteMapping("/assessments/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteAssessment(@PathVariable UUID id) {
        assessmentService.deleteAssessment(id);
        return ResponseEntity.ok(ApiResponse.success("Assessment deleted successfully"));
    }

    // ========== Mentee Assessments ==========

    @GetMapping("/mentees/{menteeId}/assessments")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'MENTOR') or @userSecurityService.isCurrentUser(#menteeId)")
    public ResponseEntity<ApiResponse<List<AssessmentDto>>> getAssessmentsByMentee(@PathVariable UUID menteeId) {
        List<AssessmentDto> assessments = assessmentService.getAssessmentsByMentee(menteeId);
        return ResponseEntity.ok(ApiResponse.success(assessments));
    }

    // ========== Evaluator Assessments ==========

    @GetMapping("/mentors/{mentorId}/assessments")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN') or @userSecurityService.isCurrentUser(#mentorId)")
    public ResponseEntity<ApiResponse<List<AssessmentDto>>> getAssessmentsByEvaluator(@PathVariable UUID mentorId) {
        List<AssessmentDto> assessments = assessmentService.getAssessmentsByEvaluator(mentorId);
        return ResponseEntity.ok(ApiResponse.success(assessments));
    }

    @GetMapping("/mentors/{mentorId}/assessments/pending")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN') or @userSecurityService.isCurrentUser(#mentorId)")
    public ResponseEntity<ApiResponse<List<AssessmentDto>>> getPendingAssessments(@PathVariable UUID mentorId) {
        List<AssessmentDto> assessments = assessmentService.getPendingAssessments(mentorId);
        return ResponseEntity.ok(ApiResponse.success(assessments));
    }

    // ========== Learning Journey Assessments ==========

    @GetMapping("/learning-journeys/{journeyId}/assessments")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<AssessmentDto>>> getAssessmentsByJourney(@PathVariable UUID journeyId) {
        List<AssessmentDto> assessments = assessmentService.getAssessmentsByJourney(journeyId);
        return ResponseEntity.ok(ApiResponse.success(assessments));
    }
}
