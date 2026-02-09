package com.company.menteeportal.program.dto;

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
public class UpdateProgramRequest {

    @Size(max = 200, message = "Program name must not exceed 200 characters")
    private String name;

    private Integer year;

    @Size(max = 1000, message = "Description must not exceed 1000 characters")
    private String description;

    private LocalDate startDate;

    private LocalDate endDate;

    private Boolean isActive;
}
