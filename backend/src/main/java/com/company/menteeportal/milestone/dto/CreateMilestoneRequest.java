package com.company.menteeportal.milestone.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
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
public class CreateMilestoneRequest {

    @NotBlank(message = "Name is required")
    @Size(max = 200, message = "Name must not exceed 200 characters")
    private String name;

    private LocalDate targetDate;

    @Size(max = 1000, message = "Description must not exceed 1000 characters")
    private String description;

    private Integer weekNumber;

    private Boolean isKeystoneEvent;

    private UUID programId;

    private UUID learningJourneyId;

    private Integer displayOrder;
}
