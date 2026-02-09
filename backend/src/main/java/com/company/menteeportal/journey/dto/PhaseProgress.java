package com.company.menteeportal.journey.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PhaseProgress {
    private Integer totalTasks;
    private Integer completedTasks;
    private Integer totalMilestones;
    private Integer completedMilestones;
    private Integer progressPercent;
    private String status; // NOT_STARTED, IN_PROGRESS, COMPLETED
}
