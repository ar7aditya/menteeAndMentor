package com.company.menteeportal.milestone.dto;

import com.company.menteeportal.common.enums.TaskStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO matching frontend Milestone type
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MilestoneDto {
    private String id;
    private String name;
    private String date;            // Target date (for frontend compatibility)
    private String achievedDate;
    private TaskStatus status;
    private String description;
    private Integer weekNumber;
    private Boolean isKeystoneEvent;
    private String programId;
    private String learningJourneyId;
    private Integer displayOrder;
}
