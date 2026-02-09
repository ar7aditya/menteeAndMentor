package com.company.menteeportal.assessment.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateAssessmentRequest {

    // Scores
    @Min(0) @Max(100)
    private Integer overallScore;

    private String overallRating;

    @Min(1) @Max(5)
    private Integer technicalCompetency;

    @Min(1) @Max(5)
    private Integer communicationSkills;

    @Min(1) @Max(5)
    private Integer problemSolving;

    @Min(1) @Max(5)
    private Integer initiative;

    @Min(1) @Max(5)
    private Integer teamwork;

    @Min(1) @Max(5)
    private Integer adaptability;

    // Text feedback
    @Size(max = 2000)
    private String accomplishments;

    @Size(max = 2000)
    private String goalsMet;

    @Size(max = 2000)
    private String areasOfStrength;

    @Size(max = 2000)
    private String areasForDevelopment;

    @Size(max = 2000)
    private String goalsForNextPeriod;

    @Size(max = 3000)
    private String evaluatorComments;

    @Size(max = 2000)
    private String menteeComments;

    private String recommendation;
}
