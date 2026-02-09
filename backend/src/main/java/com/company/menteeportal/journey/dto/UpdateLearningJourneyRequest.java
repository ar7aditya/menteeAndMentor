package com.company.menteeportal.journey.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateLearningJourneyRequest {
    private Integer day30Progress;
    private Integer day60Progress;
    private Integer day90Progress;
    private Integer currentPhase;
    private Boolean isCompleted;
    private String notes;
}
