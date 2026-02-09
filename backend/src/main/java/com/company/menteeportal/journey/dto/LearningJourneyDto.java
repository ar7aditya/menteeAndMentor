package com.company.menteeportal.journey.dto;

import com.company.menteeportal.milestone.dto.MilestoneDto;
import com.company.menteeportal.task.dto.TaskDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * DTO matching frontend LearningJourney type
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LearningJourneyDto {
    private String id;
    private String menteeId;
    private String menteeName;
    private String programId;
    private String programName;
    private String mentorId;
    private String mentorName;
    
    private String startDate;
    private String day30TargetDate;
    private String day60TargetDate;
    private String day90TargetDate;
    
    // Progress percentages
    private Integer day30Progress;
    private Integer day60Progress;
    private Integer day90Progress;
    private Integer overallProgress;
    
    // Current phase info
    private Integer currentPhase;
    private String currentPhaseName;
    private Integer daysIntoJourney;
    private Integer daysRemaining;
    
    private Boolean isCompleted;
    private String completedDate;
    
    // Tasks and milestones (optional - loaded on demand)
    private List<TaskDto> tasks;
    private List<MilestoneDto> milestones;
    
    // Phase-specific task counts
    private PhaseProgress phase30;
    private PhaseProgress phase60;
    private PhaseProgress phase90;
}
