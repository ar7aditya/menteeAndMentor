package com.company.menteeportal.task.dto;

import com.company.menteeportal.common.enums.TaskPriority;
import com.company.menteeportal.common.enums.TaskStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO matching frontend Task type
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaskDto {
    private String id;
    private String title;
    private String description;
    private TaskStatus status;
    private TaskPriority priority;
    private String dueDate;
    private Integer progress;
    private String assignedTo;      // User ID
    private String createdBy;       // User ID
    private String createdAt;
    private String category;
    private Integer estimatedHours;
    
    // Extended info
    private String assignedToName;
    private String createdByName;
}
