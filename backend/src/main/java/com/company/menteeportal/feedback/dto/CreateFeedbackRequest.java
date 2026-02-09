package com.company.menteeportal.feedback.dto;

import com.company.menteeportal.common.enums.FeedbackType;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateFeedbackRequest {

    @NotNull(message = "Recipient user ID is required")
    private UUID toUserId;

    @NotNull(message = "Feedback type is required")
    private FeedbackType feedbackType;

    @NotNull(message = "Rating is required")
    @Min(value = 1, message = "Rating must be at least 1")
    @Max(value = 5, message = "Rating must be at most 5")
    private Integer rating;

    @Size(max = 3000, message = "Comments must not exceed 3000 characters")
    private String comments;

    private Boolean isAnonymous;

    private Integer weekNumber;

    private String periodLabel;

    // Detailed ratings (optional)
    @Min(value = 1) @Max(value = 5)
    private Integer communicationRating;

    @Min(value = 1) @Max(value = 5)
    private Integer technicalSkillsRating;

    @Min(value = 1) @Max(value = 5)
    private Integer availabilityRating;

    @Min(value = 1) @Max(value = 5)
    private Integer overallSatisfactionRating;

    @Size(max = 1000)
    private String strengths;

    @Size(max = 1000)
    private String areasForImprovement;
}
