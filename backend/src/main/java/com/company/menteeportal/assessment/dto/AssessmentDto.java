package com.company.menteeportal.assessment.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for Assessment entity
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AssessmentDto {
    private String id;
    private String menteeId;
    private String menteeName;
    private String evaluatorId;
    private String evaluatorName;
    private String learningJourneyId;
    
    private String assessmentType;
    private String status;
    private String scheduledDate;
    private String completedDate;
    
    // Scores
    private Integer overallScore;
    private String overallRating;
    private Integer technicalCompetency;
    private Integer communicationSkills;
    private Integer problemSolving;
    private Integer initiative;
    private Integer teamwork;
    private Integer adaptability;
    
    // Text feedback
    private String accomplishments;
    private String goalsMet;
    private String areasOfStrength;
    private String areasForDevelopment;
    private String goalsForNextPeriod;
    private String evaluatorComments;
    private String menteeComments;
    
    private Boolean menteeAcknowledged;
    private String acknowledgedDate;
    private String recommendation;
    
    private String createdAt;
}
