package com.company.menteeportal.feedback.dto;

import com.company.menteeportal.common.enums.FeedbackType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO matching frontend Feedback type
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FeedbackDto {
    private String id;
    private String fromUserId;
    private String fromUserName;
    private String toUserId;
    private String toUserName;
    private FeedbackType feedbackType;
    private Integer rating;
    private String comments;
    private Boolean isAnonymous;
    private Integer weekNumber;
    private String periodLabel;
    private String createdAt;
    
    // Detailed ratings
    private Integer communicationRating;
    private Integer technicalSkillsRating;
    private Integer availabilityRating;
    private Integer overallSatisfactionRating;
    private String strengths;
    private String areasForImprovement;
}
