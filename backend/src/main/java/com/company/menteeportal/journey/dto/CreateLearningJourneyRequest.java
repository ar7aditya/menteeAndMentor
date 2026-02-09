package com.company.menteeportal.journey.dto;

import jakarta.validation.constraints.NotNull;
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
public class CreateLearningJourneyRequest {

    @NotNull(message = "Mentee ID is required")
    private UUID menteeId;

    @NotNull(message = "Program ID is required")
    private UUID programId;

    private UUID mappingId;

    private LocalDate startDate;

    private String notes;
}
