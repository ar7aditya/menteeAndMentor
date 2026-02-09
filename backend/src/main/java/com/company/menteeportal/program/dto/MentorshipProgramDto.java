package com.company.menteeportal.program.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO matching frontend MentorshipProgram type
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MentorshipProgramDto {
    private String id;
    private String name;
    private Integer year;
    private String description;
    private String startDate;
    private String endDate;
    private Boolean isActive;
    private String createdAt;
}
