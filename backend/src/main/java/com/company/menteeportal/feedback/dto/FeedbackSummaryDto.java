package com.company.menteeportal.feedback.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FeedbackSummaryDto {
    private String userId;
    private String userName;
    private Double averageRating;
    private Long totalFeedbackReceived;
    private Long totalFeedbackGiven;
    private Double averageCommunicationRating;
    private Double averageTechnicalSkillsRating;
    private Double averageAvailabilityRating;
    private Double averageOverallSatisfactionRating;
}
