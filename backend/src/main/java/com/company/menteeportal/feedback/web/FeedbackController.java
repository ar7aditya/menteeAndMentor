package com.company.menteeportal.feedback.web;

import com.company.menteeportal.common.dto.ApiResponse;
import com.company.menteeportal.common.dto.PagedResponse;
import com.company.menteeportal.feedback.dto.CreateFeedbackRequest;
import com.company.menteeportal.feedback.dto.FeedbackDto;
import com.company.menteeportal.feedback.dto.FeedbackSummaryDto;
import com.company.menteeportal.feedback.service.FeedbackService;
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
@RequestMapping
@RequiredArgsConstructor
public class FeedbackController {

    private final FeedbackService feedbackService;

    // ========== Feedback CRUD ==========

    @GetMapping("/feedback/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<FeedbackDto>> getFeedbackById(@PathVariable UUID id) {
        FeedbackDto feedback = feedbackService.getFeedbackById(id);
        return ResponseEntity.ok(ApiResponse.success(feedback));
    }

    @PostMapping("/feedback")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<FeedbackDto>> createFeedback(
            @Valid @RequestBody CreateFeedbackRequest request
    ) {
        FeedbackDto feedback = feedbackService.createFeedback(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Feedback submitted successfully", feedback));
    }

    @DeleteMapping("/feedback/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Void>> deleteFeedback(@PathVariable UUID id) {
        feedbackService.deleteFeedback(id);
        return ResponseEntity.ok(ApiResponse.success("Feedback deleted successfully"));
    }

    // ========== User Feedback ==========

    @GetMapping("/users/{userId}/feedback/received")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN') or @userSecurityService.isCurrentUser(#userId)")
    public ResponseEntity<ApiResponse<List<FeedbackDto>>> getFeedbackReceivedByUser(@PathVariable UUID userId) {
        List<FeedbackDto> feedback = feedbackService.getFeedbackReceivedByUser(userId);
        return ResponseEntity.ok(ApiResponse.success(feedback));
    }

    @GetMapping("/users/{userId}/feedback/received/paged")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN') or @userSecurityService.isCurrentUser(#userId)")
    public ResponseEntity<ApiResponse<PagedResponse<FeedbackDto>>> getFeedbackReceivedByUserPaged(
            @PathVariable UUID userId,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        PagedResponse<FeedbackDto> feedback = feedbackService.getFeedbackReceivedByUserPaged(userId, pageable);
        return ResponseEntity.ok(ApiResponse.success(feedback));
    }

    @GetMapping("/users/{userId}/feedback/given")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN') or @userSecurityService.isCurrentUser(#userId)")
    public ResponseEntity<ApiResponse<List<FeedbackDto>>> getFeedbackGivenByUser(@PathVariable UUID userId) {
        List<FeedbackDto> feedback = feedbackService.getFeedbackGivenByUser(userId);
        return ResponseEntity.ok(ApiResponse.success(feedback));
    }

    @GetMapping("/users/{userId}/feedback/summary")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'MENTOR') or @userSecurityService.isCurrentUser(#userId)")
    public ResponseEntity<ApiResponse<FeedbackSummaryDto>> getFeedbackSummary(@PathVariable UUID userId) {
        FeedbackSummaryDto summary = feedbackService.getFeedbackSummary(userId);
        return ResponseEntity.ok(ApiResponse.success(summary));
    }

    // ========== Mentee Feedback (Architecture-specified endpoint) ==========

    @GetMapping("/mentees/{menteeId}/feedback")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'MENTOR') or @userSecurityService.isCurrentUser(#menteeId)")
    public ResponseEntity<ApiResponse<List<FeedbackDto>>> getMenteeFeedback(@PathVariable UUID menteeId) {
        List<FeedbackDto> feedback = feedbackService.getFeedbackReceivedByUser(menteeId);
        return ResponseEntity.ok(ApiResponse.success(feedback));
    }

    // ========== Mentor-Mentee Feedback ==========

    @GetMapping("/mentors/{mentorId}/mentees/{menteeId}/feedback")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN') or @userSecurityService.isCurrentUser(#mentorId) or @userSecurityService.isCurrentUser(#menteeId)")
    public ResponseEntity<ApiResponse<List<FeedbackDto>>> getMentorToMenteeFeedback(
            @PathVariable UUID mentorId,
            @PathVariable UUID menteeId
    ) {
        List<FeedbackDto> feedback = feedbackService.getMentorToMenteeFeedback(mentorId, menteeId);
        return ResponseEntity.ok(ApiResponse.success(feedback));
    }

    @GetMapping("/mentees/{menteeId}/mentors/{mentorId}/feedback")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN') or @userSecurityService.isCurrentUser(#mentorId) or @userSecurityService.isCurrentUser(#menteeId)")
    public ResponseEntity<ApiResponse<List<FeedbackDto>>> getMenteeToMentorFeedback(
            @PathVariable UUID menteeId,
            @PathVariable UUID mentorId
    ) {
        List<FeedbackDto> feedback = feedbackService.getMenteeToMentorFeedback(menteeId, mentorId);
        return ResponseEntity.ok(ApiResponse.success(feedback));
    }
}
