package com.company.menteeportal.mapping.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateMappingRequest {

    @NotNull(message = "Program ID is required")
    private UUID programId;

    @NotNull(message = "Mentor ID is required")
    private UUID mentorId;

    @NotNull(message = "Mentee ID is required")
    private UUID menteeId;
}
