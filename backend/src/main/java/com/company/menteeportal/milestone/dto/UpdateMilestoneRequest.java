package com.company.menteeportal.milestone.dto;

import com.company.menteeportal.common.enums.TaskStatus;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateMilestoneRequest {

    @Size(max = 200, message = "Name must not exceed 200 characters")
    private String name;

    private LocalDate targetDate;

    private LocalDate achievedDate;

    private TaskStatus status;

    @Size(max = 1000, message = "Description must not exceed 1000 characters")
    private String description;

    private Integer weekNumber;

    private Boolean isKeystoneEvent;

    private Integer displayOrder;
}
