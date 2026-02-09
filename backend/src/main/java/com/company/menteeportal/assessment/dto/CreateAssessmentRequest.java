package com.company.menteeportal.assessment.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateAssessmentRequest {

    @NotNull(message = "Mentee ID is required")
    private UUID menteeId;

    @NotBlank(message = "Assessment type is required")
    private String assessmentType;

    private UUID learningJourneyId;

    private LocalDate scheduledDate;

    // Optional initial scores
    @Min(0) @Max(100)
    private Integer overallScore;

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
}
